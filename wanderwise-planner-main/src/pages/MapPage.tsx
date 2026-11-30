import { useNavigate } from "react-router-dom";
import { ArrowLeft } from "lucide-react";
import { PageContainer } from "@/components/PageContainer";
import { Button } from "@/components/ui/button";
import { MapView } from "@/components/MapView";
import { useTrip } from "@/context/TripContext";

const MapPage = () => {
  const navigate = useNavigate();
  const { hotel, attractions, itinerary, input } = useTrip();

  const mapAttractions = itinerary && itinerary.length > 0
    ? itinerary.flatMap((d) => d.attractions)
    : attractions;

  return (
    <PageContainer
      step="map"
      eyebrow="At a glance"
      title="Your trip on a map."
      subtitle={input ? `${input.destination} · ${mapAttractions.length} attractions` : ""}
      actions={
        <Button variant="outline" onClick={() => navigate("/itinerary")} className="rounded-full">
          <ArrowLeft className="h-4 w-4" /> Back to itinerary
        </Button>
      }
    >
      <MapView hotel={hotel} attractions={mapAttractions} height={620} />
    </PageContainer>
  );
};

export default MapPage;
