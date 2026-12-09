# CampusPulse cloud deployment

## Status

The GitHub Pages static site is deployed and returns HTTP 200 at https://vistula-team-project-72995.github.io/campuspulse-a07/. Its Supabase schema and Auth setup are pending, so event and RSVP flows are not verified. No Render service or database has been created. Keep the Render URL pending until it is deployed and tested.

This deployment is independent of TaskFlow. Create a new Supabase project and a new Render PostgreSQL database for CampusPulse. Do not link the Supabase CLI to the TaskFlow project.

## Supabase Cloud and GitHub Pages

### 1. Create a separate Supabase project

The project owner creates a new Supabase project named CampusPulse, chooses an appropriate region, and keeps its database password in their password manager. From the Supabase project dashboard, record the project reference, Project URL and publishable key. Never copy a secret or service-role key into the browser.

From the repository root, run:

~~~powershell
cd examples/campus-events-supabase
npx supabase login
npx supabase link <NEW_CAMPUSPULSE_PROJECT_REF>
npx supabase db push --dry-run --remote
~~~

Inspect the planned migration. If it targets the new CampusPulse project and only contains the expected events, RSVPs, grants, indexes and RLS policies, apply it interactively:

~~~powershell
npx supabase db push --remote
~~~

Do not use db reset against a remote project. Do not use the local seed file with the production project; the cloud app creates its own authenticated rows.

### 2. Configure Supabase Auth

In the new project's Authentication URL Configuration, set the Site URL to the exact Pages URL, including its repository path:

~~~text
https://<GITHUB_OWNER>.github.io/<REPOSITORY>/
~~~

Add that site's redirect pattern, for example https://<GITHUB_OWNER>.github.io/<REPOSITORY>/**. Keep local development redirects only if they are still needed. Leave email confirmation enabled for a normal hosted project and confirm the two test accounts from their mailboxes. The app uses Supabase email/password Auth; the migration enforces ownership through auth.uid() and RLS.

### 3. Configure GitHub Pages

Use the independent CampusPulse repository. Under Settings → Pages, select GitHub Actions as the publishing source. Under Settings → Secrets and variables → Actions → Variables, add:

| Variable | Value |
|---|---|
| CAMPUSPULSE_SUPABASE_URL | The new project's HTTPS Project URL |
| CAMPUSPULSE_SUPABASE_PUBLISHABLE_KEY | The new project's sb_publishable_... key |

These are public browser configuration values. The workflow writes them into the Pages build artifact as public/config.js. A Supabase secret or service-role key is never needed there. Push the workflow to the main branch or run it manually from Actions. Record the deployment URL shown by the workflow in the README only after opening the site and completing the checks below.

The Pages workflow lives at .github/workflows/campuspulse-pages.yml and publishes examples/campus-events-supabase/public.

## Java REST API and Render PostgreSQL

The root render.yaml defines a Render web service and its own Render PostgreSQL database. The web service runs the Render profile, applies the checked-in Flyway migration at startup, and uses the database's private internal network connection. Its public database IP allow list is empty.

The web service and its separate PostgreSQL database are set to Render's temporary free plans to meet the deadline without a recurring charge. Render's free Postgres expires after 30 days. Treat it as a short-lived demo database, export or migrate needed records before expiry, and replace it with a paid persistent database before continued use.

In the Render Dashboard, connect the repository and create a Blueprint from render.yaml. Keep the web service and database in Frankfurt so they can use the internal connection. The Blueprint references database host, port, name, user and password without writing them into the repository.

When Render prompts for environment values, enter:

| Variable | Value |
|---|---|
| CAMPUSPULSE_ALICE_PASSWORD | A unique strong demo password, stored only in Render |
| CAMPUSPULSE_BOB_PASSWORD | A different unique strong demo password, stored only in Render |
| APP_CORS_ALLOWED_ORIGINS | The exact browser origin, such as https://<GITHUB_OWNER>.github.io; do not include the repository path |

The app's JavaScript is served from the Render service itself, so its normal requests are same-origin. The explicit CORS origin supports a separately hosted browser client and rejects unrelated origins. Render terminates TLS and serves the onrender.com URL over HTTPS; the app honors forwarded headers. The health path is /actuator/health/readiness and includes database health.

The local Java run still uses H2. The Render profile uses the separate PostgreSQL database and the versioned schema in examples/campus-events-java/src/main/resources/db/migration. The local demo account defaults are only for localhost. Render requires passwords from its environment settings.

## End-to-end verification

Run the manual checks in deployment-smoke-tests.md after both deployments finish. Verify the Pages workflow completed, the Render readiness check is healthy, and the same event/RSVP actions work on both paths. Confirm an unauthorized owner edit is denied, duplicate RSVPs are rejected, and records persist after reload. Test an HTTPS request from the Pages origin and inspect the CORS response for the Render API.

Only replace the pending README URL values with observed URLs after these checks pass. Do not present deployment files, a successful build, or a checklist as proof of a live deployment.

## Owner access and configuration needed

- GitHub: Umud's exact GitHub username, a new public CampusPulse repository, and permission to push code and workflow files. A fine-grained token should be limited to that repository with Contents read/write and Workflows read/write; Pages deployment itself uses the workflow's short-lived GITHUB_TOKEN permissions. Do not paste tokens into source files or README.
- Supabase: owner access to a new project, its project reference, HTTPS URL and publishable key. The owner should run Supabase CLI login and keep the project database password and CLI credential in local credential storage.
- Render: owner access to the workspace connected to that repository and permission to create a Blueprint, web service and temporary free PostgreSQL instance. The owner must replace the database before its 30-day expiry if the project needs to remain online.
- Configuration: the Pages URL/origin, two different demo passwords for Alice and Bob, and approval of region and plan.
- Publication: after a verified deploy, record the GitHub Pages URL and Render URL in the README. Each student still adds their own repository, shared YouTube and direct editable PPTX links for their individual Platon submission.
