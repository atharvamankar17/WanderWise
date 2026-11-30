import { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { toast } from "sonner";
import { ArrowRight, Loader2 } from "lucide-react";
import { PageContainer } from "@/components/PageContainer";
import { Button } from "@/components/ui/button";
import { HotelCard } from "@/components/cards/HotelCard";
import { EmptyState } from "@/components/EmptyState";
import { HotelsAPI, type Hotel } from "@/lib/api";
import { useTrip } from "@/context/TripContext";

const getCoords = (a: { lat?: number; lng?: number; latitude?: number; longitude?: number }) => {
  const lat = a.lat ?? a.latitude;
  const lng = a.lng ?? a.longitude;
  return typeof lat === "number" && typeof lng === "number" ? { lat, lng } : null;
};

const HotelPage = () => {
  const navigate = useNavigate();
  const { input, attractions, hotel, setHotel } = useTrip();
  const [list, setList] = useState<Hotel[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!input) { navigate("/plan"); return; }

    let center = attractions.map(getCoords).find(Boolean) ?? null;
    if (!center) {
      // fallback to India centroid; backend may reverse-geocode by city otherwise
      center = { lat: 20.5937, lng: 78.9629 };
    }
    setLoading(true);
    HotelsAPI.best(center.lat, center.lng)
      .then((res) => setList(Array.isArray(res) ? res : [res as unknown as Hotel].filter(Boolean)))
      .catch((e) => toast.error(e?.response?.data?.message || "Failed to load hotels"))
      .finally(() => setLoading(false));
  }, [input, attractions, navigate]);

  const onContinue = () => {
    if (!hotel) return toast.error("Select a hotel to continue");
    navigate("/itinerary");
  };

  return (
    <PageContainer
      step="hotel"
      eyebrow="Where you'll rest"
      title="A stay worth coming home to."
      subtitle="Hand-picked hotels close to your selected attractions."
      actions={
        <Button
          onClick={onContinue}
          className="rounded-full bg-gradient-sunset text-primary-foreground shadow-glow hover:opacity-95"
        >
          Continue <ArrowRight className="h-4 w-4" />
        </Button>
      }
    >
      {loading ? (
        <div className="flex items-center justify-center py-20 text-muted-foreground">
          <Loader2 className="h-5 w-5 animate-spin mr-2" /> Finding the best stays…
        </div>
      ) : list.length === 0 ? (
        <EmptyState title="No hotels found nearby" />
      ) : (
        <div className="grid md:grid-cols-2 gap-4">
          {list.map((h, i) => (
            <HotelCard
              key={(h.id as string) ?? `${h.name}-${i}`}
              data={h}
              selected={hotel === h || (hotel?.id !== undefined && hotel.id === h.id)}
              onSelect={() => setHotel(h)}
            />
          ))}
        </div>
      )}
    </PageContainer>
  );
};

export default HotelPage;
