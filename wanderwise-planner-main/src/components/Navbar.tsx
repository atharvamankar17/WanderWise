import { Link, NavLink, useLocation, useNavigate } from "react-router-dom";
import { Compass, LogOut } from "lucide-react";
import { cn } from "@/lib/utils";
import { Button } from "@/components/ui/button";
import { useAuth } from "@/context/AuthContext";
import { useEffect, useState } from "react";

const linksAuth = [
  { to: "/", label: "Discover" },
  { to: "/plan", label: "Plan" },
  { to: "/concierge", label: "AI Concierge" },
  { to: "/recommend", label: "Community" },
  { to: "/history", label: "Saved" },
];

const linksGuest = [{ to: "/", label: "Discover" }];

export const Navbar = () => {
  const { isAuthenticated, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [scrolled, setScrolled] = useState(false);

  useEffect(() => {
    const onScroll = () => setScrolled(window.scrollY > 20);
    onScroll();
    window.addEventListener("scroll", onScroll, { passive: true });
    return () => window.removeEventListener("scroll", onScroll);
  }, []);

  const transparent = location.pathname === "/" && !scrolled;
  const links = isAuthenticated ? linksAuth : linksGuest;

  return (
    <header
      className={cn(
        "fixed top-0 inset-x-0 z-40 transition-all duration-500",
        transparent ? "py-5" : "py-3"
      )}
    >
      <div
        className={cn(
          "container flex items-center justify-between transition-all duration-500 rounded-full",
          transparent ? "bg-transparent" : "glass shadow-soft px-4 sm:px-6"
        )}
      >
        <Link to="/" className="flex items-center gap-2 group">
          <span className="h-9 w-9 rounded-full grid place-items-center bg-gradient-sunset shadow-glow transition-transform group-hover:rotate-12">
            <Compass className="h-5 w-5 text-primary-foreground" strokeWidth={2.2} />
          </span>
          <span
            className={cn(
              "font-display text-xl tracking-tight",
              transparent ? "text-white drop-shadow" : "text-foreground"
            )}
          >
            Wanderly
          </span>
        </Link>

        <nav className="hidden md:flex items-center gap-8">
          {links.map((l) => (
            <NavLink
              key={l.to}
              to={l.to}
              end={l.to === "/"}
              className={({ isActive }) =>
                cn(
                  "text-sm font-medium story-link transition-colors",
                  transparent ? "text-white/90 hover:text-white" : "text-foreground/70 hover:text-foreground",
                  isActive && (transparent ? "text-white" : "text-foreground")
                )
              }
            >
              {l.label}
            </NavLink>
          ))}
        </nav>

        <div className="flex items-center gap-2">
          {isAuthenticated ? (
            <>
              <Button
                asChild
                size="sm"
                className="rounded-full bg-gradient-sunset text-primary-foreground hover:opacity-95 shadow-glow"
              >
                <Link to="/plan">Plan a trip</Link>
              </Button>
              <Button
                variant="ghost"
                size="sm"
                onClick={() => { logout(); navigate("/auth"); }}
                className={cn("rounded-full", transparent && "text-white hover:bg-white/10 hover:text-white")}
              >
                <LogOut className="h-4 w-4" />
              </Button>
            </>
          ) : (
            <Button
              asChild
              size="sm"
              className="rounded-full bg-gradient-sunset text-primary-foreground hover:opacity-95 shadow-glow"
            >
              <Link to="/auth">Sign in</Link>
            </Button>
          )}
        </div>
      </div>
    </header>
  );
};
