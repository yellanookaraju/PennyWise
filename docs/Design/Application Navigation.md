# PennyWise - Application Navigation

```mermaid
flowchart TD
    A[Splash Screen] --> B{Authenticated?}
    B -->|No| C[Login or Registration]
    B -->|Yes| D{Biometric Protection Enabled?}
    C -->|Successful Authentication| D
    D -->|Yes| E[Biometric Unlock]
    D -->|No| F[Main Application]
    E -->|Successful Verification| F
    F <--> G[Dashboard]
    F <--> H[Transactions]
    F <--> I[Insights]
    F <--> J[Budget]
    F <--> K[Add Transaction]
    H <--> L[Edit Transaction]
    K --> M[Save or Cancel]
    L --> M
    M --> F
    G -->|Logout| C
    E -->|Sign Out| C
```

## Design Justification

The application contains four core financial areas:
Dashboard, Transactions, Insights and Budget.

Authentication, transaction forms, biometric protection
and the splash screen support these financial areas.

Consistent navigation reduces unnecessary complexity.
Existing transaction information is passed to the
editing form through application state.