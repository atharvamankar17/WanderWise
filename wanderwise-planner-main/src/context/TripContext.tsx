import { createContext, useContext, useState, ReactNode } from "react";
import type { Attraction, DayPlan, Flight, Hotel, Train } from "@/lib/api";

export interface TripInput {
  source: string;
  destination: string;
  date: string;
  days: number;
  budget: number;
  travelers: number;
}

interface TripState {
  input: TripInput | null;
  setInput: (v: TripInput) => void;
  travel: Flight | Train | null;
  travelType: "flight" | "train" | null;
  setTravel: (t: Flight | Train, type: "flight" | "train") => void;
  attractions: Attraction[];
  setAttractions: (a: Attraction[]) => void;
  hotel: Hotel | null;
  setHotel: (h: Hotel | null) => void;
  itinerary: DayPlan[];
  setItinerary: (i: DayPlan[]) => void;
  reset: () => void;
}

const Ctx = createContext<TripState | undefined>(undefined);

export const TripProvider = ({ children }: { children: ReactNode }) => {
  const [input, setInput] = useState<TripInput | null>(null);
  const [travel, setTravelState] = useState<Flight | Train | null>(null);
  const [travelType, setTravelType] = useState<"flight" | "train" | null>(null);
  const [attractions, setAttractions] = useState<Attraction[]>([]);
  const [hotel, setHotel] = useState<Hotel | null>(null);
  const [itinerary, setItinerary] = useState<DayPlan[]>([]);

  const setTravel = (t: Flight | Train, type: "flight" | "train") => {
    setTravelState(t);
    setTravelType(type);
  };

  const reset = () => {
    setInput(null);
    setTravelState(null);
    setTravelType(null);
    setAttractions([]);
    setHotel(null);
    setItinerary([]);
  };

  return (
    <Ctx.Provider
      value={{
        input, setInput,
        travel, travelType, setTravel,
        attractions, setAttractions,
        hotel, setHotel,
        itinerary, setItinerary,
        reset,
      }}
    >
      {children}
    </Ctx.Provider>
  );
};

export const useTrip = () => {
  const v = useContext(Ctx);
  if (!v) throw new Error("useTrip must be used within TripProvider");
  return v;
};
