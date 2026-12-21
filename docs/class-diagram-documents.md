# Class diagram: Template Method for generated documents (issue 29)

## Template Method pattern

```mermaid
classDiagram
    class GeneratedDocument {
        <<abstract>>
        #OrganizationSettings organization
        +generate() String
        +getTitle()* String
        #body()* String
        #needsSignature() boolean
        #header() String
        #signature() String
        #footer() String
    }
    class DonationReceipt {
        -Donation donation
        -DonationComponent total
        -Payment payment
        +DonationReceipt(Donation, DonationComponent, Payment)
        +getTitle() String
        #body() String
    }
    class VolunteerCertificate {
        -Volunteer volunteer
        -List~Assignment~ assignments
        +VolunteerCertificate(Volunteer, List~Assignment~)
        +getTitle() String
        #body() String
        #needsSignature() boolean
    }
    class TaxDocument {
        -String donorName
        -int year
        -List~Donation~ donations
        +TaxDocument(String, int, List~Donation~)
        +getTitle() String
        #body() String
    }
    class ImpactReport {
        -Program program
        +ImpactReport(Program)
        +getTitle() String
        #body() String
    }
    class OrganizationSettings {
        -String name
        -String address
        -String taxNumber
    }
    GeneratedDocument <|-- DonationReceipt
    GeneratedDocument <|-- VolunteerCertificate
    GeneratedDocument <|-- TaxDocument
    GeneratedDocument <|-- ImpactReport
    GeneratedDocument --> OrganizationSettings : header and footer
    GeneratedDocument ..> SettingsRepository : reads
    DonationReceipt --> Donation
    DonationReceipt --> DonationComponent : total with add-ons
    DonationReceipt --> Payment : latest payment
    VolunteerCertificate --> Volunteer
    VolunteerCertificate o-- Assignment
    TaxDocument o-- Donation
```

`generate()`, `header()`, `signature()` and `footer()` are final.

## Documents screens (MVC)

```mermaid
classDiagram
    class DonationController {
        +receipt(Donation) DonationReceipt
        +taxDocument(Donation, String) TaxDocument
    }
    class VolunteerController {
        +certificate(int) VolunteerCertificate
    }
    class DonationRepository {
        <<interface>>
        +findInYear(int) List~Donation~
    }
    class DocumentDialog {
        +show(Window, GeneratedDocument)$
    }
    DonationView --> DonationController
    VolunteerView --> VolunteerController
    DonationView ..> DocumentDialog
    VolunteerView ..> DocumentDialog
    DocumentDialog ..> GeneratedDocument : generate()
    DonationController ..> DonationReceipt : creates
    DonationController ..> TaxDocument : creates
    DonationController ..> DonationRepository
    VolunteerController ..> VolunteerCertificate : creates
```
