# Publication and submission checklist

The package is prepared locally. Do not submit this checklist as one of the three Platon links.

## Before publication

- [ ] Review the PowerPoint, PDF, speaker notes, two-voice MP4, source code and diagrams.
- [ ] Read the submission links in `README.md` and replace placeholders only after the links work.
- [ ] Keep real credentials out of the repository. Do not include `public/config.js`, `.env` files, local database files, `node_modules`, or Maven `target` output.
- [ ] Include the source, tests, migration, seed, README, presentation, PDF, narration source and diagrams in each student's repository copy.
- [ ] Keep the 361 MB MP4 for YouTube. GitHub blocks regular Git files above 100 MiB; use Git LFS only if the course explicitly requires the video in the repository.

## Cloud deployment

- [x] Create a new CampusPulse Supabase Cloud project. Do not reuse the TaskFlow project.
- [ ] Link the Supabase CLI to the new project, inspect `db push --dry-run --remote`, then apply the checked-in migration. Do not run a remote database reset.
- [ ] Configure Auth Site URL and redirect URLs for the exact GitHub Pages address, then create and confirm two demo users.
- [x] Add the new project URL and publishable key as GitHub Actions repository variables; never use a Supabase secret/service-role key in the browser.
- [x] Enable GitHub Pages from Actions and verify the Pages workflow completed successfully. The static site is live at `https://vistula-team-project-72995.github.io/campuspulse-a07/`; the app remains unverified until the Supabase schema is applied.
- [ ] Connect the CampusPulse repository to Render and review `render.yaml` before creating resources.
- [ ] Create the temporary free Render PostgreSQL database (it expires after 30 days), set two unique demo passwords and the exact CORS origin in Render's environment settings.
- [ ] Before the free database expires, export or migrate needed records and replace it with a paid persistent database if continued hosting is required.
- [ ] Run `doc/deployment-smoke-tests.md` against both live services. Fill the README's live URL rows only after the checks pass.

## GitHub — each student

- [x] Create or use the course GitHub repository under the student's own account.
- [x] Publish the project source and presentation files; check that `presentation.pptx`, `presentation.pdf`, the two example projects, and `doc/diagrams/` are present. The shared video is submitted through YouTube.
- [x] Open the public repository and direct `.pptx` link to confirm access.
- [x] Put each student's repository URL and direct PowerPoint URL in their row of `README.md`.

## YouTube — shared recording

- [ ] Upload `narrated-presentation.mp4` with a title that includes A07, CampusPulse, both names and both student IDs.
- [ ] Set visibility as required by the course; unlisted is suitable when the lecturer needs a link.
- [ ] Play the opening and several points through the video, confirm both voices are audible, and compare YouTube's duration with the local MP4 report.
- [ ] Put the working video URL in both students' README rows.

## Platon — each student submits individually

From each student's own Platon account, submit these three links:

1. That student's complete GitHub repository URL.
2. The shared YouTube video URL.
3. That student's direct editable `presentation.pptx` URL.

- [ ] Confirm all three links open and the Platon page shows the submission before the deadline.
