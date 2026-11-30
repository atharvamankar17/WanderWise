import { cn } from "@/lib/utils";
import { Check } from "lucide-react";

const STEPS = [
  { key: "plan", label: "Trip" },
  { key: "travel", label: "Travel" },
  { key: "attractions", label: "Attractions" },
  { key: "hotel", label: "Hotel" },
  { key: "itinerary", label: "Itinerary" },
  { key: "map", label: "Map" },
];

export const StepHeader = ({ current }: { current: string }) => {
  const idx = STEPS.findIndex((s) => s.key === current);
  return (
    <div className="w-full overflow-x-auto pb-2">
      <ol className="flex items-center gap-2 min-w-max">
        {STEPS.map((s, i) => {
          const done = i < idx;
          const active = i === idx;
          return (
            <li key={s.key} className="flex items-center gap-2">
              <div
                className={cn(
                  "flex items-center gap-2 px-3.5 py-1.5 rounded-full text-xs font-medium transition-all",
                  active && "bg-gradient-sunset text-primary-foreground shadow-glow",
                  done && "bg-success/10 text-success",
                  !active && !done && "bg-sand text-muted-foreground"
                )}
              >
                <span
                  className={cn(
                    "flex h-5 w-5 items-center justify-center rounded-full text-[10px]",
                    active ? "bg-white/25" : done ? "bg-success/20" : "bg-background"
                  )}
                >
                  {done ? <Check className="h-3 w-3" /> : i + 1}
                </span>
                {s.label}
              </div>
              {i < STEPS.length - 1 && <div className="h-px w-6 bg-border" />}
            </li>
          );
        })}
      </ol>
    </div>
  );
};
