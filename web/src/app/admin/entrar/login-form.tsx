"use client";

import { motion, useAnimationControls } from "motion/react";
import { useRouter } from "next/navigation";
import { useState } from "react";
import { Shine, ctaClass } from "@/components/cta";
import { ApiError, apiFetch } from "@/lib/client-api";

export function LoginForm() {
  const router = useRouter();
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  // Treme o formulário no erro sem recriá-lo (assim o e-mail digitado fica).
  const shake = useAnimationControls();

  async function submit(event: React.FormEvent<HTMLFormElement>) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    setSubmitting(true);
    setError(null);
    try {
      // O Spring Security espera os campos no formato de formulário.
      await apiFetch("/api/auth/login", {
        method: "POST",
        headers: { "Content-Type": "application/x-www-form-urlencoded" },
        body: new URLSearchParams({
          email: String(form.get("email") ?? ""),
          password: String(form.get("password") ?? ""),
        }),
      });
      router.replace("/admin");
      router.refresh();
    } catch (e) {
      setError(e instanceof ApiError ? e.message : "Não foi possível entrar.");
      void shake.start({ x: [0, -10, 10, -6, 6, 0], transition: { duration: 0.4 } });
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <motion.form
      onSubmit={submit}
      animate={shake}
      className="mt-10 space-y-5"
    >
      <label className="block">
        <span className="mb-1.5 block text-sm text-muted">E-mail</span>
        <input
          name="email"
          type="email"
          autoComplete="username"
          required
          className="h-12 w-full rounded-xl border border-line bg-surface px-4 outline-none transition focus:border-brass"
        />
      </label>
      <label className="block">
        <span className="mb-1.5 block text-sm text-muted">Senha</span>
        <input
          name="password"
          type="password"
          autoComplete="current-password"
          required
          className="h-12 w-full rounded-xl border border-line bg-surface px-4 outline-none transition focus:border-brass"
        />
      </label>
      {error && (
        <p role="alert" className="text-sm text-pole">
          {error}
        </p>
      )}
      <button type="submit" disabled={submitting} className={`${ctaClass()} w-full`}>
        <Shine />
        <span className="relative">{submitting ? "Entrando…" : "Entrar"}</span>
      </button>
    </motion.form>
  );
}
