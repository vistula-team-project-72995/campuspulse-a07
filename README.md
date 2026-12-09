# CampusPulse — A07 Challenge

**Topic:** A07 — Supabase and Java REST + SQL  
**Presenters:** Tughanbulut Kurtulush (73454) and Umud Kalbizada (72995)  
**Contribution:** equal contribution, as agreed by the team  
**Project:** a campus event and RSVP board, implemented through two backend paths  
**Recording:** 126.02 minutes (target 120–130 minutes)

## Scope

CampusPulse compares a browser that uses Supabase directly with a browser that calls a Spring Boot REST API backed by SQL. Both paths cover event listing, owner-controlled event changes, authenticated RSVPs, duplicate prevention, validation, and reload persistence. The comparison focuses on request paths, identity, authorization, relational integrity, errors, tests, and operational responsibilities.

The A07 Challenge scope is designed to target the grade-five criteria through the two working implementations, SQL and authorization analysis, automated checks, and a reproducible walkthrough.

## Files

- `presentation.pptx` — editable slides with matching speaker notes.
- `presentation.pdf` — viewing copy.
- `narrated-presentation.mp4` — two-voice recording, 126.02 minutes, ready for the shared YouTube upload.
- `examples/campus-events-supabase/` — direct Supabase implementation, migration, seed and RLS tests.
- `examples/campus-events-java/` — Spring Boot REST + SQL implementation and API tests.
- `doc/diagrams/` — exported technical diagrams; their editable versions are also in the deck.
- `doc/evidence/` — local walkthrough screenshots and video/test verification results.
- `doc/presentation-content.json` and `doc/presentation-script.md` — slide text and matching narration source.
- `.github/workflows/campuspulse-pages.yml` and `render.yaml` — independent cloud deployment configuration.
- `doc/deployment-guide.md` and `doc/deployment-smoke-tests.md` — owner setup requirements and live verification steps.

For GitHub, publish the source, tests, migration, README, presentation, PDF, narration source and diagrams. Keep the 361 MB MP4 for YouTube: GitHub blocks regular Git files above 100 MiB. If the course requires the MP4 in the repository, use Git LFS.

## Run and verify

### Supabase direct-client version

Requirements: Node.js and Docker Desktop. The local Supabase RLS suite passed all 15 assertions during preparation.

```powershell
cd examples/campus-events-supabase
npm install
npm run db:start
npm run db:reset
Copy-Item public/config.js.example public/config.js
```

Edit `public/config.js` with the local API URL and **publishable** key shown by the Supabase CLI. Do not use a secret/service-role key in the browser. Serve the `public` folder on port 4173, then open `http://127.0.0.1:4173`.

```powershell
python -m http.server 4173 --directory public
npm run db:test
```

### Java REST version

Requirements: Java 17. The Java API suite passed all 3 tests during preparation.

```powershell
cd examples/campus-events-java
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Open `http://127.0.0.1:8081`. The local demo users are `alice` and `bob`; each password is `<username>-local-demo` (for example, `alice-local-demo`). These are local teaching accounts, not production credentials. The app uses a local H2 database and does not require cloud credentials.

## Cloud deployment status

The GitHub Pages static site is deployed and returns HTTP 200. Its Supabase schema and Auth setup are pending, so end-to-end Supabase use is not verified. The Render API and database have not been deployed. Do not copy pending values as evidence.

| Component | Verified live URL | Status |
|---|---|---|
| Supabase Cloud + GitHub Pages frontend | `https://vistula-team-project-72995.github.io/campuspulse-a07/` | Static frontend deployed (HTTP 200); Supabase schema and end-to-end checks pending |
| Java REST + Render PostgreSQL demo | `<PENDING_RENDER_URL>` | Not deployed; Blueprint uses temporary free PostgreSQL, which expires after 30 days |

Deployment instructions, owner access needs, secret locations, and end-to-end checks are in [doc/deployment-guide.md](doc/deployment-guide.md) and [doc/deployment-smoke-tests.md](doc/deployment-smoke-tests.md). The root [render.yaml](render.yaml) creates a separate temporary free Render PostgreSQL database; it expires after 30 days and must be replaced with a paid persistent database before long-term use. The GitHub Pages workflow is [.github/workflows/campuspulse-pages.yml](.github/workflows/campuspulse-pages.yml).

## Submission links

Replace each placeholder after publication. Each student submits their own repository link, the shared YouTube video link, and a direct link to the editable PowerPoint from their own Platon account.

| Student | GitHub repository | Direct editable PPTX | Shared video |
|---|---|---|---|
| Tughanbulut Kurtulush (73454) | `https://github.com/vistula-team-project-72995/campuspulse-a07` | `https://github.com/vistula-team-project-72995/campuspulse-a07/blob/main/presentation.pptx` | `<SHARED_YOUTUBE_URL>` |
| Umud Kalbizada (72995) | `https://github.com/vistula-team-project-72995/campuspulse-a07` | `https://github.com/vistula-team-project-72995/campuspulse-a07/blob/main/presentation.pptx` | `<SHARED_YOUTUBE_URL>` |

## References

- [Student assessment requirements](https://vistula.devlabs.pl/grading/?doc=student-assessment-requirements)
- [Presentation topics](https://vistula.devlabs.pl/grading/?doc=presentation-topics)
- [Presentation repository guide](https://vistula.devlabs.pl/grading/?doc=presentation-repository-guide)
- [Presentation topic allocation](https://vistula.devlabs.pl/grading/?doc=presentation-topic-allocation)
- [Supabase database overview](https://supabase.com/docs/guides/database/overview)
- [Supabase REST API](https://supabase.com/docs/guides/api)
- [Supabase Row Level Security](https://supabase.com/docs/guides/database/postgres/row-level-security)
- [Supabase API keys](https://supabase.com/docs/guides/api/api-keys)
- [Supabase local development](https://supabase.com/docs/guides/local-development)
- [Supabase Realtime](https://supabase.com/docs/guides/realtime)
- [Spring Web MVC](https://docs.spring.io/spring-framework/reference/web/webmvc.html)
- [Spring Security](https://docs.spring.io/spring-security/reference/)
- [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/index.html)
- [PostgreSQL constraints](https://www.postgresql.org/docs/current/ddl-constraints.html)
- [PostgreSQL indexes](https://www.postgresql.org/docs/current/indexes.html)
- [GitHub Pages custom workflows](https://docs.github.com/en/pages/getting-started-with-github-pages/using-custom-workflows-with-github-pages)
- [Render Blueprint specification](https://render.com/docs/blueprint-spec)
- [Render health checks](https://render.com/docs/health-checks)
- [Supabase CLI deployment workflow](https://supabase.com/docs/guides/local-development/cli-workflows)
- [Supabase Auth redirect URLs](https://supabase.com/docs/guides/auth/redirect-urls)
