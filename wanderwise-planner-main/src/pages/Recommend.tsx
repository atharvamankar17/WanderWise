import { useState, useEffect } from "react";
import { toast } from "sonner";
import { MapPin, Send, Loader2, Link as LinkIcon, Globe } from "lucide-react";
import { PageContainer } from "@/components/PageContainer";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Textarea } from "@/components/ui/textarea";
import { Label } from "@/components/ui/label";
import { RecommendationsAPI, type RecommendationResponse } from "@/lib/api";

const Recommend = () => {
  // Form State
  const [destination, setDestination] = useState("");
  const [attractionName, setAttractionName] = useState("");
  const [description, setDescription] = useState("");
  const [gmapsLink, setGmapsLink] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Browse State
  const [recommendations, setRecommendations] = useState<RecommendationResponse[]>([]);
  const [isLoading, setIsLoading] = useState(true);

  const fetchRecommendations = async () => {
    setIsLoading(true);
    try {
      const data = await RecommendationsAPI.getAll();
      setRecommendations(data || []);
    } catch (error) {
      toast.error("Failed to load community recommendations.");
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchRecommendations();
  }, []);

  const extractCoords = (url: string) => {
    const match = url.match(/@(-?\d+\.\d+),(-?\d+\.\d+)/);
    if (match) {
      return { lat: parseFloat(match[1]), lng: parseFloat(match[2]) };
    }
    return null;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!destination || !attractionName || !description || !gmapsLink) {
      toast.error("Please fill in all fields to share your recommendation.");
      return;
    }

    const coords = extractCoords(gmapsLink);
    if (!coords) {
      toast.error("Invalid Google Maps Link. Make sure you copy the full URL from your browser address bar containing the '@latitude,longitude' section.");
      return;
    }
    
    setIsSubmitting(true);
    try {
      await RecommendationsAPI.add({
        destination,
        attractionName,
        description,
        latitude: coords.lat,
        longitude: coords.lng
      });
      toast.success("Thank you! Your recommendation has been added.");
      setAttractionName("");
      setDescription("");
      setGmapsLink("");
      
      // Refresh the list to show the newly added recommendation
      fetchRecommendations();
    } catch (error: any) {
      toast.error(error.response?.data?.error || "Failed to submit recommendation.");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <PageContainer
      eyebrow="Community"
      title="Traveler's Secrets."
      subtitle="Discover hidden gems shared by the community, or contribute your own."
    >
      <div className="grid lg:grid-cols-2 gap-12 mt-4">
        {/* Submit Form Section */}
        <div className="bg-card p-6 md:p-8 rounded-3xl shadow-soft border border-border h-fit">
          <div className="mb-6">
            <h3 className="text-xl font-display font-semibold mb-2">Share a Gem</h3>
            <p className="text-sm text-muted-foreground">
              Found an amazing spot? Add it to the community database. It will automatically appear when users plan trips to this destination!
            </p>
          </div>
          
          <form onSubmit={handleSubmit} className="space-y-5">
            <div className="space-y-2">
              <Label htmlFor="destination">Destination City</Label>
              <div className="relative">
                <Globe className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  id="destination"
                  placeholder="e.g. Mumbai"
                  className="pl-9"
                  value={destination}
                  onChange={(e) => setDestination(e.target.value)}
                />
              </div>
            </div>
            
            <div className="space-y-2">
              <Label htmlFor="attractionName">Place Name</Label>
              <div className="relative">
                <MapPin className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  id="attractionName"
                  placeholder="e.g. Marine Drive Promenade"
                  className="pl-9"
                  value={attractionName}
                  onChange={(e) => setAttractionName(e.target.value)}
                />
              </div>
            </div>
            
            <div className="space-y-2">
              <Label htmlFor="description">Review / Description</Label>
              <Textarea
                id="description"
                placeholder="Why do you recommend this place? What's special about it?"
                className="resize-none h-24"
                value={description}
                onChange={(e) => setDescription(e.target.value)}
              />
            </div>
            
            <div className="space-y-2">
              <Label htmlFor="gmapsLink">Google Maps URL</Label>
              <div className="relative">
                <LinkIcon className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                <Input
                  id="gmapsLink"
                  placeholder="Paste the full Google Maps URL here"
                  className="pl-9"
                  value={gmapsLink}
                  onChange={(e) => setGmapsLink(e.target.value)}
                />
              </div>
              <p className="text-xs text-muted-foreground ml-1">
                We will automatically extract the exact location from the URL.
              </p>
            </div>
            
            <Button
              type="submit"
              disabled={isSubmitting}
              className="w-full rounded-full bg-gradient-sunset text-primary-foreground shadow-glow hover:opacity-95 mt-2"
            >
              {isSubmitting ? <Loader2 className="h-4 w-4 animate-spin" /> : <><Send className="h-4 w-4 mr-2" /> Share Place</>}
            </Button>
          </form>
        </div>

        {/* Browse Section */}
        <div className="flex flex-col space-y-6">
          <div className="mb-2">
            <h3 className="text-xl font-display font-semibold mb-2">Global Community Picks</h3>
            <p className="text-sm text-muted-foreground">
              See what fellow travelers have been sharing from around the world.
            </p>
          </div>

          <div className="flex-1 overflow-y-auto space-y-4 max-h-[700px] pr-2">
            {isLoading ? (
              <div className="flex justify-center py-20 text-muted-foreground">
                <Loader2 className="h-6 w-6 animate-spin" />
              </div>
            ) : recommendations.length > 0 ? (
              recommendations.map((rec, i) => (
                <div key={i} className="bg-card p-5 rounded-2xl shadow-soft border border-border flex flex-col gap-2">
                  <div className="flex justify-between items-start">
                    <div>
                      <h4 className="font-semibold text-lg">{rec.attractionName}</h4>
                      <p className="text-xs text-muted-foreground uppercase tracking-widest mt-0.5">{rec.destination}</p>
                    </div>
                    <span className="text-[10px] uppercase tracking-widest px-2 py-1 bg-primary/10 text-primary font-bold rounded-full">
                      Community
                    </span>
                  </div>
                  <p className="text-sm text-muted-foreground leading-relaxed mt-1">
                    "{rec.description}"
                  </p>
                  <div className="flex items-center justify-between mt-2 pt-3 border-t border-border/50">
                    <p className="text-xs text-muted-foreground font-medium">Shared by {rec.addedBy.split('@')[0]}</p>
                    <a 
                      href={`https://www.google.com/maps/search/?api=1&query=${rec.latitude},${rec.longitude}`}
                      target="_blank"
                      rel="noreferrer"
                      className="text-xs text-primary hover:underline flex items-center gap-1 font-medium"
                    >
                      <MapPin className="h-3 w-3" /> View on Map
                    </a>
                  </div>
                </div>
              ))
            ) : (
              <div className="text-center py-16 bg-card/50 rounded-3xl border border-dashed border-border h-full flex flex-col justify-center">
                <MapPin className="h-8 w-8 mx-auto text-muted-foreground/50 mb-3" />
                <p className="text-muted-foreground font-medium">No recommendations yet.</p>
                <p className="text-sm text-muted-foreground/70">Be the first to share your favorite spot!</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </PageContainer>
  );
};

export default Recommend;
