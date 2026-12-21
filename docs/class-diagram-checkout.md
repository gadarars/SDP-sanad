# Class diagram: online checkout (issue 30)

## Facade pattern: CheckoutFacade

```mermaid
classDiagram
    class CheckoutDialog {
        -GeneratedDocument receipt
        +CheckoutDialog(Window, BigDecimal, List~String~, Function)
        +checkout() GeneratedDocument
    }
    class DonationView {
        -DonationController controller
        #add()
        #update(Donation)
        -checkout(int, BigDecimal, Function)
    }
    class DonationController {
        -CheckoutFacade checkout
        +getGateways() List~String~
        +check(int, String, BigDecimal, DonationMethod, List~AddOn~)
        +add(Integer, String, BigDecimal, DonationMethod, List~AddOn~, PaymentInput) GeneratedDocument
        +update(int, Integer, String, BigDecimal, DonationMethod, List~AddOn~, PaymentInput) GeneratedDocument
    }
    class CheckoutFacade {
        -Jdbi jdbi
        -DonationRepository donations
        -PaymentRepository payments
        -UserRepository users
        -Notifier notifier
        +getGateways() List~String~
        +donate(Donation, DonationComponent, PaymentInput) DonationReceipt
        -save(Donation, Payment)
        -notifyDonor(Donation, Payment)
    }
    class OnlineMethod {
        +pay(BigDecimal, PaymentInput) Payment
    }
    class PaymentGateway {
        <<interface>>
        +charge(BigDecimal, PaymentDetails) GatewayResult
        +refund(String, BigDecimal) GatewayResult
    }
    class PaymentGateways {
        +all()$ List~PaymentGateway~
        +byName(String)$ PaymentGateway
    }
    class PaymentRepository {
        <<interface>>
        +add(Payment)
    }
    class DonationRepository {
        <<interface>>
        +add(Donation, LocalDate) int
        +update(Donation)
    }
    class UserRepository {
        <<interface>>
        +findById(int) Optional~User~
    }
    class GeneratedDocument {
        <<abstract>>
        +generate() String
    }
    class DonationReceipt {
        +DonationReceipt(Donation, DonationComponent, Payment)
    }
    class Notifier {
        -NotificationSender sender
        +setSender(NotificationSender)
        +send(User, String)
    }
    class NotificationSender {
        <<interface>>
        +send(User, String)
    }
    class NotificationSenders {
        +forUser(User)$ NotificationSender
    }
    DonationView --> DonationController
    DonationView ..> CheckoutDialog : opens
    CheckoutDialog ..> DonationController : pays through
    DonationController --> CheckoutFacade : donate()
    CheckoutFacade ..> OnlineMethod : pay()
    OnlineMethod ..> PaymentGateway : charge()
    CheckoutFacade ..> PaymentGateways : getGateways(), refund()
    PaymentGateways o-- PaymentGateway
    CheckoutFacade --> PaymentRepository
    CheckoutFacade --> DonationRepository
    CheckoutFacade --> UserRepository
    CheckoutFacade ..> DonationReceipt : creates
    GeneratedDocument <|-- DonationReceipt
    CheckoutFacade --> Notifier
    CheckoutFacade ..> NotificationSenders : forUser()
    NotificationSenders ..> NotificationSender : picks
    Notifier o-- NotificationSender
```

Roles: `CheckoutFacade` is the Facade and `DonationController` its Client. The subsystems behind it are payment
(`OnlineMethod`, the gateways, `PaymentRepository`), donation (`DonationRepository`), document (`DonationReceipt`) and
notification (`Notifier` and its senders).

`donate()` charges first. A refused charge saves nothing and its message is shown in the dialog. The donation and its
payment are saved in one transaction, and the charge is given back if that fails. A donor with no account, email or phone
is not notified. Cheque and in-kind donations take no online payment, so they do not go through the checkout.
