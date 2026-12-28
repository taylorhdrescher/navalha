# Segurança do Navalha

Este documento explica **o que** foi feito para proteger o sistema, **por que**, e **onde** está no código. A base é o [OWASP Top 10](https://owasp.org/Top10/), a lista dos problemas de segurança mais comuns na web.

## 1. Login e senhas

| O quê | Por quê | Onde |
| ----- | ------- | ---- |
| Senha guardada com **BCrypt** (`{bcrypt}$2a$...`) | Se o banco vazar, ninguém lê as senhas; o BCrypt é lento de propósito para dificultar chute em massa. | `SecurityConfig.passwordEncoder()` |
| Mesma resposta `401` para e-mail inexistente e senha errada | Não revela quais e-mails têm conta (*enumeração de usuários*). | `SecurityConfig` (failureHandler) |
| Senha do admin com **no mínimo 12 caracteres**, vinda do ambiente | Nada de senha fixa no código; a aplicação nem sobe com senha fraca. | `AdminBootstrap` |
| Log mostra só o e-mail do admin criado, nunca a senha | Logs costumam ser lidos por mais gente e guardados por muito tempo. | `AdminBootstrap` |

Testes: `ApiSecurityTest` (`loginComSenhaErradaDa401ECertaAbreOPainel`, `senhaDoAdminFicaSoComoHashBcrypt`, `forcaBrutaNoLoginEBarradaDepoisDe5Tentativas`).

## 2. Sessão e cookies

- A sessão é guardada no servidor; o navegador só tem um identificador no cookie `JSESSIONID`.
- O cookie é **`HttpOnly`** (JavaScript não consegue ler, o que protege contra roubo via XSS), **`SameSite=Lax`** (não vai junto em pedidos de outros sites) e **`Secure`** em produção (`COOKIE_SECURE=true`, só HTTPS).
- A sessão expira em 8 horas, e o logout invalida a sessão no servidor.
- O site fala com a API pelo **mesmo endereço** (o Next.js repassa `/api/*`), então o cookie é "do próprio site" e não foi preciso liberar CORS.

## 3. CSRF (pedido forjado de outro site)

Um site malicioso poderia tentar fazer o navegador da vítima enviar um pedido para o Navalha. Para impedir:

1. A API manda um token aleatório no cookie `XSRF-TOKEN`.
2. O site lê esse token e o reenvia no cabeçalho `X-XSRF-TOKEN` em todo `POST`/`DELETE`.
3. Outro site não consegue ler o cookie, então não consegue montar o cabeçalho: o pedido recebe **`403`**.

Onde: `SecurityConfig` (`csrf.spa()`) e `web/src/lib/client-api.ts`. Testes: `ApiSecurityTest` e `RealServerSecurityTest` (este último num servidor de verdade).

## 4. Autorização: fechado por padrão

```
/api/admin/**     -> só ADMIN
/api/auth/me      -> só logado
/api/**           -> público (catálogo, agendamento)
health e Swagger  -> público
qualquer outra    -> NEGADO
```

Rota nova esquecida fica **bloqueada**, não aberta. Sem login, a API responde `401` em JSON (não redireciona para uma página de login).

O `proxy.ts` do site manda quem não tem cookie direto para `/admin/entrar`, mas isso é só conforto: **quem decide é a API**, que confere a sessão em todo pedido do painel.

## 5. Limite de tentativas (força bruta e spam)

- Login e criação de agendamento: **5 por minuto por IP**. Na 6ª, a resposta é `429 Too Many Requests` com `Retry-After: 60`.
- Onde: `RateLimitFilter`, com limites em `application.yaml` (`navalha.rate-limit`).
- Limitação conhecida: o contador fica na memória, então vale para **uma instância** da API. Com várias, o certo é usar um contador compartilhado (ex.: Redis).
- **Atenção no deploy:** o IP do cliente vem do cabeçalho `X-Forwarded-For`, que o Next.js repassa. A API só deve confiar nesse cabeçalho quando o pedido vem do servidor do site; senão, um atacante inventa um IP novo a cada tentativa. Em produção, configure os proxies confiáveis (`server.tomcat.remoteip.internal-proxies`) com o endereço do site.

## 6. Dados do cliente

- O código do agendamento tem **128 bits aleatórios** (`SecureRandom`, em base64url). Não dá para adivinhar nem "contar" os códigos dos outros.
- Para o cliente, a API mostra só os **4 últimos dígitos** do telefone; o número completo aparece apenas no painel do dono.
- A página do agendamento tem `noindex` (não vai para o Google) e `referrer: no-referrer` (o código não vaza para outros sites).
- Código inexistente recebe `404` sem detalhes internos.

## 7. Entrada de dados e banco

- Todo dado de entrada é validado com **Bean Validation** (`@NotBlank`, `@Size`, `@Pattern`), e as regras de negócio são conferidas de novo no serviço.
- Consultas com **JPA e parâmetros**: nada de SQL montado juntando texto, o que evita **SQL Injection**.
- O banco também se protege: `CHECK` para preço e duração positivos, status válido e fim depois do início; chaves estrangeiras; código único.
- **Corrida de reservas:** a reserva trava o barbeiro (`PESSIMISTIC_WRITE`) dentro da transação; o teste com 10 threads simultâneas garante 1 só vencedor.

## 8. Erros e cabeçalhos

- Erros seguem a **RFC 9457** e nunca mostram *stack trace*, nome de classe ou versão (`RealServerSecurityTest`).
- O site envia `X-Frame-Options: DENY` e `frame-ancestors 'none'` (contra clickjacking), `X-Content-Type-Options: nosniff`, `Referrer-Policy` e `Permissions-Policy`, e esconde o `X-Powered-By`.
- O Actuator expõe só o `health`.

## 9. Segredos e dependências

- Segredos só em variáveis de ambiente; o `.env` e o banco local (`api/data/`) estão no `.gitignore`. O repositório tem apenas o `.env.example`, com valores de exemplo.
- O CI roda com permissão **somente leitura** (`permissions: contents: read`).
- O **Dependabot** abre PRs com atualizações de Maven, npm e GitHub Actions toda semana.

## Antes de ir para produção (checklist)

- [ ] `COOKIE_SECURE=true` e HTTPS no site e na API.
- [ ] `DATABASE_URL` apontando para o PostgreSQL, com usuário próprio e sem permissão de admin no banco.
- [ ] Proxies confiáveis configurados (item 5).
- [ ] Swagger desligado ou protegido (`springdoc.swagger-ui.enabled=false`).
- [ ] Senha do admin forte e guardada num gerenciador de senhas.
