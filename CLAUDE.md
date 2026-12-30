# diploma-notification-service

Diploma project: sends the travel planner's emails. Consumes events from Kafka and sends plain-text emails through
Resend's SMTP. No HTTP API, no gateway route, no security: it only listens to Kafka.

Sibling repos in `../`: `diploma-auth-service` (publishes `user-events`), `diploma-plan-service` (publishes
`plan-events`), `diploma-gateway` (docker compose for Kafka and the databases), `diploma-trip-service`,
`diploma-client`.

## Commands

- Compile (the only check to run by default): `./mvnw -q -o compile`
- Run: `./mvnw spring-boot:run` (no web server; needs notification DB on `localhost:9084` and Kafka on
  `localhost:9090` from `../diploma-gateway` compose, and the Resend key).
- `.env` (git-ignored) holds `MAIL_RESEND_KEY` (Resend API key, the SMTP password). Never print or commit it.
  Optional overrides: `KAFKA_BOOTSTRAP_SERVERS`, `MAIL_FROM`.
- Email: Resend SMTP (`smtp.resend.com:587`, STARTTLS, user `resend`). No own domain yet, so the sender is
  `onboarding@resend.dev` and Resend delivers only to the email of the Resend account; with a verified domain, set
  `MAIL_FROM` to an address on it. Mailpit (local catcher) was used and dropped: no self-hosted mail.

## Working rules

- Do not run tests, start the app, or curl endpoints unless explicitly asked. Compile only.
- Questions and opinions get an answer or proposal; change code only on an explicit request.
- Prefer minimal, simple code.
- Never edit a migration that is committed or may have run. Add a new numbered changeset instead. Existing DB data
  does not need preserving (`TRUNCATE` is fine).
- Every table has `created_at` and `updated_at`. No `CHECK` constraints; validation lives in the app.
- Event records in `dto/event` are copies of the producers' records (no shared library); keep them in sync with
  `diploma-auth-service` and `diploma-plan-service` (`dto/event`), including `GenerationStatus` (a copy of the plan
  service's enum).

## Code conventions

- Java 25, Spring Boot 4.1, Spring Kafka, Jackson 3. Tabs, `final` on parameters and locals, Lombok.
- Layers: `listener` (`@KafkaListener`, coordinates the steps of one event) → `service` (interface) + `service/impl`
  → `repository`, and `client/mail` (`MailClient` + `impl`, wraps `JavaMailSender` and the sender address). One
  repository and one service per entity; a service only uses its own repository and calls other domains through
  their services. Services know nothing about events or email.
- Service impls: class-level `@Transactional(readOnly = true)`, `@Transactional` on writing methods.
- Constants in `constant/*Constants`: `KafkaConstants` (topics), `EmailConstants` (subjects and texts only),
  `NotificationConstants` (date format and trip link template used to fill the texts).
- Logs: `"Did something. key={}, key={}"`. Never log email addresses or links with tokens.

## How it works

- Kafka: JSON values with a logical type name in the `__TypeId__` header, keys are the user id. Each side maps the
  name to its own class with `spring.json.type.mapping` in `application.properties` (here
  `userRegistered:…dto.event.UserRegisteredEvent`; the producer maps the same name to its class), so the services keep
  their own packages. Values are read by `JacksonJsonDeserializer` wrapped in `ErrorHandlingDeserializer`, so a message
  that cannot be read goes to the error handler and is skipped instead of failing every poll. A new event: add
  `name:class` on both sides (comma-separated); several types on one topic need a class-level `@KafkaListener` with
  one `@KafkaHandler` per type. Class names in properties are not checked at compile time. Tried and dropped: no type
  headers with a `JacksonJsonMessageConverter` bean (type from the listener's parameter; one type per topic) and
  `spring.json.value.default.type=<class>` per listener. Group
  `diploma-notification-service`, default `auto-offset-reset` (`latest`: events sent before the group's first start
  are not read). Topics are not declared anywhere: the broker
  creates them on first use (`auto.create.topics.enable`, default on; 1 partition).
- Errors: Spring's default `DefaultErrorHandler` (no custom bean, by decision) retries a failed record 9 times without
  delay, then logs it and moves on (no dead letter topic, by decision). Conversion errors are not retried.
- `user-events` → `UserEventListener.onUserRegistered`: skips the event if `NotificationService.isSent(eventId)`,
  saves the recipient (`RecipientService.getOrCreate`, by `user_id`), sends the email with the verification link
  (`MailClient.send`), then records it (`NotificationService.create`). No transaction spans the steps; the order
  is what matters: send first, record after, so a failed send leaves no record and the retry sends again (recording
  first would make the retry skip a never-sent email).
- `plan-events` (`PlanStatusEvent`, type name `planStatusEvent`) → `PlanEventListener.onPlanStatus` (own topic, so a
  method-level listener is enough): skips duplicates like above, skips (logs) users without a recipient row, emails the
  status (one email per event: `GENERATING`, `DONE`, `FAILED`; shown as `GenerationStatus.label`, e.g. "has a new status: Ready") with the
  city, country, dates (`NotificationConstants.DATE_FORMAT`) and a link to the trip page (`notification.client-url` =
  `CLIENT_URL` + `/trips/{tripId}`), then records it as `PLAN_UPDATED`.
- Tables:
  - `recipients(user_id unique, email)`: the user's email, copied from `UserRegisteredEvent` (the auth service owns
    users; plan events carry only the `userId`).
  - `notifications(event_id unique, recipient_id, type)`: one row per sent email. Kafka delivers at least once, so a
    redelivered event (same `eventId`) is skipped. A crash between sending and committing can still send twice.
- Limitations: users registered before this service existed have no recipient row; an email lost on the producer
  side (Kafka down at publish time) is not resent automatically (no outbox; the user can request a new link on the
  auth service's login page, which arrives as another `UserRegisteredEvent`).

## Plans

The project roadmap lives in `../diploma-plan-service/CLAUDE.md` (Plans).
