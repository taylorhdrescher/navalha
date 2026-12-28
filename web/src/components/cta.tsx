import Link from "next/link";

/**
 * O botão principal do site (o "CTA", chamada para ação).
 * Inspiração cta.gallery: um botão só, forte, com um brilho que passa
 * por cima quando o mouse chega.
 */
const sizes = {
  sm: "h-9 px-4 text-sm",
  lg: "h-14 px-8 text-base",
};

export const ctaClass = (size: keyof typeof sizes = "lg") =>
  `group relative inline-flex shrink-0 items-center justify-center gap-2 overflow-hidden whitespace-nowrap rounded-full bg-brass font-medium text-ink shadow-[0_0_40px_-8px] shadow-brass/60 transition duration-300 hover:-translate-y-0.5 hover:bg-brass-soft hover:shadow-brass/80 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brass active:translate-y-0 disabled:pointer-events-none disabled:opacity-50 ${sizes[size]}`;

export function Shine() {
  return (
    <span
      aria-hidden
      className="pointer-events-none absolute inset-y-0 -left-1/2 w-1/3 -skew-x-12 bg-white/40 blur-sm transition-transform duration-700 group-hover:translate-x-[400%]"
    />
  );
}

export function CtaLink({
  href,
  children,
  size = "lg",
}: {
  href: string;
  children: React.ReactNode;
  size?: keyof typeof sizes;
}) {
  return (
    <Link href={href} className={ctaClass(size)}>
      <Shine />
      <span className="relative">{children}</span>
    </Link>
  );
}

export const ghostClass =
  "inline-flex h-14 shrink-0 items-center justify-center gap-2 whitespace-nowrap rounded-full border border-line px-8 text-base text-cream transition hover:border-cream/40 hover:bg-white/5";
