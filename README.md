# CTN — Concrete Testing Network

Sistema de controle tecnológico do concreto para lançamentos diários, ensaios, parâmetros de resistência, pesquisas e relatórios.

## Stack

- Java 21 e Spring Boot 3.4;
- Spring Web, Spring Data JPA, Hibernate e Bean Validation;
- PostgreSQL 16 e Flyway;
- Actuator e OpenAPI/Swagger;
- React 19, TypeScript, Vite, React Router e Axios;
- Vitest, React Testing Library e Testcontainers;
- Docker Compose.

## Execução com Docker

Pré-requisito: Docker Desktop com Docker Compose.

No PowerShell: `Copy-Item .env.example .env`, `docker compose config` e `docker compose up -d --build`.

No Linux/macOS: `cp .env.example .env`, `docker compose config` e `docker compose up -d --build`.

Endereços locais:

- Aplicação: http://localhost:3000
- API: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Health: http://localhost:8080/actuator/health

Use `docker compose ps` para verificar os serviços e `docker compose logs -f ctn-backend` para acompanhar o backend.

`docker compose down` preserva o volume `ctn_postgres_data`. `docker compose down -v` é destrutivo e remove os dados do banco.

## Variáveis de ambiente

Copie `.env.example` para `.env`. O arquivo `.env` não deve ser versionado.

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `FRONTEND_PORT` | `3000` | Porta do frontend |
| `BACKEND_PORT` | `8080` | Porta da API |
| `POSTGRES_PORT` | `5432` | Porta local do PostgreSQL |
| `POSTGRES_DB` | `ctn` | Nome do banco |
| `POSTGRES_USER` | `ctn_user` | Usuário do banco |
| `POSTGRES_PASSWORD` | `change_me` | Senha local do banco |
| `SPRING_PROFILES_ACTIVE` | `docker` | Perfil Spring |
| `SPRING_FLYWAY_ENABLED` | `true` | Ativa migrations |
| `VITE_API_BASE_URL` | `/api` | Base da API no frontend |

## Arquitetura

`ctn-frontend` (Nginx) → `ctn-backend` (Spring Boot) → `ctn-db` (PostgreSQL).

O frontend é uma SPA independente. O backend concentra validação, transações e cálculos. O banco é acessado internamente pelo host `ctn-db` e persiste os dados no volume `ctn_postgres_data`.

No backend, `controller` contém endpoints, `service` contém regras de negócio, `repository` contém persistência, `domain` contém entidades e enums, `dto` contém contratos e `exception` contém o tratamento global de erros.

No frontend, `pages` contém as telas, `components` contém componentes reutilizáveis e específicos, `api` contém o cliente Axios, `types` contém contratos TypeScript e `styles.css` contém os estilos responsivos.

## Funcionalidades

### Lançamento diário

Registra data, temperaturas, chuva, nota fiscal, anexo, compressões em kN e MPa calculado automaticamente. Cada linha possui ações de editar, salvar e excluir e a tela é responsiva.

As idades 7, 28 e 60 são classificações manuais. Não existe agenda automática nem regra de cálculo diferente por idade.

### Cálculo de resistência

O backend usa `BigDecimal` e sempre recalcula o resultado com a configuração ativa:

`área_mm² = π × diâmetro_mm² ÷ 4`; `fator_divisor = área_mm² ÷ 1000`; `MPa = força_kN ÷ fator_divisor`.

Para 10 cm e 279 kN: área `7853,981634 mm²`, fator `7,85398163` e resultado final aproximado de `35,52 MPa`.

Cada ensaio mantém um snapshot dos parâmetros usados. Alterar a configuração não recalcula históricos.

### Parâmetros de resistência

A tela fica em `Configurações > Parâmetros de Resistência`. Permite configurar diâmetro, altura, unidades, casas decimais, arredondamento, vigência, situação ativa e configuração padrão, além de simular o cálculo.

## API REST

Datas usam `YYYY-MM-DD`.

| Método | Endpoint | Descrição |
| --- | --- | --- |
| `POST` | `/api/v1/diarios` | Cria diário e ensaios |
| `GET` | `/api/v1/diarios/{data}` | Consulta por data |
| `PUT` | `/api/v1/diarios/{id}` | Atualiza lançamento |
| `DELETE` | `/api/v1/diarios/{id}` | Remove lançamento |
| `PATCH` | `/api/v1/diarios/{id}/reabrir` | Reabre lançamento fechado |
| `GET` | `/api/v1/ensaios?page=0&size=20&notaFiscal=NF-001` | Pesquisa paginada |
| `GET` | `/api/v1/relatorios/resumo?inicio=2026-01-01&fim=2026-01-31` | Resumo do período |
| `GET` | `/api/v1/notas-fiscais?data=2026-01-01` | Contrato provisório de NF |
| `POST` | `/api/v1/calculos/resistencia` | Prévia de cálculo |
| `GET` | `/api/v1/parametros-resistencia` | Lista parâmetros |
| `GET` | `/api/v1/parametros-resistencia/ativo` | Parâmetro padrão ativo |
| `GET` | `/api/v1/parametros-resistencia/{id}` | Consulta parâmetro |
| `POST` | `/api/v1/parametros-resistencia` | Cria parâmetro |
| `PUT` | `/api/v1/parametros-resistencia/{id}` | Atualiza parâmetro |
| `PATCH` | `/api/v1/parametros-resistencia/{id}/ativar` | Ativa parâmetro |
| `PATCH` | `/api/v1/parametros-resistencia/{id}/inativar` | Inativa parâmetro |
| `PATCH` | `/api/v1/parametros-resistencia/{id}/definir-padrao` | Define padrão |
| `POST` | `/api/v1/parametros-resistencia/simular` | Simula cálculo |

Filtros atuais de ensaios: `dataInicial`, `dataFinal`, `notaFiscal`, `page` e `size`.

Erros de validação retornam `fieldErrors` com o campo e a mensagem para o frontend destacar o controle correto.

## Banco e migrations

As migrations ficam em `backend/src/main/resources/db/migration`:

- `V1__create_tables.sql`;
- `V2__create_parametro_resistencia_and_snapshot.sql`;
- `V3__add_nota_fiscal_anexo.sql`;
- `V4__initialize_optimistic_versions.sql`.
- `V5__create_historico_diario.sql`;
- `V6__add_status_diario.sql`.

O Hibernate usa `validate`; alterações de schema devem ser feitas pelo Flyway.

## Build e testes

Frontend: entre em `frontend` e execute `npm install`, `npm run lint`, `npm test` e `npm run build`.

Backend: entre em `backend` e execute `mvn clean verify`.

Docker: execute `docker compose config`, `docker compose build`, `docker compose up -d` e `docker compose ps`.

Para reconstruir um serviço: `docker compose up -d --build ctn-backend` ou `docker compose up -d --build ctn-frontend`.

## Troubleshooting

Se o backend não ficar saudável, verifique `docker compose logs -f ctn-backend` e `docker compose logs -f ctn-db`. A conexão entre containers usa `ctn-db`, nunca `localhost`.

Para reconstruir sem cache, execute `docker compose down`, `docker compose build --no-cache` e `docker compose up -d`.

## Limitações conhecidas

- A API real de notas fiscais depende de URL e contrato externos; o endpoint atual retorna lista vazia para permitir preenchimento manual.
- O lançamento persiste o nome do arquivo anexado. O armazenamento binário do documento ainda é uma evolução futura.
- Autenticação e autorização completas ainda não estão implementadas na rota administrativa.
- Exportação de relatórios ainda não está disponível.
