
```mermaid
graph TD
    subgraph Controller Layer
        A[KursController]
        B[ModulController]
        C[AuthController]
        J[EinheitController]
    end

    subgraph Service Layer
        D[AuthService]
        E[UserProfileService]
    end

    subgraph Repository Layer
        F[KursRepository]
        G[ModulRepository]
        H[UserProfileRepository]
        K[EinheitRepository]
    end

    subgraph Database
        I[(H2-Datenbank)]
    end

    A --> F
    B --> G
    C --> D
    J --> F
    J --> K
    D --> H
    E --> H
    F --> I
    G --> I
    H --> I
    K --> I
```