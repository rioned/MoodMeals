#!/usr/bin/env bash
# Usage: SUPABASE_ACCESS_TOKEN=sbp_... ./setup-backend.sh <project_ref> <anon_key>
# Applies supabase/migrations/*.sql via the Management API, writes secrets.properties, builds the APK.
set -euo pipefail
REF="${1:?project ref}"; ANON="${2:?anon key}"; : "${SUPABASE_ACCESS_TOKEN:?set SUPABASE_ACCESS_TOKEN}"
cd "$(dirname "$0")"
for f in supabase/migrations/*.sql; do
  echo "Applying $f"
  body=$(python3 -c 'import json,sys;print(json.dumps({"query":open(sys.argv[1]).read()}))' "$f")
  code=$(curl -s -o /tmp/mm_resp.json -w '%{http_code}' -X POST \
    -H "Authorization: Bearer $SUPABASE_ACCESS_TOKEN" -H "Content-Type: application/json" \
    "https://api.supabase.com/v1/projects/$REF/database/query" -d "$body")
  [ "$code" = 201 ] || [ "$code" = 200 ] || { echo "FAILED ($code):"; cat /tmp/mm_resp.json; exit 1; }
done
printf 'SUPABASE_URL=https://%s.supabase.co\nSUPABASE_ANON_KEY=%s\n' "$REF" "$ANON" > secrets.properties
echo "secrets.properties written. Build: gradle :app:assembleDebug"
