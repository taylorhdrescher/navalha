import type { Metadata } from "next";
import { Suspense } from "react";
import { OfflineNotice } from "@/components/offline-notice";
import { ApiUnavailableError, apiGet } from "@/lib/api";
import type { Barber, Offering, Shop } from "@/lib/types";
import { BookingWizard } from "./booking-wizard";

export const metadata: Metadata = { title: "Agendar" };

export default function BookingPage({ searchParams }: PageProps<"/agendar">) {
  return (
    <div className="mx-auto max-w-6xl px-6 py-14">
      <p className="text-sm tracking-[0.3em] text-brass uppercase">Agendamento</p>
      <h1 className="mt-3 font-display text-5xl sm:text-6xl">Bora marcar esse corte</h1>
      <div className="mt-12">
        <Suspense fallback={<div className="shimmer h-[480px] rounded-3xl" />}>
          <BookingData searchParams={searchParams} />
        </Suspense>
      </div>
    </div>
  );
}

async function BookingData({ searchParams }: { searchParams: PageProps<"/agendar">["searchParams"] }) {
  const params = await searchParams;
  let data: [Offering[] | null, Barber[] | null, Shop | null];
  try {
    data = await Promise.all([
      apiGet<Offering[]>("/api/offerings"),
      apiGet<Barber[]>("/api/barbers"),
      apiGet<Shop>("/api/shop"),
    ]);
  } catch (error) {
    if (error instanceof ApiUnavailableError) return <OfflineNotice />;
    throw error;
  }
  const [offerings, barbers, shop] = data;
  if (!offerings || !barbers || !shop) return <OfflineNotice />;

  const wanted = Number(typeof params.servico === "string" ? params.servico : NaN);
  const initialOfferingId = offerings.some((o) => o.id === wanted) ? wanted : null;

  return <BookingWizard offerings={offerings} barbers={barbers} shop={shop} initialOfferingId={initialOfferingId} />;
}
