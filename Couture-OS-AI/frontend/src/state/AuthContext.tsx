import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { api, getStoredSession, getToken, setStoredSession, setToken } from "../api/client";
import type { LoginResponse, Session } from "../api/types";

interface AuthState {
  session: Session | null;
  loading: boolean;
  login: (tenantSlug: string, email: string, password: string) => Promise<void>;
  logout: () => void;
}

const AuthContext = createContext<AuthState | undefined>(undefined);

export function AuthProvider({ children }: { children: React.ReactNode }) {
  const [session, setSession] = useState<Session | null>(getStoredSession<Session>());
  const [loading, setLoading] = useState<boolean>(true);

  useEffect(() => {
    let active = true;
    if (!getToken()) {
      setLoading(false);
      return;
    }
    api
      .get<Session>("/auth/me")
      .then((me) => {
        if (!active) return;
        setSession(me);
        setStoredSession(me);
      })
      .catch(() => {
        if (!active) return;
        setSession(null);
        setStoredSession(null);
      })
      .finally(() => active && setLoading(false));
    return () => {
      active = false;
    };
  }, []);

  const login = useCallback(async (tenantSlug: string, email: string, password: string) => {
    const response = await api.post<LoginResponse>("/auth/login", { tenantSlug, email, password });
    setToken(response.token);
    const next = { user: response.user, tenant: response.tenant };
    setStoredSession(next);
    setSession(next);
  }, []);

  const logout = useCallback(() => {
    setToken(null);
    setStoredSession(null);
    setSession(null);
  }, []);

  const value = useMemo(() => ({ session, loading, login, logout }), [session, loading, login, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error("useAuth must be used inside AuthProvider");
  return context;
}
