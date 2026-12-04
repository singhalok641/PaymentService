# given/pieces: the files that the Stripe and reconciliation class gives you

Do not paste them one by one. In the project folder (the one with `pom.xml`) run `bash given/apply.sh FROM TO`, for example `bash given/apply.sh 1 8`: every piece from FROM to TO goes to its place (the column *Where it goes*). A piece that ends in `.add.txt` is added to the end of `application.properties`. Run it for the part that you missed, and you are back in step.

The numbers are the order of the class. Each file is a whole file, with its imports, as it is at that point of the class.
A file that grows (for example `RazorpayGateway`) comes again and again, each time a little bigger. The code you TYPE in class is not here: it is in the reference project, one folder up.

| # | Part | File | Where it goes | What it is |
|---|---|---|---|---|
| 01 | 3 | `01-V2__payment_gateway_payment_id_and_version.sql` | `src/main/resources/db/migration/V2__payment_gateway_payment_id_and_version.sql` | Two new columns on the payment table. |
| 02 | 3 | `02-Payment.java` | `src/main/java/com/scaler/paymentservice/models/Payment.java` | The Payment class with two new fields: the gateway's payment id and the version. |
| 03 | 3 | `03-GatewayStatus.java` | `src/main/java/com/scaler/paymentservice/gateways/GatewayStatus.java` | Our four words. |
| 04 | 3 | `04-GatewayState.java` | `src/main/java/com/scaler/paymentservice/gateways/GatewayState.java` | What a gateway says, in our words. |
| 05 | 3 | `05-GatewayLink.java` | `src/main/java/com/scaler/paymentservice/gateways/GatewayLink.java` | The link that a gateway gives, in our words. |
| 06 | 3 | `06-RazorpayGateway.java` | `src/main/java/com/scaler/paymentservice/gateways/RazorpayGateway.java` | The Razorpay class, with one method for all calls (`call`), and the new methods `fetchState` and `statusOf`. |
| 07 | 3 | `07-PaymentService.java` | `src/main/java/com/scaler/paymentservice/services/PaymentService.java` | The payment service, with the rule `apply`. TYPE `sync` inside it. |
| 08 | 3 | `08-PaymentController.java` | `src/main/java/com/scaler/paymentservice/controllers/PaymentController.java` | The controller, with a new door `POST /payments/{id}/sync`. |
| 09 | 4 | `09-PaymentRepo.java` | `src/main/java/com/scaler/paymentservice/repositories/PaymentRepo.java` | One new question for the repository: the PENDING payments that are old enough. |
| 10 | 4 | `10-PaymentServiceApplication.java` | `src/main/java/com/scaler/paymentservice/PaymentServiceApplication.java` | The application class with `@EnableScheduling`. |
| 11 | 4 | `11-application.properties.add.txt` | `src/main/resources/application.properties  (add at the end)` | Add to the end of `application.properties`. |
| 12 | 4 | `12-ReconciliationJob.java` | `src/main/java/com/scaler/paymentservice/services/ReconciliationJob.java` | The job, without its method `run`. TYPE `run` inside it. |
| 13 | 6 | `13-GatewayRegistry.java` | `src/main/java/com/scaler/paymentservice/gateways/GatewayRegistry.java` | The registry. |
| 14 | 6 | `14-V3__payment_gateway.sql` | `src/main/resources/db/migration/V3__payment_gateway.sql` | A column that says which gateway has the payment. |
| 15 | 6 | `15-Payment.java` | `src/main/java/com/scaler/paymentservice/models/Payment.java` | The Payment class with the new field `gateway`. |
| 16 | 6 | `16-CreatePaymentRequest.java` | `src/main/java/com/scaler/paymentservice/dtos/CreatePaymentRequest.java` | The request, with two new optional fields: `gateway` and `currency`. |
| 17 | 6 | `17-PaymentDto.java` | `src/main/java/com/scaler/paymentservice/dtos/PaymentDto.java` | The answer, with the gateway. |
| 18 | 6 | `18-RazorpayGateway.java` | `src/main/java/com/scaler/paymentservice/gateways/RazorpayGateway.java` | The Razorpay class, now an adapter: `implements PaymentGateway`, with `name()`. |
| 19 | 6 | `19-PaymentService.java` | `src/main/java/com/scaler/paymentservice/services/PaymentService.java` | The payment service, with the registry instead of Razorpay. |
| 20 | 7 | `20-StripeGateway.java` | `src/main/java/com/scaler/paymentservice/gateways/StripeGateway.java` | The Stripe class, with its form, its `call` and `createLink`. TYPE `statusOf` inside it. |
| 21 | 7 | `21-application.properties.add.txt` | `src/main/resources/application.properties  (add at the end)` | Add to the end of `application.properties`. |
| 22 | 9 | `22-GatewayEvent.java` | `src/main/java/com/scaler/paymentservice/gateways/GatewayEvent.java` | A webhook message, after its signature was checked. |
| 23 | 9 | `23-InvalidWebhookException.java` | `src/main/java/com/scaler/paymentservice/gateways/InvalidWebhookException.java` | The error for a bad signature. |
| 24 | 9 | `24-WebhookPayload.java` | `src/main/java/com/scaler/paymentservice/dtos/WebhookPayload.java` | The part of Razorpay's webhook body that we read. |
| 25 | 9 | `25-Hmac.java` | `src/main/java/com/scaler/paymentservice/webhook/Hmac.java` | HMAC SHA256, as hex. Both gateways use it. |
| 26 | 9 | `26-RazorpayWebhookVerifier.java` | `src/main/java/com/scaler/paymentservice/webhook/RazorpayWebhookVerifier.java` | The signature check of Razorpay. |
| 27 | 9 | `27-StripeWebhookVerifier.java` | `src/main/java/com/scaler/paymentservice/webhook/StripeWebhookVerifier.java` | The signature check of Stripe, without its method `matches`. TYPE `matches` inside it. |
| 28 | 9 | `28-RazorpayGateway.java` | `src/main/java/com/scaler/paymentservice/gateways/RazorpayGateway.java` | The Razorpay adapter, with `parseEvent`. |
| 29 | 9 | `29-StripeGateway.java` | `src/main/java/com/scaler/paymentservice/gateways/StripeGateway.java` | The Stripe adapter, with `parseEvent`. It keeps the methods that you typed. |
| 30 | 9 | `30-PaymentRepo.java` | `src/main/java/com/scaler/paymentservice/repositories/PaymentRepo.java` | The repository, with the question that a webhook needs. |
| 31 | 9 | `31-WebhookEventStore.java` | `src/main/java/com/scaler/paymentservice/webhook/WebhookEventStore.java` | The events that we have handled. |
| 32 | 9 | `32-V4__webhook_event.sql` | `src/main/resources/db/migration/V4__webhook_event.sql` | The table of events. |
| 33 | 9 | `33-WebhookController.java` | `src/main/java/com/scaler/paymentservice/controllers/WebhookController.java` | The webhook door. |
| 34 | 9 | `34-SecurityConfig.java` | `src/main/java/com/scaler/paymentservice/config/SecurityConfig.java` | The security rules, with the door `/webhooks/*` open without a token. |
| 35 | 9 | `35-ApiExceptionHandler.java` | `src/main/java/com/scaler/paymentservice/exceptions/ApiExceptionHandler.java` | The error handler, with a title that fits two gateways. |
| 36 | 9 | `36-PaymentService.java` | `src/main/java/com/scaler/paymentservice/services/PaymentService.java` | The payment service, with the event store. TYPE `handleEvent` inside it. |
| 37 | 9 | `37-application.properties.add.txt` | `src/main/resources/application.properties  (add at the end)` | Add to the end of `application.properties`. |
| 38 | 10 | `38-GatewayException.java` | `src/main/java/com/scaler/paymentservice/gateways/GatewayException.java` | The gateway error, with `outcomeUnknown()`: did we get an answer, or not? |
| 39 | 10 | `39-PaymentStatus.java` | `src/main/java/com/scaler/paymentservice/models/PaymentStatus.java` | Two more states, and the moves out of PAID. |
| 40 | 10 | `40-Payment.java` | `src/main/java/com/scaler/paymentservice/models/Payment.java` | The Payment class with the refunded amount. |
| 41 | 10 | `41-PaymentDto.java` | `src/main/java/com/scaler/paymentservice/dtos/PaymentDto.java` | The answer, with the refunded amount. |
| 42 | 10 | `42-V5__refund.sql` | `src/main/resources/db/migration/V5__refund.sql` | The refund table. |
| 43 | 10 | `43-RefundStatus.java` | `src/main/java/com/scaler/paymentservice/models/RefundStatus.java` | The states of a refund. |
| 44 | 10 | `44-Refund.java` | `src/main/java/com/scaler/paymentservice/models/Refund.java` | The refund row. |
| 45 | 10 | `45-RefundRepo.java` | `src/main/java/com/scaler/paymentservice/repositories/RefundRepo.java` | The refund repository. |
| 46 | 10 | `46-RefundRequest.java` | `src/main/java/com/scaler/paymentservice/dtos/RefundRequest.java` | What the caller sends. |
| 47 | 10 | `47-RefundDto.java` | `src/main/java/com/scaler/paymentservice/dtos/RefundDto.java` | What we send back. |
| 48 | 10 | `48-GatewayRefund.java` | `src/main/java/com/scaler/paymentservice/gateways/GatewayRefund.java` | A refund, in our words. |
| 49 | 10 | `49-PaymentGateway.java` | `src/main/java/com/scaler/paymentservice/gateways/PaymentGateway.java` | The interface, with `refund`. |
| 50 | 10 | `50-RazorpayGateway.java` | `src/main/java/com/scaler/paymentservice/gateways/RazorpayGateway.java` | The Razorpay adapter, with `refund`. |
| 51 | 10 | `51-StripeGateway.java` | `src/main/java/com/scaler/paymentservice/gateways/StripeGateway.java` | The Stripe adapter, with `refund`. |
| 52 | 10 | `52-RefundService.java` | `src/main/java/com/scaler/paymentservice/services/RefundService.java` | The refund service. |
| 53 | 10 | `53-PaymentController.java` | `src/main/java/com/scaler/paymentservice/controllers/PaymentController.java` | The controller, with the refund doors. |

You TYPE these in class (the answers are in the reference project): `sync` in `PaymentService`, `run` in `ReconciliationJob`, the interface `PaymentGateway`, `statusOf` in `StripeGateway`, `matches` in `StripeWebhookVerifier` and `handleEvent` in `PaymentService`.

`tools/fake_razorpay.py` and `tools/fake_stripe.py` are the pretend gateways. `given/webhook/` has the two scripts that pretend to be a gateway and sign a webhook call.
