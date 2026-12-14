import { Navigate, Route, Routes } from "react-router-dom";
import Layout from "./components/Layout";
import { Loading } from "./components/ui";
import { useAuth } from "./state/AuthContext";
import Audit from "./pages/Audit";
import Dashboard from "./pages/Dashboard";
import GarmentStudio from "./pages/GarmentStudio";
import Intelligence from "./pages/Intelligence";
import Login from "./pages/Login";
import Manufacturing from "./pages/Manufacturing";
import PublicShowcase from "./pages/PublicShowcase";
import Showroom from "./pages/Showroom";
import Studio from "./pages/Studio";
import Sustainability from "./pages/Sustainability";
import Textiles from "./pages/Textiles";

function ProtectedLayout() {
  const { session, loading } = useAuth();
  if (loading) {
    return (
      <div style={{ minHeight: "100vh", display: "grid", placeItems: "center" }}>
        <Loading label="Opening the atelier" />
      </div>
    );
  }
  if (!session) return <Navigate to="/login" replace />;
  return <Layout />;
}

export default function App() {
  const { session, loading } = useAuth();
  return (
    <Routes>
      <Route path="/login" element={session && !loading ? <Navigate to="/" replace /> : <Login />} />
      <Route path="/showcase/:slug" element={<PublicShowcase />} />
      <Route element={<ProtectedLayout />}>
        <Route index element={<Dashboard />} />
        <Route path="/studio" element={<Studio />} />
        <Route path="/garment-studio" element={<GarmentStudio />} />
        <Route path="/intelligence" element={<Intelligence />} />
        <Route path="/textiles" element={<Textiles />} />
        <Route path="/manufacturing" element={<Manufacturing />} />
        <Route path="/sustainability" element={<Sustainability />} />
        <Route path="/showroom" element={<Showroom />} />
        <Route path="/audit" element={<Audit />} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Route>
    </Routes>
  );
}
