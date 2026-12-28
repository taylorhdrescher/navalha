# Navalha · agenda de barbearia

[![CI](https://github.com/taylorhdrescher/navalha/actions/workflows/ci.yml/badge.svg)](https://github.com/taylorhdrescher/navalha/actions/workflows/ci.yml)
![Java 25](https://img.shields.io/badge/Java-25-orange)
![Spring Boot 4](https://img.shields.io/badge/Spring%20Boot-4.2-6db33f)
![Next.js 16](https://img.shields.io/badge/Next.js-16-black)
![Licença MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-blue)

Sistema de agendamento para uma barbearia (fictícia). O **cliente** marca o horário em menos de um minuto, sem login, e o **dono** acompanha a agenda do dia num painel protegido.

O projeto é dividido em duas partes que conversam por HTTP:

| Pasta  | O que é | Tecnologias |
| ------ | ------- | ----------- |
| [`api/`](api) | API REST com as regras de negócio | Java 25, Spring Boot 4, Spring Security, JPA/Hibernate, Flyway, PostgreSQL/H2 |
| [`web/`](web) | Site do cliente e painel do dono | Next.js 16, React 19, TypeScript, Tailwind CSS 4, Motion |

![Página inicial](docs/telas/inicio.jpg)

## O que dá para fazer

**Cliente**
- Escolher serviço, barbeiro, dia e horário num passo a passo animado.
- Ver só os horários realmente livres: respeita o expediente, a duração do serviço, a antecedência mínima de 30 min e os horários já marcados.
- Receber um código secreto para consultar ou cancelar o horário (até 2h antes).

**Dono**
- Entrar com e-mail e senha.
- Ver a agenda do dia em colunas por barbeiro, com o total de confirmados, de cancelados e o faturamento previsto.
- Navegar entre os dias, abrir os detalhes de um horário, ligar para o cliente e cancelar.

| Agendamento | Confirmação | Painel do dono |
| --- | --- | --- |
| ![Escolha de horário](docs/telas/agendar.jpg) | ![Tela de confirmação](docs/telas/confirmado.jpg) | ![Painel](docs/telas/painel.jpg) |

## Destaques técnicos

- **Sem horário duplicado, nem com dois cliques ao mesmo tempo.** Ao marcar, a API trava a linha do barbeiro no banco (`SELECT ... FOR UPDATE`), confere de novo se o horário está livre e só então salva. Um teste dispara 10 reservas simultâneas no mesmo horário e confere que exatamente 1 vence.
- **Dinheiro em centavos inteiros** (`4500` = R$ 45,00), para não ter erro de arredondamento.
- **Banco versionado com Flyway**: o esquema e os dados iniciais ficam em arquivos SQL numerados, e o Hibernate só *valida* que as tabelas batem com o código.
- **Erros no padrão RFC 9457 (Problem Details)**, com mensagens em português e erros por campo no formulário.
- **Relógio injetado (`Clock`)**: os testes "congelam" o tempo numa segunda-feira às 8h, então dão sempre o mesmo resultado.
- **Front-end com animações de mola** (spring), entrada em cascata, check que se desenha, contadores animados e respeito a quem prefere menos movimento (`prefers-reduced-motion`).
- **Mesma origem para o navegador:** o Next.js repassa `/api/*` para a API Java, então o cookie de sessão é do próprio site e o CORS não precisa ser aberto.

## Segurança

O resumo fica aqui, e os detalhes em [docs/SEGURANCA.md](docs/SEGURANCA.md).

- Senha guardada com **BCrypt** (nunca em texto). E-mail inexistente e senha errada recebem **a mesma resposta**, para não revelar quem tem conta.
- **Sessão em cookie `HttpOnly` + `SameSite=Lax`** (o JavaScript não lê o cookie) e proteção **CSRF** com token em todo pedido que altera dados.
- **Limite de tentativas por IP** no login e no agendamento (5 por minuto, depois `429`).
- **Bloqueado por padrão**: qualquer rota não listada é negada, e o painel exige o papel `ADMIN`.
- O código do agendamento tem **128 bits aleatórios** (impossível de adivinhar), e a API nunca devolve o telefone completo ao cliente.
- Segredos só por **variável de ambiente** (`.env` fora do Git), e o administrador é criado na primeira inicialização.
- Cabeçalhos de segurança no site (anti-clickjacking, `nosniff`, política de referrer e de permissões).
- **CI no GitHub Actions** roda os testes da API e o lint, os tipos e o build do site a cada push, e o **Dependabot** avisa de atualizações.

## Como rodar na sua máquina

Pré-requisitos: **Java 25** e **Node.js 24**.

**1. API** (porta 8080)

```bash
cd api
cp .env.example .env      # depois edite o .env e troque a senha (mínimo 12 caracteres)
./mvnw spring-boot:run    # no Windows: .\mvnw.cmd spring-boot:run
```

Em desenvolvimento, a API usa um banco H2 num arquivo local (`api/data/`), então não precisa instalar nada. A documentação interativa fica em <http://localhost:8080/swagger-ui.html>.

**2. Site** (porta 3000), em outro terminal

```bash
cd web
npm install
npm run dev
```

Abra <http://localhost:3000>. O painel fica em `/admin`, e o login é o e-mail e a senha que você pôs no `.env`.

**Testes**

```bash
cd api && ./mvnw verify                           # 31 testes da API
cd web && npm run lint && npm run typecheck && npm run build
```

## Rotas da API

| Método | Rota | Quem pode |
| ------ | ---- | --------- |
| `GET` | `/api/offerings`, `/api/barbers`, `/api/shop` | todos |
| `GET` | `/api/availability?date=&barberId=&offeringId=` | todos |
| `POST` | `/api/appointments` | todos (com token CSRF) |
| `GET` / `DELETE` | `/api/appointments/{codigo}` | quem tem o código |
| `POST` | `/api/auth/login`, `/api/auth/logout` | todos |
| `GET` | `/api/auth/me` | logado |
| `GET` | `/api/admin/agenda?date=` | `ADMIN` |
| `POST` | `/api/admin/appointments/{id}/cancel` | `ADMIN` |

## Próximos passos

- Ficha e histórico de cada cliente.
- Cadastro de serviços e barbeiros pelo painel.
- Caixa e comissão por barbeiro, com relatórios do mês.
- Lembrete por WhatsApp/e-mail antes do horário.
- Deploy (site na Vercel, API e PostgreSQL num provedor de nuvem).

## Licença

[MIT](LICENSE). Projeto de portfólio; a barbearia, os barbeiros e os clientes são fictícios.
