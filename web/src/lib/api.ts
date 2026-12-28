import "server-only";

/**
 * Chamadas à API feitas pelo SERVIDOR do Next.js (Server Components).
 * Aqui falamos direto com o Java, sem passar pelo navegador.
 */
const API_URL = process.env.API_URL ?? "http://localhost:8080";

export class ApiUnavailableError extends Error {}

export async function apiGet<T>(path: string): Promise<T | null> {
  let response: Response;
  try {
    response = await fetch(`${API_URL}${path}`, { cache: "no-store" });
  } catch {
    throw new ApiUnavailableError("A API da barbearia está fora do ar.");
  }
  if (response.status === 404) return null;
  if (!response.ok) throw new ApiUnavailableError(`A API respondeu ${response.status}.`);
  return (await response.json()) as T;
}
