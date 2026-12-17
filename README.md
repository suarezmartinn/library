```mermaid
classDiagram
    class Book {
        -Long id
        -String title
        -String author
        -String isbn
        -int totalCopies
        -int availableCopies
        +hasAvailableCopies() boolean
        +decreaseAvailableCopies() void
        +increaseAvailableCopies() void
    }

    class Member {
        -Long id
        -String name
        -String email
        -LocalDate registrationDate
        -MemberStatus status
        +isActive() boolean
        +suspend() void
        +activate() void
    }

    class Loan {
        -Long id
        -LocalDate loanDate
        -LocalDate expectedReturnDate
        -LocalDate actualReturnDate
        -LoanStatus status
        +isOverdue() boolean
        +markAsReturned() void
    }

    class MemberStatus {
        <<enumeration>>
        ACTIVE
        SUSPENDED
    }

    class LoanStatus {
        <<enumeration>>
        ACTIVE
        RETURNED
        OVERDUE
    }

    Book "1" --> "0..*" Loan : tiene
    Member "1" --> "0..*" Loan : realiza
    Member --> MemberStatus : tiene
    Loan --> LoanStatus : tiene
```

Decisiones de negocio:

- Al momento de asociar una nueva persona a la biblioteca, la fecha de alta es OPCIONAL: de esta manera, contemplamos la posibilidad de cargar los socios de la biblioteca ya existentes al momento de implementar el nuevo sistema. En cambio, para un socio nuevo, tomaremos por defecto la fecha actual. Lo mas conveniente sería un endpoint dedicado a la migración o alta de socios preexistentes, para hacerlo de manera masiva y no tener que ir 1 por 1. No lo resolveré en este challenge.
- Al momento de informar un préstamo, la fecha del mismo es OPCIONAL: contemplamos la posibilidad de cargar préstamos preexistentes al nuevo sistema. Si no se informa fecha, tomamos por defecto la fecha actual. Misma observación que para alta de socios: es más conveniente tener un endpoint dedicado a la carga de préstamos preexistentes. No lo resolveré en este challenge.
- No permitimos modificar la fecha de alta de un socio: no aplica para el alcance de este challenge. Con más tiempo disponible, se trataría de una funcionalidad solamente habilitada a usuarios de tipo ADMIN.
- Al actualizar un libro permitimos modificar la cantidad de copias disponibles, validando que la cantidad total informada no sea menor a la de los ejemplares con préstamos activos. Es una forma de contemplar la actualización del stock por roturas y/o pérdidas. Es necesario tener una funcionalidad específica para este caso.
- No permitimos actualizar socios suspendidos (con baja lógica).

Decisiones de implementación:

- Utilicé el patrón ObjectMother para los fixtures de los tests por una cuestión de simplicidad, con más tiempo crearía los TestDataBuilder correspondientes.
- Tanto BookService como MemberService inyectan LoanRepository para simplificar el desarrollo de este proyecto. Lo ideal sería tener un servicio dedicado (ej: LoanValidationService) para realizar estas comprobaciones.