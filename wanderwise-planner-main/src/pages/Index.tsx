import { Link } from "react-router-dom";
import { ArrowRight, MapPin, Sparkles, Star, Compass } from "lucide-react";
import { Button } from "@/components/ui/button";
import { useAuth } from "@/context/AuthContext";
import heroImg from "@/assets/hero-santorini.jpg";

const features = [
  {
    title: "Itineraries that think",
    body: "Aria reads your taste, pace, and budget — then composes day-by-day plans the way a private travel designer would.",
    icon: Sparkles,
  },
  {
    title: "Routes, optimized",
    body: "We sequence every stop for shortest travel, lowest cost, and best light — so you spend hours on moments, not logistics.",
    icon: MapPin,
  },
  {
    title: "Always-on concierge",
    body: "Reschedule, swap, ask. Your concierge is one tap away, fluent in 40 languages and every airport.",
    icon: Compass,
  },
];

const testimonials = [
  { quote: "Felt like having a private travel designer in my pocket. Every recommendation just… landed.", name: "Priya R.", trip: "Kyoto · 7 days" },
  { quote: "We saved two days of planning and discovered the best meal of our lives in a back-alley in Marrakech.", name: "Daniel & Eva", trip: "Morocco · 10 days" },
  { quote: "The route optimizer alone is worth it. Patagonia in 9 days, zero wasted hours.", name: "Marco S.", trip: "Patagonia · 9 days" },
];

const Index = () => {
  const { isAuthenticated, user } = useAuth();
  const cta = isAuthenticated ? "/plan" : "/auth";

  return (
    <>
      {/* HERO */}
      <section className="relative min-h-[100svh] flex items-end overflow-hidden">
        <div className="absolute inset-0">
          <img
            src={heroImg}
            alt="Santorini sunset over the Aegean Sea"
            className="h-full w-full object-cover animate-ken-burns"
          />
          <div className="absolute inset-0 bg-gradient-to-b from-foreground/40 via-foreground/10 to-foreground/70" />
        </div>

        <div className="relative container pt-32 pb-16 sm:pb-24 text-background">
          <div className="max-w-3xl animate-fade-in">
            {isAuthenticated && user?.name ? (
              <div className="inline-flex items-center gap-2 px-4 py-1.5 rounded-full bg-white/20 backdrop-blur-md border border-white/40 text-white text-xs sm:text-sm font-medium mb-5 shadow-soft">
                <Sparkles className="h-4 w-4 text-amber-300 animate-pulse" />
                <span>
                  Welcome back, <strong className="font-semibold text-amber-200">{user.name}</strong>! Ready for your next journey?
                </span>
              </div>
            ) : (
              <p className="text-xs sm:text-sm uppercase tracking-[0.28em] opacity-90 mb-5">
                The AI travel concierge
              </p>
            )}

            <h1 className="font-display text-5xl sm:text-7xl md:text-8xl leading-[0.95]">
              Travel,
              <br />
              <span className="italic font-light">
                {user?.name ? `${user.name}’s journey` : "intelligently"}
              </span>{" "}
              designed.
            </h1>
            <p className="mt-6 text-lg sm:text-xl max-w-xl text-background/90 leading-relaxed">
              {user?.name
                ? `Hey ${user.name}, your personal AI travel concierge is ready with your saved trips and custom recommendations. Where would you like to explore next?`
                : "Tell us a feeling. We'll compose the journey — every flight, every stay, every golden-hour detour."}
            </p>

            <div className="mt-10 flex flex-wrap gap-3 animate-slide-in-up" style={{ animationDelay: "200ms" }}>
              <Button
                asChild
                size="lg"
                className="rounded-full bg-gradient-sunset text-primary-foreground shadow-glow hover:opacity-95 px-7"
              >
                <Link to={cta}>
                  {user?.name ? "Plan new trip" : "Start planning"} <ArrowRight className="h-4 w-4" />
                </Link>
              </Button>
              {isAuthenticated && (
                <>
                  <Button
                    asChild
                    size="lg"
                    variant="outline"
                    className="rounded-full bg-white/10 backdrop-blur border-white/30 text-white hover:bg-white/20 hover:text-white px-7"
                  >
                    <Link to="/history">My trips</Link>
                  </Button>
                  <Button
                    asChild
                    size="lg"
                    variant="outline"
                    className="rounded-full bg-white/10 backdrop-blur border-white/30 text-white hover:bg-white/20 hover:text-white px-6 gap-2"
                  >
                    <Link to="/concierge">
                      <Sparkles className="h-4 w-4 text-amber-300" /> AI Concierge
                    </Link>
                  </Button>
                </>
              )}
            </div>
            <p className="mt-5 text-sm text-background/80 inline-flex items-center gap-2">
              <Sparkles className="h-3.5 w-3.5 text-amber-300" />
              {user?.name
                ? `Personalized for ${user.name} • Grounded in your past bookings & travel style`
                : '"10 quiet days in Japan, food-first, mid-March"'}
            </p>
          </div>
        </div>
      </section>

      {/* FEATURES — editorial */}
      <section className="bg-sand/50 py-24 sm:py-32">
        <div className="container">
          <div className="max-w-2xl mx-auto text-center">
            <p className="text-xs font-medium uppercase tracking-[0.22em] text-primary mb-3">Quietly intelligent</p>
            <h2 className="font-display text-3xl sm:text-4xl md:text-5xl leading-[1.05]">
              {user?.name ? `Tailored for you, ${user.name}.` : "A travel mind that knows you."}
            </h2>
            <p className="mt-4 text-base sm:text-lg text-muted-foreground leading-relaxed">
              Wanderly blends hard algorithms with soft intuition — to plan trips that feel less booked, more lived.
            </p>
          </div>
          <div className="mt-16 grid md:grid-cols-3 gap-6">
            {features.map((f, i) => (
              <div
                key={f.title}
                className="group relative bg-card rounded-3xl p-8 hover-lift animate-slide-in-up"
                style={{ animationDelay: `${i * 100}ms` }}
              >
                <div className="h-12 w-12 rounded-2xl grid place-items-center bg-gradient-sunset shadow-glow mb-6 transition-transform group-hover:-rotate-6">
                  <f.icon className="h-5 w-5 text-primary-foreground" />
                </div>
                <h3 className="font-display text-2xl mb-3">{f.title}</h3>
                <p className="text-muted-foreground leading-relaxed text-[0.95rem]">{f.body}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* TESTIMONIALS */}
      <section className="container py-24 sm:py-32">
        <div className="max-w-2xl">
          <p className="text-xs font-medium uppercase tracking-[0.22em] text-primary mb-3">From travelers</p>
          <h2 className="font-display text-3xl sm:text-4xl md:text-5xl leading-[1.05]">Stories the algorithm couldn't write.</h2>
        </div>
        <div className="mt-12 grid md:grid-cols-3 gap-6">
          {testimonials.map((t, i) => (
            <figure
              key={t.name}
              className="rounded-3xl border border-border bg-card p-8 hover-lift animate-slide-in-up"
              style={{ animationDelay: `${i * 100}ms` }}
            >
              <div className="flex gap-0.5 mb-4 text-primary">
                {Array.from({ length: 5 }).map((_, k) => (
                  <Star key={k} className="h-4 w-4 fill-current" />
                ))}
              </div>
              <blockquote className="font-display text-xl leading-snug">"{t.quote}"</blockquote>
              <figcaption className="mt-6 text-sm">
                <p className="font-medium">{t.name}</p>
                <p className="text-muted-foreground">{t.trip}</p>
              </figcaption>
            </figure>
          ))}
        </div>
      </section>

      {/* CTA BAND */}
      <section className="container pb-12">
        <div className="relative overflow-hidden rounded-[2.5rem] bg-gradient-sunset px-8 sm:px-16 py-20 sm:py-28 text-primary-foreground">
          <div className="absolute -top-32 -right-32 h-96 w-96 rounded-full bg-primary-glow/40 blur-3xl" />
          <div className="absolute -bottom-32 -left-32 h-96 w-96 rounded-full bg-secondary/30 blur-3xl" />
          <div className="relative max-w-2xl">
            <p className="text-xs uppercase tracking-[0.28em] opacity-80 mb-4">Begin</p>
            <h2 className="font-display text-4xl sm:text-6xl leading-[1.02]">
              Your next chapter <em className="font-light">starts here.</em>
            </h2>
            <p className="mt-5 text-base sm:text-lg opacity-90 max-w-lg">
              Three minutes to a fully designed journey. No commitments. Just possibilities.
            </p>
            <Button
              asChild
              size="lg"
              className="mt-8 rounded-full bg-background text-foreground hover:bg-background/90 px-8"
            >
              <Link to={cta}>Start planning <ArrowRight className="h-4 w-4" /></Link>
            </Button>
          </div>
        </div>
      </section>
    </>
  );
};

export default Index;
