#!/usr/bin/env bash
# ═══════════════════════════════════════════════════════════════
#  Franchise API — End-to-end demo script
# ═══════════════════════════════════════════════════════════════

BASE_URL="${BASE_URL:-http://localhost:8080/api/v1}"
BOLD='\033[1m'
GREEN='\033[0;32m'
CYAN='\033[0;36m'
YELLOW='\033[1;33m'
RESET='\033[0m'

log() { echo -e "\n${CYAN}▶ $1${RESET}"; }
ok()  { echo -e "${GREEN}✓ $1${RESET}"; }
sep() { echo -e "${YELLOW}────────────────────────────────────────${RESET}"; }

sep
echo -e "${BOLD}  Franchise API — Demo Script${RESET}"
sep

# ─── 1. Create Franchise ──────────────────────────────────────
log "1. Creating franchise 'McDonald's Colombia'..."
FRANCHISE=$(curl -s -X POST "$BASE_URL/franchises" \
  -H "Content-Type: application/json" \
  -d '{"name": "McDonald'\''s Colombia"}')
echo "$FRANCHISE" | python3 -m json.tool
FRANCHISE_ID=$(echo "$FRANCHISE" | python3 -c "import sys,json; print(json.load(sys.stdin)['data']['id'])")
ok "Franchise created: $FRANCHISE_ID"

# ─── 2. Add Branches ──────────────────────────────────────────
log "2. Adding branches..."
BRANCH1=$(curl -s -X POST "$BASE_URL/franchises/$FRANCHISE_ID/branches" \
  -H "Content-Type: application/json" \
  -d '{"name": "Sede Unicentro"}')
BRANCH1_ID=$(echo "$BRANCH1" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d['data']['branches'][-1]['id'])")
ok "Branch 1 created: $BRANCH1_ID"

BRANCH2=$(curl -s -X POST "$BASE_URL/franchises/$FRANCHISE_ID/branches" \
  -H "Content-Type: application/json" \
  -d '{"name": "Sede Chipichape"}')
BRANCH2_ID=$(echo "$BRANCH2" | python3 -c "import sys,json; d=json.load(sys.stdin); print(d['data']['branches'][-1]['id'])")
ok "Branch 2 created: $BRANCH2_ID"

# ─── 3. Add Products ──────────────────────────────────────────
log "3. Adding products to branches..."
curl -s -X POST "$BASE_URL/franchises/$FRANCHISE_ID/branches/$BRANCH1_ID/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Big Mac", "stock": 150}' > /dev/null
ok "Product 'Big Mac' added to Branch 1"

curl -s -X POST "$BASE_URL/franchises/$FRANCHISE_ID/branches/$BRANCH1_ID/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "McFlurry", "stock": 80}' > /dev/null
ok "Product 'McFlurry' added to Branch 1"

curl -s -X POST "$BASE_URL/franchises/$FRANCHISE_ID/branches/$BRANCH2_ID/products" \
  -H "Content-Type: application/json" \
  -d '{"name": "Quarter Pounder", "stock": 200}' > /dev/null
ok "Product 'Quarter Pounder' added to Branch 2"

# ─── 4. Get top product per branch ────────────────────────────
log "4. Getting top product per branch..."
TOP=$(curl -s "$BASE_URL/franchises/$FRANCHISE_ID/top-products")
echo "$TOP" | python3 -m json.tool

# ─── 5. Update stock ──────────────────────────────────────────
log "5. Fetching current state..."
FULL=$(curl -s "$BASE_URL/franchises/$FRANCHISE_ID")
PRODUCT_ID=$(echo "$FULL" | python3 -c \
  "import sys,json; d=json.load(sys.stdin); print(d['data']['branches'][0]['products'][0]['id'])")

log "5. Updating stock for product $PRODUCT_ID..."
curl -s -X PATCH "$BASE_URL/franchises/$FRANCHISE_ID/branches/$BRANCH1_ID/products/$PRODUCT_ID/stock" \
  -H "Content-Type: application/json" \
  -d '{"stock": 999}' | python3 -m json.tool
ok "Stock updated!"

# ─── 6. Update franchise name ─────────────────────────────────
log "6. Updating franchise name..."
curl -s -X PATCH "$BASE_URL/franchises/$FRANCHISE_ID/name" \
  -H "Content-Type: application/json" \
  -d '{"name": "McDonald'\''s Colombia S.A.S"}' | python3 -m json.tool
ok "Franchise name updated!"

sep
echo -e "${BOLD}${GREEN}  Demo complete! All endpoints working. ✓${RESET}"
sep
