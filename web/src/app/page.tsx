import Link from "next/link";
import { Suspense } from "react";
import { Avatar } from "@/components/avatar";
import { CtaLink } from "@/components/cta";
import { Hero } from "@/components/hero";
import { Marquee } from "@/components/marquee";
import { OfflineNotice } from "@/components/offline-notice";
import { Reveal } from "@/components/reveal";
import { ApiUnavailableError, apiGet } from "@/lib/api";
import { formatCents, formatDuration } from "@/lib/format";
import type { Barber, Offering } from "@/lib/types";

export default function HomePage() {
  return (
    <>
      <Hero />
      <Marquee />

      <section id="servicos" className="mx-auto max-w-6xl scroll-mt-20 px-6 py-28">
        <SectionTitle eyebrow="Serviços" title="O cardápio da casa" />
        <Suspense fallback={<CardsSkeleton count={5} />}>
          <Offerings />
        </Suspense>
      </section>

      <section id="barbeiros" className="border-y border-line bg-surface">
        <div className="mx-auto max-w-6xl scroll-mt-20 px-6 py-28">
          <SectionTitle eyebrow="Barbeiros" title="Quem vai cuidar de você" />
          <Suspense fallback={<CardsSkeleton count={3} />}>
            <Barbers />
          </Suspense>
        </div>
      </section>

      <HowItWorks />
      <FinalCta />
    </>
  );
}

function SectionTitle({ eyebrow, title }: { eyebrow: string; title: string }) {
  return (
    <Reveal className="mb-14">
      <p className="text-sm tracking-[0.3em] text-brass uppercase">{eyebrow}</p>
      <h2 className="mt-3 font-display text-5xl sm:text-6xl">{title}</h2>
    </Reveal>
  );
}

// Os dados vêm da API a cada visita. Enquanto chegam, o Suspense mostra o
// esqueleto com brilho (shimmer); o resto da página já aparece na hora.

async function Offerings() {
  let offerings: Offering[];
  try {
    offerings = (await apiGet<Offering[]>("/api/offerings")) ?? [];
  } catch (error) {
    if (error instanceof ApiUnavailableError) return <OfflineNotice />;
    throw error;
  }
  return (
    <ul className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
      {offerings.map((offering, i) => (
        <li key={offering.id}>
          <Reveal delay={i * 0.06} className="h-full">
            <Link
              href={`/agendar?servico=${offering.id}`}
              className="group flex h-full flex-col rounded-3xl border border-line bg-surface p-7 transition duration-300 hover:-translate-y-1 hover:border-brass/50 hover:bg-surface-2"
            >
              <div className="flex items-start justify-between gap-4">
                <h3 className="font-display text-3xl">{offering.name}</h3>
                <span className="rounded-full border border-line px-3 py-1 text-xs text-muted">
                  {formatDuration(offering.durationMinutes)}
                </span>
              </div>
              <p className="mt-3 flex-1 text-muted">{offering.description}</p>
              <div className="mt-8 flex items-end justify-between">
                <span className="text-2xl font-medium text-brass">{formatCents(offering.priceCents)}</span>
                <span className="translate-x-[-6px] text-sm text-cream/0 transition duration-300 group-hover:translate-x-0 group-hover:text-cream">
                  Agendar →
                </span>
              </div>
            </Link>
          </Reveal>
        </li>
      ))}
    </ul>
  );
}

async function Barbers() {
  let barbers: Barber[];
  try {
    barbers = (await apiGet<Barber[]>("/api/barbers")) ?? [];
  } catch (error) {
    if (error instanceof ApiUnavailableError) return <OfflineNotice />;
    throw error;
  }
  return (
    <ul className="grid gap-6 md:grid-cols-3">
      {barbers.map((barber, i) => (
        <li key={barber.id}>
          <Reveal delay={i * 0.08} className="h-full">
            <div className="flex h-full flex-col gap-5 rounded-3xl border border-line bg-ink p-7">
              <Avatar name={barber.name} index={i} size="lg" />
              <div>
                <h3 className="font-display text-3xl">{barber.name}</h3>
                <p className="mt-2 text-muted">{barber.bio}</p>
              </div>
            </div>
          </Reveal>
        </li>
      ))}
    </ul>
  );
}

function CardsSkeleton({ count }: { count: number }) {
  return (
    <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3" aria-label="Carregando">
      {Array.from({ length: count }, (_, i) => (
        <div key={i} className="shimmer h-52 rounded-3xl" />
      ))}
    </div>
  );
}

const STEPS = [
  { n: "01", title: "Escolha o serviço", text: "Corte, barba, combo. Preço e duração na tela, sem surpresa." },
  { n: "02", title: "Pegue seu horário", text: "Só aparecem horários livres de verdade, atualizados na hora." },
  { n: "03", title: "Chegue e sente", text: "Você recebe um código do agendamento para consultar ou cancelar." },
];

function HowItWorks() {
  return (
    <section className="mx-auto max-w-6xl px-6 py-28">
      <SectionTitle eyebrow="Como funciona" title="Três toques e pronto" />
      <ol className="grid gap-10 md:grid-cols-3">
        {STEPS.map((step, i) => (
          <li key={step.n}>
            <Reveal delay={i * 0.1}>
              <span className="font-display text-7xl text-brass/30">{step.n}</span>
              <h3 className="mt-2 text-xl font-medium">{step.title}</h3>
              <p className="mt-2 text-muted">{step.text}</p>
            </Reveal>
          </li>
        ))}
      </ol>
    </section>
  );
}

function FinalCta() {
  return (
    <section className="px-6 pb-28">
      <Reveal>
        <div className="relative mx-auto max-w-6xl overflow-hidden rounded-[2.5rem] border border-brass/30 bg-gradient-to-br from-surface-2 to-ink px-8 py-20 text-center sm:px-16">
          <div aria-hidden className="absolute -top-40 left-1/2 size-[500px] -translate-x-1/2 rounded-full bg-brass/20 blur-3xl" />
          <p className="relative text-sm tracking-[0.3em] text-brass uppercase">Bora?</p>
          <h2 className="relative mx-auto mt-4 max-w-3xl font-display text-5xl sm:text-7xl">
            Sua próxima cadeira já está <span className="italic text-brass">te esperando.</span>
          </h2>
          <div className="relative mt-10">
            <CtaLink href="/agendar">Escolher meu horário →</CtaLink>
          </div>
        </div>
      </Reveal>
    </section>
  );
}
