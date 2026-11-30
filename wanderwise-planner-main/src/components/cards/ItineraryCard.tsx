import { CalendarDays, MapPin } from "lucide-react";
import type { DayPlan } from "@/lib/api";

export const ItineraryCard = ({ day }: { day: DayPlan }) => {
  return (
    <div className="rounded-3xl bg-card overflow-hidden hover-lift animate-slide-in-up">
      <div className="flex items-center gap-3 px-6 py-5 bg-gradient-dawn border-b border-border">
        <div className="h-11 w-11 rounded-2xl grid place-items-center bg-gradient-sunset text-primary-foreground shadow-glow">
          <CalendarDays className="h-5 w-5" />
        </div>
        <div>
          <p className="text-[10px] uppercase tracking-[0.22em] text-muted-foreground">Day</p>
          <p className="font-display text-2xl leading-none">Day {day.dayNumber}</p>
        </div>
      </div>
      <ul className="divide-y divide-border">
        {day.attractions?.length ? day.attractions.map((a, i) => (
          <li key={`${a.id ?? a.name}-${i}`} className="flex items-start gap-3 px-6 py-4">
            <span className="mt-0.5 h-7 w-7 shrink-0 rounded-full grid place-items-center bg-accent text-accent-foreground text-xs font-medium">
              {i + 1}
            </span>
            <div className="min-w-0">
              <p className="font-medium leading-tight">{a.name}</p>
              {a.description && (
                <p className="text-sm text-muted-foreground line-clamp-2 mt-0.5">{a.description}</p>
              )}
            </div>
          </li>
        )) : (
          <li className="px-6 py-8 text-sm text-muted-foreground text-center inline-flex w-full items-center justify-center gap-2">
            <MapPin className="h-4 w-4" /> A free day to wander
          </li>
        )}
      </ul>
      {day.notes && <p className="px-6 py-3 text-xs text-muted-foreground border-t border-border bg-muted/40">{day.notes}</p>}
    </div>
  );
};
