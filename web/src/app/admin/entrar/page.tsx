import type { Metadata } from "next";
import { LoginForm } from "./login-form";

export const metadata: Metadata = { title: "Entrar no painel", robots: { index: false } };

export default function AdminLoginPage() {
  return (
    <div className="mx-auto flex max-w-md flex-col px-6 py-24">
      <span aria-hidden className="barber-pole mb-8 h-12 w-3 rounded-full" />
      <p className="text-sm tracking-[0.3em] text-brass uppercase">Painel do dono</p>
      <h1 className="mt-3 font-display text-5xl">Bem-vindo de volta</h1>
      <p className="mt-3 text-muted">Entre para ver a agenda do dia.</p>
      <LoginForm />
    </div>
  );
}
