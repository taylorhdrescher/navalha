import Link from "next/link";
import { CtaLink } from "@/components/cta";

export function SiteHeader() {
  return (
    <header className="sticky top-0 z-50 border-b border-line bg-ink/70 backdrop-blur-md">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-6">
        <Link href="/" className="group flex items-center gap-3" aria-label="Navalha, página inicial">
          <span aria-hidden className="barber-pole h-7 w-2.5 rounded-full ring-1 ring-line" />
          <span className="font-display text-2xl tracking-wide">Navalha</span>
        </Link>
        <nav className="flex items-center gap-6 text-sm text-muted">
          <Link href="/#servicos" className="hidden transition hover:text-cream sm:block">
            Serviços
          </Link>
          <Link href="/#barbeiros" className="hidden transition hover:text-cream sm:block">
            Barbeiros
          </Link>
          <Link href="/admin" className="transition hover:text-cream">
            Painel
          </Link>
          <CtaLink href="/agendar" size="sm">
            Agendar
          </CtaLink>
        </nav>
      </div>
    </header>
  );
}
