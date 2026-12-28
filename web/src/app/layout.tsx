import type { Metadata } from "next";
import { Geist, Instrument_Serif } from "next/font/google";
import { MotionProvider } from "@/components/motion-provider";
import { SiteHeader } from "@/components/site-header";
import "./globals.css";

const geistSans = Geist({
  variable: "--font-geist-sans",
  subsets: ["latin"],
});

const instrumentSerif = Instrument_Serif({
  variable: "--font-instrument-serif",
  subsets: ["latin"],
  weight: "400",
  style: ["normal", "italic"],
});

export const metadata: Metadata = {
  title: {
    default: "Navalha · Barbearia",
    template: "%s · Navalha",
  },
  description: "Corte na régua, horário na palma da mão. Agende online na barbearia Navalha.",
};

export default function RootLayout({ children }: LayoutProps<"/">) {
  return (
    <html lang="pt-BR" className={`${geistSans.variable} ${instrumentSerif.variable} h-full antialiased`}>
      <body className="grain flex min-h-full flex-col">
        <MotionProvider>
          <SiteHeader />
          <main className="flex-1">{children}</main>
          <footer className="border-t border-line px-6 py-10 text-sm text-muted">
            <div className="mx-auto flex max-w-6xl flex-col justify-between gap-4 sm:flex-row">
              <p>
                <span className="font-display text-lg text-cream">Navalha</span> · Barbearia fictícia, projeto de
                portfólio.
              </p>
              <p>Seg a sáb · 09h às 19h</p>
            </div>
          </footer>
        </MotionProvider>
      </body>
    </html>
  );
}
