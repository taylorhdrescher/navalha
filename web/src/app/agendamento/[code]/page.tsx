import type { Metadata } from "next";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import { OfflineNotice } from "@/components/offline-notice";
import { ApiUnavailableError, apiGet } from "@/lib/api";
import { formatCents, formatDay, formatTime } from "@/lib/format";
import type { Appointment } from "@/lib/types";
import { CancelButton } from "./cancel-button";

export const metadata: Metadata = {
  title: "Meu agendamento",
  // O link tem o código secreto do cliente: não deve ir para o Google
  // nem vazar para outros sites pelo "Referer".
  robots: { index: false, follow: false },
  referrer: "no-referrer",
};

export default function AppointmentPage({ params }: PageProps<"/agendamento/[code]">) {
  return (
    <div className="mx-auto max-w-xl px-6 py-14">
      <Suspense fallback={<div className="shimmer h-[420px] rounded-[2rem]" />}>
        <Ticket params={params} />
      </Suspense>
    </div>
  );
}

async function Ticket({ params }: { params: PageProps<"/agendamento/[code]">["params"] }) {
  const { code } = await params;
  let appointment: Appointment | null;
  try {
    appointment = await apiGet<Appointment>(`/api/appointments/${encodeURIComponent(code)}`);
  } catch (error) {
    if (error instanceof ApiUnavailableError) return <OfflineNotice />;
    throw error;
  }
  if (!appointment) notFound();

  const cancelled = appointment.status === "CANCELLED";

  return (
    <article className="relative overflow-hidden rounded-[2rem] border border-line bg-surface">
      <div aria-hidden className={`h-2 ${cancelled ? "bg-muted/40" : "barber-pole"}`} />
      <div className="p-8">
        <p className={`text-sm tracking-[0.3em] uppercase ${cancelled ? "text-muted" : "text-brass"}`}>
          {cancelled ? "Cancelado" : "Confirmado"}
        </p>
        <h1 className={`mt-3 font-display text-5xl ${cancelled ? "text-muted line-through" : ""}`}>
          {appointment.offeringName}
        </h1>
        <dl className="mt-8 grid grid-cols-2 gap-6">
          <Item label="Quando" value={`${formatDay(appointment.startsAt)}`} />
          <Item label="Horário" value={`${formatTime(appointment.startsAt)} às ${formatTime(appointment.endsAt)}`} />
          <Item label="Barbeiro" value={appointment.barberName} />
          <Item label="Valor" value={formatCents(appointment.priceCents)} />
          <Item label="Cliente" value={appointment.customerName} />
          <Item label="Telefone" value={`•••• ${appointment.customerPhoneLast4}`} />
        </dl>

        <div className="mt-10 border-t border-dashed border-line pt-6">
          {appointment.cancellableByCustomer ? (
            <CancelButton code={appointment.code} />
          ) : (
            !cancelled && (
              <p className="text-sm text-muted">
                Cancelamento pelo site só até 2h antes. Depois disso, fale com a barbearia.
              </p>
            )
          )}
        </div>
      </div>
    </article>
  );
}

function Item({ label, value }: { label: string; value: string }) {
  return (
    <div>
      <dt className="text-xs text-muted">{label}</dt>
      <dd className="mt-1">{value}</dd>
    </div>
  );
}
