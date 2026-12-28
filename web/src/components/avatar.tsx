import { initials } from "@/lib/format";

const GRADIENTS = [
  "from-brass to-pole",
  "from-[#2f4fa8] to-brass",
  "from-pole to-[#2f4fa8]",
];

/** Avatar com as iniciais (não usamos fotos de pessoas reais). */
export function Avatar({ name, index, size = "md" }: { name: string; index: number; size?: "md" | "lg" }) {
  const dims = size === "lg" ? "size-20 text-2xl" : "size-12 text-base";
  return (
    <span
      aria-hidden
      className={`inline-flex shrink-0 items-center justify-center rounded-full bg-gradient-to-br font-display text-ink ${dims} ${GRADIENTS[index % GRADIENTS.length]}`}
    >
      {initials(name)}
    </span>
  );
}
