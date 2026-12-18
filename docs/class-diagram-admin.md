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
        -Command command
        -Stack~Command~ history
        +setCommand(Command)
        +buttonWasPressed()
        +undoButtonWasPressed()
    }
    class AdminService {
        <<interface>>
    }
    Command <|.. CreateUserCommand
    Command <|.. EditUserCommand
    Command <|.. DeleteUserCommand
    Command <|.. SetUserActiveCommand
    Command <|.. CreateLookupCommand
    Command <|.. EditLookupCommand
    Command <|.. DeleteLookupCommand
    CommandInvoker o--> Command : history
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
    CommandInvoker ..> AuditRepository : logs to
```

## Proxy pattern

![Proxy pattern UML](proxy-pattern.png)

```mermaid
classDiagram
    class AdminService {
        <<interface>>
        +addUser(User, String) int
        +updateUser(User, String)
        +deleteUser(int)
        +setUserActive(int, boolean)
        +addLookup(Lookup) int
        +getDashboardCounts() DashboardCounts
        +getAuditLog(String, LocalDate) List~AuditEntry~
        +updateSettings(OrganizationSettings)
    }
    class AdminServiceProxy {
        -AdminService realService
        -requireAdmin()
        -requireStaff()
        -requireOwnAccount(int)
    }
    AdminService <|.. RealAdminService
    AdminService <|.. AdminServiceProxy
    AdminServiceProxy --> AdminService : realService
    AdminServiceProxy ..> Session : who is logged in?

    class BeneficiaryService {
        <<interface>>
        +addBeneficiary(Beneficiary)
        +deleteBeneficiary(int)
        +addDistribution(Distribution)
        +updateDistribution(Distribution)
        +deleteDistribution(int)
    }
    class BeneficiaryServiceProxy {
        -BeneficiaryService realService
        -requireStaff()
    }
    BeneficiaryService <|.. RealBeneficiaryService
    BeneficiaryService <|.. BeneficiaryServiceProxy
    BeneficiaryServiceProxy --> BeneficiaryService : realService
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
