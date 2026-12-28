const ITEMS = ["Corte clássico", "Degradê", "Barba na toalha quente", "Corte + barba", "Sobrancelha", "Navalha"];

/** Faixa que corre na horizontal. A lista vai duplicada para o loop não ter emenda. */
export function Marquee() {
  const row = [...ITEMS, ...ITEMS];
  return (
    <div aria-hidden className="relative overflow-hidden border-y border-line bg-surface py-5">
      <div className="marquee flex w-max gap-10 whitespace-nowrap font-display text-3xl text-cream/70 italic">
        {row.map((item, i) => (
          <span key={i} className="flex items-center gap-10">
            {item}
            <span className="text-brass not-italic">✦</span>
          </span>
        ))}
      </div>
      <div className="pointer-events-none absolute inset-y-0 left-0 w-24 bg-gradient-to-r from-surface to-transparent" />
      <div className="pointer-events-none absolute inset-y-0 right-0 w-24 bg-gradient-to-l from-surface to-transparent" />
    </div>
  );
}
