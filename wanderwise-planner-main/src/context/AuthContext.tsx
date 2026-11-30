import { createContext, useContext, useEffect, useState, ReactNode } from "react";
import { TOKEN_KEY, AuthAPI, type UserProfile } from "@/lib/api";

const USER_KEY = "tp_user_profile";

interface AuthState {
  token: string | null;
  user: UserProfile | null;
  setToken: (t: string | null, u?: UserProfile | null) => void;
  setUser: (u: UserProfile | null) => void;
  logout: () => void;
  isAuthenticated: boolean;
}

const Ctx = createContext<AuthState | undefined>(undefined);

export const AuthProvider = ({ children }: { children: ReactNode }) => {
  const [token, setTokenState] = useState<string | null>(() => localStorage.getItem(TOKEN_KEY));
  const [user, setUserState] = useState<UserProfile | null>(() => {
    const saved = localStorage.getItem(USER_KEY);
    if (saved) {
      try {
        return JSON.parse(saved);
      } catch {
        // ignore
      }
    }
    return null;
  });

  useEffect(() => {
    const onStorage = () => {
      setTokenState(localStorage.getItem(TOKEN_KEY));
      const savedUser = localStorage.getItem(USER_KEY);
      if (savedUser) {
        try {
          setUserState(JSON.parse(savedUser));
        } catch {
          // ignore
        }
      } else {
        setUserState(null);
      }
    };
    window.addEventListener("storage", onStorage);
    return () => window.removeEventListener("storage", onStorage);
  }, []);

  // Sync / refresh profile from backend if token is active
  useEffect(() => {
    if (token) {
      AuthAPI.getMe()
        .then((profile) => {
          if (profile && profile.name) {
            setUserState(profile);
            localStorage.setItem(USER_KEY, JSON.stringify(profile));
          }
        })
        .catch(() => {
          // Keep cached profile if network fails
        });
    } else {
      setUserState(null);
      localStorage.removeItem(USER_KEY);
    }
  }, [token]);

  const setToken = (t: string | null, u?: UserProfile | null) => {
    if (t) {
      localStorage.setItem(TOKEN_KEY, t);
      if (u) {
        localStorage.setItem(USER_KEY, JSON.stringify(u));
        setUserState(u);
      }
    } else {
      localStorage.removeItem(TOKEN_KEY);
      localStorage.removeItem(USER_KEY);
      setUserState(null);
    }
    setTokenState(t);
  };

  const setUser = (u: UserProfile | null) => {
    if (u) localStorage.setItem(USER_KEY, JSON.stringify(u));
    else localStorage.removeItem(USER_KEY);
    setUserState(u);
  };

  const logout = () => setToken(null, null);

  return (
    <Ctx.Provider
      value={{
        token,
        user,
        setToken,
        setUser,
        logout,
        isAuthenticated: !!token,
      }}
    >
      {children}
    </Ctx.Provider>
  );
};

export const useAuth = () => {
  const v = useContext(Ctx);
  if (!v) throw new Error("useAuth must be used within AuthProvider");
  return v;
};
