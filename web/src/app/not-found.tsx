import { CtaLink } from "@/components/cta";

export default function NotFound() {
  return (
    <div className="mx-auto flex max-w-xl flex-col items-center px-6 py-28 text-center">
      <p className="font-display text-8xl text-brass/40">404</p>
      <h1 className="mt-4 font-display text-4xl">Esse corte não está no cardápio</h1>
      <p className="mt-3 text-muted">A página ou o agendamento que você procurou não existe.</p>
      <div className="mt-8">
        <CtaLink href="/">Voltar para o início</CtaLink>
      </div>
    </div>
  );
}
