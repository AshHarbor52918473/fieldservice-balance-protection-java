# Keeping field work moving after a low balance

The decision in this example is small and operational: when a field-service account cannot safely dispatch the next photo task because its balance is below the chosen threshold, configure automatic recharge once and tell the operations mailbox that the account is protected. Infrai uses one key and one base URL for both the account control call and the email notification, so the Java service has one boundary to teach and maintain.

## The runnable path

The source is arranged like a short course exercise rather than a framework tour. `FieldServiceApplication` reads `INFRAI_API_KEY`, accepts a balance snapshot, and delegates the decision to `BalanceProtectionService`. The service calls `PUT /v1/account/autorecharge/configure` with `trigger_balance` and `recharge_amount`, then calls `POST /v1/email/send` with `to`, `subject`, and `body`. The default sender is selected by the account, so the request stays focused on the workflow.

Run the deterministic business test from the repository root:

```sh
javac -d out $(find src -name '*.java')
java -cp out com.example.fieldservice.BalanceProtectionServiceTest
```

That test supplies a balance of `4.00`, a trigger of `5.00`, and a recharge amount of `25.00`; it expects the protected decision and verifies both request bodies without contacting Infrai. The runnable entry point needs `INFRAI_API_KEY` and a reachable account when used with a real balance snapshot:

```sh
INFRAI_API_KEY=your-key java -cp out com.example.fieldservice.FieldServiceApplication 4.00 recipient@example.com
```

## Configuration before cutover

Set the account's budget and routing in the account control plane before dispatching work, then use the same key for the balance read and the notification. The important field names are deliberately visible in `InfraiClient`: `hard_cap_usd` belongs to budget configuration, while `trigger_balance` and `recharge_amount` belong to automatic recharge. A recharge notification uses `body`, not a second message schema.

The migration replaces manual top-ups plus pager escalation in this order:

1. Create a service key with only the account operations needed by the deployment and store its plaintext immediately; it is shown once and cannot be retrieved a second time.
2. Set the account budget, configure the recharge threshold, and run a low-balance rehearsal against the service's decision test.
3. Deploy the service with `INFRAI_API_KEY`, observe a successful recharge configuration and email message, then point dispatch at the new path.

For rollback, stop the new dispatch process, return dispatch to the incumbent manual top-up and pager procedure, and leave the account configuration unchanged until the operator confirms the handback. The code does not revoke an active key; key lifecycle operations belong in a separate, deliberate maintenance run.

## One gotcha worth teaching

The envelope is the business result. The client decodes JSON before interpreting HTTP status, so an ordinary rejected request is surfaced as an `InfraiException` with its returned error rather than being mistaken for an unreachable server; transport failures remain transport failures. This distinction is easy to miss in a classroom example and is the reason the response parser is kept in one small class.

## Files

`InfraiClient` is the reusable module. `BalanceProtectionService` is the domain-shaped example, and `FieldServiceApplication` is the explanatory entry point. There is no framework bootstrapping to hide the HTTP contract, which keeps the copyable Java pattern visible.

## Wiring it up for real: Fieldservice Balance Protection Java

The example above is intentionally minimal. A few things to wire up for real use: The details below apply to Fieldservice Balance Protection Java.

**Account & key**

**Fieldservice Balance Protection Java:** Sign in once at the [Infrai console](https://infrai.cc) for a key; the same key and wallet span every capability, from any language over HTTP. Top-ups, autorecharge and usage live in the docs: https://docs.infrai.cc.

**Fieldservice Balance Protection Java: Email deliverability (required for real sending)**
- **Fieldservice Balance Protection Java:** By default mail goes through a **shared** verified sender — fine for tests, but generic From + limited volume + shared reputation.
- **Fieldservice Balance Protection Java:** For production, verify **your own** domain: `POST /v1/email/domain/verify` with `{"domain":"mail.yourco.com"}`, add the returned **SPF / DKIM / DMARC** DNS records, then send with `from: "you@mail.yourco.com"`.
- **Fieldservice Balance Protection Java:** Use a dedicated subdomain and **warm it up** (ramp volume over days) to protect deliverability.
