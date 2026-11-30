import { useEffect, useState } from "react";
import { toast } from "sonner";
import { ChevronDown, ChevronUp, Loader2, MapPin, Plus } from "lucide-react";
import { Link } from "react-router-dom";
import { PageContainer } from "@/components/PageContainer";
import { Button } from "@/components/ui/button";
import { ItineraryCard } from "@/components/cards/ItineraryCard";
import { TravelCard } from "@/components/cards/TravelCard";
import { HotelCard } from "@/components/cards/HotelCard";
import { MapView } from "@/components/MapView";
import { EmptyState } from "@/components/EmptyState";
import { TripsAPI, type Trip } from "@/lib/api";

const History = () => {
  const [trips, setTrips] = useState<Trip[]>([]);
  const [loading, setLoading] = useState(true);
  const [open, setOpen] = useState<string | null>(null);

  useEffect(() => {
    setLoading(true);
    TripsAPI.list()
      .then((r) => setTrips(Array.isArray(r) ? r : []))
      .catch((e) => toast.error(e?.response?.data?.message || "Failed to load trips"))
      .finally(() => setLoading(false));
  }, []);

  return (
    <PageContainer
      eyebrow="Your library"
      title="Trips, remembered."
      subtitle="Revisit, replay and share the journeys you've designed."
      actions={
        <Link to="/plan">
          <Button className="rounded-full bg-gradient-sunset text-primary-foreground shadow-glow hover:opacity-95">
            <Plus className="h-4 w-4" /> New trip
          </Button>
        </Link>
      }
    >
      {loading ? (
        <div className="flex items-center justify-center py-20 text-muted-foreground">
          <Loader2 className="h-5 w-5 animate-spin mr-2" /> Loading trips…
        </div>
      ) : trips.length === 0 ? (
        <EmptyState
          icon={<MapPin className="h-5 w-5" />}
          title="No saved trips yet"
          description="Plan your first adventure to see it here."
          action={<Link to="/plan"><Button>Plan a trip</Button></Link>}
        />
      ) : (
        <div className="space-y-4">
          {trips.map((t, i) => {
            const id = String(t.id ?? i);
            const isOpen = open === id;
            return (
              <div key={id} className="rounded-2xl border bg-card shadow-soft overflow-hidden">
                <button
                  onClick={() => setOpen(isOpen ? null : id)}
                  className="w-full flex items-center justify-between gap-4 px-5 py-4 text-left hover:bg-muted/40 transition-smooth"
                >
                  <div className="min-w-0">
                    <p className="text-xs uppercase tracking-wider text-muted-foreground">
                      {t.createdAt ? new Date(t.createdAt).toLocaleDateString() : "Trip"}
                    </p>
                    <p className="font-semibold truncate">
                      {t.selectedFlight?.source || t.selectedTrain?.source || "Origin"} → {t.destination}
                    </p>
                    <p className="text-sm text-muted-foreground">
                      {t.days} days · ₹{Number(t.budget).toLocaleString()}
                    </p>
                  </div>
                  {isOpen ? <ChevronUp className="h-5 w-5 text-muted-foreground" /> : <ChevronDown className="h-5 w-5 text-muted-foreground" />}
                </button>

                {isOpen && (
                  <div className="border-t border-border/60 p-5 bg-muted/20 space-y-8">
                    {/* Summary Cards */}
                    {(t.selectedFlight || t.selectedTrain || t.hotel) && (
                      <div className="grid md:grid-cols-2 gap-5">
                        {t.selectedFlight ? (
                          <div className="space-y-3">
                            <p className="text-xs uppercase tracking-[0.2em] text-muted-foreground ml-2">Outbound Flight</p>
                            <TravelCard data={t.selectedFlight} type="flight" selected={true} />
                          </div>
                        ) : t.selectedTrain ? (
                          <div className="space-y-3">
                            <p className="text-xs uppercase tracking-[0.2em] text-muted-foreground ml-2">Outbound Train</p>
                            <TravelCard data={t.selectedTrain} type="train" selected={true} />
                          </div>
                        ) : null}
                        {t.hotel && (
                          <div className="space-y-3">
                            <p className="text-xs uppercase tracking-[0.2em] text-muted-foreground ml-2">Accommodation</p>
                            <HotelCard data={t.hotel} selected={true} />
                          </div>
                        )}
                      </div>
                    )}

                    {/* Map View */}
                    <div className="space-y-3">
                      <p className="text-xs uppercase tracking-[0.2em] text-muted-foreground ml-2">Route Map</p>
                      <MapView hotel={t.hotel || null} attractions={t.attractions || []} height={400} />
                    </div>

                    {/* Itinerary */}
                    <div className="space-y-3">
                      <p className="text-xs uppercase tracking-[0.2em] text-muted-foreground ml-2">Day-by-Day Plan</p>
                      {t.itinerary && t.itinerary.length > 0 ? (
                        <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-4">
                          {t.itinerary.map((d) => <ItineraryCard key={d.dayNumber} day={d} />)}
                        </div>
                      ) : (
                        <p className="text-sm text-muted-foreground">No itinerary saved with this trip.</p>
                      )}
                    </div>
                  </div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </PageContainer>
  );
};

export default History;
