import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { toast } from "sonner";
import { Compass, Loader2 } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { AuthAPI } from "@/lib/api";
import { useAuth } from "@/context/AuthContext";
import heroImg from "@/assets/hero-santorini.jpg";

const Auth = () => {
  const navigate = useNavigate();
  const { setToken } = useAuth();
  const [mode, setMode] = useState<"login" | "register">("login");
  const [loading, setLoading] = useState(false);
  const [form, setForm] = useState({ name: "", email: "", password: "" });

  const update = (k: keyof typeof form) => (e: React.ChangeEvent<HTMLInputElement>) =>
    setForm((s) => ({ ...s, [k]: e.target.value }));

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!form.email || !form.password) return toast.error("Email and password required");
    setLoading(true);
    try {
      if (mode === "register") {
        const regRes = await AuthAPI.register({ name: form.name, email: form.email, password: form.password });
        toast.success(`Welcome to Wanderly, ${form.name || "traveler"}! Please sign in to begin.`);
        setMode("login");
      } else {
        const data = await AuthAPI.login({ email: form.email, password: form.password });
        if (!data?.token) throw new Error("No token in response");
        const resolvedName = data.name || form.name || "Traveler";
        setToken(data.token, { name: resolvedName, email: data.email || form.email });
        toast.success(`Welcome back, ${resolvedName}!`);
        navigate("/");
      }
    } catch (err: unknown) {
      const msg = (err as { response?: { data?: { message?: string } }; message?: string })?.response?.data?.message
        || (err as { message?: string })?.message
        || "Something went wrong";
      toast.error(msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen grid lg:grid-cols-2">
      {/* Visual side */}
      <div className="relative hidden lg:block overflow-hidden">
        <img src={heroImg} alt="Travel inspiration" className="absolute inset-0 h-full w-full object-cover animate-ken-burns" />
        <div className="absolute inset-0 bg-gradient-to-br from-foreground/60 via-foreground/20 to-foreground/70" />
        <div className="relative h-full flex flex-col justify-between p-12 text-background">
          <div className="flex items-center gap-2">
            <span className="h-9 w-9 rounded-full grid place-items-center bg-gradient-sunset shadow-glow">
              <Compass className="h-5 w-5 text-primary-foreground" />
            </span>
            <span className="font-display text-xl">Wanderly</span>
          </div>
          <div className="max-w-md animate-fade-in">
            <p className="text-xs uppercase tracking-[0.28em] opacity-90 mb-4">A journey, in three minutes</p>
            <h2 className="font-display text-4xl xl:text-5xl leading-[1.05]">
              Welcome to the <em className="font-light">art</em> of effortless travel.
            </h2>
            <p className="mt-5 text-background/85 leading-relaxed">
              Sign in to compose itineraries, save journeys, and pick up exactly where you left off.
            </p>
          </div>
        </div>
      </div>

      {/* Form side */}
      <div className="relative flex items-center justify-center px-6 py-12 bg-background">
        <div className="absolute inset-0 -z-10 bg-gradient-dawn" />
        <div className="w-full max-w-md">
          <div className="lg:hidden mb-8 flex items-center gap-2">
            <span className="h-9 w-9 rounded-full grid place-items-center bg-gradient-sunset shadow-glow">
              <Compass className="h-5 w-5 text-primary-foreground" />
            </span>
            <span className="font-display text-xl">Wanderly</span>
          </div>

          <h1 className="font-display text-4xl leading-tight">
            {mode === "login" ? "Welcome back." : "Begin your story."}
          </h1>
          <p className="mt-2 text-muted-foreground">
            {mode === "login" ? "Sign in to continue your journey." : "Create an account to start planning."}
          </p>

          <div className="mt-8">
            <Tabs value={mode} onValueChange={(v) => setMode(v as "login" | "register")}>
              <TabsList className="grid grid-cols-2 w-full rounded-full bg-sand p-1">
                <TabsTrigger value="login" className="rounded-full">Sign in</TabsTrigger>
                <TabsTrigger value="register" className="rounded-full">Register</TabsTrigger>
              </TabsList>

              <form onSubmit={submit} className="mt-6 space-y-4">
                <TabsContent value="register" className="mt-0 space-y-4">
                  <div>
                    <Label htmlFor="name" className="text-xs uppercase tracking-[0.18em] text-muted-foreground">Name</Label>
                    <Input id="name" value={form.name} onChange={update("name")} placeholder="Jane Doe" className="mt-1.5 rounded-2xl h-12" />
                  </div>
                </TabsContent>

                <div>
                  <Label htmlFor="email" className="text-xs uppercase tracking-[0.18em] text-muted-foreground">Email</Label>
                  <Input id="email" type="email" value={form.email} onChange={update("email")} placeholder="you@example.com" required className="mt-1.5 rounded-2xl h-12" />
                </div>
                <div>
                  <Label htmlFor="password" className="text-xs uppercase tracking-[0.18em] text-muted-foreground">Password</Label>
                  <Input id="password" type="password" value={form.password} onChange={update("password")} placeholder="••••••••" required className="mt-1.5 rounded-2xl h-12" />
                </div>

                <Button
                  type="submit"
                  className="w-full rounded-full bg-gradient-sunset text-primary-foreground shadow-glow hover:opacity-95 h-12 text-base"
                  disabled={loading}
                >
                  {loading && <Loader2 className="h-4 w-4 animate-spin" />}
                  {mode === "login" ? "Sign in" : "Create account"}
                </Button>
              </form>
            </Tabs>
          </div>
        </div>
      </div>
    </div>
  );
};

export default Auth;
