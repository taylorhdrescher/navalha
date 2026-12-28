import type { DayOfWeek, Shop } from "@/lib/types";

const money = new Intl.NumberFormat("pt-BR", { style: "currency", currency: "BRL" });

/** 4500 → "R$ 45,00" (a API manda centavos; só aqui vira reais). */
export function formatCents(cents: number) {
  return money.format(cents / 100);
}

export function formatDuration(minutes: number) {
  if (minutes < 60) return `${minutes} min`;
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return m ? `${h}h${String(m).padStart(2, "0")}` : `${h}h`;
}

// As datas da API vêm sem fuso ("2027-01-05T10:00:00") e já estão no
// horário da barbearia. Por isso montamos tudo "na mão", sem converter
// fuso, para não correr o risco de o dia mudar no navegador do cliente.

const WEEKDAYS = ["SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"] as const;
const WEEKDAY_SHORT = ["dom", "seg", "ter", "qua", "qui", "sex", "sáb"];
const WEEKDAY_LONG = ["domingo", "segunda", "terça", "quarta", "quinta", "sexta", "sábado"];
const MONTHS = ["jan", "fev", "mar", "abr", "mai", "jun", "jul", "ago", "set", "out", "nov", "dez"];

function parseDate(isoDate: string) {
  const [y, m, d] = isoDate.slice(0, 10).split("-").map(Number);
  return new Date(Date.UTC(y, m - 1, d));
}

export function toIsoDate(date: Date) {
  return date.toISOString().slice(0, 10);
}

export function addDays(isoDate: string, days: number) {
  const date = parseDate(isoDate);
  date.setUTCDate(date.getUTCDate() + days);
  return toIsoDate(date);
}

export function dayParts(isoDate: string) {
  const date = parseDate(isoDate);
  const w = date.getUTCDay();
  return {
    weekday: WEEKDAYS[w] as DayOfWeek,
    weekdayShort: WEEKDAY_SHORT[w],
    weekdayLong: WEEKDAY_LONG[w],
    day: date.getUTCDate(),
    month: MONTHS[date.getUTCMonth()],
  };
}

/** "terça, 5 de jan" */
export function formatDay(isoDate: string) {
  const p = dayParts(isoDate);
  return `${p.weekdayLong}, ${p.day} de ${p.month}`;
}

/** "2027-01-05T10:00:00" → "10:00" */
export function formatTime(isoDateTime: string) {
  return isoDateTime.slice(11, 16);
}

/** Próximos dias em que a barbearia abre, a partir de hoje. */
export function openDays(shop: Shop, count: number) {
  const days: string[] = [];
  for (let i = 0; i <= shop.bookingWindowDays && days.length < count; i++) {
    const iso = addDays(shop.today, i);
    if (shop.openDays.includes(dayParts(iso).weekday)) days.push(iso);
  }
  return days;
}

export function initials(name: string) {
  return name
    .split(" ")
    .filter(Boolean)
    .slice(0, 2)
    .map((part) => part[0]!.toUpperCase())
    .join("");
}

/** Máscara de telefone enquanto digita: "11987654321" → "(11) 98765-4321". */
export function maskPhone(value: string) {
  const d = value.replace(/\D/g, "").slice(0, 11);
  if (d.length <= 2) return d.length ? `(${d}` : "";
  if (d.length <= 6) return `(${d.slice(0, 2)}) ${d.slice(2)}`;
  if (d.length <= 10) return `(${d.slice(0, 2)}) ${d.slice(2, 6)}-${d.slice(6)}`;
  return `(${d.slice(0, 2)}) ${d.slice(2, 7)}-${d.slice(7)}`;
}
