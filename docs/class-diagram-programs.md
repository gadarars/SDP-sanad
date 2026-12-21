# Class diagram: programs and their impact (issue 31)

## Programs and assessments (MVC)

```mermaid
classDiagram
    class Program {
        -int id
        -String name
        -String need
        -int reached
        -BigDecimal itemsDistributed
        -BigDecimal firstScore
        -BigDecimal latestScore
    }
    class Assessment {
        -int id
        -int beneficiaryId
        -int programId
        -String programName
        -LocalDate assessedOn
        -int score
        -String notes
    }
    class Distribution {
        -int id
        -int beneficiaryId
        -Integer programId
        -String programName
        -String item
        -BigDecimal quantity
        -LocalDate givenOn
    }
    class ProgramRepository {
        <<interface>>
        +add(Program)
        +findAll() List~Program~
        +findById(int) Optional~Program~
        +update(Program)
        +delete(int)
    }
    class AssessmentRepository {
        <<interface>>
        +add(Assessment)
        +findByBeneficiary(int) List~Assessment~
        +update(Assessment)
        +delete(int)
    }
    class ProgramController {
        +getAll() List~Program~
        +add(String, String)
        +update(int, String, String)
        +delete(int)
        +impactReport(int) ImpactReport
    }
    class BeneficiaryController {
        +getPrograms() List~Program~
        +addDistribution(int, Program, String, BigDecimal, LocalDate)
        +updateDistribution(int, Program, String, BigDecimal, LocalDate)
        +getAssessments(int) List~Assessment~
        +addAssessment(int, Program, LocalDate, Integer, String)
        +updateAssessment(int, Program, LocalDate, Integer, String)
        +deleteAssessment(int)
    }
    CrudView <|-- ProgramView
    CrudView <|-- AssessmentView
    CrudView <|-- DistributionView
    ProgramView --> ProgramController
    AssessmentView --> BeneficiaryController
    DistributionView --> BeneficiaryController
    BeneficiaryView *-- DistributionView
    BeneficiaryView *-- AssessmentView
    ProgramController --> BeneficiaryService
    BeneficiaryController --> BeneficiaryService
    ProgramController ..> ProgramRepository
    BeneficiaryController ..> AssessmentRepository
    ProgramRepository ..> Program
    AssessmentRepository ..> Assessment
    Distribution --> "0..1" Program
    Assessment --> Program
    Assessment --> Beneficiary
    ProgramController ..> ImpactReport : creates
    ImpactReport --> Program
    GeneratedDocument <|-- ImpactReport
```

## Proxy pattern: new protected operations

```mermaid
classDiagram
    class BeneficiaryService {
        <<interface>>
        +addProgram(Program)
        +updateProgram(Program)
        +deleteProgram(int)
        +addAssessment(Assessment)
        +updateAssessment(Assessment)
        +deleteAssessment(int)
    }
    BeneficiaryService <|.. RealBeneficiaryService
    BeneficiaryService <|.. BeneficiaryServiceProxy
    BeneficiaryServiceProxy --> RealBeneficiaryService : creates and delegates to
    RealBeneficiaryService ..> ProgramRepository
    RealBeneficiaryService ..> AssessmentRepository
```
