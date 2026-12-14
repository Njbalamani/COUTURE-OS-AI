import { NavLink, Outlet, useLocation } from "react-router-dom";
import { useAuth } from "../state/AuthContext";

const groups: { label: string; items: { to: string; label: string; index: string }[] }[] = [
  {
    label: "Atelier",
    items: [
      { to: "/", label: "Command Deck", index: "01" },
      { to: "/studio", label: "Design Studio", index: "02" },
      { to: "/garment-studio", label: "3D Garment Lab", index: "03" },
      { to: "/showroom", label: "Virtual Showroom", index: "04" }
    ]
  },
  {
    label: "Intelligence",
    items: [{ to: "/intelligence", label: "Fashion Intelligence", index: "05" }]
  },
  {
    label: "Supply & Making",
    items: [
      { to: "/textiles", label: "Textiles & Materials", index: "06" },
      { to: "/manufacturing", label: "Manufacturing", index: "07" },
      { to: "/sustainability", label: "Circular Fashion", index: "08" }
    ]
  },
  {
    label: "Governance",
    items: [{ to: "/audit", label: "Audit Trail", index: "09" }]
  }
];

const titles: Record<string, string> = Object.fromEntries(groups.flatMap((g) => g.items.map((i) => [i.to, i.label])));

export default function Layout() {
  const { session, logout } = useAuth();
  const location = useLocation();
  const title = titles[location.pathname] || "COUTURE OS AI";
  const initials = session?.user.fullName
    .split(" ")
    .map((part) => part[0])
    .slice(0, 2)
    .join("");

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <div className="brand-mark">C//O</div>
          <div className="brand-text">
            <strong>COUTURE OS</strong>
            <span>Fashion Intelligence</span>
          </div>
        </div>
        <nav className="nav">
          {groups.map((group) => (
            <div className="nav-group" key={group.label}>
              <div className="nav-group-label">{group.label}</div>
              {group.items.map((item) => (
                <NavLink
                  key={item.to}
                  to={item.to}
                  end={item.to === "/"}
                  className={({ isActive }) => `nav-item${isActive ? " active" : ""}`}
                >
                  <em>{item.index}</em>
                  {item.label}
                </NavLink>
              ))}
            </div>
          ))}
        </nav>
        <div className="sidebar-foot">
          <div className="user-block">
            <div className="avatar">{initials}</div>
            <div className="user-meta">
              <strong>{session?.user.fullName}</strong>
              <span>{session?.user.role.replaceAll("_", " ")}</span>
            </div>
          </div>
          <button className="logout-link" onClick={logout}>
            Sign out
          </button>
        </div>
      </aside>
      <div className="main">
        <header className="topbar">
          <div className="crumb">
            Maison / <strong>{title}</strong>
          </div>
          <div className="topbar-meta">
            <span>
              <span className="live-dot" /> {session?.tenant.name}
            </span>
            <span>{new Date().toLocaleDateString("en-IE", { day: "2-digit", month: "short", year: "numeric" })}</span>
          </div>
        </header>
        <main className="page">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
