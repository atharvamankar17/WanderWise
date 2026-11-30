import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { toast } from "sonner";
import { ArrowRight, Loader2, Map, Save } from "lucide-react";
import { PageContainer } from "@/components/PageContainer";
import { Button } from "@/components/ui/button";
import { ItineraryCard } from "@/components/cards/ItineraryCard";
import { TravelCard } from "@/components/cards/TravelCard";
import { HotelCard } from "@/components/cards/HotelCard";
import { EmptyState } from "@/components/EmptyState";
import { PlanAPI, TripsAPI } from "@/lib/api";
import { useTrip } from "@/context/TripContext";

const Itinerary = () => {
  const navigate = useNavigate();
  const { input, attractions, setAttractions, hotel, travel, travelType, itinerary, setItinerary } = useTrip();
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (!input) { navigate("/plan"); return; }
    if (itinerary.length > 0) return;
    setLoading(true);
    PlanAPI.generate({
      destination: input.destination,
      days: input.days,
      attractions,
      hotel,
    })
      .then((res) => {
        const days = Array.isArray(res) ? res : [];
        setItinerary(days);
        const flattened = days.flatMap((d) => d.attractions);
        if (flattened.length > 0) {
          setAttractions(flattened);
        }
      })
      .catch((e) => toast.error(e?.response?.data?.message || "Failed to generate itinerary"))
      .finally(() => setLoading(false));
  }, [input, attractions, hotel, itinerary.length, navigate, setItinerary, setAttractions]);

  const save = async () => {
    if (!input) return;
    
    if (!localStorage.getItem("tp_token")) {
      toast.error("Please log in to save your trip!");
      setTimeout(() => navigate("/auth"), 1500);
      return;
    }

    setSaving(true);
    try {
      await TripsAPI.save({
        source: input.source,
        destination: input.destination,
        days: input.days,
        budget: input.budget,
        travelers: input.travelers,
        selectedFlight: travelType === "flight" ? (travel as any) : null,
        selectedTrain: travelType === "train" ? (travel as any) : null,
        hotel,
        attractions,
        itinerary,
      });
      toast.success("Trip saved to your history");
    } catch (e: unknown) {
      const msg = (e as { response?: { data?: { message?: string } } })?.response?.data?.message || "Failed to save trip";
      toast.error(msg);
    } finally {
      setSaving(false);
    }
  };

  return (
    <PageContainer
      step="itinerary"
      eyebrow="Composed for you"
      title="Your day-by-day journey."
      subtitle={`${input?.days ?? 0} day${(input?.days ?? 0) > 1 ? "s" : ""} in ${input?.destination ?? ""}`}
      actions={
        <>
          <Button variant="outline" onClick={() => navigate("/map")} className="rounded-full">
            <Map className="h-4 w-4" /> View map
          </Button>
          <Button
            onClick={save}
            disabled={saving || itinerary.length === 0}
            className="rounded-full bg-gradient-sunset text-primary-foreground shadow-glow hover:opacity-95"
          >
            {saving ? <Loader2 className="h-4 w-4 animate-spin" /> : <Save className="h-4 w-4" />}
            Save trip
          </Button>
        </>
      }
    >
      {loading ? (
        <div className="flex items-center justify-center py-20 text-muted-foreground">
          <Loader2 className="h-5 w-5 animate-spin mr-2" /> Crafting your itinerary…
        </div>
      ) : itinerary.length === 0 ? (
        <EmptyState
          title="No itinerary yet"
          description="Try regenerating with selected attractions."
          action={<Button onClick={() => setItinerary([])}>Regenerate</Button>}
        />
      ) : (
        <div className="space-y-12">
          {/* Trip Summary Section */}
          <div className="space-y-6">
            <h3 className="font-display text-2xl">Trip Summary</h3>
            <div className="grid md:grid-cols-2 gap-5">
              {travel && travelType && (
                <div className="space-y-3">
                  <p className="text-xs uppercase tracking-[0.2em] text-muted-foreground ml-2">Outbound Travel</p>
                  <TravelCard data={travel} type={travelType} selected={true} />
                </div>
              )}
              {hotel && (
                <div className="space-y-3">
                  <p className="text-xs uppercase tracking-[0.2em] text-muted-foreground ml-2">Accommodation</p>
                  <HotelCard data={hotel} selected={true} />
                </div>
              )}
            </div>
          </div>

          {/* Day-by-day Breakdown */}
          <div className="space-y-6">
            <h3 className="font-display text-2xl">Day-by-Day Plan</h3>
            <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-5">
              {itinerary.map((d) => (
                <ItineraryCard key={d.dayNumber} day={d} />
              ))}
            </div>
          </div>
        </div>
      )}

      <div className="mt-8 flex justify-end">
        <Button variant="ghost" onClick={() => navigate("/map")}>
          Open map view <ArrowRight className="h-4 w-4 ml-1" />
        </Button>
      </div>
    </PageContainer>
  );
};

export default Itinerary;
