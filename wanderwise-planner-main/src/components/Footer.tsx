import { Compass } from "lucide-react";

export const Footer = () => (
  <footer className="mt-24 border-t border-border bg-sand/40">
    <div className="container py-14 grid gap-10 md:grid-cols-4">
      <div className="md:col-span-2 max-w-sm">
        <div className="flex items-center gap-2 mb-4">
          <span className="h-8 w-8 rounded-full grid place-items-center bg-gradient-sunset">
            <Compass className="h-4 w-4 text-primary-foreground" />
          </span>
          <span className="font-display text-lg">Wanderly</span>
        </div>
        <p className="text-sm text-muted-foreground leading-relaxed">
          Your AI travel concierge. Designed for travelers who want every detail considered, every moment intentional.
        </p>
      </div>
      <div>
        <h4 className="text-xs uppercase tracking-[0.18em] text-muted-foreground mb-4">Travel</h4>
        <ul className="space-y-2 text-sm">
          <li><a className="story-link" href="/plan">Plan a trip</a></li>
          <li><a className="story-link" href="/history">Saved trips</a></li>
        </ul>
      </div>
      <div>
        <h4 className="text-xs uppercase tracking-[0.18em] text-muted-foreground mb-4">Company</h4>
        <ul className="space-y-2 text-sm">
          <li><a className="story-link" href="#">Manifesto</a></li>
          <li><a className="story-link" href="#">Contact</a></li>
        </ul>
      </div>
    </div>
    <div className="container py-6 border-t border-border flex flex-col sm:flex-row gap-2 justify-between text-xs text-muted-foreground">
      <span>© {new Date().getFullYear()} Wanderly. Travel, intelligently designed.</span>
      <span>Crafted with care · No two journeys alike</span>
    </div>
  </footer>
);
