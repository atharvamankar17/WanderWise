import React from "react";

interface Props {
  content: string;
  className?: string;
}

/**
 * Parses markdown-like text (headers, bold, bullets, paragraphs)
 * into rich, beautifully styled JSX elements with zero raw syntax artifacts.
 */
export const FormattedMessage: React.FC<Props> = ({ content, className = "" }) => {
  if (!content) return null;

  // Helper to parse inline bold (**text**) and italic (*text*)
  const renderInline = (text: string): React.ReactNode => {
    // Split by **bold** first
    const parts = text.split(/(\*\*[^*]+?\*\*)/g);
    return parts.map((part, i) => {
      if (part.startsWith("**") && part.endsWith("**")) {
        const inner = part.slice(2, -2);
        return (
          <strong key={i} className="font-semibold text-foreground">
            {inner}
          </strong>
        );
      }
      // Check for *italic* within normal parts
      const italicParts = part.split(/(\*[^*]+?\*)/g);
      if (italicParts.length > 1) {
        return italicParts.map((sub, j) => {
          if (sub.startsWith("*") && sub.endsWith("*")) {
            return (
              <em key={`${i}-${j}`} className="italic opacity-90">
                {sub.slice(1, -1)}
              </em>
            );
          }
          return sub;
        });
      }
      return part;
    });
  };

  // Split into lines
  const lines = content.split("\n");
  const renderedElements: React.ReactNode[] = [];
  let bulletGroup: React.ReactNode[] = [];

  const flushBullets = (keyPrefix: number) => {
    if (bulletGroup.length > 0) {
      renderedElements.push(
        <div key={`bg-${keyPrefix}`} className="my-1.5 space-y-1">
          {bulletGroup}
        </div>
      );
      bulletGroup = [];
    }
  };

  lines.forEach((rawLine, idx) => {
    const line = rawLine.trim();

    if (!line) {
      flushBullets(idx);
      // Small vertical space for empty line
      renderedElements.push(<div key={`sp-${idx}`} className="h-2" />);
      return;
    }

    // Check for headings: ### Title, ## Title, # Title
    const headerMatch = line.match(/^(#{1,4})\s+(.+)$/);
    if (headerMatch) {
      flushBullets(idx);
      const title = headerMatch[2];
      renderedElements.push(
        <div
          key={`h-${idx}`}
          className="font-bold text-sm sm:text-base text-foreground mt-3 mb-1.5 flex items-center gap-1.5 tracking-tight border-b border-border/40 pb-1"
        >
          {renderInline(title)}
        </div>
      );
      return;
    }

    // Check for bullet items: "* ", "- ", "• ", "+ "
    const bulletMatch = line.match(/^([*\-•+])\s+(.+)$/);
    if (bulletMatch) {
      const bulletText = bulletMatch[2];
      bulletGroup.push(
        <div key={`b-${idx}`} className="flex items-start gap-2 text-xs sm:text-sm leading-relaxed pl-1">
          <span className="text-primary font-bold select-none shrink-0 text-sm leading-tight">•</span>
          <div className="flex-1 text-foreground/90">{renderInline(bulletText)}</div>
        </div>
      );
      return;
    }

    // Check for numbered lists: "1. ", "2. "
    const numMatch = line.match(/^(\d+)\.\s+(.+)$/);
    if (numMatch) {
      flushBullets(idx);
      renderedElements.push(
        <div key={`num-${idx}`} className="flex items-start gap-2 text-xs sm:text-sm leading-relaxed pl-1 my-1">
          <span className="text-primary font-bold shrink-0 text-xs mt-0.5">{numMatch[1]}.</span>
          <div className="flex-1 text-foreground/90">{renderInline(numMatch[2])}</div>
        </div>
      );
      return;
    }

    // Regular paragraph line
    flushBullets(idx);
    renderedElements.push(
      <p key={`p-${idx}`} className="text-xs sm:text-sm leading-relaxed text-foreground/90 my-0.5">
        {renderInline(line)}
      </p>
    );
  });

  flushBullets(lines.length);

  return <div className={`space-y-0.5 ${className}`}>{renderedElements}</div>;
};
