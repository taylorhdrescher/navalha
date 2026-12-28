/**
 * Chamadas à API feitas pelo NAVEGADOR (componentes "use client").
 *
 * Sempre para o próprio site (/api/...): o Next.js repassa para o Java.
 * Em todo POST/DELETE mandamos o token anti-CSRF no cabeçalho
 * X-XSRF-TOKEN, copiado do cookie XSRF-TOKEN que a API criou. Um site
 * malicioso não consegue ler esse cookie, então não consegue imitar o
 * pedido.
 */

export class ApiError extends Error {
  constructor(
    public status: number,
    message: string,
    public fieldErrors: Record<string, string> = {},
  ) {
    super(message);
  }
}

function readCookie(name: string) {
  const match = document.cookie.split("; ").find((c) => c.startsWith(`${name}=`));
  return match ? decodeURIComponent(match.slice(name.length + 1)) : null;
}

async function csrfToken() {
  const existing = readCookie("XSRF-TOKEN");
  if (existing) return existing;
  await fetch("/api/auth/csrf", { credentials: "same-origin" });
  return readCookie("XSRF-TOKEN") ?? "";
}

export async function apiFetch<T>(path: string, init: RequestInit = {}): Promise<T> {
  const method = (init.method ?? "GET").toUpperCase();
  const headers = new Headers(init.headers);
  headers.set("Accept", "application/json");
  if (method !== "GET") headers.set("X-XSRF-TOKEN", await csrfToken());

  let response: Response;
  try {
    response = await fetch(path, { ...init, method, headers, credentials: "same-origin" });
  } catch {
    throw new ApiError(0, "Sem conexão com a barbearia. Confira sua internet.");
  }

  if (!response.ok) {
    let detail = "Algo deu errado. Tente de novo.";
    let fieldErrors: Record<string, string> = {};
    try {
      const body = await response.json();
      detail = body.detail ?? detail;
      fieldErrors = body.errors ?? {};
    } catch {
      // resposta sem corpo JSON (ex.: 401 vazio)
    }
    throw new ApiError(response.status, detail, fieldErrors);
  }

  if (response.status === 204) return undefined as T;
  return (await response.json()) as T;
}

export function postJson<T>(path: string, body: unknown) {
  return apiFetch<T>(path, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(body),
  });
}
