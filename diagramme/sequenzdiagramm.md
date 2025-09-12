```mermaid
sequenceDiagram
    participant Browser
    participant Controller
    participant Service
    participant Repository
    participant Database

    Browser->>+Controller: HTTP Request (z.B. /kurse/create)
    Controller->>+Service: Ruft Service-Methode auf (z.B. authService.register)
    Service->>+Repository: Nutzt Repository zur Dateninteraktion (z.B. userProfileRepository.save)
    Repository->>+Database: Führt Datenbankoperation aus (z.B. INSERT)
    Database-->>-Repository: Gibt Ergebnis zurück
    Repository-->>-Service: Gibt Daten an Service zurück
    Service-->>-Controller: Gibt Ergebnis an Controller zurück
    Controller-->>-Browser: HTTP Response (z.B. Redirect oder rendert Template)
```