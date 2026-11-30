import { useEffect, useMemo, useState } from "react";
import { useNavigate } from "react-router-dom";
import { toast } from "sonner";
import { ArrowRight, Loader2 } from "lucide-react";
import { PageContainer } from "@/components/PageContainer";
import { Button } from "@/components/ui/button";
import { AttractionCard } from "@/components/cards/AttractionCard";
import { EmptyState } from "@/components/EmptyState";
import { AttractionsAPI, type Attraction } from "@/lib/api";
import { useTrip } from "@/context/TripContext";

const keyOf = (a: Attraction) => String(a.id ?? a.name);

const Attractions = () => {
  const navigate = useNavigate();
  const { input, attractions, setAttractions } = useTrip();
  const [list, setList] = useState<Attraction[]>([]);
  const [loading, setLoading] = useState(true);
  const [selected, setSelected] = useState<Set<string>>(
    () => new Set(attractions.map(keyOf))
  );

  useEffect(() => {
    if (!input) { navigate("/plan"); return; }
    setLoading(true);
    AttractionsAPI.all(input.destination, input.days, input.budget)
      .then((res) => setList(Array.isArray(res) ? res : []))
      .catch((e) => toast.error(e?.response?.data?.message || "Failed to load attractions"))
      .finally(() => setLoading(false));
  }, [input, navigate]);

  const toggle = (a: Attraction) => {
    const k = keyOf(a);
    setSelected((s) => {
      const next = new Set(s);
      if (next.has(k)) next.delete(k); else next.add(k);
      return next;
    });
  };

  const chosen = useMemo(() => list.filter((a) => selected.has(keyOf(a))), [list, selected]);

  const onContinue = async () => {
    if (chosen.length === 0) return toast.error("Select at least one attraction");
    try {
      await AttractionsAPI.select(chosen);
    } catch {
      // non-blocking
    }
    setAttractions(chosen);
    navigate("/hotel");
  };

  return (
    <PageContainer
      step="attractions"
      eyebrow="Curated by Aria"
      title={`Moments to collect in ${input?.destination ?? ""}.`}
      subtitle={`${chosen.length} selected · tap to add to your journey`}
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
          <Loader2 className="h-5 w-5 animate-spin mr-2" /> Curating attractions…
        </div>
      ) : list.length === 0 ? (
        <EmptyState title="No attractions found" description="Try a different destination or budget." />
      ) : (
        <div className="grid sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-5">
          {list.map((a) => (
            <AttractionCard
              key={keyOf(a)}
              data={a}
              destination={input?.destination}
              selected={selected.has(keyOf(a))}
              onToggle={() => toggle(a)}
            />
          ))}
        </div>
      )}
    </PageContainer>
  );
};

export default Attractions;
