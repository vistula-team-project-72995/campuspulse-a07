# CampusPulse: Supabase and Java REST + SQL - presentation script

Target: advanced A07 Challenge presentation. Speaker narration is generated from the same notes stored in the PowerPoint.

## Slide 1: CampusPulse: two backend paths for one campus workflow

Start with the invariant, then trace how each layer contributes. A campus events board is a useful comparison because it has public reads, authenticated writes, ownership rules, relational records, and a visible result after a change. The project is called CampusPulse. We will trace the same event-and-RSVP workflow through two implementations: a browser using Supabase services directly, and a browser calling a Java REST API backed by SQL.

For the CampusPulse walkthrough, keep this concrete case in mind. A07 asks us to compare the BaaS way of composing a backend with a custom backend path. The question is not which product is universally better. We will name the responsibilities, examine trust boundaries and failure modes, and use the same domain behavior to make the tradeoffs testable.

Now compare the A07 paths rather than treating the tools as interchangeable. The course guide describes a Challenge-level presentation as a substantial technical treatment, not a guaranteed grade. We target its depth with implementations, schema and authorization analysis, automated checks, and an evidence-led walkthrough. A lecturer assigns a grade after evaluating the actual work and submission.

A careful technical explanation also names the failure mode. The project materials identify Tughanbulut Kurtulush and Umud Kalbizada as equal contributors, as the team confirmed. No claim is made here that a particular student authored a specific source file or implemented a particular feature. Both presenters will explain both architecture paths and their evidence.

To verify the claim, connect it to observable evidence. As we go, keep one test in mind: can a signed-in student create an event, another student RSVP once, reload the page, and see the durable result? We will answer that question twice, then compare how each architecture enforces the rules.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 2: A07 Challenge scope and grade-five evidence

Keep the same user and same data in view as we compare. For CampusPulse, our vertical slice includes event listing, event creation and editing by the owner, RSVP creation and cancellation, and reload persistence. The two paths share user-facing behavior and domain rules, so we can compare architecture without changing the product requirement halfway through.

For the CampusPulse walkthrough, keep this concrete case in mind. The grade-five target means evidence should be reproducible and specific: schema and SQL, one real authorization boundary, meaningful tests, screenshots or a recorded walkthrough, and a comparison that discusses measured or observed behavior. These are preparation criteria, not a promise of any particular grade or approval.

Now compare the A07 paths rather than treating the tools as interchangeable. A weak scope check would say only that a tool is connected. A stronger account names the policy, data constraint, request route, test that exercises it, and resulting status or row. Avoid replacing implementation evidence with a list of framework terms.

A careful technical explanation also names the failure mode. At each later section, map the idea to an artifact in this package: migration, Java source, test, diagram, or presentation note. If a capability is explained but has not been run, label it as a design or test plan rather than implying it was demonstrated.

To verify the claim, connect it to observable evidence. For a07 challenge scope and grade-five evidence, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Same workflow implemented on two backend paths; PostgreSQL schema, relations, constraints and seed data; Authorization tests and API tests; Reproducible local setup and end-to-end walkthrough.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 3: Learning goals: trace, compare, verify

Notice which part of the system can actually enforce this rule. For example, pressing RSVP should produce an HTTP request or a Supabase data operation, identify the signed-in user, pass authorization checks, insert one row, and update the interface only after success. This chain gives us a practical way to discuss code without treating a screenshot as proof of every backend claim.

For the CampusPulse walkthrough, keep this concrete case in mind. The same method works for both implementations. The Supabase version delegates parts of the API and identity platform to Supabase, while the Java version exposes our own controller and service. Both still depend on PostgreSQL constraints and on policy that blocks unauthorized changes.

Now compare the A07 paths rather than treating the tools as interchangeable. When troubleshooting, locate the first boundary whose observed result differs from the intended behavior. If no request was sent, inspect the component. If a request returns 401 or 403, inspect identity and policy. If it returns success but the reload loses the row, inspect persistence and query conditions.

A careful technical explanation also names the failure mode. A useful answer to a reviewer includes the operation, the identity, the expected status or row, and the artifact used to verify it. We will apply that format in the walkthrough and in the test discussion, so conclusions remain easy to reproduce.

To verify the claim, connect it to observable evidence. For learning goals: trace, compare, verify, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Follow one user action across each system; Separate UI state from durable state; Compare where policy runs and how it is tested; State what evidence supports each conclusion.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 4: Product requirement: a small but relational campus board

The example makes the boundary visible; the test makes it checkable. The user journey starts with reading the public event board. A signed-in student publishes a workshop, sees it in the list, and can edit or remove it. A different student opens the same event and reserves a place by creating one RSVP. Cancelling removes that relationship but leaves the event intact.

For the CampusPulse walkthrough, keep this concrete case in mind. A shared requirement lets us compare direct Supabase access with Java REST meaningfully. Both versions use the same core columns and business invariant: one RSVP per attendee per event. The API shape differs, and the security implementation differs, but the durable domain remains aligned.

Now compare the A07 paths rather than treating the tools as interchangeable. A design trap is putting the RSVP list on the event row as a comma-separated string. That makes uniqueness, ownership, query filtering, and deletion behavior fragile. A separate relationship table with a composite unique constraint expresses the rule directly in PostgreSQL.

A careful technical explanation also names the failure mode. We can verify the requirement by querying the database after each action and reloading the browser. The UI is not the source of truth: the durable event and RSVP rows are. This distinction will recur when we discuss optimistic updates, realtime, and API responses.

To verify the claim, connect it to observable evidence. For product requirement: a small but relational campus board, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Public event list and detail; Owners create, edit and delete events; Students RSVP once and may cancel; Every successful change survives a reload.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 5: Two implementations, one request path comparison

This is a design decision with a concrete operational consequence. A create-event action makes the contrast concrete. In the direct path, the browser submits a row containing allowed event fields and an owner identity supplied from the current auth session; the database policy checks that identity. In the Java path, the browser submits a DTO, and the service derives the owner from the authenticated principal instead of trusting an owner field in the JSON.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase reduces the amount of custom server code and provides managed Auth, REST, and realtime components. The Java path gives the team more control over API shape, orchestration, and application policy, but also makes the team responsible for operating those layers. Neither path removes the need to model SQL carefully.

Now compare the A07 paths rather than treating the tools as interchangeable. Do not confuse a direct browser request with a request that bypasses security. A direct client can be safe when public configuration is restricted and RLS is correct. Conversely, routing through Java does not guarantee safety if the controller trusts client-supplied identity or the database lacks constraints.

A careful technical explanation also names the failure mode. Follow one request in the network panel and then inspect the database row or API test. Our diagram shows the calls and trust boundaries; the remaining slides examine each one in detail and use the same feature to compare behavior.

To verify the claim, connect it to observable evidence. For two implementations, one request path comparison, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Browser → Supabase Auth and generated REST → PostgreSQL; Browser → Spring controller → service → repository → SQL; Shared domain and UI journey; Different trust and maintenance boundaries.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 6: Relational schema: events and RSVPs

Start with the invariant, then trace how each layer contributes. When a student RSVPs, the application inserts a relationship row rather than copying the event title or attendee email into a second place. A later event title correction therefore appears through the relationship query without denormalized RSVP copies becoming stale. Foreign keys stop an RSVP from pointing at a nonexistent event or user.

For the CampusPulse walkthrough, keep this concrete case in mind. The schema belongs to PostgreSQL in both variants. Supabase exposes a generated API over it, while Java code reaches it through repositories and SQL mappings. The database-level unique constraint is deliberately shared so neither application can accidentally permit duplicates because of a race between two browser requests.

Now compare the A07 paths rather than treating the tools as interchangeable. A tempting client-only check is to fetch the RSVP list, see no matching event, and then insert. Two simultaneous tabs can both observe no row and both attempt the insert. Only the unique constraint is atomic across those requests; the losing request must be translated into a useful already-registered result.

A careful technical explanation also names the failure mode. Inspect the migration for the primary keys, foreign keys, checks, and unique constraint. Then try the same RSVP twice and verify that the database has at most one row. The next sections will show how the application layer presents that invariant.

To verify the claim, connect it to observable evidence. For relational schema: events and rsvps, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: events.id is a UUID primary key; rsvps.event_id references events.id; rsvps.attendee_id references auth.users.id; Unique(event_id, attendee_id) prevents duplicate RSVP.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 7: Trust boundaries and ownership

Keep the same user and same data in view as we compare. For a new event, the Supabase client uses its current session token and the database policy compares created_by with auth.uid. In the Java variant, Spring Security authenticates the request and passes a principal to the controller; the service persists auth.getName as owner. Both paths tie the action to the verified caller.

For the CampusPulse walkthrough, keep this concrete case in mind. The direct path reduces custom API code but moves authorization into PostgreSQL policies that must be correct and tested. The Java path gives a centralized service check and custom API response but still needs database constraints and careful query filtering. Security is a property of the full path, not of a product label.

Now compare the A07 paths rather than treating the tools as interchangeable. Never accept a creator ID from the form as authority. An attacker can replace it with another user's identifier. Also avoid embedding a Supabase service-role key in the frontend; a privileged key would bypass the intended RLS protection if exposed.

A careful technical explanation also names the failure mode. To verify ownership, create an event as account Alice, authenticate as Bob, and attempt update and delete. The expected result is a denial and an unchanged row. Repeat in both variants, and inspect the actor identity used by the policy or service.

To verify the claim, connect it to observable evidence. For trust boundaries and ownership, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Browser inputs are untrusted; Identity comes from a verified auth context; Database policy protects every direct operation; Java derives owner from Authentication.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 8: Workflow contract and state transitions

Notice which part of the system can actually enforce this rule. The application should display a pending state while saving, prevent an accidental double click, and show success only after the backend confirms the mutation. On reload, it fetches records again, which demonstrates persistence rather than relying on an in-memory array kept in the same tab.

For the CampusPulse walkthrough, keep this concrete case in mind. Both backends can support this contract, but the error surface is different. Supabase returns structured error objects from its client library. Java returns HTTP statuses and a JSON problem payload. The UI should map each into a clear message without confusing the user with SQL or stack traces.

Now compare the A07 paths rather than treating the tools as interchangeable. If the interface optimistically adds a row and never reconciles a failed write, it can show an event that does not exist. If the client retries a non-idempotent operation after a timeout, it can create duplicates unless the operation has an idempotency strategy or database constraint.

A careful technical explanation also names the failure mode. For a reproducible demo, reset the local database, start from the seed state, perform create, RSVP, cancel, reload, and compare the rows. Capture the request and final state so the workflow contract is evidenced rather than merely described.

To verify the claim, connect it to observable evidence. For workflow contract and state transitions, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Draft → submit → persisted event; Open event → RSVP → one relationship row; Cancel RSVP → row removed, event retained; Reload reads durable state again.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 9: What Backend-as-a-Service actually supplies

The example makes the boundary visible; the test makes it checkable. CampusPulse can issue a select from the browser without first writing a Java controller for the list endpoint. Supabase exposes the table through its API and applies the current request context. That shortens the initial implementation path, while the team still writes migrations, policies, and client behavior.

For the CampusPulse walkthrough, keep this concrete case in mind. BaaS moves some operational responsibility to the provider, such as service orchestration and managed infrastructure. It does not outsource product ownership: the team decides what data exists, who can read or mutate it, what counts as a valid RSVP, and how failures appear to users.

Now compare the A07 paths rather than treating the tools as interchangeable. A common misunderstanding is to treat generated CRUD as a complete domain backend. CRUD does not automatically implement capacity limits, moderation workflows, payment invariants, or a complex multi-table transaction. Those rules may need a database function, edge function, or separate custom service.

A careful technical explanation also names the failure mode. When evaluating a BaaS feature, identify the exact service, its public interface, and the rule enforced at the database. Do not write that a provider feature is present in CampusPulse unless it is configured and demonstrated in the included project.

To verify the claim, connect it to observable evidence. For what backend-as-a-service actually supplies, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Managed PostgreSQL and generated REST endpoints; Authentication, storage and realtime services; Client libraries and local development tooling; The application still owns data design and policy.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 10: Supabase service boundary and request lifecycle

This is a design decision with a concrete operational consequence. For an RSVP insert, the browser calls the client library with event_id. Supabase sends the request to its data API. PostgreSQL sees the authenticated user claim and checks the insert policy that attendee_id must equal auth.uid. If allowed, it inserts the row; otherwise it returns a denied operation.

For the CampusPulse walkthrough, keep this concrete case in mind. Because the browser talks to a generated API, there is no custom CampusPulse Java controller on this path. This makes request tracing shorter, but means the database policy is the decisive authorization boundary for table operations. The client interface itself is not a security barrier.

Now compare the A07 paths rather than treating the tools as interchangeable. If policy is missing, a table may be exposed according to grants; if policy is too restrictive, a legitimate insert may look like an empty or denied result. Avoid diagnosing from UI behavior alone; inspect the request status, response body, and database policy.

A careful technical explanation also names the failure mode. The migration and RLS tests should be read alongside a network trace. The request tells us what was attempted, the policy explains the allow or deny decision, and the resulting row establishes whether the data changed.

To verify the claim, connect it to observable evidence. For supabase service boundary and request lifecycle, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: supabase-js reads public project configuration; Access token accompanies authenticated operations; API gateway resolves request and database role; PostgreSQL evaluates grants and RLS policies.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 11: Generated REST over PostgreSQL

Start with the invariant, then trace how each layer contributes. The public event board can request rows ordered by starts_at. An owner editing one event can filter by its UUID, but filtering by ID does not prove ownership; the RLS policy must also check created_by. This distinction separates query convenience from authorization.

For the CampusPulse walkthrough, keep this concrete case in mind. A custom Java API can present a narrower domain-specific route such as POST /api/events/{id}/rsvp rather than exposing table operations. That can clarify intent and centralize orchestration. The generated Supabase API is faster to compose but makes the relational shape more visible to the client.

Now compare the A07 paths rather than treating the tools as interchangeable. Overfetching every column is unnecessary and may expose more data than the view needs. Also remember that a client-side filter changes the requested result set but never serves as a row-access policy.

A careful technical explanation also names the failure mode. Compare the select and mutation calls in app.js with the SQL policies. Each query should have an explicit purpose, and each user-visible result should be compatible with what a role can actually read.

To verify the claim, connect it to observable evidence. For generated rest over postgresql, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Tables map to resource endpoints; Filters express query conditions; HTTP methods represent CRUD operations; RLS narrows each request to permitted rows.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 12: JWT claims carry a verified user context

Keep the same user and same data in view as we compare. Suppose a student signs in and posts an RSVP. The request token identifies the student, and the policy compares that subject to attendee_id. In the Spring version, the security filter constructs an Authentication principal; the service uses its name rather than an attendee ID from the JSON body.

For the CampusPulse walkthrough, keep this concrete case in mind. Authentication answers who is calling. Authorization decides whether that user may read or mutate the specific row. A valid token does not imply ownership of every event. Both implementations need operation-specific checks beyond establishing a session.

Now compare the A07 paths rather than treating the tools as interchangeable. Do not decode a token in frontend code and trust its text without server verification. Do not log full tokens. A stale token can expire between page load and a later mutation, so the client must handle a renewal or reauthentication path without claiming that the operation succeeded.

A careful technical explanation also names the failure mode. Check the authenticated identity with a safe current-user endpoint or client session, then attempt an owner and non-owner mutation. The expected evidence is a verified principal plus an authorization result, not a user ID typed into a form.

To verify the claim, connect it to observable evidence. For jwt claims carry a verified user context, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Access tokens identify a subject and expiry; Supabase maps the subject to auth.uid(); The Java demo maps Authentication to an owner; Authorization remains a separate decision.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 13: Row Level Security policies as database authorization

Notice which part of the system can actually enforce this rule. CampusPulse allows public reading of event rows. Creating an event requires created_by to equal auth.uid. Editing or deleting requires the existing event to belong to the caller, and the updated row must still retain that owner. RSVP reads and cancellations are limited to the caller's own attendee_id.

For the CampusPulse walkthrough, keep this concrete case in mind. This database-level enforcement protects direct table API calls, including a request made outside the intended UI. In a Java-only design, a service check can also enforce ownership, but a database policy remains useful defense in depth if other clients can access the same tables.

Now compare the A07 paths rather than treating the tools as interchangeable. A policy mistake can be subtle. An UPDATE policy with a correct USING clause but a permissive or missing WITH CHECK may allow ownership transfer. A policy for SELECT alone does not grant INSERT. Grants and policies are separate layers and both should be inspected.

A careful technical explanation also names the failure mode. Use tests with two distinct authenticated users and exercise each operation. Verify both the allowed owner's result and the forbidden non-owner result, including that the database row remains unchanged after denial.

To verify the claim, connect it to observable evidence. For row level security policies as database authorization, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: SELECT policy controls visible rows; INSERT policy uses WITH CHECK; UPDATE uses row visibility and new-row checks; DELETE policy controls removable rows.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 14: RLS policy evaluation: grants, roles and predicates

The example makes the boundary visible; the test makes it checkable. The CampusPulse migration grants public SELECT on events, but only authenticated roles receive event mutation grants. Policies further constrain writes to the authenticated owner. RSVP rows are restricted to authenticated users, with each row tied to the current identity.

For the CampusPulse walkthrough, keep this concrete case in mind. This model is more explicit than assuming that a hidden button protects data. It also makes database configuration part of the application threat model. The direct BaaS path depends on it for every table operation; a custom REST layer may centralize checks but should still keep database invariants.

Now compare the A07 paths rather than treating the tools as interchangeable. Disabling RLS during development can hide missing policies, while a privileged server key may bypass them and create a false sense of success. Keep local verification aligned with the actual client role, and do not run the frontend with a service-role key.

A careful technical explanation also names the failure mode. Inspect both grants and policy definitions, then test through the same publishable key and user session the browser uses. A SQL test that runs as database owner alone is not sufficient evidence for client authorization.

To verify the claim, connect it to observable evidence. For rls policy evaluation: grants, roles and predicates, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: SQL grants allow an operation class; RLS policies filter rows for that role; The request role and auth claim must align; Default-deny behavior needs deliberate testing.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 15: Schema constraints protect durable invariants

This is a design decision with a concrete operational consequence. A user can bypass a browser form with a manual HTTP call. The same row should still fail if a title is blank or a category falls outside the supported list. A second RSVP for the same person and event should also fail atomically at the database, even if two requests arrive almost simultaneously.

For the CampusPulse walkthrough, keep this concrete case in mind. The Java service checks request fields early and translates database outcomes into HTTP results; the Supabase path receives database errors from the API. In both paths, the database owns the final durable constraint so alternative clients cannot weaken it.

Now compare the A07 paths rather than treating the tools as interchangeable. Constraints are not a substitute for friendly form validation. A raw SQL error can be confusing or reveal implementation detail. The frontend and server should translate known constraint violations into safe user-facing messages without hiding unexpected errors during diagnosis.

A careful technical explanation also names the failure mode. Run invalid-input cases through both clients and inspect the database afterward. Confirm no partial row was stored. For duplicates, assert there is one persisted relationship and a clear response to the second attempt.

To verify the claim, connect it to observable evidence. For schema constraints protect durable invariants, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: NOT NULL prevents incomplete records; CHECK validates bounded text and categories; Foreign keys maintain entity relationships; Unique constraints enforce one RSVP per user.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 16: Indexes and query shape

Start with the invariant, then trace how each layer contributes. The event board needs event summary fields, not every RSVP identity or every stored column. A query should select only the values the card renders. If the detail view later displays an RSVP count, a grouped query or safe aggregate can avoid sending personal RSVP rows to every visitor.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase exposes filters that resemble SQL conditions, while the Java repository can name a query method or define a tailored query. Both should be judged by the actual query plan and data returned, not by whether the API call looks concise.

Now compare the A07 paths rather than treating the tools as interchangeable. Too many indexes slow writes and consume space. A low-selectivity column may not benefit from a standalone index. Conversely, an unbounded query can return too many events and make both network latency and rendering worse.

A careful technical explanation also names the failure mode. For the current small demo, verify the expected ordering and role behavior. For larger data, capture EXPLAIN ANALYZE with representative rows and describe the measured plan. Do not claim a performance improvement without a workload and result.

To verify the claim, connect it to observable evidence. For indexes and query shape, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Order public events by start time; Index common filter and ownership columns; Avoid fetching all RSVP details for each card; Use EXPLAIN when scale warrants it.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 17: Authentication flow and session lifecycle

Keep the same user and same data in view as we compare. On the Supabase path, a successful login lets the app show the create-event controls and submit an owner-bound insert. On the Java path, the browser sends credentials to the local API; Spring Security authenticates them, then the controller uses the principal for changes. Public event reads remain available according to each configuration.

For the CampusPulse walkthrough, keep this concrete case in mind. These are deliberately different identity mechanisms but serve the same scenario. A production Java API would normally integrate a managed identity provider or issue and validate an appropriate token; local demo credentials are not production authentication guidance.

Now compare the A07 paths rather than treating the tools as interchangeable. A sign-out that only hides controls but leaves a stale token in a request header can produce confusing results. A failed credential request should not be mistaken for an application 403, and passwords must never be embedded in the frontend source or committed as real user secrets.

A careful technical explanation also names the failure mode. Test a successful login, a bad password, a protected write without a session, and sign-out. Verify the browser's visible state and the actual server response, and keep demonstration credentials clearly scoped to local-only use.

To verify the claim, connect it to observable evidence. For authentication flow and session lifecycle, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Sign-up and sign-in establish a session; Session token accompanies protected requests; Sign-out clears local identity state; Expired sessions need a recoverable path.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 18: Realtime updates: useful notification, not durable truth

Notice which part of the system can actually enforce this rule. If a second student has the event board open, a committed event insert can prompt a refresh or an update to the local event list. The client should unsubscribe when the view is disposed and recover after a network reconnect. It should not assume that every notification arrives exactly once.

For the CampusPulse walkthrough, keep this concrete case in mind. The direct Supabase version has a built-in realtime option. The Java REST version in this package uses explicit fetches after mutations; a production custom API could add WebSockets or a message broker, but that is a separate operational and consistency choice.

Now compare the A07 paths rather than treating the tools as interchangeable. A realtime event can be duplicated, delayed, or missed while disconnected. Blindly appending every notification can show duplicate cards. A robust handler uses stable IDs and reconciles state with the authoritative query after reconnect or ambiguous delivery.

A careful technical explanation also names the failure mode. Demonstrate the realtime setting only if the local service is running and the change is observed. Otherwise present it as an architecture extension and verify the core persisted CRUD path independently.

To verify the claim, connect it to observable evidence. For realtime updates: useful notification, not durable truth, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Subscribe to event row changes; Refresh or reconcile authoritative rows; Handle duplicate and reconnect events; The database remains the source of truth.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 19: Data change subscriptions and publication configuration

The example makes the boundary visible; the test makes it checkable. A public event insert is suitable for the public event board, while attendee-specific RSVP changes should not be broadcast indiscriminately. If an event's description changes, the listener can refresh that row; if a private RSVP changes, only the relevant user should receive or query it.

For the CampusPulse walkthrough, keep this concrete case in mind. The Java version has no realtime channel in this challenge slice. That omission is useful in the comparison: the feature is not free just because a REST API exists. It requires a push transport, connection lifecycle, and a policy for missed messages.

Now compare the A07 paths rather than treating the tools as interchangeable. A subscription registered on every render without removing older listeners causes duplicated callbacks and resource leaks. A broad wildcard subscription can increase traffic and expose too much activity metadata.

A careful technical explanation also names the failure mode. Inspect publication membership, the subscription lifecycle in app.js, and the visible behavior in two clients. If that demonstration cannot be reproduced locally, report the configuration and test status accurately rather than describing it as observed.

To verify the claim, connect it to observable evidence. For data change subscriptions and publication configuration, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Table must be included in the publication; Subscription filters should be narrow; RLS still controls what rows are visible; Disconnect and resubscribe are expected cases.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 20: Realtime versus polling and explicit refresh

This is a design decision with a concrete operational consequence. CampusPulse is a modest campus event board. If students expect updates within seconds during a live registration, realtime may be valuable. If the board changes a few times per day, a refresh button or moderate polling interval may be simpler and cheaper.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase supplies a realtime service that the direct path can use. The custom Java path would need to implement or integrate a push channel. Comparing the tradeoff tells us more than marking realtime as a checkbox.

Now compare the A07 paths rather than treating the tools as interchangeable. Frequent polling can overload a backend; a fragile push handler can present stale or duplicate UI state. Any design should state its freshness expectation and what happens when the connection is unavailable.

A careful technical explanation also names the failure mode. Measure change-to-display delay, request count, and reconnect behavior under a defined test. If no measurement was made, describe these as evaluation criteria, not as measured performance results.

To verify the claim, connect it to observable evidence. For realtime versus polling and explicit refresh, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Polling is simple but repeats requests; Realtime lowers update delay but adds lifecycle state; Manual refresh is often adequate for small boards; Choose against a measured freshness need.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 21: Publishable keys, service-role secrets and browser exposure

Start with the invariant, then trace how each layer contributes. CampusPulse's public config file contains a placeholder Supabase URL and publishable key. The student copies that example into config.js for a local project, and the gitignore excludes local config. A Java database connection string belongs on the server side and is not sent to browser code.

For the CampusPulse walkthrough, keep this concrete case in mind. The direct BaaS path is safe only when exposed operations are intentionally granted and row policies are verified. The Java path can hide database credentials behind the API, but the API itself must authenticate and authorize calls correctly.

Now compare the A07 paths rather than treating the tools as interchangeable. The dangerous failure is accidentally committing a service-role key or production password. Rotating an exposed credential is not enough if git history, logs, or artifacts still contain it; treat any real key found in source as compromised.

A careful technical explanation also names the failure mode. Scan the package for accidental keys and confirm the only committed frontend configuration is a placeholder example. Verify the local `.gitignore` and make an authenticated request using a publishable key and user session.

To verify the claim, connect it to observable evidence. For publishable keys, service-role secrets and browser exposure, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Publishable client key is not a database password; RLS is essential for browser-accessible tables; Service-role credentials stay on trusted servers; Local config files keep real secrets untracked.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 22: Migrations as reviewable database history

Keep the same user and same data in view as we compare. A teammate should be able to clone the package, start the local Supabase stack, apply migrations, load seed rows, and see the same public event board. A schema edit should become a new migration rather than a dashboard-only change that another checkout cannot reproduce.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase's local CLI runs a PostgreSQL-backed service and applies migration files. The Java project uses JPA schema initialization for the self-contained demo; a production Java system should use an explicit schema migration tool such as Flyway or Liquibase to manage versioned SQL changes.

Now compare the A07 paths rather than treating the tools as interchangeable. Editing a migration after it has already been applied may create different states on two developers' databases. Keep schema history additive where possible and test destructive changes against disposable data before applying them to a real project.

A careful technical explanation also names the failure mode. Use a clean local reset to verify the documented steps. Record the CLI version and migration outcome. Seed rows should be clearly sample data and should not rely on a real student's account or private information.

To verify the claim, connect it to observable evidence. For migrations as reviewable database history, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Timestamped SQL defines schema and policies; Changes are reviewed rather than hand-edited silently; A clean database can replay the sequence; Seed data separates examples from structure.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 23: Database policy tests with two identities

Notice which part of the system can actually enforce this rule. The test creates an event for one user, switches to a second identity, and attempts to edit it. It then verifies that the owner can update it, the second user cannot see private RSVP rows, and each person can cancel only their own relationship.

For the CampusPulse walkthrough, keep this concrete case in mind. This evidence is central to A07 because the direct client reaches table APIs without a custom Java controller. The custom Java version has its own endpoint tests, but those do not replace RLS tests if a browser can also query Supabase directly.

Now compare the A07 paths rather than treating the tools as interchangeable. A test executed as the table owner can bypass or obscure row policies. Test helper claims must use the expected role and subject, and fixtures must be isolated so results do not depend on prior local database state.

A careful technical explanation also names the failure mode. Run the SQL suite through the Supabase CLI and save its actual result. If local Docker is unavailable, state that the test could not be run and keep the SQL file as a test artifact; do not describe intended assertions as passing evidence.

To verify the claim, connect it to observable evidence. For database policy tests with two identities, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Test public reads without signing in; Allow owner create and update; Deny another user's update and delete; Allow only the RSVP owner to read or cancel.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 24: Validation, safe errors and recovery

The example makes the boundary visible; the test makes it checkable. When a student enters a title that is too short, the form can explain the minimum before sending. If an alternate client still sends it, the backend returns a validation error. The interface should associate that response with a field or show a safe message and leave the user's input available for correction.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase surfaces a database/API error object, while Java maps validation and domain exceptions into statuses such as 400 and 409. These API shapes differ, so a client adapter can normalize them into a common CampusPulse message model.

Now compare the A07 paths rather than treating the tools as interchangeable. Returning a stack trace or raw SQL constraint name to a user can disclose internals. Silently swallowing an error and showing a success toast is worse because it makes the interface contradict durable state.

A careful technical explanation also names the failure mode. Test blank title, invalid category, unauthorized edit, duplicate RSVP, and missing event. For each, record expected status or policy outcome, visible message, and whether database state remained consistent.

To verify the claim, connect it to observable evidence. For validation, safe errors and recovery, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Validate at the form for quick feedback; Validate again at the API or database boundary; Translate known failures without leaking internals; Restore controls after error or retry.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 25: Frontend state: pending, empty, success and error

This is a design decision with a concrete operational consequence. On first load, CampusPulse can show a progress message. If there are no events, it should invite the user to create one rather than display a blank page. During event creation, disable the submit button; after a confirmed response, update the list and clear the form. On error, retain input and explain recovery.

For the CampusPulse walkthrough, keep this concrete case in mind. Both backends are asynchronous from the browser's perspective. The Supabase client returns a promise; Java REST uses fetch. A shared UI state model should not assume one particular response library.

Now compare the A07 paths rather than treating the tools as interchangeable. If the UI marks a write complete before awaiting the result, failure produces phantom data. If a loading flag is never cleared in a finally block, the form can become permanently unusable after an exception.

A careful technical explanation also names the failure mode. Use network throttling or a deliberate invalid request to observe pending and failure states. Check keyboard focus, disable duplicate submissions, and reload after success to distinguish a durable event from temporary client state.

To verify the claim, connect it to observable evidence. For frontend state: pending, empty, success and error, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Separate loaded data from request status; Show an explicit empty state; Prevent double submission while pending; Reconcile UI with confirmed backend results.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 26: Event form validation and input boundaries

Start with the invariant, then trace how each layer contributes. A student enters a title, event description, location, local start time, and category. The frontend converts the input to an ISO timestamp with an offset or UTC representation. The backend stores timestamptz, allowing queries to compare instants consistently across student locales.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase validates the returned row against database rules. The Java path uses Jakarta Bean Validation on EventRequest as well as SQL mapping. Both approaches benefit from the same user-facing constraints while each still has its own enforcement mechanism.

Now compare the A07 paths rather than treating the tools as interchangeable. A local datetime string without timezone can shift when parsed in another locale. Validation that runs only on blur may be missed, and a client can submit JSON that ignores the form entirely.

A careful technical explanation also names the failure mode. Test boundary values, whitespace-only text, invalid category, and a date around a timezone transition. Confirm the saved timestamp represents the intended instant and that an error is attached to the relevant field.

To verify the claim, connect it to observable evidence. For event form validation and input boundaries, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Title: 4–80 trimmed characters; Description: 10–600 trimmed characters; Location: 2–100 characters; Category and timestamp must be recognized.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 27: Create-event mutation through Supabase

Keep the same user and same data in view as we compare. A student publishes a workshop scheduled for next week. The frontend trims text, validates required values, converts the timestamp, and sends one insert. PostgreSQL assigns the UUID and creation time, then the list refresh shows the new event ordered with other events.

For the CampusPulse walkthrough, keep this concrete case in mind. The Supabase path avoids writing a custom POST controller and repository method for this feature. The tradeoff is that the client knows the table schema and has to handle database-shaped results and errors; policy quality is critical.

Now compare the A07 paths rather than treating the tools as interchangeable. Never trust a `created_by` value just because it came from the logged-in page. An attacker can alter it before sending. Also ensure the insert cannot be retried accidentally into duplicate event rows after an ambiguous timeout without an idempotency decision.

A careful technical explanation also names the failure mode. Compare the request payload, response, and persisted row. Then sign in as another user and attempt to set the first user's ID. The expected result is a database policy denial and no owner transfer.

To verify the claim, connect it to observable evidence. For create-event mutation through supabase, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Collect allowed fields from the form; Use the authenticated user's ID as creator; Await insert and inspect returned result; Refresh or reconcile after success.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 28: Create-event mutation through Java REST

Notice which part of the system can actually enforce this rule. The same workshop form sends title, description, location, startsAt, and category to POST /api/events. It does not send createdBy as authority. The server attaches the authenticated username, saves the row, and returns a representation that the browser can display.

For the CampusPulse walkthrough, keep this concrete case in mind. Compared with direct Supabase access, the Java boundary hides entity persistence details and can evolve an API contract independent of table shape. It also creates more code to maintain: controller, service, repository, security configuration, and error mapping.

Now compare the A07 paths rather than treating the tools as interchangeable. If the controller writes directly without validating or checking the principal, the custom API can be less safe than the BaaS route. Returning 200 for every outcome also makes clients handle success and failure less precisely.

A careful technical explanation also names the failure mode. Run the Spring integration test for an authenticated create and a missing or invalid body. Check status, Location, response JSON, and database row. The supplied test should prove the API behavior locally, not imply a deployed production service.

To verify the claim, connect it to observable evidence. For create-event mutation through java rest, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: POST /api/events accepts an EventRequest; Bean Validation checks required fields; Controller delegates to EventService; Response uses 201 Created and a Location.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 29: Owner-only edit and delete rules

The example makes the boundary visible; the test makes it checkable. Alice publishes an event. Bob obtains the URL from a shared board and changes the request path to that UUID. Both APIs should reject Bob's edit and delete, while Alice can change the description and remove the event. The public listing can remain readable without making the record writable.

For the CampusPulse walkthrough, keep this concrete case in mind. The direct path enforces this rule in SQL at the row itself. The Java path enforces it in a domain service, with the SQL row still carrying owner information. A more complex organization model could use membership tables and role checks in both designs.

Now compare the A07 paths rather than treating the tools as interchangeable. A check-then-update sequence can race if ownership or event state changes between the read and write. The service should use a transaction and a clear policy for concurrent changes. Error status choice can also disclose whether an inaccessible event exists.

A careful technical explanation also names the failure mode. Test as owner and non-owner for both update and delete. Verify the unauthorized row remains byte-for-byte unchanged and that the browser displays a safe message rather than silently updating local state.

To verify the claim, connect it to observable evidence. For owner-only edit and delete rules, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Identify owner from session or principal; Filter by row ID and enforce ownership; Do not equate an opaque UUID with permission; Return a stable forbidden or not-found outcome.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 30: RSVP uniqueness and concurrency

This is a design decision with a concrete operational consequence. A student double-clicks RSVP or opens two tabs and submits at the same time. One transaction inserts the row; the other gets a uniqueness violation. The frontend should resolve this as already registered rather than show a generic failure or create duplicate entries.

For the CampusPulse walkthrough, keep this concrete case in mind. In the Supabase path, the client can interpret the known unique constraint error. In the Java path, the service or exception handler can map DuplicateRsvpException to HTTP 409 Conflict. The contract differs, but the database invariant is shared.

Now compare the A07 paths rather than treating the tools as interchangeable. If the event later has a capacity limit, counting RSVPs in Java and then inserting without locking can oversubscribe under concurrency. That requirement needs an atomic transaction strategy such as row locking or a constrained counter update.

A careful technical explanation also names the failure mode. Run a duplicate submission test sequentially and, if possible, concurrent requests against a disposable database. Confirm one RSVP row remains and the second result is conflict or a clear duplicate outcome.

To verify the claim, connect it to observable evidence. For rsvp uniqueness and concurrency, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: One row represents one attendee's RSVP; Unique pair constraint closes concurrent races; A duplicate becomes a friendly already-registered result; Capacity logic would need an atomic design.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 31: RSVP privacy and user-scoped reads

Start with the invariant, then trace how each layer contributes. A student opens their saved-events view and sees whether they RSVP'd. They should not automatically see the email, account ID, or attendance history of everyone else. If event hosts need a count, an aggregate can return a number without exposing names.

For the CampusPulse walkthrough, keep this concrete case in mind. The direct path applies row filtering at PostgreSQL. The Java path uses a repository query scoped by the authenticated principal. The database remains a source of privacy constraints, and the API response shape determines which fields leave the server.

Now compare the A07 paths rather than treating the tools as interchangeable. A frontend filter that hides other attendees is not privacy if the API already returned their rows. A broad RSVP select can reveal sensitive participation data and should be treated as an exposure even if the current UI does not render it.

A careful technical explanation also names the failure mode. Authenticate as two users and compare the response bodies and visible rows. Search the Java query and the Supabase policies for user scoping, then verify that no email or unrelated RSVP row appears in network responses.

To verify the claim, connect it to observable evidence. For rsvp privacy and user-scoped reads, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Public event details do not imply public attendee lists; RLS filters RSVP rows to attendee_id; Java query filters by authenticated username; Aggregate counts can avoid exposing identities.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 32: Delete semantics and referential integrity

Keep the same user and same data in view as we compare. If a student removes a workshop, all associated RSVPs should disappear with it, and no broken relationships should remain. If the owner account is deleted, the product may retain the event but lose its creator attribution; a real institution may instead require moderation or archival rules.

For the CampusPulse walkthrough, keep this concrete case in mind. Both frontends ultimately depend on these PostgreSQL semantics, although Supabase exposes direct delete and Java invokes repository deletion. This is an example of a shared database decision beneath two different API styles.

Now compare the A07 paths rather than treating the tools as interchangeable. Cascade deletion can remove more data than expected when relationships grow. Conversely, restricting a delete may surprise users if related records exist. A production project should review retention and audit requirements before adopting the simplified student-project behavior.

A careful technical explanation also names the failure mode. In a disposable local database, delete an event with an RSVP and verify the child row is removed. Also test a missing event ID and ensure the UI presents the expected not-found or no-content response.

To verify the claim, connect it to observable evidence. For delete semantics and referential integrity, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Deleting an event cascades dependent RSVPs; Deleting a user removes their RSVP rows; Event ownership reference may become null; Choose cascade behavior from domain meaning.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 33: The API comparison: table resources versus domain routes

Notice which part of the system can actually enforce this rule. The domain route hides attendee_id and chooses it from Authentication. A direct insert expresses attendee_id in the row, with the database policy proving it matches the token. Both can be safe, but the contract communicates a different abstraction to the client.

For the CampusPulse walkthrough, keep this concrete case in mind. A table-oriented API is fast to develop and can be flexible for internal tools. A domain API can aggregate multiple tables, provide stable payloads, and orchestrate business steps, at the cost of more implementation and versioning work.

Now compare the A07 paths rather than treating the tools as interchangeable. Directly exposing every table can couple the UI to the internal schema and broaden the attack surface. A custom controller can also become a thin pass-through that adds code without adding policy or clarity.

A careful technical explanation also names the failure mode. Compare the request and response for create-event and RSVP. Ask which domain rule is enforced where, and whether a database schema change would force a client change in each version.

To verify the claim, connect it to observable evidence. For the api comparison: table resources versus domain routes, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Supabase resource API mirrors relational tables; Java routes represent named application operations; Generated CRUD saves code but exposes schema choices; Custom API decouples clients from storage shape.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 34: Spring Boot layers and responsibility flow

The example makes the boundary visible; the test makes it checkable. When Bob requests Alice's event edit, the controller identifies Bob, the service compares Bob with the stored owner, and only then does the repository save a change. When a new event is created, the service fills owner and timestamp so the request cannot control those fields.

For the CampusPulse walkthrough, keep this concrete case in mind. This explicit layering contrasts with the shorter direct Supabase client path. It provides seams for unit testing and custom behavior, but can become ceremony if every layer merely forwards values without adding responsibility.

Now compare the A07 paths rather than treating the tools as interchangeable. If controllers contain business rules, tests may become tightly coupled to HTTP details. If repositories are called without transaction boundaries for multi-step changes, partial updates can be stored when an exception occurs.

A careful technical explanation also names the failure mode. Trace the create and update method from controller through service to repository. For each layer, identify one responsibility and one test that demonstrates it; do not infer architecture quality merely from the number of Java classes.

To verify the claim, connect it to observable evidence. For spring boot layers and responsibility flow, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Controller maps HTTP and authentication context; Service owns use-case and ownership rules; Repository performs persistence operations; Entity and DTO keep storage and contract distinct.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 35: DTO validation and API contract stability

This is a design decision with a concrete operational consequence. A POST body contains title, description, location, startsAt, and category. The authenticated principal supplies owner. The response includes the generated event UUID and persisted timestamp. The frontend can rely on this documented response rather than guess what JPA serialized.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase's generated response follows selected database columns; Java can intentionally provide a stable domain representation. The latter is valuable when internal column names change, but requires a team to maintain and document mapping code.

Now compare the A07 paths rather than treating the tools as interchangeable. Returning a JPA entity can expose newly added columns by accident, create lazy-loading serialization errors, or let mass assignment overwrite an owner field. A DTO constrains this boundary and makes version changes more deliberate.

A careful technical explanation also names the failure mode. Use an API test to send invalid fields and inspect the status and response. Review both DTO definitions and frontend payloads for matching names, date representation, and excluded authority fields.

To verify the claim, connect it to observable evidence. For dto validation and api contract stability, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Request DTO is not the JPA entity; Bean Validation constrains external input; Response DTO omits fields the client should not set; Version and document status and error behavior.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 36: Spring Security and principal-derived authority

Start with the invariant, then trace how each layer contributes. The demo uses seeded local users and HTTP Basic so API tests can authenticate reproducibly. Alice and Bob have separate identities. A protected create requires credentials, and the response owner is set from the principal associated with those credentials.

For the CampusPulse walkthrough, keep this concrete case in mind. For a hosted application, basic authentication with fixed demo accounts is not an appropriate complete user identity strategy. A production design would validate tokens or sessions and manage credential storage, transport security, account lifecycle, and role assignment.

Now compare the A07 paths rather than treating the tools as interchangeable. A controller that reads ownerId from JSON lets a caller impersonate another owner. A broad permit-all configuration turns otherwise correct service checks into a false security story if anonymous Authentication is mishandled.

A careful technical explanation also names the failure mode. Run the unauthenticated request and the two-user ownership test. Inspect the security configuration, not just the UI, and verify that the stored owner follows the authenticated account even when a malicious body includes a different owner field.

To verify the claim, connect it to observable evidence. For spring security and principal-derived authority, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Authentication filter establishes caller; Controller receives verified Authentication; Service derives owner on the server; Request body cannot choose the acting user.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 37: Service transaction and domain operations

Keep the same user and same data in view as we compare. For RSVP, the service first confirms that the event exists, then attempts a relationship insert. A unique constraint protects concurrency, and the service can map that failure to a domain conflict. The controller remains small and does not encode the UI's wording.

For the CampusPulse walkthrough, keep this concrete case in mind. The direct Supabase path expresses several of these checks through SQL policy and constraints rather than a Java service. This can be concise, but complex multi-step workflows may need a database function or custom API to make the operation atomic and legible.

Now compare the A07 paths rather than treating the tools as interchangeable. Catching every exception and converting it to HTTP 200 hides defects. Catching too broadly can also turn a database outage into a misleading duplicate message. Error mapping should be specific and unexpected failures should be logged safely.

A careful technical explanation also names the failure mode. Review transaction annotations and exception mapping. A test should prove the domain result and persisted state; a manual UI message alone cannot prove that the database operation was atomic.

To verify the claim, connect it to observable evidence. For service transaction and domain operations, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Use-case rules belong in EventService; Transactions group related database changes; Throw domain errors with stable meanings; Keep policy decisions independent of UI text.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 38: JPA repositories and database mapping

Notice which part of the system can actually enforce this rule. The public board loads a bounded list of events with deterministic ordering. The `myRsvps` endpoint returns identifiers for only the authenticated user. It should not load every RSVP entity and then filter in Java, because that wastes data transfer and risks privacy leaks.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase clients express filters at the data API layer; Java repositories encode query methods in the backend. The two paths both generate SQL under the hood, and both can suffer from overfetching or missing indexes.

Now compare the A07 paths rather than treating the tools as interchangeable. Lazy relationships can trigger N+1 queries if every event card asks for related data separately. Automatically serializing entities can expose columns and cause recursion. Use tailored DTOs and query plans for endpoints with growing data needs.

A careful technical explanation also names the failure mode. Inspect repository methods and API response fields. For performance claims, capture SQL or an execution plan under representative data rather than assuming a repository method is efficient because its name reads well.

To verify the claim, connect it to observable evidence. For jpa repositories and database mapping, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Entity defines table mapping and ownership; Repository offers persistence query operations; Explicit fetch strategy avoids hidden N+1 queries; SQL constraints remain authoritative.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 39: Transactions and consistency across operations

The example makes the boundary visible; the test makes it checkable. Suppose an event has a capacity of twenty and nineteen RSVPs. Two students submit concurrently. If each request separately counts nineteen and then inserts, the event can reach twenty-one. The design must lock or atomically update the capacity condition, not rely on a prior read alone.

For the CampusPulse walkthrough, keep this concrete case in mind. A Java service can define a transaction boundary around several repository calls. In Supabase, the client should not emulate a multi-step database transaction with multiple HTTP requests; a Postgres function or trusted server operation may be necessary.

Now compare the A07 paths rather than treating the tools as interchangeable. Distributed calls to an external email service cannot be rolled back with a database transaction. A production workflow might use an outbox and retry policy. This challenge slice does not implement a capacity rule or outbound email, so those are extensions rather than claimed features.

A careful technical explanation also names the failure mode. Run a concurrency test if capacity is implemented; otherwise use this as a design analysis. State exactly which part is supported by current code and which invariant would require an extension.

To verify the claim, connect it to observable evidence. For transactions and consistency across operations, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: One RSVP insert should be atomic; Multi-row workflows require explicit transaction boundaries; Database constraints close races regardless of service checks; Do not split one invariant across network calls.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 40: SQL schema parity and the limits of JPA auto-DDL

This is a design decision with a concrete operational consequence. H2 makes it quick to run the Spring API tests without credentials or a separate managed database. However, H2 is not PostgreSQL and may differ in SQL behavior, data types, constraint semantics, and query plans. The comparison is about backend architecture, not a claim that H2 performance equals Postgres.

For the CampusPulse walkthrough, keep this concrete case in mind. The two variants share relational intent but differ in their local database engines and authorization mechanism. A stronger production Java version would connect to PostgreSQL and manage schema with versioned migration scripts, then run the same contract tests against it.

Now compare the A07 paths rather than treating the tools as interchangeable. Silently saying both use the same database would be inaccurate in the current package. A test passing in H2 does not prove a PostgreSQL-specific RLS policy or migration behaves correctly.

A careful technical explanation also names the failure mode. The README and walkthrough should identify the exact engine for each test. Keep SQL migration evidence separate from Java H2 test evidence, and add an integration profile if both paths are later connected to the same PostgreSQL instance.

To verify the claim, connect it to observable evidence. For sql schema parity and the limits of jpa auto-ddl, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Use the same event and RSVP model in both paths; H2 helps make Java tests portable; Supabase migration is the explicit production-style SQL artifact; Review database differences before claiming parity.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 41: API status codes and error vocabulary

Start with the invariant, then trace how each layer contributes. The browser can respond to a 409 by stating that the student is already registered, while a 400 can point to the title or date field. A 503 database outage should offer retry behavior rather than claiming the event was saved.

For the CampusPulse walkthrough, keep this concrete case in mind. The Supabase client surfaces platform responses and error objects; the Java API owns its explicit status mapping. An adapter in the frontend can normalize these differences but should retain the original status for debugging.

Now compare the A07 paths rather than treating the tools as interchangeable. Returning 200 for a failed mutation makes monitoring and clients less reliable. Returning raw exceptions as text can leak internal class names or query structure. Stable error types help tests and user feedback stay aligned.

A careful technical explanation also names the failure mode. Inspect the Spring exception handler and write tests for each mapped status. For Supabase, reproduce known database and policy errors through the client. Verify the message and final row for every failure.

To verify the claim, connect it to observable evidence. For api status codes and error vocabulary, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: 201 Created for a new event; 204 No Content for successful RSVP mutation; 400 for invalid input, 403/404 for denied or missing; 409 for a duplicate RSVP.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 42: CORS and browser origin controls

Keep the same user and same data in view as we compare. A local Vite page at one port calling Spring on another needs an explicit development origin. Production configuration should name the actual frontend domain, and should not use wildcard origins with credentials. Same-origin deployment may remove this browser boundary but not the need for authentication.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase project APIs have their own origin behavior, while a custom Spring API requires a CORS configuration chosen by the team. The Java CORS setting is a network permission, not a user-specific access control rule.

Now compare the A07 paths rather than treating the tools as interchangeable. CORS does not stop curl, a mobile app, or a malicious server-side client from calling the API. A correct CORS response cannot replace Spring Security or SQL authorization.

A careful technical explanation also names the failure mode. Use the browser network panel to distinguish a failed preflight from a 401, 403, or application error. Test the intended origin and an unapproved origin; document the environment-specific setting without claiming production deployment.

To verify the claim, connect it to observable evidence. For cors and browser origin controls, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: CORS is enforced by browsers for cross-origin reads; Preflight checks can precede JSON mutations; Allow exact trusted origins and methods; CORS is not authentication.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 43: A reproducible API contract test

Notice which part of the system can actually enforce this rule. The current EventApiTest covers a valid create and list flow, a non-owner denial, deletion, and invalid input. The test-specific application properties use an isolated in-memory database so results do not depend on local Supabase state.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase RLS tests exercise a different layer: database policy with auth claims. Passing Spring tests cannot prove Supabase security, and a pgTAP result cannot prove Java API response mapping. Each architecture needs evidence suited to its boundary.

Now compare the A07 paths rather than treating the tools as interchangeable. A test with only a mocked service may miss Spring security filters or SQL mapping. A test that reuses global data may pass locally and fail in CI depending on execution order.

A careful technical explanation also names the failure mode. Run the exact Maven wrapper command from the Java folder and preserve the exit code and summary. If any test fails or cannot be run, report that plainly and fix or qualify the result before including it as evidence.

To verify the claim, connect it to observable evidence. For a reproducible api contract test, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Start from isolated in-memory test data; Authenticate test users explicitly; Assert response status and Location; Reload/query persistence and owner filtering.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 44: Testing pyramid for the two implementations

The example makes the boundary visible; the test makes it checkable. For CampusPulse, the automated suite should include valid creation, invalid event fields, owner-only edits, duplicate RSVP, and authenticated personal RSVP reads. A manual browser scenario then checks keyboard entry, page reload, and error display. These layers complement one another.

For the CampusPulse walkthrough, keep this concrete case in mind. A02 or A03 client tests would focus on the browser framework; A07 needs the backend comparison to be visible. Here, we test both backend paths where feasible, and we must not count screenshots as automated authorization proof.

Now compare the A07 paths rather than treating the tools as interchangeable. An end-to-end test that passes once against a developer's already-seeded local database may be brittle. Reset fixtures, use deterministic test identities, and keep external network dependencies outside the normal unit suite.

A careful technical explanation also names the failure mode. Keep a test matrix with requirement, test location, expected outcome, and actual run result. This matrix makes it clear what is checked automatically and what remains a manual demonstration.

To verify the claim, connect it to observable evidence. For testing pyramid for the two implementations, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Unit tests cover isolated domain logic; Integration tests cover API and database mapping; RLS tests cover direct-client row policy; Browser checks cover end-to-end interaction.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 45: Local Supabase workflow and prerequisites

This is a design decision with a concrete operational consequence. The setup sequence installs the pinned CLI package, runs `supabase start`, applies the migration and seed data, copies `config.js.example` to a local config file, and serves the static frontend. The browser then uses the local API URL and the generated publishable key.

For the CampusPulse walkthrough, keep this concrete case in mind. This local route makes the BaaS implementation reproducible without a hosted Supabase account. It also consumes disk and startup time for containers. The Java side can be run separately without the Supabase stack, which helps isolate errors during the comparison.

Now compare the A07 paths rather than treating the tools as interchangeable. A failed first startup may be a slow image pull rather than a schema defect. A port collision can also make the API unavailable while the container database is healthy. Do not copy secret keys from a cloud project's dashboard into committed files.

A careful technical explanation also names the failure mode. Check `supabase status`, migration output, and a health request before opening the app. Document the actual machine requirements and the CLI version; if a container service cannot start, retain the exact error rather than writing that the demo passed.

To verify the claim, connect it to observable evidence. For local supabase workflow and prerequisites, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Install Node.js, Docker Desktop and Supabase CLI; Start local services and wait for health; Apply migration and sample data; Use a publishable local key in config.js.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 46: Running the Spring REST version locally

Start with the invariant, then trace how each layer contributes. Start the application, open the static frontend, authenticate with one of the clearly labeled demo accounts, create an event, and reload. The same REST calls can be inspected with curl or the browser network panel. Test data should be reset through a documented local procedure before a repeat recording.

For the CampusPulse walkthrough, keep this concrete case in mind. This self-contained Java run demonstrates a custom REST boundary without requiring Render credentials or a hosted SQL service. A production deployment would need external Postgres, secret management, HTTPS, and a proper identity provider; local demo settings should not be reused unchanged.

Now compare the A07 paths rather than treating the tools as interchangeable. An H2 file from a previous run can make expected seed counts differ. JPA auto-DDL is convenient for this small local example but not a migration strategy for production. A stale process can also keep the configured port occupied.

A careful technical explanation also names the failure mode. Record the Java version, startup command, application URL, and health response. Run Maven tests first, then test a clean local data directory so the described seed state can be reproduced.

To verify the claim, connect it to observable evidence. For running the spring rest version locally, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Java 17 is required; Maven wrapper resolves project dependencies; H2 file database persists local demo records; Health check and seeded accounts prove startup.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 47: Demo plan: start with the shared requirement

Keep the same user and same data in view as we compare. In the Supabase demo, create a workshop while signed in as Alice and reload the page to show persistence. In the Java demo, perform the same action through POST `/api/events`. Keep titles unique or reset the database so the two runs are easy to tell apart.

For the CampusPulse walkthrough, keep this concrete case in mind. The comparison should hold the product behavior constant and make the architectural differences visible: generated table API plus RLS on one side, custom REST route plus Spring Security/service on the other.

Now compare the A07 paths rather than treating the tools as interchangeable. Do not present a simulated screen or a prefilled database as a live test. If a cloud or local service is unavailable, switch to an honest source-and-test walkthrough and say what the evidence can and cannot establish.

A careful technical explanation also names the failure mode. A recording should show the browser action, network request, test or SQL artifact, and resulting database state. Remove real personal data and avoid showing passwords, access tokens, or service credentials on screen.

To verify the claim, connect it to observable evidence. For demo plan: start with the shared requirement, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Show the clean event board and current user; Create one event and reload; Open the other backend implementation; Explain only behavior visible in evidence.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 48: Demo: create an event through Supabase

Notice which part of the system can actually enforce this rule. Then inspect the corresponding event row in the local database or Studio. Confirm the owner matches the signed-in account and that the generated UUID and timestamp were assigned by the database. Reload the page to prove the row was fetched again rather than remaining only in memory.

For the CampusPulse walkthrough, keep this concrete case in mind. The most important explanatory pause is at RLS: show the insert policy and point out that it compares created_by with auth.uid. The client may send a row, but the database decides whether the identity is allowed to create it.

Now compare the A07 paths rather than treating the tools as interchangeable. If a request reveals the user's token, do not zoom in or copy the credential into the recording. If the row fails to appear, check local service health and the response before repeatedly clicking the button.

A careful technical explanation also names the failure mode. Capture evidence only from the actual local run. A screenshot of the policy is useful but should be paired with the successful or denied request and a final row state.

To verify the claim, connect it to observable evidence. For demo: create an event through supabase, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Use the browser-authenticated account; Inspect the Supabase data request; Show policy and insert result; Reload and confirm the persisted row.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 49: Demo: owner denial in the direct path

The example makes the boundary visible; the test makes it checkable. The expected response is a policy denial or filtered result, and the event row remains owned by Alice with its original title. The UI should explain that the action is unavailable without revealing unnecessary account information.

For the CampusPulse walkthrough, keep this concrete case in mind. This case demonstrates what RLS adds to a direct client architecture. Even though a user can call the table API manually, PostgreSQL evaluates the ownership predicate for that user's token and blocks the write.

Now compare the A07 paths rather than treating the tools as interchangeable. If the attempted request is made with an admin key, the test proves nothing about the publishable client path because the key can bypass row policies. Keep the browser configured with the public client key and inspect which role the request uses.

A careful technical explanation also names the failure mode. Record the request status, policy definition, and unchanged row. If local RLS test setup differs from the browser setup, label the two pieces separately so they are not conflated.

To verify the claim, connect it to observable evidence. For demo: owner denial in the direct path, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Create an event under account Alice; Sign in as Bob and reuse its UUID; Attempt edit or delete from the client; Verify denial and unchanged owner row.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 50: Demo: RSVP once, duplicate once, cancel once

This is a design decision with a concrete operational consequence. After the duplicate result is shown, Bob cancels. The RSVP row disappears, while Alice's event row remains. Reloading the board confirms the event remains and Bob's registration status is cleared.

For the CampusPulse walkthrough, keep this concrete case in mind. In Supabase, the uniqueness constraint is the ultimate race-safe guard and RLS ties attendee_id to auth.uid. In Java, the service maps the duplicate to 409 and the endpoint derives the attendee from Authentication. The same invariant has different error surfaces.

Now compare the A07 paths rather than treating the tools as interchangeable. Do not claim capacity handling from this test; the current schema enforces uniqueness per person, not a maximum number of attendees. Capacity is a separate concurrency problem and would require an additional invariant.

A careful technical explanation also names the failure mode. Show the before-and-after row count and the API response for the duplicate. Use a disposable database so a previous RSVP cannot make the demonstration confusing.

To verify the claim, connect it to observable evidence. For demo: rsvp once, duplicate once, cancel once, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Bob creates an RSVP for Alice's event; Second insert receives duplicate outcome; Cancel removes only Bob's relationship; Event remains available to other students.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 51: Demo: same RSVP workflow through Java REST

Start with the invariant, then trace how each layer contributes. The first call should return the configured success status, and the H2 database should contain one relationship. A second call should produce a conflict response. Cancelling then deletes Bob's own row without touching Alice's event.

For the CampusPulse walkthrough, keep this concrete case in mind. This route hides attendee identity from the request body and expresses the use case explicitly. It costs a controller, service, repository method, and exception mapping, but gives the team a clear place to extend application rules.

Now compare the A07 paths rather than treating the tools as interchangeable. If the browser sends an owner or attendee field despite the server ignoring it, discuss why the trusted identity comes from Authentication. If the endpoint returns 500 for a known duplicate, improve the exception map rather than normalizing the result in the UI only.

A careful technical explanation also names the failure mode. Check browser network details, Spring logs without secrets, and H2 rows. The test suite should cover the same outcomes so the demonstration is not the only evidence.

To verify the claim, connect it to observable evidence. For demo: same rsvp workflow through java rest, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Authenticate with a local demo user; Call the domain RSVP route; Inspect 204 or 409 response; Verify row persistence in H2.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 52: Demo: compare requests side by side

Keep the same user and same data in view as we compare. The Supabase call addresses a generated table endpoint and relies on the token context plus RLS. The Java call addresses a custom route and the service derives the principal. Both use a SQL unique constraint to prevent duplicate RSVP rows.

For the CampusPulse walkthrough, keep this concrete case in mind. This gives us a concrete basis for discussing development effort, API abstraction, policy location, observability, and operational responsibility. We should not call one faster without measuring implementation time or request latency under the same conditions.

Now compare the A07 paths rather than treating the tools as interchangeable. The two local databases are not identical engines in the current package, so raw latency would not be a fair platform benchmark. Report the architectural comparison and functionality evidence, not an unsupported speed winner.

A careful technical explanation also names the failure mode. Use a small comparison table in the recording and link each row to a source file, test, or request capture. The viewer should be able to follow the claim back to reproducible evidence.

To verify the claim, connect it to observable evidence. For demo: compare requests side by side, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Hold the user story and data fields constant; Compare URL, payload, identity source and status; Point to the policy or service rule; Compare files changed to add the feature.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 53: Failure injection: expired identity and network loss

Notice which part of the system can actually enforce this rule. For an event create that times out, refreshing the event list can reveal whether the write persisted before the user submits again. For a known authentication expiry, prompt a sign-in flow and retain the draft locally only if that is appropriate for the data.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase manages token refresh within its client library, while a custom Java API can integrate its own session/token strategy. In either case, the UI must not equate a network exception with a definite rollback.

Now compare the A07 paths rather than treating the tools as interchangeable. Automatically retrying a create can make duplicate event records. Automatically replaying an RSVP is safer only if the unique constraint makes the duplicate recognizable. Logging raw request bodies may expose private information.

A careful technical explanation also names the failure mode. Use browser offline mode or a controlled test response to observe recovery. State whether the operation result is known or uncertain, and verify durable state before retrying.

To verify the claim, connect it to observable evidence. For failure injection: expired identity and network loss, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: An expired token is an authentication failure; A timeout leaves mutation outcome uncertain; Retry reads before repeating non-idempotent writes; The UI must preserve user input.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 54: Failure injection: malformed input, missing row and duplicate

The example makes the boundary visible; the test makes it checkable. Try an empty title, a random event UUID, and a repeated RSVP. Observe the network status, response payload, UI message, and database. No event should be created for invalid input, and the RSVP count should remain one after a duplicate.

For the CampusPulse walkthrough, keep this concrete case in mind. The Java handler maps known validation and domain exceptions; the Supabase version receives database errors and should normalize known codes. A small client error adapter avoids scattering raw error-string checks across event card code.

Now compare the A07 paths rather than treating the tools as interchangeable. Treating all 4xx responses as permission failures misleads the user. Treating every database error as a duplicate can hide outages or schema mismatches. Keep unexpected errors observable for debugging but safe in the UI.

A careful technical explanation also names the failure mode. Save test outputs for the exact cases that pass. If a test fails, fix the implementation and rerun it before reporting. A designed test case is not evidence that the implementation passed.

To verify the claim, connect it to observable evidence. For failure injection: malformed input, missing row and duplicate, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Malformed JSON should not write partial data; Unknown UUID returns a stable not-found result; Duplicate RSVP maps to conflict; The visible message should match the stored state.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 55: Security review: least privilege and exposed surfaces

This is a design decision with a concrete operational consequence. The CampusPulse public board needs event reads, but RSVP roster details are private by default. Event creation requires an authenticated user. Editing and deletion require ownership. The Java routes follow the same intent by deriving identity and using service checks.

For the CampusPulse walkthrough, keep this concrete case in mind. Least privilege means granting only the operations the feature needs. Supabase client keys are public identifiers, not a reason to grant unrestricted writes. Java database credentials belong on the server, and a public API route still needs its own authorization.

Now compare the A07 paths rather than treating the tools as interchangeable. Do not include real student passwords, access tokens, service-role keys, or cloud credentials in the repository, PowerPoint, screen recording, or README. Local demo passwords must be clearly local-only and easy to rotate or remove.

A careful technical explanation also names the failure mode. Run a source and artifact scan for key patterns, inspect Git ignore rules, and verify role behavior with two users. A security statement should point to the exact policy and test supporting it.

To verify the claim, connect it to observable evidence. For security review: least privilege and exposed surfaces, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: List all public routes and table operations; Use least-privilege grants and RLS; Keep admin credentials out of browser and Git; Separate local sample accounts from production identity.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 56: Privacy: minimize data and response shape

Start with the invariant, then trace how each layer contributes. The `/api/rsvps/mine` endpoint returns event identifiers for the current user. A future host dashboard could return an RSVP count through an aggregate, while a roster view would require a separate authorization rule and a clear purpose.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase RLS constrains visible rows at the database boundary. Java can shape an API response, but a repository that loads too much data still increases risk and operational exposure. Both approaches should minimize returned information.

Now compare the A07 paths rather than treating the tools as interchangeable. Browser devtools can reveal every field returned over the network, even if the UI hides it. Logs and screenshots can leak emails or account identifiers. Seed data should use invented sample records and not personal information.

A careful technical explanation also names the failure mode. Inspect request responses and network payloads for unnecessary fields. If the feature doesn't use a value, remove it from the projection or response and verify the app still works.

To verify the claim, connect it to observable evidence. For privacy: minimize data and response shape, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Collect only event details needed by the feature; Keep attendee identity out of public payloads; Use aggregate counts when identities are unnecessary; Avoid logging credentials and full personal records.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 57: Accessibility and resilient interaction

Keep the same user and same data in view as we compare. After saving an event, the app can announce a status message through an appropriate live region. A duplicate RSVP should be explained in text rather than shown only as a red card. A disabled pending button should not trap keyboard focus or disappear unexpectedly.

For the CampusPulse walkthrough, keep this concrete case in mind. These requirements apply equally to both backend paths because they shape the client contract and status handling. A backend error message that is technically correct can still be unusable if it is not exposed to assistive technology.

Now compare the A07 paths rather than treating the tools as interchangeable. Color-only status, placeholder-only labels, and focus loss after a modal closes create barriers. Automated accessibility checkers can catch some issues but cannot replace keyboard and screen-reader review.

A careful technical explanation also names the failure mode. Test the sign-in, create-event and RSVP flow with keyboard only and inspect focus movement after errors. Keep the findings and fixes tied to specific components instead of making a generic accessibility claim.

To verify the claim, connect it to observable evidence. For accessibility and resilient interaction, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Label every form control; Pair error text with its input; Support keyboard and visible focus; Announce status without relying on color.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 58: Operational tradeoffs: managed platform versus custom service

Notice which part of the system can actually enforce this rule. If an event listing is unavailable, Supabase's platform status and database health are part of the direct path. In the Java path, the team must inspect the API service and its database connection. The user's desired outcome is the same, but the operational diagnosis differs.

For the CampusPulse walkthrough, keep this concrete case in mind. Managed service does not mean no operations, and self-hosted application code does not automatically mean more reliable. Compare the team's capacity, policy complexity, compliance needs, latency, integration requirements, and cost model.

Now compare the A07 paths rather than treating the tools as interchangeable. A local demonstration cannot substantiate production uptime, backup restoration, scalability, or cloud security. Avoid inferring those properties from an application starting successfully on one machine.

A careful technical explanation also names the failure mode. For each variant, list required services, environment variables, health signals, and recovery procedures. Mark which were actually exercised locally and which would need cloud deployment evidence.

To verify the claim, connect it to observable evidence. For operational tradeoffs: managed platform versus custom service, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: BaaS reduces setup for common backend capabilities; Custom REST adds control and an operations surface; Both need secrets, monitoring, backups and recovery; The team owns its data and user-facing reliability.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 59: Deployment boundaries and production configuration

The example makes the boundary visible; the test makes it checkable. If the Java API runs on a separate host, the frontend must use its URL and the server must allow the exact frontend origin. If Supabase Auth is enabled, redirect URLs need to match the deployed site. A frontend refresh on a nested route should still resolve through the static host correctly.

For the CampusPulse walkthrough, keep this concrete case in mind. The direct Supabase path relies on the hosted platform's API and database configuration; the Java path adds an independently deployed server and SQL connection. Deployment topology is part of the architecture comparison, not simply a final button click.

Now compare the A07 paths rather than treating the tools as interchangeable. A development localhost URL baked into the production frontend makes requests fail after upload. A permissive CORS wildcard with credentials or a committed environment file can expose the application.

A careful technical explanation also names the failure mode. This package does not claim either variant is deployed. Use the deployment checklist, replace placeholders only after the owner configures the environment, and verify the live URLs before describing a hosted result.

To verify the claim, connect it to observable evidence. For deployment boundaries and production configuration, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Frontend build must point to the intended API; Backend secrets belong in host environment settings; CORS and auth callback URLs are environment-specific; Deep links and HTTPS need a deployment check.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 60: Observability: correlate request, decision and result

This is a design decision with a concrete operational consequence. If Bob's RSVP returns 409, a trace can show the RSVP route, authenticated actor, conflict mapping, and duration. If the frontend shows a timeout, the request ID can help determine whether the API completed the insert before the response was lost.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase provides platform logs and database observability; the Java API can add structured application logs. A custom layer offers control over log structure but imposes responsibility to configure retention and access.

Now compare the A07 paths rather than treating the tools as interchangeable. Logging request bodies may expose descriptions, emails, tokens, or passwords. Logging only a generic `error` also makes production diagnosis difficult. Use classification and correlation rather than sensitive payload capture.

A careful technical explanation also names the failure mode. Demonstrate a safe trace or local console output and correlate it with the HTTP response. Do not state that production monitoring exists unless a monitoring service is actually configured and checked.

To verify the claim, connect it to observable evidence. For observability: correlate request, decision and result, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Log request ID, route, status and duration; Avoid logging tokens and full user inputs; Use database evidence for durable state; Keep client errors distinguishable from server errors.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 61: Performance: define the measurement before comparing

Start with the invariant, then trace how each layer contributes. For a public event list, compare the direct Supabase select and the Java GET endpoint with identical ordering and projection. Include request start and response completion, but do not compare one run of each path and call it a benchmark.

For the CampusPulse walkthrough, keep this concrete case in mind. The paths may have different network hops and service regions. In the current package, Java tests use H2 while Supabase uses PostgreSQL, so raw latency would confound backend architecture with database engine and environment.

Now compare the A07 paths rather than treating the tools as interchangeable. Latency measured on a localhost test can favor the local API over a remote cloud API simply because of network placement. An empty table also does not model production scale. State the configuration alongside any number.

A careful technical explanation also names the failure mode. If we do not run the benchmark, leave results out and present a measurement plan. No invented numbers appear in this presentation; the comparison is based on implementation structure and observed functional tests.

To verify the claim, connect it to observable evidence. For performance: define the measurement before comparing, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Same data, client, network and operation; Measure median and tail latency across repetitions; Separate cold start from warm steady state; Report test environment and limitations.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 62: Architecture extension: event capacity and atomic reservation

Keep the same user and same data in view as we compare. One option is a PostgreSQL function that locks the event row, checks count, and inserts the RSVP in a single transaction. Another is a carefully designed atomic counter with a constraint and transaction. The Java service could call the same function or coordinate its own transaction against PostgreSQL.

For the CampusPulse walkthrough, keep this concrete case in mind. This extension reveals a real tradeoff. Direct client access may keep a small feature close to the data, but a complex multi-step rule needs a trusted atomic operation. A custom Java API offers orchestration, while the database still needs to enforce correctness.

Now compare the A07 paths rather than treating the tools as interchangeable. A naive implementation can oversell seats and then attempt cleanup afterward, which races again. A frontend button disabled after the count reaches capacity is helpful UX but not a concurrency guarantee.

A careful technical explanation also names the failure mode. The package does not claim that capacity is implemented. Present a concurrency test design with two simultaneous requests and an invariant that accepted RSVP count never exceeds the limit.

To verify the claim, connect it to observable evidence. For architecture extension: event capacity and atomic reservation, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Add capacity as a domain invariant; Concurrent RSVP attempts need atomic checks; Use a transaction or stored operation; Report full-event status as a conflict.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 63: Architecture extension: moderation and audit history

Notice which part of the system can actually enforce this rule. A student can create a draft; a moderator reviews it and publishes. Supabase RLS could constrain transitions with a role table or trusted database function. A Java service could expose review routes and centralize the transition logic. In both cases, the server must identify the moderator from trusted identity state.

For the CampusPulse walkthrough, keep this concrete case in mind. Direct BaaS policies are powerful but can become difficult to understand when rules depend on related membership rows and permitted state transitions. A custom service can make the use case explicit but should not move the only enforcement into frontend buttons.

Now compare the A07 paths rather than treating the tools as interchangeable. An `isAdmin` value stored in localStorage is not authorization. A status enum alone does not prevent a caller from posting `published` in a request body. Audit events should be append-only or otherwise protected from tampering.

A careful technical explanation also names the failure mode. Treat this as a design extension, not an implemented feature. A proof plan would test student denial, moderator approval, immutable audit entry, and public visibility only after approval.

To verify the claim, connect it to observable evidence. For architecture extension: moderation and audit history, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Add event status and moderator role; Restrict publication and removal transitions; Retain audit facts for accountability; Avoid hard-coding roles in the browser.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 64: Maintainability: change one rule in both systems

The example makes the boundary visible; the test makes it checkable. If the maximum title changes from eighty to one hundred characters, the Supabase migration must alter its check; the Java request annotation and H2 test schema must align; both forms should accept the same value; and tests should cover the old and new boundary.

For the CampusPulse walkthrough, keep this concrete case in mind. The Supabase client exposes more of the table contract, so schema edits can touch frontend queries. The Java DTO can insulate the client but creates mapping and migration work. Neither approach automatically eliminates coordinated changes.

Now compare the A07 paths rather than treating the tools as interchangeable. Changing only the UI lets invalid writes through. Changing only the database may create unfamiliar errors. A test suite that mirrors constants instead of testing the boundary may simply repeat the same wrong assumption.

A careful technical explanation also names the failure mode. Use a change checklist and make one actual modification only if time permits. Otherwise describe the files and tests required, and avoid presenting the proposed update as completed code.

To verify the claim, connect it to observable evidence. For maintainability: change one rule in both systems, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Choose a domain rule with observable consequences; Update API and database behavior intentionally; Keep client messaging consistent; Test both implementations after the change.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 65: README, reproducibility and three submission links

This is a design decision with a concrete operational consequence. Tughan and Umud each need a complete copy in their own course GitHub repository. The shared video URL can be the same for both. The PowerPoint URL must directly open the editable `.pptx` file in the corresponding repository, not just its front page.

For the CampusPulse walkthrough, keep this concrete case in mind. The package contains placeholders for two individual repository URLs, one shared YouTube URL, and two direct PowerPoint URLs. The user asked us not to push or upload, so those links remain to be filled by the students after their accounts publish the files.

Now compare the A07 paths rather than treating the tools as interchangeable. A folder on a local disk is not a published GitHub URL, and a local MP4 is not a YouTube submission. A placeholder must not be copied into Platon as if it were a working link.

A careful technical explanation also names the failure mode. Before submission, open each published URL in a private browser, confirm the lecturer can access it, verify the MP4 duration and playback, and submit the three links separately from each student's account.

To verify the claim, connect it to observable evidence. For readme, reproducibility and three submission links, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Keep each student's repository complete; Include editable PPTX, PDF, MP4, notes and sources; Submit GitHub, YouTube and direct PPTX URLs; Each student submits from their own Platon account.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 66: Contribution record and shared presentation roles

Start with the invariant, then trace how each layer contributes. A clear presentation split can still make the recording balanced: one presenter introduces the domain and direct Supabase path, the other explains Java REST and SQL, then both discuss tests and compare the designs. Equal contribution can be shown by equal speaking time and joint review, if that matches what the team actually did.

For the CampusPulse walkthrough, keep this concrete case in mind. The repository should carry the same team names and IDs as the title slide and video opening. Each student's own submission still points to their own complete copy even though the technical work and recording are shared.

Now compare the A07 paths rather than treating the tools as interchangeable. Do not claim a specific personal coding task, test authorship, or deployment activity unless both students agree that it accurately describes their work. If the actual speaking split changes, update the recording plan but preserve the truthful equal-work statement.

A careful technical explanation also names the failure mode. Before upload, each teammate should independently check the contribution sentence and confirm that the deck, repository, and video show consistent names and IDs.

To verify the claim, connect it to observable evidence. For contribution record and shared presentation roles, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: The team confirmed equal contribution; Both students explain both backend paths; No individual implementation split is invented; Each student checks name, ID and course link.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 67: A07 compliance checklist and limits

Keep the same user and same data in view as we compare. This package includes both source paths, migrations, SQL RLS tests, Java endpoint tests, slide notes, a local reproducibility guide, and a walkthrough plan. A reviewer should use the actual build reports and test outputs in this folder to see which commands completed in this environment.

For the CampusPulse walkthrough, keep this concrete case in mind. The team still has to publish each complete repository, upload the shared video, verify playback, and submit the required links in Platon. Hosting or live Supabase credentials are not invented here, and a local run should not be described as a cloud deployment.

Now compare the A07 paths rather than treating the tools as interchangeable. A strong grade target is not a guarantee of a grade. Final evaluation depends on the lecturer's reading of the actual code, demonstration quality, rubric, and timely submission. Missing deployment evidence or an unverified video can lower the strength of the package.

A careful technical explanation also names the failure mode. Use the checklist in README and TODO, confirm the state of each artifact, and replace only those placeholders that have real URLs. Then test one clean clone and one complete playback before submission.

To verify the claim, connect it to observable evidence. For a07 compliance checklist and limits, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Both backend paths implement the same workflow; SQL schema and practical queries are visible; Tests cover API behavior and authorization; Publication and deployment still need account-owner action.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 68: Key comparison: where the rule lives

Notice which part of the system can actually enforce this rule. For owner edit, the direct request is filtered by the row owner policy; Java loads the event and compares its owner with the authenticated principal. For duplicate RSVP, each path receives a database uniqueness outcome and should translate it into a clear conflict.

For the CampusPulse walkthrough, keep this concrete case in mind. Supabase minimizes custom backend code and places more schema and policy knowledge in database configuration. Java adds an explicit API contract and more maintainable orchestration for complex rules, with extra code and operations to own.

Now compare the A07 paths rather than treating the tools as interchangeable. Neither version is automatically secure. A missed RLS policy can expose direct table operations; a missing Java check can expose an API route. A client-side condition cannot secure either implementation.

A careful technical explanation also names the failure mode. When answering reviewer questions, name the route or table operation, identity source, enforcement artifact, expected response, and test that proves it. That is a compact, evidence-based architecture explanation.

To verify the claim, connect it to observable evidence. For key comparison: where the rule lives, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Supabase path: token context plus Postgres RLS; Java path: Spring principal plus service policy; Both rely on SQL constraints for durable invariants; The browser is trusted with no authority by default.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 69: Key comparison: development, flexibility and operations

The example makes the boundary visible; the test makes it checkable. CampusPulse's event create is concise with Supabase. A future approval workflow that coordinates event publication, audit history, capacity, and email may be clearer in a trusted service or database function. That is a conditional argument based on domain complexity, not a universal rule.

For the CampusPulse walkthrough, keep this concrete case in mind. The direct path ties the frontend more closely to tables and RLS. The Java path decouples the UI from storage with DTOs and routes, but the team must manage versioning, deployment, logging, secrets, and database connectivity.

Now compare the A07 paths rather than treating the tools as interchangeable. A vendor checklist or code-line count alone cannot decide the architecture. Deployment experience, compliance constraints, expected integrations, policy complexity, and operational capacity all affect the choice.

A careful technical explanation also names the failure mode. State a recommendation only with its assumptions. For this small events board, Supabase gives the shorter path; for complex orchestration, a custom Java service may provide a better boundary. The course task asks us to understand and demonstrate both.

To verify the claim, connect it to observable evidence. For key comparison: development, flexibility and operations, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: BaaS offers quick access to common services; Custom API offers explicit domain orchestration; Schema coupling differs between clients; Choose against team skills and requirements.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

## Slide 70: What this challenge does not claim

This is a design decision with a concrete operational consequence. For CampusPulse, we will record whether the Supabase stack started, whether RLS SQL tests ran, whether Java tests passed, and the MP4 duration measured with FFprobe. If a service cannot start or a test fails, the package must state that fact and not substitute a checklist for evidence.

For the CampusPulse walkthrough, keep this concrete case in mind. The distinction matters for both A07 architectures. A local Supabase database does not prove cloud hosting. An H2 integration test does not prove a production PostgreSQL rollout. A README command is reproducibility guidance, not a build result by itself.

Now compare the A07 paths rather than treating the tools as interchangeable. Overstating evidence can create credibility problems during a live review, especially when a lecturer asks to reproduce a claim. Use timestamps and captured output, and make the run environment clear.

A careful technical explanation also names the failure mode. Before delivery, inspect every statement in README, TODO, slide notes, and test reports. Replace any sentence that says something passed unless there is a corresponding result file or recorded output.

To verify the claim, connect it to observable evidence. For what this challenge does not claim, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Local tests are not production deployment; A test plan is not a passing test result; No cloud credentials or uploads are included; Only measured media duration is a duration claim.

Pause and trace the request from browser input to the trusted decision point. Name the identity, policy, response, and durable result before moving to the next slide.

## Slide 71: Closing walkthrough and oral defense questions

Start with the invariant, then trace how each layer contributes. A reviewer may ask why there are two implementations, why the database has both foreign keys and application validation, or how the project would avoid exceeding event capacity. These questions are answered by the diagrams and tests rather than by memorizing product slogans.

For the CampusPulse walkthrough, keep this concrete case in mind. The comparison demonstrates that BaaS and custom backend approaches shift responsibility differently. Supabase reduces routine code but makes database policy central. Java adds explicit REST and domain layers but increases operational and maintenance responsibility. Both require relational design and secure identity handling.

Now compare the A07 paths rather than treating the tools as interchangeable. If a claim is outside the present implementation, say so and describe the extension. A precise limitation is more technically credible than claiming a feature is complete because it appears on a future-work slide.

A careful technical explanation also names the failure mode. We close with the core evidence: reproducible source, SQL schema and RLS tests, Java API tests, matching speaker notes, a measured MP4, and the exact links students publish themselves. The project is ready for that final verification and submission workflow.

To verify the claim, connect it to observable evidence. For closing walkthrough and oral defense questions, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Trace a create and RSVP request; Explain one allow and one deny policy; Compare API contracts and ownership checks; Name the next high-value extension.

As a review exercise, ask what a caller could change in developer tools and which server or database rule would reject that change. Follow the denied path as carefully as the successful path.

## Slide 72: References and official project sources

Keep the same user and same data in view as we compare. PostgreSQL's primary documentation should be consulted for SQL constraints, foreign keys, indexes, and transaction behavior. The source code and tests included with CampusPulse show how those concepts are applied to this event domain rather than asking viewers to accept an abstract diagram alone.

For the CampusPulse walkthrough, keep this concrete case in mind. References support technical explanations but do not replace evidence. The migration, policy tests, Java controller and service, API tests, and measured video report are the artifacts that a reviewer can inspect in this package.

Now compare the A07 paths rather than treating the tools as interchangeable. Documentation versions evolve; open the linked official pages during final review and check that current guidance still matches the project's dependency versions. Pin tool dependencies in the local manifests where applicable.

A careful technical explanation also names the failure mode. Thank you for following the same event workflow through both backend choices. The final question is practical: which responsibilities does your team want the platform to manage, and which does it need to own directly?

To verify the claim, connect it to observable evidence. For references and official project sources, connect the requirement, caller identity, enforcement rule, response, and stored state. The visible checklist is: Vistula grading and topic allocation documents; Supabase Auth, REST, database, RLS and Realtime guides; Spring MVC, Security, JPA, validation and transactions; PostgreSQL concepts and the included source artifacts.

When presenting this section, point to the exact source file or test that supports the explanation. If the relevant behavior has not been run, describe it as a design and do not call it observed evidence.

