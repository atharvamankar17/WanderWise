import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { BrowserRouter, Route, Routes, useLocation } from "react-router-dom";
import { Toaster as Sonner } from "@/components/ui/sonner";
import { Toaster } from "@/components/ui/toaster";
import { TooltipProvider } from "@/components/ui/tooltip";
import { AuthProvider } from "@/context/AuthContext";
import { TripProvider } from "@/context/TripContext";
import { Navbar } from "@/components/Navbar";
import { Footer } from "@/components/Footer";
import { ProtectedRoute } from "@/components/ProtectedRoute";
import Index from "./pages/Index";
import Auth from "./pages/Auth";
import Plan from "./pages/Plan";
import Travel from "./pages/Travel";
import Attractions from "./pages/Attractions";
import HotelPage from "./pages/HotelPage";
import Itinerary from "./pages/Itinerary";
import MapPage from "./pages/MapPage";
import History from "./pages/History";
import Recommend from "./pages/Recommend";
import AiConcierge from "./pages/AiConcierge";
import { AiConciergeWidget } from "./components/AiConciergeWidget";
import NotFound from "./pages/NotFound";

const queryClient = new QueryClient();

const Layout = () => {
  const loc = useLocation();
  const hideChrome = loc.pathname.startsWith("/auth");
  return (
    <>
      {!hideChrome && <Navbar />}
      <Routes>
        <Route path="/" element={<Index />} />
        <Route path="/auth" element={<Auth />} />
        <Route path="/plan" element={<ProtectedRoute><Plan /></ProtectedRoute>} />
        <Route path="/travel" element={<ProtectedRoute><Travel /></ProtectedRoute>} />
        <Route path="/attractions" element={<ProtectedRoute><Attractions /></ProtectedRoute>} />
        <Route path="/hotel" element={<ProtectedRoute><HotelPage /></ProtectedRoute>} />
        <Route path="/itinerary" element={<ProtectedRoute><Itinerary /></ProtectedRoute>} />
        <Route path="/map" element={<ProtectedRoute><MapPage /></ProtectedRoute>} />
        <Route path="/history" element={<ProtectedRoute><History /></ProtectedRoute>} />
        <Route path="/recommend" element={<ProtectedRoute><Recommend /></ProtectedRoute>} />
        <Route path="/concierge" element={<ProtectedRoute><AiConcierge /></ProtectedRoute>} />
        <Route path="*" element={<NotFound />} />
      </Routes>
      <AiConciergeWidget />
      {!hideChrome && <Footer />}
    </>
  );
};

const App = () => (
  <QueryClientProvider client={queryClient}>
    <TooltipProvider>
      <Toaster />
      <Sonner />
      <AuthProvider>
        <TripProvider>
          <BrowserRouter>
            <Layout />
          </BrowserRouter>
        </TripProvider>
      </AuthProvider>
    </TooltipProvider>
  </QueryClientProvider>
);

export default App;
