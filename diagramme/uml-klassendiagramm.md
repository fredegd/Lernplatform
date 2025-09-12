```mermaid
classDiagram
    direction LR

    class UserProfile {
        +Long id
        +String vorname
        +String nachname
        +String email
        +UserRole role
        +Set~Kurs~ enrolledKurse
    }

    class Modul {
        +Long id
        +String titel
        +UserProfile owner
        +List~Kurs~ kurse
    }

    class Kurs {
        +Long id
        +String titel
        +UserProfile kursLeiter
        +Modul modul
        +List~Einheit~ einheiten
        +Set~UserProfile~ teilnehmende
    }

    class Einheit {
        +Long id
        +String titel
        +String einheitInhalt
        +Kurs kurs
    }

    class UserRole {
        <<Enumeration>>
        ROLE_ADMIN
        ROLE_DOZENT
        ROLE_STUDENT
    }

    UserProfile "1" -- "0..*" Modul : besitzt
    UserProfile "1" -- "0..*" Kurs : leitet
    UserProfile "0..*" -- "0..*" Kurs : ist eingeschrieben in
    Modul "1" -- "0..*" Kurs : beinhaltet
    Kurs "1" -- "0..*" Einheit : beinhaltet
    UserProfile --|> UserRole : hat
```
