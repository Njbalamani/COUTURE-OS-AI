import { useEffect, useMemo, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { errorMessage, publicApi } from "../api/client";
import type { PublicShowroom } from "../api/types";
import { Badge, ErrorAlert, Loading, StatusBadge, Swatches } from "../components/ui";
import { formatMoney, parsePalette } from "../lib/format";
import { looksFromGarments } from "../lib/looks";
import { ShowroomCanvas } from "../three/garmentScene";

export default function PublicShowcase() {
  const { slug } = useParams();
  const [data, setData] = useState<PublicShowroom | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [activeLook, setActiveLook] = useState<number | null>(0);

  useEffect(() => {
    let active = true;
    if (!slug) return;
    setError(null);
    publicApi
      .get<PublicShowroom>(`/public/showrooms/${slug}`)
      .then((payload) => {
        if (active) setData(payload);
      })
      .catch((err) => {
        if (active) setError(errorMessage(err));
      });
    return () => {
      active = false;
    };
  }, [slug]);

  useEffect(() => {
    if (!data) return;
    const previous = document.title;
    document.title = `${data.showroom.name} · ${data.brand.name}`;
    return () => {
      document.title = previous;
    };
  }, [data]);

  const looks = useMemo(() => looksFromGarments(data?.garments || []), [data?.garments]);

  if (error) {
    return (
      <div style={{ minHeight: "100vh", display: "grid", placeItems: "center", padding: 40 }}>
        <div className="panel" style={{ maxWidth: 480 }}>
          <div className="eyebrow">Private viewing</div>
          <h2 style={{ fontSize: 32, marginBottom: 12 }}>This runway is not available.</h2>
          <ErrorAlert message={error} />
          <p className="small muted section-gap">
            The showroom may be unpublished or the link may have changed. Contact the maison for a new invitation.
          </p>
          <Link className="btn ghost small section-gap" to="/login">Enter the atelier</Link>
        </div>
      </div>
    );
  }

  if (!data) return <Loading label="Preparing the runway" />;

  return (
    <div style={{ minHeight: "100vh", background: "#070709" }}>
      <div className="showroom-stage" style={{ height: "100vh", border: 0 }}>
        <ShowroomCanvas looks={looks} active={activeLook} />
        <div className="showroom-overlay">
          <div className="runway-title">
            <div className="caption">
              {data.brand.name} · {data.showroom.collection?.season} {data.showroom.collection?.year}
            </div>
            <h2>
              {data.showroom.name.split(" ").slice(0, -1).join(" ")}{" "}
              <em>{data.showroom.name.split(" ").slice(-1)}</em>
            </h2>
            <p className="visual-caption" style={{ marginTop: 14 }}>
              {data.showroom.description || data.brand.tagline || "A private viewing of the collection."}
            </p>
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
              <span className="tiny muted" style={{ color: "rgba(255,255,255,0.5)" }}>
                Development preview · stylized visualization
              </span>
              <Link className="btn ghost small" to="/login">Atelier access</Link>
            </div>
          </div>
        </div>
      </div>

      <div className="page" style={{ maxWidth: 1500, margin: "0 auto" }}>
        <div className="page-head">
          <div>
            <div className="eyebrow">The collection</div>
            <h1>{data.showroom.collection?.name}</h1>
            <p>{data.showroom.collection?.description || "Looks from the atelier, staged in the round."}</p>
          </div>
          <Badge tone="gold">{data.garments.length} looks</Badge>
        </div>
        {data.garments.length ? (
          <div className="gallery">
            {data.garments.map((garment) => (
              <div className="look-card" key={garment.id}>
                <div>
                  <div className="row between">
                    <div className="eyebrow">{garment.sku}</div>
                    <StatusBadge status={garment.status} ai={garment.aiGenerated} />
                  </div>
                  <h3>{garment.name}</h3>
                  <p className="small muted section-gap">{garment.description || "Atelier look."}</p>
                </div>
                <div>
                  <Swatches colors={parsePalette(garment.paletteJson || data.showroom.collection?.paletteJson)} />
                  <div className="row between section-gap">
                    <span className="tiny muted">{garment.silhouette || garment.category || "Couture"}</span>
                    <span className="small muted">{formatMoney(garment.sellPrice)}</span>
                  </div>
                </div>
              </div>
            ))}
          </div>
        ) : (
          <div className="empty">No looks published for this collection.</div>
        )}
        <p className="tiny muted section-gap" style={{ lineHeight: 1.8 }}>
          This is a stylized digital preview created for the maison. Garment geometry and drape are art-directed and do
          not represent physical fit or cloth simulation. Prices shown are indicative.
        </p>
      </div>
    </div>
  );
}
