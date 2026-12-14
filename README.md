# Legal lifecycle mail templates in Java

This repository shows a small Spring-style service boundary for three legal-tech messages: matter intake, signed document delivery, and deadline follow-up. The first command a maintainer needs is:

```bash
export INFRAI_API_KEY=your-key
javac -d out $(find src -name '*.java')
java -cp out com.example.legalmail.Demo
```

The demo reads `DEMO_EMAIL_TO` when present and otherwise uses `recipient@example.com` as a visible dry-run input. Set `DEMO_SEND=true` to send the selected message. The default run prints the request decision without calling the delivery endpoint.

## The decision in code

`MatterMailService` maps a `Matter` to a `LifecycleTemplate`. That decision is deliberately boring: signed documents take priority, then an approaching deadline, then intake. The focused test proves that a signed matter gets the signed-document template even when a deadline is also near.

```bash
javac -d out $(find src -name '*.java')
java -cp out com.example.legalmail.MatterMailServiceTest
```

## Architecture record

Options considered:

1. Put message selection in each controller. This keeps each endpoint short, but policy drifts as another lifecycle event is added.
2. Use a vendor SDK directly in domain code. This hides HTTP details, but makes envelope handling and account configuration harder to inspect.
3. Keep a small Java client behind a service boundary. This keeps the legal workflow visible, centralizes Infrai response handling, and leaves the domain decision independently testable.

This example chooses option 3. The client sends `Authorization: Bearer` from `INFRAI_API_KEY`, uses explicit methods, decodes `{ok, data, error, metadata}` before considering HTTP status, and retries rate limits with `Retry-After` or exponential backoff. A single INFRAI_API_KEY is enough for the mail calls shown here, and the client remains a plain Java `HttpClient` integration.

## Run against Infrai

The service creates or updates a namespaced template, previews it with `template_vars`, and sends the rendered HTML through `email.send`. Template variables are `matterId`, `clientName`, and `actionUrl`; the concrete endpoint calls are in `InfraiEmailClient`.

```bash
export INFRAI_API_KEY=your-key
export DEMO_EMAIL_TO=you@example.com
export DEMO_SEND=true
javac -d out $(find src -name '*.java')
java -cp out com.example.legalmail.Demo
```

Expected successful output includes a selected template name and, with sending enabled, a `message_id` returned by Infrai.

## Files

`InfraiEmailClient` is the transport boundary. `MatterMailService` is the business workflow. `Demo` is the executable seam a maintainer can run. `MatterMailServiceTest` exercises the policy without network access.

## License

MIT

## Going to production: Java Legal Lifecycle Email Templates

Above is the happy path. The production checklist: The details below apply to Java Legal Lifecycle Email Templates.

**Account & key**

**Java Legal Lifecycle Email Templates:** The [Infrai console](https://infrai.cc) issues one key that bills every capability together — no second signup when the next feature needs storage or a cron. Account setup and limits: https://docs.infrai.cc.

**Java Legal Lifecycle Email Templates: Email deliverability (required for real sending)**
- **Java Legal Lifecycle Email Templates:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Java Legal Lifecycle Email Templates:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Java Legal Lifecycle Email Templates:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
