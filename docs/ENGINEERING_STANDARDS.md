1) Кодын хэв маяг (Java 21 + Spring Boot 3)

Хэлний түвшин: Java 21 (LTS).

Код стиль: Google Java Style (Checkstyle) + .editorconfig (LF, UTF-8, 2-space indent).

Илэрхий байдал: var-ыг богино хүрээнд л ашигла. Null-ээс зайл, Optional-ыг зөвхөн return-д хэрэглэ.

Immutable: Domain model/DTO-г immutable (constructor/records) баримтал.

Lombok: зөвхөн boilerplate багасгахад (@Getter, @RequiredArgsConstructor). @Data-г domain дээр бүү ашигла.

MapStruct: DTO ↔ Domain, JPA Entity ↔ Domain map хийхэд заавал хэрэглэ.

Package layer: api/, application/, domain/, infrastructure/ (Hexagonal/Clean).

Нэршил:

Controller: XxxController, DTO: CreateXxxRequest, XxxResponse

Service (use case): XxxService (public API нь бизнес нэршилтэй)

Repository порт: XxxRepository (domain/ports), JPA хэрэгжилт: JpaXxxRepository (infra)

2) API загвар (REST + OpenAPI)

Path: нэр үгээр (олон тоо) — /api/experts, /api/appointments/{id}.

HTTP codes: 200/201/204/400/401/403/404/409/422/429/5xx.

Алдаа format: RFC-7807 Problem+JSON (type, title, status, detail, instance).

Pagination: page, size, sort; X-Total-Count header + Link (RFC 5988).

Идэмпотент: бичилт дагалдах урсгалд Idempotency-Key header дэмж.

Versioning: URL-д v1 бүү хий — semantic version release-ээр API contract-аа барь; breaking өөрчлөлт гарвал /v2.

OpenAPI: springdoc /swagger-ui.html; examples/schemas заавал.

HATEOAS/ETag: cache-тэй нөөцөд ETag дэмж.

3) Security (OWASP ASVS-тай нийцүүл)

Stateless: JWT Bearer (HS256 эсвэл RS256). Access 15–30 мин, Refresh 14–30 хоног.

RBAC: ROLE_STUDENT/ROLE_EXPERT/ROLE_ADMIN; endpoint-д method security (@PreAuthorize).

Input validation: Bean Validation (@NotBlank, @Email, @Pattern).

Output encoding: Jackson secure defaults.

CORS: зөвхөн итгэмжлэгдсэн origin (dev: localhost), method/header-аа whitelist.

Secrets: .env/Vault; repo-д бүү commit хий.

Logging: PII/JWT/парол бүү логлож, headers-ийг масклах.

Rate limit: Reverse proxy эсвэл Redis-ээр token bucket (X-RateLimit-* headers).

Headers: X-Content-Type-Options: nosniff, Referrer-Policy: no-referrer, Content-Security-Policy (UI-д).

4) Persistence (Postgres + Flyway + JPA)

Миграци: Flyway V1__init.sql, V2__*.sql — DDL зөвхөн Flyway-гаар.

Индекс: хайлтын талбаруудад btree/gin (jsonb).

JPA: open-in-view=false; N+1-ээс зайл (fetch graph/spec).

Төрөл: uuid (DB-ийн талд), мөнгө/үнэ NUMERIC(12,2).

Transaction boundary: application layer-ийн public use case дээр л @Transactional.

Soft delete (хийвэл): deleted_at + partial index.

5) Observability (Logs + Traces + Metrics)

Logging: JSON формат (logback), correlation id (X-Request-Id).

Tracing: OpenTelemetry (otlp exporter).

Metrics: Micrometer + Prometheus (/actuator/prometheus).

Health: /actuator/health, /actuator/info; readiness/liveness probe-ууд.

6) Тестийн пирамид

Unit (Domain/Application): 60–70%

Slice (WebMvc/DataJpa): 20–30%

Integration (Testcontainers): 10–20%

Coverage босго: 80% (business-critical багцуудад 90%+).

Fixture: Test Data Builder; хуурамч цаг/ID (Clock/IdProvider интерфэйс).

7) Git & PR ёс зүй

Branching: main (protected) + feat/*, fix/*, chore/*.

Conventional Commits: feat:, fix:, refactor:, test:, docs:, chore:.

PR Template: Scope, What/Why, Screenshots (API contract change бол OpenAPI diff).

Review checklist:

Архитектурын давхарга зөрчөөгүй юу?

Null/Optional/validation зөв үү?

Transactional хүрээ зөв үү?

Query N+1/индекс асуудалгүй?

Алдаа формат RFC-7807-д нийцэж байна уу?

Лог/секрет/PII алдагдах эрсдэлгүй?

8) Coding rules — хурдад чиглэсэн мини дүрмүүд

open-in-view=false (N+1-ийг хоригло, service-дээ fetch graph/Spec).

MapStruct (reflection-гүй mapping).

@Transactional зөвхөн use case public method.

Null-гүй: Optional зөвхөн return.

Validation: DTO дээр, бизнес дүрмийг Application layer-т.

Feature flags: ачаалал ихтэй feature-үүдийг аажмаар асаах.


9) Load test — “хурд”-аа шинжилж баталгаажуулах

k6 жишээ (experts list / appointments create):

import http from 'k6/http'; import { check, sleep } from 'k6';
export let options = {
  vus: 100, duration: '2m',
  thresholds: { http_req_duration: ['p(95)<150','p(99)<400'] }
};

export default function () {
  let r = http.get('http://localhost:8080/api/experts?page=0&size=20');
  check(r, { 'status 200': (res) => res.status === 200 });
  sleep(1);
}

CI-д smoke (vus=5, 30s), staging-д real (vus=100–300).
