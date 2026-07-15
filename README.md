# CTN — Concrete Testing Network

Aplicação de controle tecnológico do concreto com backend Java 21/Spring Boot, frontend React/TypeScript e PostgreSQL.

## Execução com Docker

1. Copie `.env.example` para `.env` e ajuste os valores.
2. Valide: `docker compose config`
3. Suba: `docker compose up -d --build`
4. Acesse `http://localhost:3000`.

O backend fica em `http://localhost:8080`; Swagger em `/swagger-ui.html` e health em `/actuator/health`. Os dados ficam no volume nomeado `ctn_postgres_data`; `docker compose down` preserva dados. `docker compose down -v` é destrutivo e remove o volume.

## Arquitetura

`backend` separa controllers, services, repositories, entities, DTOs e tratamento global de erros. O salvamento de um diário e seus ensaios é transacional. MPa é sempre recalculado no servidor usando `BigDecimal`, área de corpo cilíndrico de 100 mm e a maior força entre os ensaios informados. As idades 7, 28 e 60 são classificações manuais do ensaio: não existe agenda automática, espera obrigatória ou regra de cálculo específica por idade.

`frontend` é uma SPA React responsiva com rotas de lançamento, pesquisa e relatórios. A interface usa uma organização compacta, cards de rompimento, tabela densa e menu mobile.

## API

- `POST /api/v1/diarios` — cria diário e ensaios.
- `GET /api/v1/diarios/{data}` — consulta por data ISO.
- `PUT /api/v1/diarios/{id}` — atualiza um lançamento completo.
- `DELETE /api/v1/diarios/{id}` — remove um lançamento completo.
- `GET /api/v1/ensaios?page=0&size=20&notaFiscal=...` — pesquisa paginada.
- `POST /api/v1/calculos/resistencia` — prévia de conversão, recalculada também ao salvar.
- `GET /api/v1/relatorios/resumo?inicio=YYYY-MM-DD&fim=YYYY-MM-DD` — indicadores básicos.
- `GET /api/v1/notas-fiscais?data=YYYY-MM-DD` — contrato provisório; lista vazia ativa o fallback manual.

## Desenvolvimento e testes

Com Node disponível: `cd frontend`, `npm install`, `npm run build`, `npm run lint`, `npm test`.

Com Java/Maven disponível: `cd backend`, `mvn clean verify`. O Dockerfile usa Maven e Java 21 no estágio de build. Testcontainers está configurado para a expansão dos testes de integração PostgreSQL.

