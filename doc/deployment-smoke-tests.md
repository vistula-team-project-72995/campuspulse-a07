# CampusPulse deployment smoke checks

Run these checks only against the new CampusPulse deployments. Do not use TaskFlow URLs, credentials or databases.

## Render Java service

Replace the placeholder with the verified Render hostname:

~~~text
curl -i https://<RENDER_HOST>/actuator/health/readiness
curl -i https://<RENDER_HOST>/api/events
~~~

Expected: HTTPS succeeds, readiness returns 200 with a healthy database, and the event endpoint returns JSON.

Create one event as Alice, then RSVP as Bob. Use passwords from the Render environment settings without saving them in shell history or the repository. Example PowerShell commands:

~~~powershell
$base = "https://<RENDER_HOST>"

function New-BasicAuthHeader([string]$User) {
  $securePassword = Read-Host "Password for $User" -AsSecureString
  $plainPassword = [Net.NetworkCredential]::new("", $securePassword).Password
  $raw = [Text.Encoding]::ASCII.GetBytes("${User}:$plainPassword")
  return @{ Authorization = "Basic $([Convert]::ToBase64String($raw))" }
}

$aliceCredential = New-BasicAuthHeader "alice"
$bobCredential = New-BasicAuthHeader "bob"
$body = @{
  title = "Cloud verification workshop"
  description = "A deployed event used to verify persistence and ownership."
  location = "Campus room C214"
  startsAt = (Get-Date).AddDays(3).ToUniversalTime().ToString("o")
  category = "Workshop"
} | ConvertTo-Json

$created = Invoke-RestMethod -Method Post -Uri "$base/api/events" -Headers $aliceCredential -ContentType "application/json" -Body $body
$id = $created.id

Invoke-WebRequest -Method Post -Uri "$base/api/events/$id/rsvp" -Headers $bobCredential
~~~

Then verify:

1. A second RSVP by Bob returns 409.
2. Bob's attempt to PUT or DELETE Alice's event returns 403.
3. GET /api/events still includes the created event after a page reload or service restart.
4. Alice can edit and delete her event; deleting it removes related RSVP rows.
5. Render logs show the Flyway migration and a healthy database without exposing passwords.

Do not paste real demo passwords into this document. The placeholders above are examples only.

## GitHub Pages and Supabase Cloud

1. Open the Actions run for CampusPulse Pages and record its deployed page URL.
2. Open that HTTPS URL in a private browser. Confirm the login form loads and the browser console has no configuration, mixed-content or module errors.
3. Create or sign in with two confirmed Supabase Auth test users.
4. As Alice, create an event and reload. Confirm it remains and only Alice sees edit/delete controls.
5. As Bob, RSVP once, reload, cancel, then try a duplicate RSVP after signing in again. Confirm the unique constraint prevents duplicates.
6. Attempt an owner-only mutation as Bob through the browser's authenticated Supabase client. Confirm PostgreSQL RLS denies it. Do not use the SQL owner role or a secret key for this check.
7. Check the Supabase dashboard's Auth logs and database rows. Verify only the intended test data exists.

## Cross-origin and HTTPS checks

The Java client bundled with the Render app uses same-origin URLs. If a browser client on GitHub Pages calls the Render API directly, send an OPTIONS preflight from that exact Pages origin and confirm the response allows that origin, Authorization and Content-Type. An unrelated origin must not receive an allow-origin response.

Confirm all public links begin with https://. Supabase publishable keys may appear in the browser bundle; Supabase secret/service-role keys, database passwords and Render demo passwords must not.
