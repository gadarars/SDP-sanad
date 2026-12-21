# Class diagram: payments and payment gateways (issues 24 and 25)

## Adapter pattern: payment gateways

```mermaid
classDiagram
    class PaymentGateway {
        <<interface>>
        +getName() String
        +charge(BigDecimal, PaymentDetails) GatewayResult
        +refund(String, BigDecimal) GatewayResult
    }
    class OnlineMethod {
        +pay(BigDecimal, PaymentInput) Payment
    }
    class PaymentController {
        +refund(Payment)
    }
    class GatewayResult {
        <<record>>
        +boolean success
        +String reference
        +String message
        +String cardLast4
        +ok(String, String)$ GatewayResult
        +failed(String)$ GatewayResult
    }
    class PaymentDetails {
        <<record>>
        +String account
        +String expiry
        +String secret
    }
    class CardAdapter {
        -CardProcessor processor
        +CardAdapter(CardProcessor)
        +charge(BigDecimal, PaymentDetails) GatewayResult
        +refund(String, BigDecimal) GatewayResult
    }
    class CardProcessor {
        +authorize(String, int, int, String, long) Authorization
        +reverse(String, long) boolean
    }
    class Authorization {
        <<record>>
        +boolean approved
        +String authCode
        +String declineReason
    }
    class FawryAdapter {
        -FawryClient fawry
        +FawryAdapter(FawryClient)
        +charge(BigDecimal, PaymentDetails) GatewayResult
        +refund(String, BigDecimal) GatewayResult
    }
    class FawryClient {
        +payByCode(String, String, double) String
        +cancelPayment(String, String) String
    }
    class MobileWalletAdapter {
        -MobileWalletClient wallet
        +MobileWalletAdapter(MobileWalletClient)
        +charge(BigDecimal, PaymentDetails) GatewayResult
        +refund(String, BigDecimal) GatewayResult
    }
    class MobileWalletClient {
        -Map~String, Integer~ balances
        +transfer(String, String, int) long
        +reverse(long) long
    }
    class WalletException {
        +WalletException(String)
    }
    class PaymentGateways {
        -Map~String, PaymentGateway~ GATEWAYS$
        +all()$ List~PaymentGateway~
        +byName(String)$ PaymentGateway
    }
    PaymentGateway <|.. CardAdapter
    PaymentGateway <|.. FawryAdapter
    PaymentGateway <|.. MobileWalletAdapter
    CardAdapter --> CardProcessor : adaptee
    FawryAdapter --> FawryClient : adaptee
    MobileWalletAdapter --> MobileWalletClient : adaptee
    CardProcessor ..> Authorization : returns
    MobileWalletClient ..> WalletException : throws
    OnlineMethod ..> PaymentGateway : charge()
    PaymentController ..> PaymentGateway : refund()
    PaymentGateway ..> GatewayResult : returns
    PaymentGateway ..> PaymentDetails : reads
    PaymentGateways o-- PaymentGateway
```

Roles: `PaymentGateway` is the Target; `CardProcessor`, `FawryClient` and `MobileWalletClient` are the Adaptees,
each with its own method names, parameters and way of failing (an `Authorization` object, a `"status|text"` line and
a thrown `WalletException`); the three `*Adapter` classes are the Adapters. `OnlineMethod` (to charge) and
`PaymentController` (to refund) are the Clients.

## Payments (MVC) and the donation methods that take them

```mermaid
classDiagram
    class Payment {
        -int id
        -Integer donationId
        -Integer registrationId
        -Integer userId
        -String payer
        -BigDecimal amount
        -String method
        -PaymentStatus status
        -String gateway
        -String gatewayReference
        -String refundReference
        -String cardLast4
        -String chequeNumber
        -String bank
        -LocalDateTime createdAt
        -LocalDateTime updatedAt
        +online(BigDecimal, String, String, String)$ Payment
        +cheque(BigDecimal, String, String)$ Payment
        +getPaysFor() String
        +isPendingCheque() boolean
        +describe() String
    }
    class PaymentStatus {
        <<enumeration>>
        PENDING
        PAID
        FAILED
        REFUNDED
    }
    class PaymentInput {
        <<record>>
        +String gateway
        +PaymentDetails details
        +String chequeNumber
        +String bank
        +none()$ PaymentInput
    }
    class PaymentRepository {
        <<interface>>
        +add(Payment)
        +findAll() List~Payment~
        +findByUserId(int) List~Payment~
        +findById(int) Optional~Payment~
        +findByDonation(int) List~Payment~
        +findUnreceivedDonationIds() Set~Integer~
        +updateStatus(int, PaymentStatus, LocalDateTime)
        +refund(int, String, LocalDateTime)
    }
    class DonationMethod {
        <<interface>>
        +getName() String
        +getLabel() String
        +process(Donation) String
        +pay(BigDecimal, PaymentInput) Payment
    }
    class OnlineMethod {
        +pay(BigDecimal, PaymentInput) Payment
    }
    class CheckMethod {
        +pay(BigDecimal, PaymentInput) Payment
    }
    class InKindMethod {
        +pay(BigDecimal, PaymentInput) Payment
    }
    class DonationController {
        +getGateways() List~String~
        +check(int, String, BigDecimal, DonationMethod, List~AddOn~)
        +add(Integer, String, BigDecimal, DonationMethod, List~AddOn~, PaymentInput) GeneratedDocument
        +update(int, Integer, String, BigDecimal, DonationMethod, List~AddOn~, PaymentInput) GeneratedDocument
        +delete(int)
        +total(List~Donation~) BigDecimal
        +taxDocument(Donation, String) TaxDocument
        -hasPayment(int)$ boolean
        -received(List~Donation~)$ List~Donation~
        +receipt(Donation) DonationReceipt
        -payAndSave(Donation, PaymentInput) GeneratedDocument
    }
    class PaymentController {
        +getAll() List~Payment~
        +canManage() boolean
        +refund(Payment)
        +markCleared(Payment)
        +markBounced(Payment)
    }
    class DonationReceipt {
        -Donation donation
        -DonationComponent total
        -Payment payment
        +DonationReceipt(Donation, DonationComponent, Payment)
    }
    class PaymentView {
        -PaymentController controller
        #load() List~Payment~
        -refund(Payment)
    }
    class DonationView {
        -DonationController controller
        #add()
        #update(Donation)
        -cheque() PaymentInput
        -showChequeFields()
    }
    class ReadOnlyView~T~ {
        <<abstract>>
        #ReadOnlyView(String, String)
    }
    DonationMethod <|.. OnlineMethod
    DonationMethod <|.. CheckMethod
    DonationMethod <|.. InKindMethod
    DonationMethod ..> Payment : creates
    OnlineMethod ..> PaymentGateway : charge()
    OnlineMethod ..> PaymentGateways : byName()
    PaymentInput --> PaymentDetails
    Payment --> PaymentStatus
    Payment --> Donation : pays for
    Payment --> Registration : pays for
    DonationView --> DonationController
    DonationView ..> PaymentInput : builds
    ReadOnlyView <|-- PaymentView
    PaymentView --> PaymentController
    DonationController ..> DonationMethod : pay()
    DonationController ..> PaymentRepository
    DonationController --> CheckoutFacade : online donations
    DonationController ..> DonationReceipt : creates
    PaymentController ..> PaymentRepository
    PaymentController ..> PaymentGateways : refund()
    DonationReceipt --> Payment : latest payment
    PaymentRepository ..> Payment : maps
```

Only a card's last 4 digits are stored; the full number, CVV and wallet PIN live only in `PaymentDetails`, which is
never saved. An in-kind donation's `pay()` returns null, so it records no payment. A cheque starts `PENDING` and staff
mark it cleared (`PAID`) or bounced (`FAILED`). Refunded donations and cheques that have not cleared are left out of
the donation totals and the tax document. A donation with a payment cannot be deleted.
