import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { toast } from "sonner";
import { ArrowRight, Loader2, Plane, TrainFront } from "lucide-react";
import { PageContainer } from "@/components/PageContainer";
import { Button } from "@/components/ui/button";
import { TravelCard } from "@/components/cards/TravelCard";
import { EmptyState } from "@/components/EmptyState";
import { TravelAPI, getIataCode, type Flight, type Train, type TravelOptions } from "@/lib/api";
import { useTrip } from "@/context/TripContext";

const Travel = () => {
  const navigate = useNavigate();
  const { input, travel, travelType, setTravel } = useTrip();
  const [flights, setFlights] = useState<Flight[]>([]);
  const [trains, setTrains] = useState<Train[]>([]);
  const [loading, setLoading] = useState(true);
  const [selecting, setSelecting] = useState(false);
  const [tab, setTab] = useState<"flight" | "train">("flight");

  useEffect(() => {
    if (!input) { navigate("/plan"); return; }
    setLoading(true);
    const srcIata = getIataCode(input.source);
    const destIata = getIataCode(input.destination);
    Promise.all([
      TravelAPI.flights(srcIata, destIata),
      TravelAPI.trains(srcIata, destIata)
    ])
      .then(([fData, tData]) => {
        setFlights(fData);
        setTrains(tData);
      })
      .catch((e) => toast.error(e?.response?.data?.message || "Failed to load travel options"))
      .finally(() => setLoading(false));
  }, [input, navigate]);

  const handleContinue = async () => {
    if (!travel || !travelType) return;
    setSelecting(true);
    try {
      if (travelType === "flight") {
        const validated = await TravelAPI.selectFlight(travel as Flight);
        setTravel(validated, "flight");
      } else {
        const validated = await TravelAPI.selectTrain(travel as Train);
        setTravel(validated, "train");
      }
      navigate("/attractions");
    } catch (e: any) {
      toast.error(e?.response?.data?.message || "Failed to select option");
    } finally {
      setSelecting(false);
    }
  };

  const isSelected = (item: Flight | Train) =>
    travel && (travel as { id?: unknown }).id !== undefined
      ? (travel as { id?: unknown }).id === (item as { id?: unknown }).id
      : travel === item;

  return (
    <PageContainer
      step="travel"
      eyebrow="Step one"
      title={`Getting to ${input?.destination ?? ""}`}
      subtitle="Choose how you'd like to arrive — every option, side by side."
      actions={
        <Button
          onClick={handleContinue}
          disabled={!travel || selecting}
          className="rounded-full bg-gradient-sunset text-primary-foreground shadow-glow hover:opacity-95 disabled:opacity-50"
        >
          {selecting ? <Loader2 className="h-4 w-4 animate-spin mr-2" /> : null}
          Continue <ArrowRight className="h-4 w-4 ml-1" />
        </Button>
      }
    >
      <div className="mb-8 inline-flex rounded-full bg-sand p-1">
        <TabBtn active={tab === "flight"} onClick={() => setTab("flight")}>
          <Plane className="h-4 w-4 mr-1.5" /> Flights ({flights.length})
        </TabBtn>
        <TabBtn active={tab === "train"} onClick={() => setTab("train")}>
          <TrainFront className="h-4 w-4 mr-1.5" /> Trains ({trains.length})
        </TabBtn>
      </div>


      {loading ? (
        <div className="flex items-center justify-center py-20 text-muted-foreground">
          <Loader2 className="h-5 w-5 animate-spin mr-2" /> Searching options…
        </div>
      ) : (
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 gap-4">
          {(tab === "flight" ? flights : trains).map((item, i) => (
            <TravelCard
              key={(item as { id?: string }).id ?? i}
              data={item}
              type={tab}
              selected={!!isSelected(item)}
              onSelect={() => setTravel(item, tab)}
            />
          ))}
          {(tab === "flight" ? flights : trains).length === 0 && (
            <div className="col-span-full">
              <EmptyState title={`No ${tab}s found`} description="Try adjusting your trip details." />
            </div>
          )}
        </div>
      )}
    </PageContainer>
  );
};

const TabBtn = ({ active, onClick, children }: { active: boolean; onClick: () => void; children: React.ReactNode }) => (
  <button
    onClick={onClick}
    className={`inline-flex items-center px-5 py-2 rounded-full text-sm font-medium transition-all ${
      active ? "bg-card shadow-soft text-foreground" : "text-muted-foreground hover:text-foreground"
    }`}
  >
    {children}
  </button>
);

export default Travel;
