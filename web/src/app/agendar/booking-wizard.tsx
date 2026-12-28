"use client";

import { AnimatePresence, motion } from "motion/react";
import Link from "next/link";
import { useEffect, useState } from "react";
import { Avatar } from "@/components/avatar";
import { Shine, ctaClass } from "@/components/cta";
import { ApiError, apiFetch, postJson } from "@/lib/client-api";
import { dayParts, formatCents, formatDay, formatDuration, formatTime, maskPhone, openDays } from "@/lib/format";
import type { Appointment, Barber, Offering, Shop } from "@/lib/types";

type Props = {
  offerings: Offering[];
  barbers: Barber[];
  shop: Shop;
  initialOfferingId: number | null;
};

const STEPS = ["Serviço", "Barbeiro", "Dia e hora", "Seus dados"];

export function BookingWizard({ offerings, barbers, shop, initialOfferingId }: Props) {
  const [step, setStep] = useState(initialOfferingId ? 1 : 0);
  const [direction, setDirection] = useState(1);
  const [offeringId, setOfferingId] = useState<number | null>(initialOfferingId);
  const [barberId, setBarberId] = useState<number | null>(null);
  const [date, setDate] = useState<string | null>(null);
  const [time, setTime] = useState<string | null>(null);
  const [booked, setBooked] = useState<Appointment | null>(null);
  const [notice, setNotice] = useState<string | null>(null);

  const offering = offerings.find((o) => o.id === offeringId) ?? null;
  const barber = barbers.find((b) => b.id === barberId) ?? null;
  const barberIndex = barbers.findIndex((b) => b.id === barberId);

  function goTo(next: number) {
    setDirection(next > step ? 1 : -1);
    setStep(next);
  }

  if (booked) return <Success appointment={booked} />;

  return (
    <div className="grid gap-8 lg:grid-cols-[1fr_320px]">
      <div className="min-w-0">
        <Progress step={step} onJump={(i) => i < step && goTo(i)} />

        <div className="relative mt-8 overflow-hidden">
          <AnimatePresence mode="wait" custom={direction} initial={false}>
            <motion.div
              key={step}
              custom={direction}
              variants={{
                enter: (d: number) => ({ x: d * 60, opacity: 0, filter: "blur(4px)" }),
                center: { x: 0, opacity: 1, filter: "blur(0px)" },
                exit: (d: number) => ({ x: d * -60, opacity: 0, filter: "blur(4px)" }),
              }}
              initial="enter"
              animate="center"
              exit="exit"
              transition={{ duration: 0.35, ease: [0.22, 1, 0.36, 1] }}
            >
              {step === 0 && (
                <OfferingStep
                  offerings={offerings}
                  selected={offeringId}
                  onSelect={(id) => {
                    setOfferingId(id);
                    setTime(null);
                    setTimeout(() => goTo(1), 220);
                  }}
                />
              )}
              {step === 1 && (
                <BarberStep
                  barbers={barbers}
                  selected={barberId}
                  onSelect={(id) => {
                    setBarberId(id);
                    setTime(null);
                    setTimeout(() => goTo(2), 220);
                  }}
                />
              )}
              {step === 2 && offering && barber && (
                <SlotStep
                  shop={shop}
                  offering={offering}
                  barber={barber}
                  date={date}
                  time={time}
                  onDate={(d) => {
                    setDate(d);
                    setTime(null);
                  }}
                  notice={notice}
                  onTime={(t) => {
                    setNotice(null);
                    setTime(t);
                    setTimeout(() => goTo(3), 220);
                  }}
                />
              )}
              {step === 3 && offering && barber && date && time && (
                <DetailsStep
                  offering={offering}
                  barber={barber}
                  date={date}
                  time={time}
                  onBooked={setBooked}
                  onSlotTaken={(message) => {
                    setTime(null);
                    setNotice(message);
                    goTo(2);
                  }}
                />
              )}
            </motion.div>
          </AnimatePresence>
        </div>

        {step > 0 && (
          <button
            type="button"
            onClick={() => goTo(step - 1)}
            className="mt-8 text-sm text-muted transition hover:text-cream"
          >
            ← Voltar
          </button>
        )}
      </div>

      <Summary offering={offering} barber={barber} barberIndex={barberIndex} date={date} time={time} />
    </div>
  );
}

function Progress({ step, onJump }: { step: number; onJump: (i: number) => void }) {
  return (
    <ol className="grid grid-cols-4 gap-2">
      {STEPS.map((label, i) => (
        <li key={label}>
          <button
            type="button"
            onClick={() => onJump(i)}
            disabled={i >= step}
            className="w-full text-left disabled:cursor-default"
            aria-current={i === step ? "step" : undefined}
          >
            <div className="relative h-1 overflow-hidden rounded-full bg-line">
              <motion.div
                className="absolute inset-y-0 left-0 rounded-full bg-brass"
                initial={false}
                animate={{ width: i < step ? "100%" : i === step ? "35%" : "0%" }}
                transition={{ type: "spring", stiffness: 120, damping: 20 }}
              />
            </div>
            <span className={`mt-2 block text-xs sm:text-sm ${i <= step ? "text-cream" : "text-muted"}`}>
              {label}
            </span>
          </button>
        </li>
      ))}
    </ol>
  );
}

/** Card selecionável com efeito mola (spring) e destaque que "desliza" entre opções. */
function ChoiceCard({
  selected,
  onClick,
  group,
  children,
}: {
  selected: boolean;
  onClick: () => void;
  group: string;
  children: React.ReactNode;
}) {
  return (
    <motion.button
      type="button"
      onClick={onClick}
      aria-pressed={selected}
      whileHover={{ y: -3 }}
      whileTap={{ scale: 0.97 }}
      transition={{ type: "spring", stiffness: 400, damping: 25 }}
      className="relative w-full rounded-3xl border border-line bg-surface p-6 text-left transition-colors hover:bg-surface-2"
    >
      {selected && (
        <motion.span
          layoutId={`highlight-${group}`}
          className="absolute inset-0 rounded-3xl border-2 border-brass bg-brass/5"
          transition={{ type: "spring", stiffness: 350, damping: 30 }}
        />
      )}
      <span className="relative block">{children}</span>
    </motion.button>
  );
}

function OfferingStep({
  offerings,
  selected,
  onSelect,
}: {
  offerings: Offering[];
  selected: number | null;
  onSelect: (id: number) => void;
}) {
  return (
    <section>
      <h2 className="font-display text-3xl">O que vamos fazer hoje?</h2>
      <div className="mt-6 grid gap-3 sm:grid-cols-2">
        {offerings.map((o, i) => (
          <motion.div
            key={o.id}
            initial={{ opacity: 0, y: 12 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: i * 0.05 }}
          >
            <ChoiceCard group="offering" selected={selected === o.id} onClick={() => onSelect(o.id)}>
              <span className="flex items-start justify-between gap-3">
                <span className="font-display text-2xl">{o.name}</span>
                <span className="text-lg text-brass">{formatCents(o.priceCents)}</span>
              </span>
              <span className="mt-1 block text-sm text-muted">{o.description}</span>
              <span className="mt-3 inline-block rounded-full border border-line px-3 py-0.5 text-xs text-muted">
                {formatDuration(o.durationMinutes)}
              </span>
            </ChoiceCard>
          </motion.div>
        ))}
      </div>
    </section>
  );
}

function BarberStep({
  barbers,
  selected,
  onSelect,
}: {
  barbers: Barber[];
  selected: number | null;
  onSelect: (id: number) => void;
}) {
  return (
    <section>
      <h2 className="font-display text-3xl">Com quem?</h2>
      <div className="mt-6 grid gap-3 md:grid-cols-3">
        {barbers.map((b, i) => (
          <motion.div
            key={b.id}
            initial={{ opacity: 0, y: 12 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: i * 0.06 }}
          >
            <ChoiceCard group="barber" selected={selected === b.id} onClick={() => onSelect(b.id)}>
              <Avatar name={b.name} index={i} />
              <span className="mt-4 block font-display text-2xl">{b.name}</span>
              <span className="mt-1 block text-sm text-muted">{b.bio}</span>
            </ChoiceCard>
          </motion.div>
        ))}
      </div>
    </section>
  );
}

function SlotStep({
  shop,
  offering,
  barber,
  date,
  time,
  onDate,
  onTime,
  notice,
}: {
  notice: string | null;
  shop: Shop;
  offering: Offering;
  barber: Barber;
  date: string | null;
  time: string | null;
  onDate: (d: string) => void;
  onTime: (t: string) => void;
}) {
  const days = openDays(shop, 14);
  const current = date ?? days[0] ?? null;
  // Guardamos a resposta junto com a "chave" (dia + barbeiro + serviço) que
  // a gerou. Se a chave mudou e ainda não chegou resposta nova, está carregando.
  const key = `${current}|${barber.id}|${offering.id}`;
  const [result, setResult] = useState<{ key: string; slots: string[] | null; error: string | null } | null>(null);

  useEffect(() => {
    if (!current) return;
    let active = true;
    const params = new URLSearchParams({ barberId: String(barber.id), offeringId: String(offering.id), date: current });
    apiFetch<{ slots: string[] }>(`/api/availability?${params}`)
      .then((data) => active && setResult({ key, slots: data.slots, error: null }))
      .catch((e: unknown) =>
        active && setResult({ key, slots: null, error: e instanceof ApiError ? e.message : "Erro ao carregar." }),
      );
    return () => {
      active = false;
    };
  }, [current, barber.id, offering.id, key]);

  const loading = result?.key !== key;
  const slots = loading ? null : result.slots;
  const error = loading ? null : result.error;
  const morning = slots?.filter((s) => s < "12:00") ?? [];
  const afternoon = slots?.filter((s) => s >= "12:00") ?? [];

  return (
    <section>
      <h2 className="font-display text-3xl">Quando fica bom?</h2>
      {notice && (
        <motion.p
          role="alert"
          initial={{ opacity: 0, y: -6 }}
          animate={{ opacity: 1, y: 0 }}
          className="mt-4 rounded-2xl border border-pole/40 bg-pole/10 p-4 text-sm"
        >
          {notice}
        </motion.p>
      )}

      <div className="-mx-1 mt-6 flex gap-2 overflow-x-auto px-1 pb-3 [scrollbar-width:thin]">
        {days.map((d) => {
          const p = dayParts(d);
          const active = d === current;
          return (
            <button
              key={d}
              type="button"
              onClick={() => onDate(d)}
              aria-pressed={active}
              className={`flex w-16 shrink-0 flex-col items-center rounded-2xl border py-3 transition ${
                active ? "border-brass bg-brass text-ink" : "border-line bg-surface hover:border-cream/30"
              }`}
            >
              <span className={`text-xs uppercase ${active ? "text-ink/70" : "text-muted"}`}>{p.weekdayShort}</span>
              <span className="font-display text-2xl leading-tight">{p.day}</span>
              <span className={`text-xs ${active ? "text-ink/70" : "text-muted"}`}>{p.month}</span>
            </button>
          );
        })}
      </div>

      <div className="mt-6 min-h-48">
        {loading && (
          <div className="grid grid-cols-4 gap-2 sm:grid-cols-6" aria-label="Carregando horários">
            {Array.from({ length: 12 }, (_, i) => (
              <div key={i} className="shimmer h-11 rounded-xl" />
            ))}
          </div>
        )}
        {error && <p className="text-pole">{error}</p>}
        {slots && slots.length === 0 && (
          <p className="rounded-2xl border border-line p-6 text-muted">
            Agenda cheia neste dia com {barber.name.split(" ")[0]}. Tenta outro dia ou outro barbeiro.
          </p>
        )}
        {slots && slots.length > 0 && (
          <div className="space-y-6">
            <SlotGroup label="Manhã" slots={morning} selected={time} onSelect={onTime} />
            <SlotGroup label="Tarde" slots={afternoon} selected={time} onSelect={onTime} offset={morning.length} />
          </div>
        )}
      </div>
    </section>
  );
}

function SlotGroup({
  label,
  slots,
  selected,
  onSelect,
  offset = 0,
}: {
  label: string;
  slots: string[];
  selected: string | null;
  onSelect: (t: string) => void;
  offset?: number;
}) {
  if (slots.length === 0) return null;
  return (
    <div>
      <p className="mb-2 text-sm text-muted">{label}</p>
      <div className="grid grid-cols-4 gap-2 sm:grid-cols-6">
        {slots.map((slot, i) => (
          <motion.button
            key={slot}
            type="button"
            onClick={() => onSelect(slot)}
            aria-pressed={selected === slot}
            initial={{ opacity: 0, scale: 0.9 }}
            animate={{ opacity: 1, scale: 1 }}
            transition={{ delay: Math.min((i + offset) * 0.015, 0.4) }}
            whileTap={{ scale: 0.92 }}
            className={`h-11 rounded-xl border text-sm tabular-nums transition ${
              selected === slot ? "border-brass bg-brass text-ink" : "border-line bg-surface hover:border-brass/60"
            }`}
          >
            {slot}
          </motion.button>
        ))}
      </div>
    </div>
  );
}

function DetailsStep({
  offering,
  barber,
  date,
  time,
  onBooked,
  onSlotTaken,
}: {
  offering: Offering;
  barber: Barber;
  date: string;
  time: string;
  onBooked: (a: Appointment) => void;
  onSlotTaken: (message: string) => void;
}) {
  const [name, setName] = useState("");
  const [phone, setPhone] = useState("");
  const [submitting, setSubmitting] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});

  async function submit(event: React.FormEvent) {
    event.preventDefault();
    setSubmitting(true);
    setError(null);
    setFieldErrors({});
    try {
      const appointment = await postJson<Appointment>("/api/appointments", {
        barberId: barber.id,
        offeringId: offering.id,
        date,
        time,
        customerName: name,
        customerPhone: phone,
      });
      onBooked(appointment);
    } catch (e) {
      if (e instanceof ApiError && e.status === 409) {
        // Alguém pegou o horário segundos antes: volta para escolher outro.
        onSlotTaken(e.message);
        return;
      }
      setError(e instanceof ApiError ? e.message : "Algo deu errado. Tente de novo.");
      if (e instanceof ApiError) setFieldErrors(e.fieldErrors);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <section>
      <h2 className="font-display text-3xl">Quase lá. Como te chamamos?</h2>
      <form onSubmit={submit} className="mt-6 max-w-md space-y-5" noValidate>
        <Field label="Seu nome" error={fieldErrors.customerName}>
          <input
            value={name}
            onChange={(e) => setName(e.target.value)}
            autoComplete="name"
            maxLength={80}
            required
            className="h-12 w-full rounded-xl border border-line bg-surface px-4 outline-none transition focus:border-brass"
            placeholder="Como está no RG ou como gosta de ser chamado"
          />
        </Field>
        <Field label="WhatsApp / telefone" error={fieldErrors.customerPhone}>
          <input
            value={phone}
            onChange={(e) => setPhone(maskPhone(e.target.value))}
            inputMode="tel"
            autoComplete="tel"
            required
            className="h-12 w-full rounded-xl border border-line bg-surface px-4 tabular-nums outline-none transition focus:border-brass"
            placeholder="(11) 98765-4321"
          />
        </Field>

        {error && (
          <p role="alert" className="text-sm text-pole">
            {error}
          </p>
        )}

        <button type="submit" disabled={submitting} className={`${ctaClass()} w-full`}>
          <Shine />
          <span className="relative">{submitting ? "Reservando…" : `Confirmar ${formatDay(date)} às ${time}`}</span>
        </button>
        <p className="text-xs text-muted">
          Usamos seu telefone só para avisar sobre o horário. Nada de propaganda.
        </p>
      </form>
    </section>
  );
}

function Field({ label, error, children }: { label: string; error?: string; children: React.ReactNode }) {
  return (
    <label className="block">
      <span className="mb-1.5 block text-sm text-muted">{label}</span>
      {children}
      {error && <span className="mt-1 block text-sm text-pole">{error}</span>}
    </label>
  );
}

function Summary({
  offering,
  barber,
  barberIndex,
  date,
  time,
}: {
  offering: Offering | null;
  barber: Barber | null;
  barberIndex: number;
  date: string | null;
  time: string | null;
}) {
  return (
    <aside className="h-fit rounded-3xl border border-line bg-surface p-6 lg:sticky lg:top-24">
      <p className="text-sm tracking-[0.2em] text-brass uppercase">Seu horário</p>
      <dl className="mt-5 space-y-4">
        <SummaryRow label="Serviço" value={offering?.name} />
        <SummaryRow
          label="Barbeiro"
          value={barber?.name}
          icon={barber ? <Avatar name={barber.name} index={barberIndex} /> : undefined}
        />
        <SummaryRow label="Quando" value={date && time ? `${formatDay(date)}, ${time}` : date ? formatDay(date) : undefined} />
      </dl>
      <div className="mt-6 flex items-end justify-between border-t border-line pt-5">
        <span className="text-sm text-muted">{offering ? formatDuration(offering.durationMinutes) : "Total"}</span>
        <AnimatePresence mode="popLayout">
          <motion.span
            key={offering?.id ?? "none"}
            initial={{ y: 12, opacity: 0 }}
            animate={{ y: 0, opacity: 1 }}
            exit={{ y: -12, opacity: 0 }}
            className="font-display text-3xl text-brass"
          >
            {offering ? formatCents(offering.priceCents) : "—"}
          </motion.span>
        </AnimatePresence>
      </div>
    </aside>
  );
}

function SummaryRow({ label, value, icon }: { label: string; value?: string; icon?: React.ReactNode }) {
  return (
    <div className="flex items-center gap-3">
      {icon}
      <div className="min-w-0">
        <dt className="text-xs text-muted">{label}</dt>
        <AnimatePresence mode="wait" initial={false}>
          <motion.dd
            key={value ?? "empty"}
            initial={{ opacity: 0, x: 8 }}
            animate={{ opacity: 1, x: 0 }}
            exit={{ opacity: 0, x: -8 }}
            className={value ? "text-cream" : "text-muted/60"}
          >
            {value ?? "a escolher"}
          </motion.dd>
        </AnimatePresence>
      </div>
    </div>
  );
}

function Success({ appointment }: { appointment: Appointment }) {
  return (
    <motion.div
      initial={{ opacity: 0, scale: 0.96 }}
      animate={{ opacity: 1, scale: 1 }}
      className="mx-auto max-w-xl rounded-[2rem] border border-brass/30 bg-surface p-10 text-center"
    >
      <svg viewBox="0 0 80 80" className="mx-auto size-24" aria-hidden>
        <motion.circle
          cx="40"
          cy="40"
          r="36"
          fill="none"
          stroke="var(--color-brass)"
          strokeWidth="3"
          initial={{ pathLength: 0 }}
          animate={{ pathLength: 1 }}
          transition={{ duration: 0.6, ease: "easeOut" }}
        />
        <motion.path
          d="M24 41 L35 52 L57 29"
          fill="none"
          stroke="var(--color-brass)"
          strokeWidth="4"
          strokeLinecap="round"
          strokeLinejoin="round"
          initial={{ pathLength: 0 }}
          animate={{ pathLength: 1 }}
          transition={{ duration: 0.4, delay: 0.5, ease: "easeOut" }}
        />
      </svg>
      <h2 className="mt-6 font-display text-5xl">Tá marcado!</h2>
      <p className="mt-3 text-muted">
        {appointment.offeringName} com {appointment.barberName}
        <br />
        <span className="text-cream">
          {formatDay(appointment.startsAt)} às {formatTime(appointment.startsAt)}
        </span>
      </p>
      <div className="mt-8 rounded-2xl border border-dashed border-line p-4">
        <p className="text-xs text-muted">Código do agendamento (guarde para consultar ou cancelar)</p>
        <p className="mt-1 font-mono text-sm break-all text-brass">{appointment.code}</p>
      </div>
      <Link href={`/agendamento/${appointment.code}`} className={`${ctaClass()} mt-8`}>
        <Shine />
        <span className="relative">Ver meu agendamento</span>
      </Link>
    </motion.div>
  );
}
