import { Plane, TrainFront, Clock, Check } from "lucide-react";
import { cn } from "@/lib/utils";
import type { Flight, Train } from "@/lib/api";

interface Props {
  data: Flight | Train;
  type: "flight" | "train";
  selected?: boolean;
  onSelect?: () => void;
}

export const TravelCard = ({ data, type, selected, onSelect }: Props) => {
  const Icon = type === "flight" ? Plane : TrainFront;
  const title =
    (data as Flight).airline ||
    (data as Train).trainName ||
    (data as { name?: string }).name ||
    (type === "flight" ? "Flight" : "Train");

  return (
    <button
      onClick={onSelect}
      className={cn(
        "group relative w-full text-left rounded-3xl bg-card p-6 hover-lift",
        selected ? "ring-2 ring-primary" : ""
      )}
    >
      {selected && (
        <span className="absolute top-4 right-4 h-7 w-7 rounded-full grid place-items-center bg-gradient-sunset text-primary-foreground shadow-glow">
          <Check className="h-4 w-4" />
        </span>
      )}
      <div className="flex items-center gap-4">
        <div className="h-12 w-12 rounded-2xl grid place-items-center bg-gradient-sunset shadow-glow text-primary-foreground">
          <Icon className="h-5 w-5" />
        </div>
        <div className="min-w-0">
          <p className="font-display text-xl leading-tight truncate">{title}</p>
          <p className="text-xs uppercase tracking-[0.18em] text-muted-foreground mt-0.5">{type}</p>
        </div>
      </div>

      <div className="mt-6 flex items-end justify-between">
        <div className="text-sm text-muted-foreground">
          <p className="truncate max-w-[16rem]">{data.source ?? "—"} → {data.destination ?? "—"}</p>
          {data.duration && (
            <p className="mt-1 inline-flex items-center gap-1.5"><Clock className="h-3.5 w-3.5" /> {data.duration}</p>
          )}
        </div>
        {data.price !== undefined && (
          <p className="font-display text-2xl">₹{Number(data.price).toLocaleString()}</p>
        )}
      </div>
    </button>
  );
};
