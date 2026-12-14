import { FormEvent, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { api, errorMessage } from "../api/client";
import type { Collection, Garment, Showroom as ShowroomModel } from "../api/types";
import { useApi } from "../hooks/useApi";
import { Badge, Empty, ErrorAlert, Loading, OkAlert, PageHeader, StatusBadge, Swatches } from "../components/ui";
import { formatDate, formatMoney, parsePalette } from "../lib/format";
import { looksFromGarments } from "../lib/looks";
import { ShowroomCanvas } from "../three/garmentScene";

export default function Showroom() {
  const showrooms = useApi<ShowroomModel[]>(() => api.get("/showrooms"));
  const collections = useApi<Collection[]>(() => api.get("/collections"));
  const [selectedId, setSelectedId] = useState<number | null>(null);
  const [activeLook, setActiveLook] = useState<number | null>(0);
  const [message, setMessage] = useState<string | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);

  const [form, setForm] = useState({
    collectionId: "",
    name: "",
    slug: "",
    description: "",
    published: true
  });

  const selected = showrooms.data?.find((showroom) => showroom.id === selectedId) || null;
  const collectionGarments = useApi<Garment[]>(
    () => (selected ? api.get<Garment[]>(`/garments?collectionId=${selected.collection.id}`) : Promise.resolve([])),
    [selected?.collection.id]
  );
  const looks = useMemo(() => looksFromGarments(collectionGarments.data || []), [collectionGarments.data]);

  useEffect(() => {
    if (selectedId === null && showrooms.data?.length) setSelectedId(showrooms.data[0].id);
  }, [showrooms.data, selectedId]);

  useEffect(() => {
    if (!form.collectionId && collections.data?.length) {
      setForm((current) => ({ ...current, collectionId: String(collections.data![0].id) }));
    }
  }, [collections.data, form.collectionId]);

  useEffect(() => {
    setActiveLook(0);
  }, [selectedId]);

  function flash(text: string) {
    setMessage(text);
    setError(null);
  }

  function fail(err: unknown) {
    setError(errorMessage(err));
    setMessage(null);
  }

  async function createShowroom(event: FormEvent) {
    event.preventDefault();
    if (!form.collectionId) return fail("Choose a collection first.");
    setBusy(true);
    try {
      const created = await api.post<ShowroomModel>("/showrooms", {
        collectionId: Number(form.collectionId),
        name: form.name,
        slug: form.slug,
        description: form.description || null,
        published: form.published
      });
      await showrooms.reload();
      setSelectedId(created.id);
      setForm({ ...form, name: "", slug: "", description: "" });
      flash(`Showroom ${created.name} created at /showcase/${created.slug}.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function togglePublished(showroom: ShowroomModel) {
    setBusy(true);
    try {
      const updated = await api.patch<ShowroomModel>(`/showrooms/${showroom.id}/publish`, {
        published: !showroom.published
      });
      await showrooms.reload();
      flash(`${updated.name} is now ${updated.published ? "published" : "unpublished"}.`);
    } catch (err) {
      fail(err);
    } finally {
      setBusy(false);
    }
  }

  async function copyLink(slug: string) {
    const url = `${window.location.origin}/showcase/${slug}`;
    try {
      await navigator.clipboard.writeText(url);
      flash("Public link copied to clipboard.");
    } catch {
      flash(url);
    }
  }

  if (showrooms.loading && !showrooms.data) return <Loading label="Preparing the runway" />;
  if (showrooms.error) return <ErrorAlert message={showrooms.error} />;

  return (
    <div className="fade-in">
      <PageHeader
        eyebrow="Virtual Showroom"
        title={
          <>
            A runway without
            <br />
            a <em>guest list</em>.
          </>
        }
        description="Stage a collection in a cinematic 3D showroom. Publish it to a public link for clients and press — only published showrooms are exposed."
        actions={<Badge tone="gold">{showrooms.data?.filter((showroom) => showroom.published).length || 0} published</Badge>}
      />

      <ErrorAlert message={error} />
      <OkAlert message={message} />

      {selected ? (
        <>
          <div className="showroom-stage">
            <ShowroomCanvas looks={looks} active={activeLook} />
            <div className="showroom-overlay">
              <div className="runway-title">
                <div className="caption">
                  {selected.collection?.brand?.name || "Maison"} · {selected.collection?.season} {selected.collection?.year}
                </div>
                <h2>
                  {selected.name.split(" ").slice(0, -1).join(" ")}{" "}
                  <em>{selected.name.split(" ").slice(-1)}</em>
                </h2>
              </div>
              <div className="showroom-bottom">
                <div className="look-selector">
                  {looks.map((look, index) => (
                    <button
                      key={look.name}
                      className={`pill${activeLook === index ? " active" : ""}`}
                      type="button"
                      onClick={() => setActiveLook(index)}
                    >
                      {String(index + 1).padStart(2, "0")} · {look.name}
                    </button>
                  ))}
                </div>
                <div className="row" style={{ pointerEvents: "auto" }}>
                  <StatusBadge status={selected.published ? "PUBLISHED" : "DRAFT"} />
                  <Link className="btn ghost small" to={`/showcase/${selected.slug}`} target="_blank">
                    Open public view
                  </Link>
                </div>
              </div>
            </div>
          </div>
          <div className="row between section-gap">
            <div className="row">
              <button className="btn ghost small" type="button" disabled={busy} onClick={() => togglePublished(selected)}>
                {selected.published ? "Unpublish" : "Publish"}
              </button>
              <button className="btn ghost small" type="button" onClick={() => copyLink(selected.slug)}>
                Copy public link
              </button>
            </div>
            <span className="tiny muted">
              /showcase/{selected.slug} · updated {formatDate(selected.createdAt)}
            </span>
          </div>

          <div className="split section-gap">
            <div className="panel">
              <div className="panel-head">
                <h2>Showroom looks</h2>
                <span className="hint">{collectionGarments.data?.length || 0} garments</span>
              </div>
              {collectionGarments.data?.length ? (
                <div className="table-wrap">
                  <table>
                    <thead>
                      <tr>
                        <th>Garment</th>
                        <th>Silhouette</th>
                        <th>Palette</th>
                        <th>Price</th>
                        <th>Status</th>
                      </tr>
                    </thead>
                    <tbody>
                      {collectionGarments.data.map((garment) => (
                        <tr key={garment.id}>
                          <td><strong>{garment.name}</strong><span className="sub">{garment.sku}</span></td>
                          <td>{garment.silhouette || "—"}</td>
                          <td><Swatches colors={parsePalette(garment.paletteJson)} /></td>
                          <td>{formatMoney(garment.sellPrice)}</td>
                          <td><StatusBadge status={garment.status} ai={garment.aiGenerated} /></td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              ) : (
                <Empty>This collection has no garments yet.</Empty>
              )}
              <div className="ai-disclaimer section-gap">
                <strong>Stylized runway</strong>
                <br />
                Looks are rendered from palettes and parametric garment forms. This is an art-directed preview, not a
                physical simulation or a substitute for a fit session.
              </div>
            </div>
            <div className="panel">
              <div className="panel-head">
                <h2>Showroom details</h2>
                <span className="hint">{selected.slug}</span>
              </div>
              <p className="small muted">{selected.description || "No description set."}</p>
              <div className="section-title">Collection</div>
              <div className="row between">
                <strong className="serif" style={{ fontSize: 24 }}>{selected.collection?.name}</strong>
                <Badge tone="gold">{selected.collection?.season} {selected.collection?.year}</Badge>
              </div>
              <div className="section-title">House</div>
              <p className="small muted">{selected.collection?.brand?.story || "No brand story on file."}</p>
            </div>
          </div>
        </>
      ) : (
        <Empty>No showrooms yet. Create one below.</Empty>
      )}

      <div className="split even section-gap">
        <div className="panel">
          <div className="panel-head">
            <h2>Showroom register</h2>
            <span className="hint">Select</span>
          </div>
          {showrooms.data?.length ? (
            <div className="list-tight">
              {showrooms.data.map((showroom) => (
                <div
                  key={showroom.id}
                  onClick={() => setSelectedId(showroom.id)}
                  style={{ cursor: "pointer", background: showroom.id === selectedId ? "rgba(201,162,39,0.05)" : undefined }}
                >
                  <div>
                    <strong>{showroom.name}</strong>
                    <span className="sub tiny muted">{showroom.collection?.name} · /{showroom.slug}</span>
                  </div>
                  <StatusBadge status={showroom.published ? "PUBLISHED" : "DRAFT"} />
                </div>
              ))}
            </div>
          ) : (
            <Empty>No showrooms created.</Empty>
          )}
        </div>
        <div className="panel">
          <div className="panel-head">
            <h2>New showroom</h2>
            <span className="hint">Kebab-case slug</span>
          </div>
          <form className="form-grid" onSubmit={createShowroom}>
            <label className="field full">
              Collection
              <select
                value={form.collectionId}
                onChange={(event) => setForm({ ...form, collectionId: event.target.value })}
                required
              >
                <option value="">Choose collection</option>
                {collections.data?.map((collection) => (
                  <option key={collection.id} value={collection.id}>
                    {collection.name} · {collection.season} {collection.year}
                  </option>
                ))}
              </select>
            </label>
            <label className="field">
              Name
              <input value={form.name} onChange={(event) => setForm({ ...form, name: event.target.value })} required />
            </label>
            <label className="field">
              Slug
              <input
                value={form.slug}
                onChange={(event) => setForm({ ...form, slug: event.target.value.toLowerCase().replace(/[^a-z0-9-]/g, "-") })}
                required
                placeholder="aurora-runway"
              />
            </label>
            <label className="field full">
              Description
              <textarea value={form.description} onChange={(event) => setForm({ ...form, description: event.target.value })} />
            </label>
            <label className="row full" style={{ fontSize: 11 }}>
              <input
                type="checkbox"
                style={{ width: "auto" }}
                checked={form.published}
                onChange={(event) => setForm({ ...form, published: event.target.checked })}
              />
              Publish immediately
            </label>
            <button className="btn full" type="submit" disabled={busy || !form.name || !form.slug}>
              Create showroom
            </button>
          </form>
        </div>
      </div>
    </div>
  );
}
