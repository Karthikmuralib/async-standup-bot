#!/usr/bin/env bash
set -euo pipefail

# StandupSync invite/accept test script
# Usage: edit the INVITE_TOKENS and INVITE_NAMES sections, then run:
#   bash invite-and-join.sh

BASE_URL="http://localhost:8080"
ADMIN_EMAIL="karthik@sk.com"
ADMIN_PASSWORD="Karthik@123"
TEAM_ID=1

# Paste the invite tokens here after you read them from the DB
INVITE_TOKENS=(
  "bd958a38-77b5-4d20-9073-474a5a4064ec"
  "39fbd4ba-1a14-47ca-b77f-3f01f18cd57e"
  "1d914a93-c87f-4a54-a16a-cedae51205d0"
)

# Names for the users that will join using the tokens above.
# The arrays are matched by index.
INVITE_NAMES=(
  "Priya"
  "Tom"
  "Maria"
)

PASSWORD_FOR_NEW_USERS="password123"

# Helper: parse JSON response for a field, use jq if available,
# otherwise use grep/sed fallback.
parse_json() {
  local query="$1"
  if command -v jq >/dev/null 2>&1; then
    jq -r "$query"
  else
    # Very simple fallback for small predictable JSON
    # Example: {"success":true,"data":{"token":"..."}}
    if [[ "$query" == '.data.token' ]]; then
      sed -n 's/.*"token"[[:space:]]*:[[:space:]]*"\([^"]*\)".*/\1/p'
    else
      sed -n "s/.*\"${query#*.}\"[[:space:]]*:[[:space:]]*\"\([^\"}]*\)\".*/\1/p"
    fi
  fi
}

echo "1) Logging in as admin..."
login_response=$(curl -s -X POST "${BASE_URL}/api/auth/login" \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"${ADMIN_EMAIL}\",\"password\":\"${ADMIN_PASSWORD}\"}")

echo "Login response:"
echo "${login_response}"
echo

admin_token=$(printf '%s' "$login_response" | parse_json '.data.token')

if [[ -z "${admin_token}" || "${admin_token}" == "null" ]]; then
  echo "ERROR: Failed to extract JWT token from login response."
  exit 1
fi

echo "Admin JWT token extracted successfully."
echo

echo "2) Sending 3 invites as admin..."
invite_emails=(
  "priya@sk.com"
  "tom@sk.com"
  "maria@sk.com"
)

for email in "${invite_emails[@]}"; do
  echo "Inviting ${email}..."
  invite_response=$(curl -s -X POST "${BASE_URL}/api/teams/${TEAM_ID}/invites" \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer ${admin_token}" \
    -d "{\"email\":\"${email}\"}")
  echo "Response for ${email}:"
  echo "${invite_response}"
  echo
done

echo "NOTE: The invite endpoint does not return the invite token."
echo "Please check the MySQL invites table and copy each token manually."
echo

if [[ ${#INVITE_TOKENS[@]} -eq 0 ]]; then
  echo "No invite tokens configured in INVITE_TOKENS. Add them above to continue."
  exit 0
fi

echo "3) Accepting invites with provided tokens..."
for index in "${!INVITE_TOKENS[@]}"; do
  token="${INVITE_TOKENS[$index]}"
  name="${INVITE_NAMES[$index]:-New User}"
  if [[ -z "$token" ]]; then
    echo "Skipping empty token at index $index"
    continue
  fi

  echo "Joining invite token #$((index + 1)): ${token}"
  response=$(curl -s -w "\nHTTP_STATUS_CODE:%{http_code}" -X POST "${BASE_URL}/api/teams/join/${token}" \
    -H "Content-Type: application/json" \
    -d "{\"name\":\"${name}\",\"password\":\"${PASSWORD_FOR_NEW_USERS}\"}")

  http_code=$(printf '%s' "$response" | tr -d '\r' | awk -F'HTTP_STATUS_CODE:' '{print $2}')
  body=$(printf '%s' "$response" | sed 's/HTTP_STATUS_CODE:.*//')

  echo "Status code: ${http_code}"
  echo "Body:"
  echo "${body}"
  echo
done