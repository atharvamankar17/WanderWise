import { Building2, Check, MapPin, Star } from "lucide-react";
import { cn } from "@/lib/utils";
import type { Hotel } from "@/lib/api";

interface Props {
  data: Hotel;
  selected?: boolean;
  onSelect?: () => void;
}

export const HotelCard = ({ data, selected, onSelect }: Props) => {
  return (
    <button
      onClick={onSelect}
      className={cn(
        "relative w-full text-left rounded-3xl bg-card p-6 hover-lift",
        selected && "ring-2 ring-primary"
      )}
    >
      {selected && (
        <span className="absolute top-4 right-4 h-7 w-7 rounded-full grid place-items-center bg-gradient-sunset text-primary-foreground shadow-glow">
          <Check className="h-4 w-4" />
        </span>
      )}
      <div className="flex items-start gap-4">
        <div className="h-14 w-14 shrink-0 rounded-2xl grid place-items-center bg-gradient-ocean text-primary-foreground shadow-soft">
          <Building2 className="h-6 w-6" />
        </div>
        <div className="flex-1 min-w-0">
          <h3 className="font-display text-2xl leading-tight truncate">{data.name}</h3>
          {data.address && (
            <p className="mt-1 text-sm text-muted-foreground line-clamp-1">{data.address}</p>
          )}
          <div className="mt-4 flex flex-wrap items-center gap-3 text-sm">
            {data.rating !== undefined && (
              <span className="inline-flex items-center gap-1 text-muted-foreground">
                <Star className="h-3.5 w-3.5 fill-primary text-primary" /> {data.rating}
              </span>
            )}
            {data.distance !== undefined && (
              <span className="inline-flex items-center gap-1 text-muted-foreground">
                <MapPin className="h-3.5 w-3.5" /> {Number(data.distance).toFixed(2)} km
              </span>
            )}
            {data.price !== undefined && (
              <span className="ml-auto font-display text-lg">₹{Number(data.price).toLocaleString()}<span className="text-xs text-muted-foreground font-sans">/night</span></span>
            )}
          </div>
        </div>
      </div>
    </button>
  );
};
