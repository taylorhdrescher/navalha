"use client";

import { motion, useMotionTemplate, useMotionValue, useSpring } from "motion/react";
import Link from "next/link";
import { CtaLink, ghostClass } from "@/components/cta";

const WORDS = ["Corte", "na", "régua,"];
const WORDS_2 = ["horário", "na", "palma", "da", "mão."];

/**
 * Topo da página inicial.
 * - Palavra gigante e apagada no fundo (inspiração 60fps.design).
 * - Holofote dourado que segue o mouse com efeito mola.
 * - Título entrando palavra por palavra (stagger).
 */
export function Hero() {
  const x = useMotionValue(50);
  const y = useMotionValue(40);
  const sx = useSpring(x, { stiffness: 80, damping: 20 });
  const sy = useSpring(y, { stiffness: 80, damping: 20 });
  const spotlight = useMotionTemplate`radial-gradient(600px circle at ${sx}% ${sy}%, rgb(212 162 76 / 0.16), transparent 60%)`;

  function onPointerMove(event: React.PointerEvent<HTMLElement>) {
    const rect = event.currentTarget.getBoundingClientRect();
    x.set(((event.clientX - rect.left) / rect.width) * 100);
    y.set(((event.clientY - rect.top) / rect.height) * 100);
  }

  return (
    <section
      onPointerMove={onPointerMove}
      className="relative isolate flex min-h-[calc(100svh-4rem)] flex-col justify-center overflow-hidden px-6 py-24"
    >
      <motion.div aria-hidden className="absolute inset-0 -z-10" style={{ background: spotlight }} />

      <motion.p
        aria-hidden
        initial={{ opacity: 0, scale: 1.08 }}
        animate={{ opacity: 1, scale: 1 }}
        transition={{ duration: 1.6, ease: [0.22, 1, 0.36, 1] }}
        className="pointer-events-none absolute inset-x-0 top-1/2 -z-10 -translate-y-1/2 select-none text-center font-display text-[24vw] leading-none text-cream/[0.035]"
      >
        NAVALHA
      </motion.p>

      <div className="mx-auto grid w-full max-w-6xl items-center gap-16 lg:grid-cols-[1fr_auto]">
        <div>
          <motion.p
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.6 }}
            className="mb-6 inline-flex items-center gap-2 rounded-full border border-line px-4 py-1.5 text-sm text-muted"
          >
            <span className="size-2 animate-pulse rounded-full bg-brass" />
            Agenda aberta · seg a sáb, 09h às 19h
          </motion.p>

          <h1 className="font-display text-6xl leading-[0.95] tracking-tight sm:text-7xl lg:text-8xl">
            <span className="block">
              {WORDS.map((word, i) => (
                <AnimatedWord key={i} word={word} index={i} />
              ))}
            </span>
            <span className="block italic text-brass">
              {WORDS_2.map((word, i) => (
                <AnimatedWord key={i} word={word} index={i + WORDS.length} />
              ))}
            </span>
          </h1>

          <motion.p
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.7, delay: 0.9 }}
            className="mt-8 max-w-xl text-lg text-muted"
          >
            Escolha o serviço, o barbeiro e o horário em menos de um minuto. Sem ligação, sem fila, sem
            &ldquo;vou ver e te falo&rdquo;.
          </motion.p>

          <motion.div
            initial={{ opacity: 0, y: 16 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ duration: 0.7, delay: 1.05 }}
            className="mt-10 flex flex-wrap gap-4"
          >
            <CtaLink href="/agendar">Agendar meu horário →</CtaLink>
            <Link href="/#servicos" className={ghostClass}>
              Ver serviços
            </Link>
          </motion.div>
        </div>

        <motion.div
          aria-hidden
          initial={{ opacity: 0, y: 40, rotate: -4 }}
          animate={{ opacity: 1, y: 0, rotate: 0 }}
          transition={{ type: "spring", stiffness: 60, damping: 14, delay: 0.5 }}
          className="relative mx-auto hidden h-[420px] w-24 lg:block"
        >
          <div className="absolute -inset-x-2 top-0 h-6 rounded-t-2xl bg-gradient-to-b from-brass-soft to-brass" />
          <div className="barber-pole absolute inset-x-0 top-6 bottom-6 rounded-sm shadow-[inset_0_0_24px_rgba(0,0,0,0.45)]" />
          <div className="absolute inset-x-0 top-6 bottom-6 rounded-sm bg-gradient-to-r from-black/40 via-white/25 to-black/50" />
          <div className="absolute -inset-x-2 bottom-0 h-6 rounded-b-2xl bg-gradient-to-t from-brass-soft to-brass" />
          <div className="absolute -inset-10 -z-10 rounded-full bg-brass/20 blur-3xl" />
        </motion.div>
      </div>
    </section>
  );
}

function AnimatedWord({ word, index }: { word: string; index: number }) {
  return (
    <span className="inline-block overflow-hidden pb-2 align-bottom">
      <motion.span
        className="mr-[0.22em] inline-block"
        initial={{ y: "110%", rotate: 4 }}
        animate={{ y: "0%", rotate: 0 }}
        transition={{ duration: 0.9, delay: 0.15 + index * 0.07, ease: [0.22, 1, 0.36, 1] }}
      >
        {word}
      </motion.span>
    </span>
  );
}
