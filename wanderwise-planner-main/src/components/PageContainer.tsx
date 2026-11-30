import { ReactNode } from "react";
import { StepHeader } from "./StepHeader";

interface Props {
  step?: string;
  eyebrow?: string;
  title: string;
  subtitle?: string;
  actions?: ReactNode;
  children: ReactNode;
}

export const PageContainer = ({ step, eyebrow, title, subtitle, actions, children }: Props) => (
  <main className="container pt-28 md:pt-32 pb-20">
    {step && <div className="mb-8"><StepHeader current={step} /></div>}
    <div className="mb-10 flex flex-col md:flex-row md:items-end md:justify-between gap-6 animate-fade-in">
      <div className="max-w-2xl">
        {eyebrow && (
          <p className="text-xs font-medium uppercase tracking-[0.22em] text-primary mb-3">{eyebrow}</p>
        )}
        <h1 className="font-display text-4xl md:text-5xl leading-[1.05]">{title}</h1>
        {subtitle && <p className="mt-3 text-base md:text-lg text-muted-foreground leading-relaxed">{subtitle}</p>}
      </div>
      {actions && <div className="flex gap-2 shrink-0">{actions}</div>}
    </div>
    {children}
  </main>
);
