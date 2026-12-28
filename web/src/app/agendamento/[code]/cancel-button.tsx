"use client";

import { AnimatePresence, motion } from "motion/react";
import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import { ApiError, apiFetch } from "@/lib/client-api";

/** Cancelar pede confirmação em dois passos, para ninguém cancelar sem querer. */
export function CancelButton({ code }: { code: string }) {
  const router = useRouter();
  const [confirming, setConfirming] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [pending, startTransition] = useTransition();

  function cancel() {
    setError(null);
    startTransition(async () => {
      try {
        await apiFetch(`/api/appointments/${encodeURIComponent(code)}`, { method: "DELETE" });
        router.refresh();
      } catch (e) {
        setError(e instanceof ApiError ? e.message : "Não foi possível cancelar.");
      }
    });
  }

  return (
    <div>
      <AnimatePresence mode="wait" initial={false}>
        {confirming ? (
          <motion.div
            key="confirm"
            initial={{ opacity: 0, y: 6 }}
            animate={{ opacity: 1, y: 0 }}
            exit={{ opacity: 0, y: -6 }}
            className="flex flex-wrap items-center gap-3"
          >
            <span className="text-sm">Cancelar mesmo?</span>
            <button
              type="button"
              onClick={cancel}
              disabled={pending}
              className="rounded-full bg-pole px-5 py-2 text-sm font-medium text-cream transition hover:bg-pole/80 disabled:opacity-50"
            >
              {pending ? "Cancelando…" : "Sim, cancelar"}
            </button>
            <button
              type="button"
              onClick={() => setConfirming(false)}
              className="rounded-full border border-line px-5 py-2 text-sm transition hover:bg-white/5"
            >
              Manter horário
            </button>
          </motion.div>
        ) : (
          <motion.button
            key="ask"
            type="button"
            onClick={() => setConfirming(true)}
            initial={{ opacity: 0 }}
            animate={{ opacity: 1 }}
            exit={{ opacity: 0 }}
            className="text-sm text-muted underline-offset-4 transition hover:text-pole hover:underline"
          >
            Preciso cancelar este horário
          </motion.button>
        )}
      </AnimatePresence>
      {error && (
        <p role="alert" className="mt-3 text-sm text-pole">
          {error}
        </p>
      )}
    </div>
  );
}
