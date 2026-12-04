#!/bin/bash
# Pretends to be Stripe: makes a webhook body, signs it the way Stripe does, and posts it to our service.
# Usage: ./stripe-hook.sh <event-id> <event-type> <session-id> [age of the call in seconds] [a signature to use instead of the right one]
# Example: ./stripe-hook.sh evt_1 checkout.session.completed cs_test_AbC123
#          ./stripe-hook.sh evt_2 checkout.session.completed cs_test_AbC123 3600     (a call that is one hour old)
# Set TAMPER=1 to change the body AFTER it was signed (a man in the middle).
# The signed text is  <time>.<body>. The secret is the one in STRIPE_WEBHOOK_SECRET.
# The body has only the things our service reads. A real Stripe body is much longer.
EVENT_ID=$1; TYPE=$2; SESSION=$3; AGE=${4:-0}
BODY=$(printf '{"id":"%s","object":"event","type":"%s","data":{"object":{"id":"%s","object":"checkout.session"}}}' "$EVENT_ID" "$TYPE" "$SESSION")
T=$(( $(date +%s) - AGE ))
SIGNATURE=${5:-$(printf '%s.%s' "$T" "$BODY" | openssl dgst -sha256 -hmac "$STRIPE_WEBHOOK_SECRET" | sed 's/^.* //')}
[ -n "$TAMPER" ] && BODY=${BODY/completed/completer}
curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8082/webhooks/stripe \
  -H "Content-Type: application/json" -H "Stripe-Signature: t=$T,v1=$SIGNATURE" -d "$BODY"
