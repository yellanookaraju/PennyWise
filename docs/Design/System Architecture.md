# PennyWise - System Architecture

```mermaid
flowchart TD
    UI[Jetpack Compose UI] <--> VM[ViewModel and StateFlow]
    VM --> REPO[Repository and Financial Validation]
    REPO <--> DAO[Room DAO]
    DAO <--> DB[(Account-specific Room Database)]
    VM --> SYNC[Sync Coordinator]
    SYNC <--> DB
    SYNC <--> FIRE[Cloud Firestore]
    AUTH[Firebase Authentication] --> SESSION[Authenticated Session]
    SESSION --> VM
    SESSION --> SYNC
    NET[Network Monitor] --> VM
    UI --> BIO[Android Biometric API]
    UI --> CAM[Camera Activity Result API]
    CAM --> FILE[Private Receipt Storage]
```

## Design Justification

The layered architecture separates interface components,
application state, validation and data persistence.

Room provides local financial storage, while Kotlin Flow
supports reactive interface updates.

Firebase Authentication manages account identity.
Optional Firestore synchronisation supports cloud storage.

Camera receipts remain in private local storage.
Biometric protection uses Android authentication APIs.

This architecture improves maintainability, separation
of responsibilities and testability.