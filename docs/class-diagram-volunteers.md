# Class diagram: volunteer tasks and preferences (issue 32)

```mermaid
classDiagram
    class Volunteer {
        -int id
        -Integer userId
        -String name
        -String skills
        -String availableDays
        -String preferredCategories
        -String preferredTaskTypes
        -BigDecimal totalHours
        +hasSkill(String) boolean
        +isAvailableOn(LocalDate) boolean
        +prefersCategory(String) boolean
        +prefersTaskType(String) boolean
    }
    class VolunteerTask {
        -int id
        -String title
        -LocalDate date
        -String skill
        -BigDecimal estimatedHours
    }
    class Assignment {
        -int id
        -int volunteerId
        -Integer eventId
        -Integer taskId
        -String activity
        -LocalDate date
        -String skill
        -BigDecimal hours
    }
    class HourLog {
        -int id
        -int assignmentId
        -String activity
        -LocalDate date
        -BigDecimal hours
    }
    class VolunteerTaskRepository {
        <<interface>>
        +add(VolunteerTask)
        +findAll() List~VolunteerTask~
        +findById(int) Optional~VolunteerTask~
        +update(VolunteerTask)
        +delete(int)
    }
    class TaskController {
        +getAll() List~VolunteerTask~
        +add(String, LocalDate, String, BigDecimal)
        +update(int, String, LocalDate, String, BigDecimal)
        +delete(int)
    }
    class AssignmentController {
        +suitableVolunteers(Event, String) List~Volunteer~
        +suitableVolunteers(VolunteerTask) List~Volunteer~
        +add(Volunteer, Event, VolunteerTask, String)
        +update(int, Volunteer, Event, VolunteerTask, String)
        +delete(int)
    }
    class VolunteerController {
        +getCategories() List~String~
        +add(String, User, List, Collection, List, List)
        +update(int, String, User, List, Collection, List, List)
        +certificate(int) VolunteerCertificate
    }
    CrudView <|-- TaskView
    CrudView <|-- AssignmentView
    CrudView <|-- VolunteerView
    TaskView --> TaskController
    AssignmentView --> AssignmentController
    AssignmentView --> TaskController
    VolunteerView --> VolunteerController
    TaskController ..> VolunteerTaskRepository
    AssignmentController ..> AssignmentRepository
    AssignmentController ..> VolunteerRepository
    VolunteerTaskRepository ..> VolunteerTask
    Assignment --> Volunteer
    Assignment --> "0..1" Event
    Assignment --> "0..1" VolunteerTask
    HourLog --> Assignment
    VolunteerCertificate --> Assignment
```
