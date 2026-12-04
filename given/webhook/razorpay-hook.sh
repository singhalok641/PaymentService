#!/bin/bash
# Pretends to be Razorpay: makes a webhook body, signs it the way Razorpay does, and posts it to our service.
# Usage: ./razorpay-hook.sh <event-id> <event> <payment-link-id> [a signature to use instead of the right one]
# Example: ./razorpay-hook.sh evt_1 payment_link.paid plink_AbC123
# Set TAMPER=1 to change the body AFTER it was signed (a man in the middle).
# The body has only the things our service reads. A real Razorpay body is much longer.
# The secret is the one in RAZORPAY_WEBHOOK_SECRET.
EVENT_ID=$1; EVENT=$2; LINK=$3
BODY=$(printf '{"event":"%s","payload":{"payment_link":{"entity":{"id":"%s"}}}}' "$EVENT" "$LINK")
SIGNATURE=${4:-$(printf '%s' "$BODY" | openssl dgst -sha256 -hmac "$RAZORPAY_WEBHOOK_SECRET" | sed 's/^.* //')}
[ -n "$TAMPER" ] && BODY=${BODY/paid/paie}
curl -s -w "\nHTTP %{http_code}\n" -X POST localhost:8082/webhooks/razorpay \
  -H "Content-Type: application/json" -H "X-Razorpay-Signature: $SIGNATURE" -H "x-razorpay-event-id: $EVENT_ID" -d "$BODY"
