# Class diagram: Command, Proxy and admin pages (issues 26, 27, 28)

## Command pattern

![Command pattern UML](command-pattern.png)

```mermaid
classDiagram
    class Command {
        <<interface>>
        +execute()
        +undo()
        +getAction() String
        +getRecord() String
    }
    class CommandInvoker {
        -AdminService service
        -Command command = NoCommand
        -Stack~Command~ history
        +CommandInvoker(AdminService)
        +setCommand(Command)
        +buttonWasPressed()
        +undoButtonWasPressed()
    }
    class SetUserActiveCommand {
        -boolean active
        -boolean prevActive
        +execute()
        +undo()
    }
    class AdminService {
        <<interface>>
        +getUser(int) User
        +setUserActive(int, boolean)
        +logAction(String, String)
    }
    Command <|.. NoCommand
    Command <|.. CreateUserCommand
    Command <|.. EditUserCommand
    Command <|.. DeleteUserCommand
    Command <|.. SetUserActiveCommand
    Command <|.. CreateLookupCommand
    Command <|.. EditLookupCommand
    Command <|.. DeleteLookupCommand
    CommandInvoker o--> Command : history
    CommandInvoker --> AdminService : logAction
    CreateUserCommand --> AdminService : receiver
    EditUserCommand --> AdminService : receiver
    DeleteUserCommand --> AdminService : receiver
    SetUserActiveCommand --> AdminService : receiver
    CreateLookupCommand --> AdminService : receiver
    EditLookupCommand --> AdminService : receiver
    DeleteLookupCommand --> AdminService : receiver
    UserController *--> CommandInvoker
    LookupController *--> CommandInvoker
    UserController ..> Command : creates
    LookupController ..> Command : creates
```

## Proxy pattern

![Proxy pattern UML](proxy-pattern.png)

```mermaid
classDiagram
    class AdminService {
        <<interface>>
        +listUsers() List~User~
        +addUser(User, String) int
        +updateUser(User, String)
        +deleteUser(int)
        +setUserActive(int, boolean)
        +addLookup(Lookup) int
        +getDashboardCounts() DashboardCounts
        +logAction(String, String)
        +getAuditLog(String, LocalDate) List~AuditEntry~
        +updateSettings(OrganizationSettings)
    }
    class AdminServiceProxy {
        -AdminService realService
        +AdminServiceProxy()
        -requireLoggedIn()
        -requireAdmin()
        -requireStaff()
        -requireOwnAccount(int)
    }
    AdminService <|.. RealAdminService
    AdminService <|.. AdminServiceProxy
    AdminServiceProxy --> RealAdminService : creates and delegates to
    AdminServiceProxy ..> Session : who is logged in?
    UserController --> AdminService
    LookupController --> AdminService

    class BeneficiaryService {
        <<interface>>
        +addBeneficiary(Beneficiary)
        +getBeneficiary(int) Beneficiary
        +updateBeneficiary(Beneficiary)
        +deleteBeneficiary(int)
        +addDistribution(Distribution)
        +updateDistribution(Distribution)
        +deleteDistribution(int)
    }
    class BeneficiaryServiceProxy {
        -BeneficiaryService realService
        +BeneficiaryServiceProxy()
        -requireStaff()
    }
    BeneficiaryService <|.. RealBeneficiaryService
    BeneficiaryService <|.. BeneficiaryServiceProxy
    BeneficiaryServiceProxy --> RealBeneficiaryService : creates and delegates to
    BeneficiaryServiceProxy ..> Session : who is logged in?
    BeneficiaryController --> BeneficiaryService
```

## Admin pages (MVC)

```mermaid
classDiagram
    CrudView <|-- ReadOnlyView
    ReadOnlyView <|-- DashboardView
    ReadOnlyView <|-- AuditLogView
    CrudView <|-- SettingsView
    DashboardView --> AdminController
    AuditLogView --> AdminController
    SettingsView --> AdminController
    AdminController --> AdminService
    RealAdminService ..|> AdminService
    RealAdminService ..> AuditRepository
    RealAdminService ..> DashboardRepository
    RealAdminService ..> SettingsRepository
    AuditRepository ..> AuditEntry
    DashboardRepository ..> DashboardCounts
    SettingsRepository ..> OrganizationSettings
```
