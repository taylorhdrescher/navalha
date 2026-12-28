"use client";

import { AnimatePresence, animate, motion, useMotionValue, useTransform } from "motion/react";
import { useRouter } from "next/navigation";
import { useCallback, useEffect, useState } from "react";
import { Avatar } from "@/components/avatar";
import { ApiError, apiFetch } from "@/lib/client-api";
import { addDays, formatCents, formatDay, formatTime } from "@/lib/format";
import type { AdminAppointment, Agenda, Barber, Shop } from "@/lib/types";

const HOUR_HEIGHT = 96; // pixels por hora na linha do tempo (15 min = 24px)

function minutesOf(isoDateTime: string) {
  const [h, m] = isoDateTime.slice(11, 16).split(":").map(Number);
  return h * 60 + m;
}

export function Dashboard() {
  const router = useRouter();
  const [me, setMe] = useState<{ name: string } | null>(null);
  const [shop, setShop] = useState<Shop | null>(null);
  const [barbers, setBarbers] = useState<Barber[]>([]);
  const [date, setDate] = useState<string | null>(null);
  const [agenda, setAgenda] = useState<Agenda | null>(null);
  const [selected, setSelected] = useState<AdminAppointment | null>(null);
  const [error, setError] = useState<string | null>(null);

  const handleError = useCallback(
    (e: unknown) => {
      if (e instanceof ApiError && e.status === 401) {
        router.replace("/admin/entrar");
        return;
      }
      setError(e instanceof ApiError ? e.message : "Erro ao carregar o painel.");
    },
    [router],
  );

  // Primeiro: quem está logado? Sem sessão válida, a API responde 401.
  useEffect(() => {
    Promise.all([
      apiFetch<{ name: string }>("/api/auth/me"),
      apiFetch<Shop>("/api/shop"),
      apiFetch<Barber[]>("/api/barbers"),
    ])
      .then(([user, shopData, barberList]) => {
        setMe(user);
        setShop(shopData);
        setBarbers(barberList);
        setDate(shopData.today);
      })
      .catch(handleError);
  }, [handleError]);

  const loadAgenda = useCallback(
    (day: string) => {
      apiFetch<Agenda>(`/api/admin/agenda?date=${day}`)
        .then((data) => {
          setAgenda(data);
          setError(null);
        })
        .catch(handleError);
    },
    [handleError],
  );

  useEffect(() => {
    if (date) loadAgenda(date);
  }, [date, loadAgenda]);

  function changeDay(delta: number) {
    if (!date) return;
    setSelected(null);
    setAgenda(null);
    setDate(addDays(date, delta));
  }

  async function cancel(appointment: AdminAppointment) {
    try {
      await apiFetch(`/api/admin/appointments/${appointment.id}/cancel`, { method: "POST" });
      setSelected(null);
      if (date) loadAgenda(date);
    } catch (e) {
      handleError(e);
    }
  }

  async function logout() {
    await apiFetch("/api/auth/logout", { method: "POST" }).catch(() => undefined);
    router.replace("/admin/entrar");
  }

  if (!me || !shop || !date) {
    return (
      <div className="mx-auto max-w-6xl px-6 py-14">
        {error ? <p className="text-pole">{error}</p> : <div className="shimmer h-[600px] rounded-3xl" />}
      </div>
    );
  }

  const opens = Number(shop.opensAt.slice(0, 2));
  const closes = Number(shop.closesAt.slice(0, 2));
  const hours = Array.from({ length: closes - opens + 1 }, (_, i) => opens + i);

  return (
    <div className="mx-auto max-w-6xl px-6 py-14">
      <div className="flex flex-wrap items-end justify-between gap-6">
        <div>
          <p className="text-sm tracking-[0.3em] text-brass uppercase">Olá, {me.name.split(" ")[0]}</p>
          <h1 className="mt-3 font-display text-5xl first-letter:uppercase">{formatDay(date)}</h1>
        </div>
        <div className="flex items-center gap-2">
          <DayButton onClick={() => changeDay(-1)} label="Dia anterior">←</DayButton>
          <button
            type="button"
            onClick={() => {
              setSelected(null);
              setDate(shop.today);
            }}
            className="h-10 rounded-full border border-line px-4 text-sm transition hover:bg-white/5"
          >
            Hoje
          </button>
          <DayButton onClick={() => changeDay(1)} label="Próximo dia">→</DayButton>
          <button type="button" onClick={logout} className="ml-4 text-sm text-muted transition hover:text-cream">
            Sair
          </button>
        </div>
      </div>

      <div className="mt-8 grid grid-cols-3 gap-2 sm:mt-10 sm:gap-4">
        <Stat label="Confirmados" value={agenda?.summary.confirmed ?? 0} />
        <Stat label="Cancelados" value={agenda?.summary.cancelled ?? 0} />
        <Stat label="Faturamento previsto" value={agenda?.summary.expectedRevenueCents ?? 0} money />
      </div>

      {error && <p className="mt-6 text-pole">{error}</p>}

      <div className="mt-10 overflow-x-auto rounded-3xl border border-line bg-surface">
        <div className="grid min-w-[720px]" style={{ gridTemplateColumns: `64px repeat(${barbers.length}, 1fr)` }}>
          <div className="border-b border-line" />
          {barbers.map((barber, i) => (
            <div key={barber.id} className="flex items-center gap-3 border-b border-l border-line p-4">
              <Avatar name={barber.name} index={i} />
              <span className="font-medium">{barber.name}</span>
            </div>
          ))}

          <div className="relative" style={{ height: (closes - opens) * HOUR_HEIGHT }}>
            {hours.map((h, i) => (
              <span
                key={h}
                className="absolute right-3 -translate-y-1/2 text-xs text-muted tabular-nums"
                style={{ top: i * HOUR_HEIGHT }}
              >
                {String(h).padStart(2, "0")}:00
              </span>
            ))}
          </div>

          {barbers.map((barber) => (
            <div key={barber.id} className="relative border-l border-line" style={{ height: (closes - opens) * HOUR_HEIGHT }}>
              {hours.slice(1, -1).map((h, i) => (
                <div key={h} className="absolute inset-x-0 border-t border-line/60" style={{ top: (i + 1) * HOUR_HEIGHT }} />
              ))}
              <AnimatePresence>
                {agenda?.appointments
                  .filter((a) => a.barberId === barber.id)
                  .map((a, i) => {
                    const top = ((minutesOf(a.startsAt) - opens * 60) / 60) * HOUR_HEIGHT;
                    const height = ((minutesOf(a.endsAt) - minutesOf(a.startsAt)) / 60) * HOUR_HEIGHT;
                    const cancelled = a.status === "CANCELLED";
                    return (
                      <motion.button
                        key={a.id}
                        type="button"
                        onClick={() => setSelected(a)}
                        initial={{ opacity: 0, scale: 0.9 }}
                        animate={{ opacity: 1, scale: 1 }}
                        exit={{ opacity: 0 }}
                        transition={{ delay: i * 0.04, type: "spring", stiffness: 300, damping: 25 }}
                        whileHover={{ scale: 1.02 }}
                        title={`${a.customerName} · ${formatTime(a.startsAt)} · ${a.offeringName}`}
                        className={`absolute inset-x-2 flex flex-col justify-center overflow-hidden rounded-xl border px-3 text-left text-xs ${
                          cancelled
                            ? "border-line bg-ink/60 text-muted line-through"
                            : "border-brass/40 bg-brass/15 text-cream hover:bg-brass/25"
                        } ${selected?.id === a.id ? "ring-2 ring-brass" : ""}`}
                        style={{ top: top + 2, height: Math.max(height - 4, 20) }}
                      >
                        {height < 64 ? (
                          // Bloco curto (até 30 min): tudo numa linha só, para não cortar.
                          <span className="block truncate leading-tight">
                            <span className="font-medium">{a.customerName}</span>
                            <span className="text-muted"> · {formatTime(a.startsAt)}</span>
                          </span>
                        ) : (
                          <>
                            <span className="block truncate font-medium">{a.customerName}</span>
                            <span className="block truncate text-muted">
                              {formatTime(a.startsAt)} · {a.offeringName}
                            </span>
                          </>
                        )}
                      </motion.button>
                    );
                  })}
              </AnimatePresence>
            </div>
          ))}
        </div>
      </div>

      {agenda && agenda.appointments.length === 0 && (
        <p className="mt-6 text-center text-muted">Nenhum agendamento neste dia. Dia tranquilo.</p>
      )}

      <AnimatePresence>
        {selected && (
          <Details appointment={selected} onClose={() => setSelected(null)} onCancel={() => cancel(selected)} />
        )}
      </AnimatePresence>
    </div>
  );
}

function DayButton({ onClick, label, children }: { onClick: () => void; label: string; children: React.ReactNode }) {
  return (
    <button
      type="button"
      onClick={onClick}
      aria-label={label}
      className="size-10 rounded-full border border-line transition hover:bg-white/5"
    >
      {children}
    </button>
  );
}

/** Número que "conta" até o valor (efeito de contador). */
function Stat({ label, value, money = false }: { label: string; value: number; money?: boolean }) {
  const count = useMotionValue(0);
  const text = useTransform(count, (v) => (money ? formatCents(Math.round(v)) : String(Math.round(v))));

  useEffect(() => {
    const controls = animate(count, value, { duration: 0.8, ease: "easeOut" });
    return () => controls.stop();
  }, [count, value]);

  return (
    <div className="rounded-2xl border border-line bg-surface p-3 sm:rounded-3xl sm:p-6">
      <p className="text-[11px] leading-tight text-muted sm:text-sm">{label}</p>
      <motion.p className={`mt-1 font-display text-xl tabular-nums sm:mt-2 sm:text-4xl ${money ? "text-brass" : ""}`}>{text}</motion.p>
    </div>
  );
}

function Details({
  appointment,
  onClose,
  onCancel,
}: {
  appointment: AdminAppointment;
  onClose: () => void;
  onCancel: () => void;
}) {
  const [confirming, setConfirming] = useState(false);
  const cancelled = appointment.status === "CANCELLED";
  const phone = appointment.customerPhone;
  const pretty =
    phone.length === 11
      ? `(${phone.slice(0, 2)}) ${phone.slice(2, 7)}-${phone.slice(7)}`
      : `(${phone.slice(0, 2)}) ${phone.slice(2, 6)}-${phone.slice(6)}`;

  return (
    <motion.aside
      initial={{ opacity: 0, y: 40 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: 40 }}
      transition={{ type: "spring", stiffness: 300, damping: 30 }}
      className="fixed inset-x-4 bottom-4 z-50 mx-auto max-w-md rounded-3xl border border-line bg-surface-2 p-6 shadow-2xl shadow-black/60"
      role="dialog"
      aria-label="Detalhes do agendamento"
    >
      <div className="flex items-start justify-between gap-4">
        <div>
          <p className={`text-xs tracking-[0.2em] uppercase ${cancelled ? "text-muted" : "text-brass"}`}>
            {cancelled ? "Cancelado" : "Confirmado"}
          </p>
          <h2 className="mt-1 font-display text-3xl">{appointment.customerName}</h2>
        </div>
        <button type="button" onClick={onClose} aria-label="Fechar" className="text-muted hover:text-cream">
          ✕
        </button>
      </div>
      <p className="mt-3 text-sm text-muted">
        {appointment.offeringName} com {appointment.barberName} · {formatTime(appointment.startsAt)} às{" "}
        {formatTime(appointment.endsAt)} · {formatCents(appointment.priceCents)}
      </p>
      <a href={`tel:+55${phone}`} className="mt-2 inline-block text-sm text-brass tabular-nums hover:underline">
        {pretty}
      </a>
      {!cancelled && (
        <div className="mt-5 flex gap-3">
          {confirming ? (
            <>
              <button
                type="button"
                onClick={onCancel}
                className="rounded-full bg-pole px-5 py-2 text-sm font-medium text-cream hover:bg-pole/80"
              >
                Confirmar cancelamento
              </button>
              <button type="button" onClick={() => setConfirming(false)} className="text-sm text-muted">
                Voltar
              </button>
            </>
          ) : (
            <button
              type="button"
              onClick={() => setConfirming(true)}
              className="rounded-full border border-line px-5 py-2 text-sm transition hover:border-pole hover:text-pole"
            >
              Cancelar horário
            </button>
          )}
        </div>
      )}
    </motion.aside>
  );
}
