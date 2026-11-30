import { ReactNode } from "react";

export const EmptyState = ({
  icon, title, description, action,
}: { icon?: ReactNode; title: string; description?: string; action?: ReactNode }) => (
  <div className="rounded-3xl border border-dashed border-border bg-sand/30 p-14 text-center">
    {icon && <div className="mx-auto mb-4 h-12 w-12 rounded-2xl grid place-items-center bg-card shadow-soft text-muted-foreground">{icon}</div>}
    <h3 className="font-display text-2xl">{title}</h3>
    {description && <p className="mt-2 text-sm text-muted-foreground max-w-sm mx-auto">{description}</p>}
    {action && <div className="mt-5">{action}</div>}
  </div>
);
