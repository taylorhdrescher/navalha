// Formatos dos dados que a API Java devolve (espelham os DTOs do Spring).

export type Offering = {
  id: number;
  name: string;
  description: string;
  durationMinutes: number;
  priceCents: number;
};

export type Barber = {
  id: number;
  name: string;
  bio: string;
};

export type DayOfWeek = "MONDAY" | "TUESDAY" | "WEDNESDAY" | "THURSDAY" | "FRIDAY" | "SATURDAY" | "SUNDAY";

export type Shop = {
  opensAt: string;
  closesAt: string;
  openDays: DayOfWeek[];
  slotMinutes: number;
  bookingWindowDays: number;
  customerCancelNoticeMinutes: number;
  today: string; // "2027-01-04", no fuso da barbearia
};

export type Appointment = {
  code: string;
  status: "CONFIRMED" | "CANCELLED";
  customerName: string;
  customerPhoneLast4: string;
  barberName: string;
  offeringName: string;
  startsAt: string; // "2027-01-05T10:00:00" (horário local da barbearia)
  endsAt: string;
  priceCents: number;
  cancellableByCustomer: boolean;
};

export type AdminAppointment = {
  id: number;
  status: "CONFIRMED" | "CANCELLED";
  customerName: string;
  customerPhone: string;
  barberId: number;
  barberName: string;
  offeringName: string;
  startsAt: string;
  endsAt: string;
  priceCents: number;
};

export type Agenda = {
  date: string;
  summary: { confirmed: number; cancelled: number; expectedRevenueCents: number };
  appointments: AdminAppointment[];
};
