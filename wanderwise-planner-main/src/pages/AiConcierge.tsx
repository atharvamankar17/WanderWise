import { useState, useEffect, useRef } from "react";
import { Sparkles, Send, Bot, User, Compass, Trash2, MapPin, Calendar, Wallet } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { ChatAPI, type ChatMessage } from "@/lib/api";
import { useTrip } from "@/context/TripContext";
import { useAuth } from "@/context/AuthContext";
import { FormattedMessage } from "@/components/FormattedMessage";

export default function AiConcierge() {
  const { destination, days, budget, attractions, hotel, transport } = useTrip();
  const { user } = useAuth();

  const [messages, setMessages] = useState<ChatMessage[]>(() => {
    const saved = sessionStorage.getItem("ww_chat_history");
    if (saved) {
      try {
        return JSON.parse(saved);
      } catch {
        // ignore
      }
    }
    return [
      {
        role: "assistant",
        content: `👋 Hello${user?.name ? ` ${user.name}` : ""}! I am your **WanderWise AI Concierge**.\n\nI have access to your saved trips and travel preferences. I can help you brainstorm your next vacation, recall details from past bookings, optimize budgets, or suggest hidden gems.\n\nHow can I help you explore today?`,
      },
    ];
  });

  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [meta, setMeta] = useState<{
    userName?: string;
    savedTripsCount?: number;
    pastDestinations?: string[];
  }>({});

  const scrollRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    sessionStorage.setItem("ww_chat_history", JSON.stringify(messages));
    scrollRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, loading]);

  const handleSend = async (textToSend?: string) => {
    const content = (textToSend || input).trim();
    if (!content || loading) return;

    const nextMessages: ChatMessage[] = [...messages, { role: "user", content }];
    setMessages(nextMessages);
    if (!textToSend) setInput("");
    setLoading(true);

    // Build context if user has an active draft
    const currentTripContext: Record<string, unknown> = {};
    if (destination) currentTripContext.destination = destination;
    if (days) currentTripContext.days = days;
    if (budget) currentTripContext.budget = budget;
    if (hotel?.name) currentTripContext.selectedHotel = hotel.name;
    if (attractions?.length) {
      currentTripContext.selectedAttractions = attractions.map((a) => a.name).slice(0, 5);
    }
    if (transport?.flight?.airline) currentTripContext.selectedFlight = transport.flight.airline;
    if (transport?.train?.trainName) currentTripContext.selectedTrain = transport.train.trainName;

    try {
      const res = await ChatAPI.sendMessage({
        messages: nextMessages.filter((m) => m.role !== "system"),
        currentTripContext: Object.keys(currentTripContext).length > 0 ? currentTripContext : undefined,
      });

      setMessages((prev) => [...prev, { role: "assistant", content: res.reply }]);
      setMeta({
        userName: res.userName,
        savedTripsCount: res.savedTripsCount,
        pastDestinations: res.pastDestinations,
      });
    } catch {
      setMessages((prev) => [
        ...prev,
        {
          role: "assistant",
          content:
            "⚠️ I couldn't connect with the AI engine right now. Please ensure your backend is running and Groq API key is valid.",
        },
      ]);
    } finally {
      setLoading(false);
    }
  };

  const handleClear = () => {
    const initial: ChatMessage[] = [
      {
        role: "assistant",
        content: `Conversation reset! What would you like to plan or discuss today?`,
      },
    ];
    setMessages(initial);
    sessionStorage.removeItem("ww_chat_history");
  };

  const promptSuggestions = [
    "Recommend a new destination based on my past trips",
    "What hotel did I stay in during my previous journey?",
    "How can I plan a 4-day trip within ₹25,000 budget?",
    "Suggest top cultural and culinary spots for my next adventure",
  ];

  return (
    <div className="min-h-screen pt-24 pb-12 px-4 sm:px-6 bg-gradient-to-b from-background via-muted/20 to-background flex flex-col items-center">
      <div className="w-full max-w-4xl flex flex-col h-[calc(100vh-8.5rem)]">
        {/* Header card */}
        <div className="bg-card border border-border/80 rounded-2xl p-4 sm:p-6 shadow-soft mb-3 flex flex-wrap items-center justify-between gap-3">
          <div className="flex items-center gap-3">
            <div className="h-11 w-11 rounded-xl bg-gradient-sunset grid place-items-center shadow-glow text-white">
              <Sparkles className="h-6 w-6 animate-pulse" />
            </div>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-xl font-bold tracking-tight text-foreground font-display">
                  Personal AI Travel Concierge
                </h1>
                <span className="text-[10px] font-semibold uppercase tracking-wider px-2 py-0.5 rounded-full bg-primary/10 text-primary border border-primary/20">
                  Knowledge-Grounded
                </span>
              </div>
              <p className="text-xs text-muted-foreground">
                Grounded in your saved trips & travel history • Powered by Groq AI
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2">
            {meta.savedTripsCount !== undefined && meta.savedTripsCount > 0 && (
              <span className="hidden sm:inline-flex items-center gap-1.5 text-xs text-muted-foreground bg-muted/50 px-2.5 py-1 rounded-full border border-border">
                <Compass className="h-3.5 w-3.5 text-primary" />
                {meta.savedTripsCount} Saved {meta.savedTripsCount === 1 ? "Trip" : "Trips"} Indexed
              </span>
            )}
            <Button
              variant="outline"
              size="sm"
              onClick={handleClear}
              className="text-xs h-8 gap-1.5 hover:text-destructive hover:border-destructive/30"
              title="Clear conversation"
            >
              <Trash2 className="h-3.5 w-3.5" />
              Reset
            </Button>
          </div>
        </div>

        {/* Active Draft Context Banner (if user is planning a trip right now) */}
        {destination && (
          <div className="bg-primary/5 border border-primary/20 rounded-xl px-4 py-2.5 mb-3 flex items-center justify-between gap-3 text-xs">
            <div className="flex items-center gap-2 flex-wrap">
              <span className="font-semibold text-primary flex items-center gap-1">
                <MapPin className="h-3.5 w-3.5" />
                Active Draft: {destination}
              </span>
              {days && (
                <span className="text-muted-foreground flex items-center gap-1">
                  <Calendar className="h-3 w-3" />
                  {days} Days
                </span>
              )}
              {budget && (
                <span className="text-muted-foreground flex items-center gap-1">
                  <Wallet className="h-3 w-3" />
                  ₹{budget.toLocaleString()}
                </span>
              )}
            </div>
            <span className="text-[11px] text-muted-foreground hidden md:inline">
              Your AI knows you are currently planning this journey
            </span>
          </div>
        )}

        {/* Chat message stream container */}
        <div className="flex-1 bg-card/60 backdrop-blur-sm border border-border/70 rounded-2xl p-4 sm:p-6 overflow-y-auto shadow-inner flex flex-col gap-4">
          {messages.map((m, idx) => {
            const isUser = m.role === "user";
            return (
              <div
                key={idx}
                className={`flex gap-3 max-w-[85%] ${
                  isUser ? "ml-auto flex-row-reverse" : "mr-auto"
                }`}
              >
                <div
                  className={`h-8 w-8 rounded-full grid place-items-center shrink-0 ${
                    isUser
                      ? "bg-primary text-primary-foreground font-semibold text-xs"
                      : "bg-gradient-sunset text-white shadow-soft"
                  }`}
                >
                  {isUser ? <User className="h-4 w-4" /> : <Bot className="h-4 w-4" />}
                </div>

                <div
                  className={`rounded-2xl px-4 py-3 text-sm leading-relaxed ${
                    isUser
                      ? "bg-primary text-primary-foreground rounded-tr-none shadow-sm whitespace-pre-wrap"
                      : "bg-muted/70 text-foreground border border-border/80 rounded-tl-none shadow-soft"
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
            <div className="flex gap-3 max-w-[80%] mr-auto items-center">
              <div className="h-8 w-8 rounded-full bg-gradient-sunset text-white grid place-items-center shrink-0">
                <Bot className="h-4 w-4 animate-spin" />
              </div>
              <div className="bg-muted/70 rounded-2xl px-4 py-2.5 text-xs text-muted-foreground border border-border/80 flex items-center gap-2">
                <span className="inline-block h-2 w-2 rounded-full bg-primary animate-ping" />
                Thinking & analyzing your travel history...
              </div>
            </div>
          )}
          <div ref={scrollRef} />
        </div>

        {/* Suggestion Chips */}
        <div className="py-2 flex items-center gap-2 overflow-x-auto no-scrollbar">
          {promptSuggestions.map((text, idx) => (
            <button
              key={idx}
              onClick={() => handleSend(text)}
              disabled={loading}
              className="text-xs bg-muted/40 hover:bg-muted text-foreground border border-border/60 hover:border-primary/40 px-3 py-1.5 rounded-full transition-all whitespace-nowrap shrink-0 cursor-pointer disabled:opacity-50"
            >
              💡 {text}
            </button>
          ))}
        </div>

        {/* Input box */}
        <div className="bg-card border border-border/80 rounded-2xl p-2 shadow-soft flex items-center gap-2">
          <Input
            value={input}
            onChange={(e) => setInput(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === "Enter" && !e.shiftKey) {
                e.preventDefault();
                handleSend();
              }
            }}
            placeholder="Ask anything about your past trips, get ideas for your next destination, or plan..."
            disabled={loading}
            className="border-0 focus-visible:ring-0 focus-visible:ring-offset-0 bg-transparent text-sm h-10 px-3"
          />
          <Button
            onClick={() => handleSend()}
            disabled={!input.trim() || loading}
            size="sm"
            className="h-10 px-4 rounded-xl bg-gradient-sunset text-white shadow-glow hover:opacity-90 transition-opacity gap-1.5"
          >
            <Send className="h-4 w-4" />
            <span className="hidden sm:inline">Send</span>
          </Button>
        </div>
      </div>
    </div>
  );
}
