import axios from "axios";

export const API_BASE_URL =
  (import.meta.env.VITE_API_BASE_URL as string) || "";

export const TOKEN_KEY = "tp_token";

export const api = axios.create({
  baseURL: API_BASE_URL,
  headers: { "Content-Type": "application/json" },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token && config.headers) {
    (config.headers as unknown as Record<string, string>).Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (r) => r,
  (err) => {
    if (err?.response?.status === 401 || err?.response?.status === 403) {
      localStorage.removeItem(TOKEN_KEY);
      if (typeof window !== "undefined" && !window.location.pathname.startsWith("/auth")) {
        window.location.href = "/auth";
      }
    }
    return Promise.reject(err);
  }
);

// ---------- Types ----------
export interface Flight {
  id?: string;
  airline?: string;
  name?: string;
  price?: number;
  duration?: string;
  source?: string;
  destination?: string;
  departureTime?: string;
  arrivalTime?: string;
  [k: string]: unknown;
}
export interface Train {
  id?: string;
  trainNumber?: string;
  trainName?: string;
  price?: number;
  durationMinutes?: number;
  classType?: string;
  source?: string;
  destination?: string;
  departureTime?: string;
  arrivalTime?: string;
  [k: string]: unknown;
}
export interface TravelOptions { flights: Flight[]; trains: Train[]; }

export interface Attraction {
  id?: string | number;
  name: string;
  description?: string;
  lat?: number;
  lng?: number;
  latitude?: number;
  longitude?: number;
  rating?: number;
  cost?: number;
  imageUrl?: string;
  [k: string]: unknown;
}

export interface Hotel {
  id?: string | number;
  name: string;
  distance?: number;
  rating?: number;
  price?: number;
  lat?: number;
  lng?: number;
  latitude?: number;
  longitude?: number;
  address?: string;
  [k: string]: unknown;
}

export interface DayPlan {
  dayNumber: number;
  attractions: Attraction[];
  notes?: string;
}

export interface Trip {
  id?: string | number;
  source: string;
  destination: string;
  days: number;
  budget: number;
  travelers?: number;
  selectedFlight?: Flight | null;
  selectedTrain?: Train | null;
  hotel?: Hotel | null;
  attractions?: Attraction[];
  itinerary?: DayPlan[];
  createdAt?: string;
}

export interface UserProfile {
  name: string;
  email: string;
}

// ---------- Endpoints ----------
export const AuthAPI = {
  login: (payload: { email: string; password: string }) =>
    api.post<{ token: string; name?: string; email?: string }>("/api/auth/login", payload).then((r) => r.data),
  register: (payload: { name?: string; email: string; password: string }) =>
    api.post<{ message?: string; name?: string }>("/api/auth/register", payload).then((r) => r.data),
  getMe: () =>
    api.get<UserProfile>("/api/auth/me").then((r) => r.data),
};

export const getIataCode = (city: string): string => {
  const map: Record<string, string> = {
    "mumbai": "BOM",
    "pune": "PNQ",
    "goa": "GOA",
    "delhi": "DEL",
    "new delhi": "DEL",
    "bangalore": "BLR",
    "bengaluru": "BLR",
    "hyderabad": "HYD",
    "chennai": "MAA",
    "kolkata": "CCU",
    "ahmedabad": "AMD",
    "jaipur": "JAI",
  };
  const normalized = city.trim().toLowerCase();
  return map[normalized] || city.toUpperCase().substring(0, 3);
};

export const TravelAPI = {
  flights: (source: string, destination: string) =>
    api
      .get<Flight[]>("/api/flights", { params: { source, destination } })
      .then((r) => r.data),
  trains: (source: string, destination: string) =>
    api
      .get<Train[]>("/api/trains", { params: { source, destination } })
      .then((r) => r.data),
  selectFlight: (flight: Flight) =>
    api.post<Flight>("/api/flights/select", flight).then((r) => r.data),
  selectTrain: (train: Train) =>
    api.post<Train>("/api/trains/select", train).then((r) => r.data),
};

export const AttractionsAPI = {
  all: (destination: string, days: number, budget: number) =>
    api
      .get<Attraction[]>("/api/all-attractions", { params: { destination, days, budget } })
      .then((r) => r.data),
  select: (attractions: Attraction[]) =>
    api.post("/api/attractions/select", { attractions }).then((r) => r.data),
};

export const HotelsAPI = {
  best: (lat: number, lng: number) =>
    api.get<Hotel[]>("/api/hotels/best", { params: { lat, lng } }).then((r) => r.data),
};

export const PlanAPI = {
  generate: (payload: {
    destination: string;
    days: number;
    attractions: Attraction[];
    hotel?: Hotel | null;
  }) => api.post<{ hotel?: Hotel; days: DayPlan[] }>("/api/plan", payload).then((r) => r.data.days),
};

export const TripsAPI = {
  save: (trip: Trip) => api.post<Trip>("/api/trips", trip).then((r) => r.data),
  list: () => api.get<Trip[]>("/api/trips").then((r) => r.data),
};

export interface RecommendationRequest {
  destination: string;
  attractionName: string;
  description: string;
  latitude: number;
  longitude: number;
}

export interface RecommendationResponse {
  attractionName: string;
  description: string;
  latitude: number;
  longitude: number;
  addedBy: string;
}

export const RecommendationsAPI = {
  add: (payload: RecommendationRequest) => 
    api.post("/api/recommendations", payload).then((r) => r.data),
  getByDestination: (destination: string) => 
    api.get<RecommendationResponse[]>(`/api/recommendations/${destination}`).then((r) => r.data),
  getAll: () =>
    api.get<RecommendationResponse[]>("/api/recommendations").then((r) => r.data),
};

export interface ChatMessage {
  role: "user" | "assistant" | "system";
  content: string;
}

export interface ChatRequest {
  messages: ChatMessage[];
  currentTripContext?: Record<string, unknown>;
}

export interface ChatResponse {
  reply: string;
  userName?: string;
  savedTripsCount?: number;
  pastDestinations?: string[];
}

export const ChatAPI = {
  sendMessage: (payload: ChatRequest) =>
    api.post<ChatResponse>("/api/chat", payload).then((r) => r.data),
};

