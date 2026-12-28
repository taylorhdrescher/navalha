import { NextResponse, type NextRequest } from "next/server";

/**
 * Porteiro do painel: sem o cookie de sessão do Spring (JSESSIONID),
 * manda direto para o login, sem nem carregar o painel.
 *
 * É uma checagem rápida e "otimista": quem decide de verdade se a sessão
 * vale é a API Java, que responde 401 para qualquer pedido do painel sem
 * login válido.
 */
export function proxy(request: NextRequest) {
  if (!request.cookies.has("JSESSIONID")) {
    return NextResponse.redirect(new URL("/admin/entrar", request.url));
  }
  return NextResponse.next();
}

export const config = {
  matcher: ["/admin"],
};
