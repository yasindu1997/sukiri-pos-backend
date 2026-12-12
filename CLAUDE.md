# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project

The backend of the Sukiri Hotel POS: a restaurant point-of-sale system covering menu items with ingredient recipes, customers, orders (dine-in, takeaway, delivery), discounts, 80mm bills and kitchen order tickets (KOTs), ingredient stock, and revenue/profit reports. The business time zone is Asia/Colombo.

Stack: Spring Boot 4.2, Java 17, Maven, WAR packaging, Spring Data JPA, MySQL 8.

Related folders (siblings, opened together through `../../sukiri-pos.code-workspace`):
- `../../sukiri-pos/`: the React frontend (separate git repo)
- `../../docs/`: `spec.md` (functional spec) and `architecture.md` (technical design)

**This project is still the generated scaffold** (only `SukiriPosApplication` and `ServletInitializer` exist). Before implementing anything, read `../../docs/spec.md` (requirements with FR-x.y IDs, data model §4, REST API §5, error format §5.7, bill calculation §3.8) and `../../docs/architecture.md` §4 (packages, layering, security, CORS, exceptions). Where the two disagree, `architecture.md` wins; for example, the schema uses Hibernate `ddl-auto=update` + `DataSeeder`, not Flyway.

## Rules (shared by frontend and backend)

- **Branching:** both repos have `main` (stable) and `development` (integration). For each new feature, create a branch from an up-to-date `development` named `feat/feature_name` (e.g. `feat/customer_management`), and merge it back into `development`.
- **Commit history:** keep the history clean and readable in both repos. Make small, focused commits, each a single logical change, with clear messages in Conventional Commits style (e.g. `feat: add customer search`, `fix: correct VAT rounding`). Don't mix unrelated changes in one commit.
- **Currency:** use `Rs.` everywhere a currency appears (UI, bills, KOTs, reports, CSV exports, messages, docs), formatted as `Rs. 1,250.00`. Never use `$`, `LKR` or a bare number for money shown to users. On the backend, this applies to error messages, CSV export headers and values, and bill/KOT data.
- **Frontend UI/UX:** frontend pages use modern UI and UX techniques:
  - a clean, consistent shadcn layout
  - loading, empty and error states
  - toasts and confirmation dialogs
  - inline validation
  - touch-friendly, responsive and accessible controls
  - minimal-click cashier flows

  Backend APIs should support this with consistent `ErrorResponse` bodies and field-level `fieldErrors`.

## Commands

On Windows use `mvnw.cmd` instead of `./mvnw`.
```
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # http://localhost:8080/api
./mvnw test
./mvnw test -Dtest=ClassName                # single test class
./mvnw test -Dtest=ClassName#methodName     # single test method
./mvnw package                               # builds the WAR
```
Requires MySQL on `localhost:3306` (the database `sukiri_pos` is created automatically) and the environment variables `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET`. Secrets stay in environment variables or a git-ignored `application-dev.properties`.

## Architecture (base package `lk.acpt.sukiri_pos`)

- **Strict layering:** `controller` → `dto/{request,response,common}` → `service` (interface) + `service/impl` → `repository` → `entity` (+ `entity/enums`). Other packages:
  - `mapper`: MapStruct, `componentModel = "spring"`
  - `exception`: custom exceptions extending `ApiException` + `GlobalExceptionHandler`
  - `security`: `JwtService`, `JwtAuthenticationFilter`, entry point and access denied handler
  - `config`, `util`, `seed`
- Controllers take and return DTOs only, contain no business logic, and call one service method. Entities never leave the service layer (`spring.jpa.open-in-view=false`). Request DTOs carry Bean Validation annotations that must match the frontend Zod schemas (e.g. phone `^0\d{9}$`).
- **Errors:** services throw custom exceptions (`ResourceNotFoundException` 404, `DuplicateResourceException` 409, `InsufficientStockException` 409, `InvalidOrderStateException` 409, `ApprovalRequiredException` and `InvalidApprovalException` 403, `BusinessValidationException` 400). `GlobalExceptionHandler` converts them to `ErrorResponse { timestamp, status, error, message, fieldErrors }`. Paged lists return `PageResponse<T>`.
- **Security:** stateless JWT (HS256, 12 h, no refresh token; claims `sub`, `uid`, `role`). Roles are `ADMIN` and `CASHIER`, checked with `@PreAuthorize` and `@EnableMethodSecurity`. Only `POST /api/auth/login` and `OPTIONS` are public. CORS is configured once, as a `CorsConfigurationSource` in `SecurityConfig` (origins from `app.cors.allowed-origins`, default `http://localhost:5173`); don't use `@CrossOrigin`.
- **Admin approval:** cashier actions such as large discounts, removing items already sent to the kitchen, and cancel/void carry `approval: {username, password}` in the request body. `AdminApprovalService` checks them (ADMIN callers are approved automatically) and the approving user is stored as `approved_by`.
- **Stock** is ingredient-based. Each item size has a recipe, and stock is deducted when items are **sent to the kitchen**, not at payment. Every change goes through `StockService` as a `stock_movements` row (`PURCHASE`, `SALE`, `SALE_RETURN`, `WASTAGE`, `ADJUSTMENT`). Ingredient quantity and average cost are never set directly. Purchases update a weighted average cost. Order lines snapshot the unit price and unit cost, so reports don't change afterwards.
- **Money** is `BigDecimal`, scale 2, `HALF_UP` (DB `DECIMAL(12,2)`; quantities `DECIMAL(12,3)`; percentages `DECIMAL(5,2)`). Only `PricingService` calculates bill totals, in this order: line discount → order discount → service charge (dine-in only) → delivery fee → VAT on (net + service charge + delivery fee). Spec §3.8.2's worked example must total Rs. 4,543.00; use it as a unit test.
- **Reports** count only `PAID` orders, grouped by payment time. Profit = net sales (after discounts, excluding service charge and VAT) − COGS from the snapshot costs.
- **Concurrency:** service write methods are `@Transactional` (KOT, pay and cancel are each atomic). Use `@Lock(PESSIMISTIC_WRITE)` on `ingredients` and `order_sequences` (daily `ORD-YYYYMMDD-NNNN`), and `@Version` on `Order` and `Ingredient`.
- **Pending dependencies:** `pom.xml` still needs spring-boot-starter-security, spring-boot-starter-validation, jjwt (api, impl, jackson), Lombok, MapStruct and spring-security-test. The annotation processor order must be lombok, then lombok-mapstruct-binding, then mapstruct-processor.
