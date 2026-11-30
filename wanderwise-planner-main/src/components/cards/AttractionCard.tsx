import { useState } from "react";
import { Check, Star } from "lucide-react";
import { cn } from "@/lib/utils";
import type { Attraction } from "@/lib/api";
import { getAttractionImageUrl } from "@/lib/attractionImages";

interface Props {
  data: Attraction;
  selected?: boolean;
  onToggle?: () => void;
  destination?: string;
}

export const AttractionCard = ({ data, selected, onToggle, destination }: Props) => {
  const initialImage = getAttractionImageUrl(data.name, destination, data.imageUrl);
  const [imgSrc, setImgSrc] = useState(initialImage);
  const [imgError, setImgError] = useState(false);

  return (
    <button
      onClick={onToggle}
      type="button"
      className={cn(
        "group relative w-full text-left rounded-3xl overflow-hidden bg-card hover-lift animate-scale-in shadow-soft cursor-pointer",
        selected && "ring-2 ring-primary shadow-glow"
      )}
    >
      <div className="relative aspect-[4/5] overflow-hidden bg-muted">
        <img
          src={imgSrc}
          alt={data.name}
          loading="lazy"
          onError={() => {
            if (!imgError) {
              setImgError(true);
              setImgSrc("https://images.unsplash.com/photo-1512343879784-a960bf40e7f2?auto=format&fit=crop&w=800&q=80");
            }
          }}
          className="h-full w-full object-cover transition-transform duration-[1200ms] ease-out group-hover:scale-110"
        />
        {/* Cinematic gradient overlay */}
        <div className="absolute inset-0 bg-gradient-to-t from-black/85 via-black/25 to-transparent pointer-events-none" />

        {data.rating !== undefined && (
          <div className="absolute top-4 left-4 glass rounded-full px-3 py-1 text-xs font-medium text-foreground inline-flex items-center gap-1 shadow-sm">
            <Star className="h-3 w-3 fill-amber-400 text-amber-400" /> {data.rating}
          </div>
        )}
        {selected && (
          <div className="absolute top-4 right-4 h-8 w-8 rounded-full grid place-items-center bg-gradient-sunset text-white shadow-glow animate-in zoom-in-50 duration-200">
            <Check className="h-4 w-4 stroke-[2.5]" />
          </div>
        )}

        <div className="absolute inset-x-0 bottom-0 p-5 text-white">
          <h3 className="font-display text-xl sm:text-2xl leading-tight text-white drop-shadow-md">
            {data.name}
          </h3>
          {data.description && (
            <p className="mt-1.5 text-xs sm:text-sm text-white/90 line-clamp-2 leading-relaxed drop-shadow-sm">
              {data.description}
            </p>
          )}
        </div>
      </div>
    </button>
  );
};
