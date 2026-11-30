import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { toast } from "sonner";
import { ArrowRight, CalendarDays, IndianRupee, MapPin, Users } from "lucide-react";
import { PageContainer } from "@/components/PageContainer";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { useTrip } from "@/context/TripContext";

const Plan = () => {
  const navigate = useNavigate();
  const { setInput, reset } = useTrip();
  const [form, setForm] = useState({
    source: "",
    destination: "",
    date: new Date().toISOString().split("T")[0],
    days: 3,
    budget: 25000,
    travelers: 2,
  });

  const submit = (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.source || !form.destination) return toast.error("Source and destination required");
    if (form.days < 1) return toast.error("Days must be at least 1");
    reset();
    setInput(form);
    navigate("/travel");
  };

  return (
    <PageContainer
      step="plan"
      eyebrow="Compose your journey"
      title="Tell us where your heart goes."
      subtitle="A few details — we'll handle every flight, stay and detour."
    >
      <form
        onSubmit={submit}
        className="rounded-[2rem] bg-card shadow-soft p-6 md:p-10 max-w-3xl animate-slide-in-up"
      >
        <div className="grid md:grid-cols-2 gap-x-6 gap-y-5">
          <Field icon={<MapPin className="h-3.5 w-3.5" />} label="From">
            <Input
              value={form.source}
              onChange={(e) => setForm({ ...form, source: e.target.value })}
              placeholder="Mumbai"
              className="h-12 rounded-2xl"
            />
          </Field>
          <Field icon={<MapPin className="h-3.5 w-3.5" />} label="To">
            <Input
              value={form.destination}
              onChange={(e) => setForm({ ...form, destination: e.target.value })}
              placeholder="Goa"
              className="h-12 rounded-2xl"
            />
          </Field>
          <Field icon={<CalendarDays className="h-3.5 w-3.5" />} label="Departure Date">
            <Input type="date" value={form.date} onChange={(e) => setForm({ ...form, date: e.target.value })} className="h-12 rounded-2xl" />
          </Field>
          <Field icon={<CalendarDays className="h-3.5 w-3.5" />} label="Days">
            <Input type="number" min={1} value={form.days} onChange={(e) => setForm({ ...form, days: Number(e.target.value) })} className="h-12 rounded-2xl" />
          </Field>
          <Field icon={<IndianRupee className="h-3.5 w-3.5" />} label="Budget (INR)">
            <Input type="number" min={0} step={500} value={form.budget} onChange={(e) => setForm({ ...form, budget: Number(e.target.value) })} className="h-12 rounded-2xl" />
          </Field>
          <Field icon={<Users className="h-3.5 w-3.5" />} label="Travelers">
            <Input type="number" min={1} value={form.travelers} onChange={(e) => setForm({ ...form, travelers: Number(e.target.value) })} className="h-12 rounded-2xl" />
          </Field>
        </div>

        <div className="mt-8 flex justify-end">
          <Button
            type="submit"
            size="lg"
            className="rounded-full bg-gradient-sunset text-primary-foreground shadow-glow hover:opacity-95 px-7"
          >
            Find travel options <ArrowRight className="h-4 w-4" />
          </Button>
        </div>
      </form>
    </PageContainer>
  );
};

const Field = ({ icon, label, children }: { icon: React.ReactNode; label: string; children: React.ReactNode }) => (
  <div>
    <Label className="inline-flex items-center gap-1.5 mb-1.5 text-[10px] uppercase tracking-[0.22em] text-muted-foreground">
      {icon} {label}
    </Label>
    {children}
  </div>
);

export default Plan;
