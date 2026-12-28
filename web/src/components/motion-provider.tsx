"use client";

import { MotionConfig } from "motion/react";

/**
 * Configuração global das animações. reducedMotion="user" respeita quem
 * ativou "reduzir movimento" no sistema (acessibilidade): as animações
 * viram transições simples, sem deslocamento.
 */
export function MotionProvider({ children }: { children: React.ReactNode }) {
  return <MotionConfig reducedMotion="user">{children}</MotionConfig>;
}
