import { FormEvent, useEffect, useRef, useState } from "react";
import { gsap } from "gsap";
import { errorMessage } from "../api/client";
import { useAuth } from "../state/AuthContext";

const demoUsers = [
  { email: "admin@coutureos.ai", role: "Brand Manager" },
  { email: "designer@coutureos.ai", role: "Designer" },
  { email: "maker@coutureos.ai", role: "Manufacturer" },
  { email: "sustain@coutureos.ai", role: "Sustainability" },
  { email: "analyst@coutureos.ai", role: "Analyst" }
];

export default function Login() {
  const { login } = useAuth();
  const [tenantSlug, setTenantSlug] = useState("maison-aurelia");
  const [email, setEmail] = useState("admin@coutureos.ai");
  const [password, setPassword] = useState("Couture#2026");
  const [error, setError] = useState<string | null>(null);
  const [busy, setBusy] = useState(false);
  const visualRef = useRef<HTMLDivElement>(null);
  const formRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const ctx = gsap.context(() => {
      gsap.from(".login-visual h1", { y: 36, opacity: 0, duration: 1.1, ease: "power3.out" });
      gsap.from(".login-visual .visual-caption, .login-visual .visual-mark", {
        y: 18,
        opacity: 0,
        duration: 0.9,
        delay: 0.35,
        stagger: 0.12,
        ease: "power2.out"
      });
      gsap.from(".login-card > *", { y: 16, opacity: 0, duration: 0.7, delay: 0.2, stagger: 0.06, ease: "power2.out" });
    }, visualRef);
    return () => ctx.revert();
  }, []);

  async function submit(event: FormEvent) {
    event.preventDefault();
    setBusy(true);
    setError(null);
    try {
      await login(tenantSlug.trim(), email.trim(), password);
    } catch (err) {
      setError(errorMessage(err));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="login-screen">
      <div className="login-visual" ref={visualRef}>
        <div className="orbit o1" />
        <div className="orbit o2" />
        <div className="orbit o3" />
        <div className="visual-mark">
          <div className="brand" style={{ border: 0, padding: 0 }}>
            <div className="brand-mark">C//O</div>
            <div className="brand-text">
              <strong>COUTURE OS</strong>
              <span>AI Fashion Intelligence</span>
            </div>
          </div>
        </div>
        <div>
          <div className="eyebrow">Global digital fashion house</div>
          <h1>
            Where couture
            <br />
            meets <em>computation</em>.
          </h1>
        </div>
        <p className="visual-caption">
          Collections, textiles, manufacturing and circularity in one intelligence layer. A cinematic
          operating system for fashion houses that build with intention.
        </p>
      </div>
      <div className="login-form-wrap">
        <div className="login-card" ref={formRef}>
          <div className="brand">
            <div className="brand-mark">C//O</div>
            <div className="brand-text">
              <strong>COUTURE OS</strong>
              <span>Atelier access</span>
            </div>
          </div>
          <h2>Enter the house</h2>
          <p className="login-sub">Signal in with your atelier credentials. Tenant isolation and role permissions apply to every request.</p>
          {error ? <div className="alert">{error}</div> : null}
          <form onSubmit={submit} className="stack">
            <label className="field">
              Atelier tenant
              <input value={tenantSlug} onChange={(event) => setTenantSlug(event.target.value)} autoComplete="organization" />
            </label>
            <label className="field">
              Email
              <input
                type="email"
                value={email}
                onChange={(event) => setEmail(event.target.value)}
                autoComplete="username"
                required
              />
            </label>
            <label className="field">
              Password
              <input
                type="password"
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                autoComplete="current-password"
                required
              />
            </label>
            <button className="btn wide" type="submit" disabled={busy}>
              {busy ? "Opening atelier…" : "Enter COUTURE OS"}
            </button>
          </form>
          <div className="demo-creds">
            <span style={{ letterSpacing: "0.18em", textTransform: "uppercase", color: "var(--gold)" }}>
              Development access · password Couture#2026
            </span>
            {demoUsers.map((user) => (
              <button key={user.email} type="button" onClick={() => setEmail(user.email)}>
                {user.role} — {user.email}
              </button>
            ))}
            <span style={{ color: "var(--muted)" }}>Demo data is seeded per tenant and clearly labelled as development data.</span>
          </div>
        </div>
      </div>
    </div>
  );
}
