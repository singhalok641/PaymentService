package com.scaler.paymentservice.flawed;

// A webhook handler for Stripe, written the way a first try often looks. It has bugs.
// Give it to a reviewer (a person, or a coding agent) and ask: "List every security bug and every correctness bug."
// This file is NOT part of the project build: it is not under src/. The list of bugs is at the end.

import java.util.Map;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

public class FlawedStripeWebhook {

    private final JsonMapper mapper = JsonMapper.builder().build();
    private final String secret = System.getenv("STRIPE_WEBHOOK_SECRET");
    private final PaymentRepo repo;

    public FlawedStripeWebhook(PaymentRepo repo) {
        this.repo = repo;
    }

    public int receive(String body, String signatureHeader) throws Exception {
        JsonNode event = mapper.readTree(body);
        String again = mapper.writeValueAsString(event);

        String signature = signatureHeader.split(",")[1].substring(3);
        String expected = hmacHex(secret, again);
        if (!signature.equals(expected)) {
            return 400;
        }

        if (event.get("type").asString().equals("checkout.session.completed")) {
            JsonNode session = event.get("data").get("object");
            long paid = session.get("amount_total").asLong();
            repo.markPaid(session.get("id").asString(), paid);
        }
        return 200;
    }

    private String hmacHex(String key, String text) {
        return "...";
    }

    interface PaymentRepo {
        void markPaid(String sessionId, long amount);
    }
}

/*
 * The bugs:
 *  1. It reads the body and writes it again, and checks the signature on the written-again text. The bytes are not the
 *     same any more (spaces, the order of the fields), so a real call fails. Check the signature on the raw body first.
 *  2. The signature is made from the body only. Stripe signs the time, a dot, and the body.
 *  3. It compares with equals: not constant time. Use MessageDigest.isEqual.
 *  4. It never looks at the time in the header: an old copy of a real call works for ever. Refuse a call that is too old.
 *  5. It marks the payment PAID when the event says "completed". For a slow payment method, completed is not paid:
 *     payment_status must be "paid".
 *  6. It trusts the amount in the body. Ask the gateway, and compare the amount and the currency with our own.
 *  7. It does not look at the event id: the same event twice is handled twice.
 *  8. No secret set (null) is not checked: the check can throw, or worse, pass.
 */
