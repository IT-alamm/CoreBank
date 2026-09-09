import { createContext, useCallback, useContext, useMemo, useState } from "react";
import { api } from "./api";

const AuthContext = createContext(null);

const loadStored = () => {
  try {
    return {
      token: localStorage.getItem("corebank.accessToken") || "",
      refreshToken: localStorage.getItem("corebank.refreshToken") || "",
      user: JSON.parse(localStorage.getItem("corebank.user") || "null"),
    };
  } catch {
    return { token: "", refreshToken: "", user: null };
  }
};

export function AuthProvider({ children }) {
  const [stored, setStored] = useState(loadStored);

  const persist = useCallback((data) => {
    if (!data?.accessToken) return;
    localStorage.setItem("corebank.accessToken", data.accessToken);
    localStorage.setItem("corebank.refreshToken", data.refreshToken ?? "");
    localStorage.setItem("corebank.user", JSON.stringify(data));
    setStored({
      token: data.accessToken,
      refreshToken: data.refreshToken ?? "",
      user: data,
    });
  }, []);

  const logout = useCallback(async () => {
    try {
      await api.logout();
    } catch {
      /* best-effort */
    }
    ["corebank.accessToken", "corebank.refreshToken", "corebank.user"].forEach((k) =>
      localStorage.removeItem(k)
    );
    setStored({ token: "", refreshToken: "", user: null });
  }, []);

  const value = useMemo(
    () => ({
      token: stored.token,
      refreshToken: stored.refreshToken,
      user: stored.user,
      signedIn: !!stored.token,
      isStaff: stored.user?.role === "ADMIN" || stored.user?.role === "MANAGER",
      persist,
      logout,
    }),
    [stored, persist, logout]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export const useAuth = () => useContext(AuthContext);
