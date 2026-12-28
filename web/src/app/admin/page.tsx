import type { Metadata } from "next";
import { Dashboard } from "./dashboard";

export const metadata: Metadata = { title: "Painel", robots: { index: false } };

export default function AdminPage() {
  return <Dashboard />;
}
