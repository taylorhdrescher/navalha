# Navalha · site (Next.js)

Site do cliente e painel do dono. As instruções completas estão no [README principal](../README.md).

```bash
npm install
npm run dev        # http://localhost:3000 (precisa da API rodando na porta 8080)
```

| Comando | O que faz |
| ------- | --------- |
| `npm run lint` | Procura problemas no código (ESLint) |
| `npm run typecheck` | Confere os tipos do TypeScript |
| `npm run build` | Gera a versão de produção |

Variável opcional: `API_URL` (padrão `http://localhost:8080`), o endereço da API Java.

## Estrutura

```
src/
  app/
    page.tsx                 página inicial
    agendar/                 passo a passo do agendamento
    agendamento/[code]/      consultar e cancelar um horário
    admin/entrar/            login do dono
    admin/                   painel com a agenda do dia
  components/                peças reutilizáveis (hero, botões, animações)
  lib/                       chamadas à API, tipos e formatação
  proxy.ts                   manda quem não está logado para o login
```
