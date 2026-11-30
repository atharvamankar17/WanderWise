import { useState, useRef, useEffect } from "react";
import { Sparkles, X, Send, Bot, User, Maximize2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { ChatAPI, type ChatMessage } from "@/lib/api";
import { useTrip } from "@/context/TripContext";
import { useAuth } from "@/context/AuthContext";
import { useNavigate, useLocation } from "react-router-dom";
import { FormattedMessage } from "@/components/FormattedMessage";

export const AiConciergeWidget = () => {
  const { isAuthenticated, user } = useAuth();
  const { destination, days, budget, hotel, attractions } = useTrip();
  const navigate = useNavigate();
  const location = useLocation();

  const [open, setOpen] = useState(false);
  const [messages, setMessages] = useState<ChatMessage[]>([
    {
      role: "assistant",
      content: `👋 Hi${user?.name ? ` ${user.name}` : ""}! I am your AI Travel Concierge. Need recommendations or questions about past trips?`,
    },
  ]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const scrollRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (open) {
      scrollRef.current?.scrollIntoView({ behavior: "smooth" });
    }
  }, [messages, open, loading]);

  // Don't show floating widget on full concierge page or auth page or when not logged in
  if (!isAuthenticated || location.pathname === "/concierge" || location.pathname.startsWith("/auth")) {
    return null;
  }

  const handleSend = async (textToSend?: string) => {
    const content = (textToSend || input).trim();
    if (!content || loading) return;

    const nextMessages: ChatMessage[] = [...messages, { role: "user", content }];
    setMessages(nextMessages);
    if (!textToSend) setInput("");
    setLoading(true);

    const currentTripContext: Record<string, unknown> = {};
    if (destination) currentTripContext.destination = destination;
    if (days) currentTripContext.days = days;
    if (budget) currentTripContext.budget = budget;
    if (hotel?.name) currentTripContext.selectedHotel = hotel.name;
    if (attractions?.length) {
      currentTripContext.selectedAttractions = attractions.map((a) => a.name).slice(0, 5);
    }

    try {
      const res = await ChatAPI.sendMessage({
        messages: nextMessages.filter((m) => m.role !== "system"),
        currentTripContext: Object.keys(currentTripContext).length > 0 ? currentTripContext : undefined,
      });
      setMessages((prev) => [...prev, { role: "assistant", content: res.reply }]);
    } catch {
      setMessages((prev) => [
        ...prev,
        {
          role: "assistant",
          content: "⚠️ Could not connect to WanderWise AI right now. Please verify the backend.",
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="fixed bottom-6 right-6 z-50">
      {!open ? (
        <button
          onClick={() => setOpen(true)}
          className="group flex items-center gap-2.5 bg-gradient-sunset text-white px-4 py-3 rounded-full shadow-glow hover:scale-105 active:scale-95 transition-all duration-300"
          title="Open AI Travel Concierge"
        >
          <div className="h-6 w-6 rounded-full bg-white/20 grid place-items-center">
            <Sparkles className="h-4 w-4 animate-pulse" />
          </div>
          <span className="font-semibold text-xs tracking-wide pr-1">AI Concierge</span>
        </button>
      ) : (
        <div className="bg-card/95 backdrop-blur-md border border-border/90 rounded-2xl shadow-2xl w-[360px] sm:w-[420px] h-[520px] flex flex-col overflow-hidden animate-in fade-in zoom-in-95 duration-200">
          {/* Top header */}
          <div className="bg-gradient-sunset text-white px-4 py-3 flex items-center justify-between shrink-0 shadow-md">
            <div className="flex items-center gap-2">
              <Sparkles className="h-4 w-4" />
              <div>
                <h3 className="font-bold text-sm leading-tight">WanderWise AI Concierge</h3>
                <p className="text-[10px] text-white/80">Personal Knowledge-Based Travel Agent</p>
              </div>
            </div>
            <div className="flex items-center gap-1">
              <button
                onClick={() => {
                  setOpen(false);
                  navigate("/concierge");
                }}
                className="h-7 w-7 rounded-lg hover:bg-white/20 grid place-items-center transition-colors text-white"
                title="Expand to Full Page"
              >
                <Maximize2 className="h-3.5 w-3.5" />
              </button>
              <button
                onClick={() => setOpen(false)}
                className="h-7 w-7 rounded-lg hover:bg-white/20 grid place-items-center transition-colors text-white"
                title="Close"
              >
                <X className="h-4 w-4" />
              </button>
            </div>
          </div>

          {/* Active destination alert inside widget */}
          {destination && (
            <div className="bg-primary/10 border-b border-primary/20 px-3 py-1.5 text-[11px] text-primary flex items-center justify-between">
              <span>📍 Planning: <strong>{destination}</strong> ({days} days)</span>
            </div>
          )}

          {/* Messages */}
          <div className="flex-1 p-3.5 overflow-y-auto flex flex-col gap-3 text-xs leading-relaxed bg-background/50">
            {messages.map((m, idx) => {
              const isUser = m.role === "user";
              return (
                <div
                  key={idx}
                  className={`flex gap-2 max-w-[88%] ${isUser ? "ml-auto flex-row-reverse" : "mr-auto"}`}
                >
                  <div
                    className={`h-6 w-6 rounded-full grid place-items-center shrink-0 ${
                      isUser
                        ? "bg-primary text-primary-foreground font-semibold text-[10px]"
                        : "bg-gradient-sunset text-white"
                    }`}
                  >
                    {isUser ? <User className="h-3 w-3" /> : <Bot className="h-3 w-3" />}
                  </div>
                  <div
                    className={`rounded-xl px-3 py-2 ${
                      isUser
                        ? "bg-primary text-primary-foreground rounded-tr-none text-xs"
                        : "bg-muted/80 text-foreground border border-border/80 rounded-tl-none shadow-xs text-xs"
                    }`}
                  >
                    {isUser ? (
                      <p className="whitespace-pre-wrap">{m.content}</p>
                    ) : (
                      <FormattedMessage content={m.content} />
                    )}
                  </div>
                </div>
              );
            })}
            {loading && (
              <div className="flex gap-2 max-w-[85%] mr-auto items-center text-muted-foreground text-[11px]">
                <Bot className="h-4 w-4 animate-spin text-primary" />
                <span>Checking your travel profile...</span>
              </div>
            )}
            <div ref={scrollRef} />
          </div>

          {/* Input */}
          <div className="p-2.5 border-t border-border/80 bg-card/90 flex items-center gap-1.5">
            <Input
              value={input}
              onChange={(e) => setInput(e.target.value)}
              onKeyDown={(e) => {
                if (e.key === "Enter" && !e.shiftKey) {
                  e.preventDefault();
                  handleSend();
                }
              }}
              placeholder="Ask anything..."
              disabled={loading}
              className="border-0 focus-visible:ring-0 text-xs h-8 px-2 bg-transparent"
            />
            <Button
              onClick={() => handleSend()}
              disabled={!input.trim() || loading}
              size="sm"
              className="h-8 w-8 p-0 rounded-lg bg-gradient-sunset text-white shrink-0 shadow-soft"
            >
              <Send className="h-3.5 w-3.5" />
            </Button>
          </div>
        </div>
      )}
    </div>
  );
};
