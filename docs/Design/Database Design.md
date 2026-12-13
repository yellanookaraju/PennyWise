# PennyWise - Database Design

Room database version: 4

```mermaid
erDiagram
    TRANSACTIONS {
        long id PK
        string type
        long amountInPence
        string description
        string category
        string notes
        long date
        string cloudId UK
        string syncState
        long updatedAt
        string receiptFileName
    }

    BUDGETS {
        int id PK
        long monthlyBudgetInPence
        long updatedAt
        string syncState
    }

    PENDING_DELETIONS {
        string cloudId PK
        long deletedAt
    }
```

## Design Justification

Financial amounts are stored as integer pence to
avoid floating-point precision errors.

Each authenticated account uses a separate local
Room database.

Cloud identifiers support transaction synchronisation.
Pending deletions preserve deletion requests until
they can be processed by the synchronisation system.

Receipt filenames reference privately stored images
and are nullable.

The application stores one recurring monthly budget.

No foreign-key relationships are defined between
these three tables.

Database migrations from version 2 to 3 and
version 3 to 4 are implemented.