
```mermaid
erDiagram

    UserProfile ||--o{ Modul : "besitzt"
    Modul ||--o{ Kurs : "beinhaltet"
    UserProfile ||--o{ Kurs : "leitet"
    Kurs ||--o{ Einheit : "beinhaltet"
    UserProfile }o--o{ Kurs : "ist_angemeldet_für"
```