# PennyWise - Smart Expense Tracker

## Project Overview

PennyWise is a personal expense tracking Android application that I am developing as part of the Mobile App Development (CIS4034-N) module at Teesside University.

The main aim of this application is to help users manage their income, expenses and monthly budgets in one place. It also provides spending insights to help users understand their spending habits and make better financial decisions.

## Technologies

- Kotlin
- Android Studio
- Android SDK
- Jetpack Compose
- Material Design 3
- Room Database
- SQLite
- Android ViewModel
- Kotlin Coroutines
- Flow and StateFlow
- Kotlin Symbol Processing (KSP)
- JUnit
- AndroidJUnitRunner
- Gradle
- Git and GitHub
- Trello
- Figma

## Project Progress

### Sprint 1 - Initial Setup

- Created the initial Android Studio project.
- Configured Kotlin and Jetpack Compose.
- Created the project folder structure.
- Created the GitHub repository.
- Prepared the Sprint 1 plan.
- Planned the application features and screen designs.

### Sprint 2 - User Interface and Navigation

During Sprint 2, I focused on developing the main user interface and navigation of the PennyWise application using Jetpack Compose.

#### Completed Features

- Splash screen with PennyWise branding.
- Dashboard with balance, income and expense summaries.
- Transactions screen with search and filtering options.
- Add Transaction screen with input fields.
- Basic transaction input validation.
- Transaction preview dialog.
- Insights screen with monthly spending and category charts.
- Budget screen with monthly budget editing.
- Budget progress and remaining balance calculations.
- Bottom navigation between the main sections.
- Consistent colours, typography and UI components.

### Sprint 3 - Database and Data Persistence

During Sprint 3, I focused on converting the existing user interface into a functional expense tracking application using Room Database.

The sample financial data was replaced with actual locally stored transactions. The Dashboard, Transactions, Insights and Budget screens are now connected to the application database.

#### Completed Features

- Room database configuration with transaction and budget tables.
- Permanent local storage of income and expense transactions.
- Create, Read, Update and Delete (CRUD) operations.
- Dynamic transaction search and filtering.
- Transaction details dialog.
- Editing existing transactions.
- Transaction deletion with confirmation.
- Automatic calculation of income, expenses and balance.
- Dynamic monthly spending bar chart.
- Dynamic category spending donut chart.
- Category-based spending insights.
- Permanent monthly budget storage.
- Synchronisation of budget information across application screens.
- Budget approaching, reached and exceeded warnings.
- Shared financial input validation.
- Repository-level data validation.
- Improved error handling and generic logging.
- Android backup restrictions and security configuration.
- Automated unit and database instrumentation testing.
- Manual regression and persistence testing.

#### Sprint 3 User Stories

| ID | User Story | Development Status |
|---|---|---|
| US16 | Room Database Configuration | Completed |
| US17 | Save Income and Expense Transactions | Completed |
| US18 | Retrieve Transactions, Search and Filtering | Completed |
| US19 | Edit and Delete Transactions | Completed |
| US20 | Dashboard Financial Calculations | Completed |
| US21 | Dynamic Spending Insights | Completed |
| US22 | Permanent Budget Storage | Completed |
| US23 | Data Validation and Security | Completed |
| US24 | Database Testing and Evidence | Completed |

## Application Screens

| Screen | Description |
|---|---|
| Splash | Displays PennyWise branding when the application opens. |
| Dashboard | Displays actual balance, income, expenses, recent transactions and monthly budget information. |
| Transactions | Displays locally stored transactions with search, filtering, editing and deletion options. |
| Add Transaction | Allows users to enter, validate and save new transactions or edit existing transactions. |
| Insights | Displays actual monthly spending and category distribution using dynamic bar and donut charts. |
| Budget | Allows users to view and update their monthly budget, remaining budget and category spending. |

The Add Transaction screen is a supporting form within the transaction management feature.

## Application Architecture

PennyWise uses a layered application structure to separate the user interface, application state, business rules and database operations.

The main application data flow is:

    Jetpack Compose UI
            |
            v
    PennyWise ViewModel
            |
            v
    Repository and Financial Validation
            |
            v
    Data Access Objects (DAO)
            |
            v
    Room Database

The ViewModel manages application state and financial calculations. The repository provides access to database operations and validates financial information before saving it.

Room and Kotlin Flow are used to observe stored financial information and update the user interface when database records change.

This structure helps improve maintainability, separation of responsibilities and testability.

## Database Implementation

PennyWise uses Room Database for local financial data storage.

Database name: `pennywise_database`

Database version: `2`

### Transactions Table

| Field | Data Type | Description |
|---|---|---|
| id | Long | Automatically generated primary key |
| type | String | Income or Expense |
| amountInPence | Long | Financial amount stored in integer pence |
| description | String | Transaction description |
| category | String | Transaction category |
| notes | String | Optional transaction notes |
| date | Long | Transaction date stored as a timestamp |

### Budgets Table

| Field | Data Type | Description |
|---|---|---|
| id | Int | Primary key for the budget record |
| monthlyBudgetInPence | Long | Monthly budget stored in integer pence |
| updatedAt | Long | Timestamp of the latest budget update |

Financial amounts are stored as integer pence instead of floating-point values to reduce financial precision errors.

The application currently stores one recurring monthly budget limit and calculates spending for the current calendar month.

## Project Structure

- `app/` - Android application source code.
- `app/src/main/` - Main application files and resources.
- `app/src/main/java/` - Kotlin source code.
- `app/src/main/res/` - Android resources and configuration files.
- `app/src/test/` - Local unit tests.
- `app/src/androidTest/` - Android instrumentation tests.
- `app/schemas/` - Exported Room database schemas.
- `docs/Agile/` - Agile sprint documentation.
- `docs/Evidence/` - Application screenshots and development evidence.
- `gradle/` - Gradle configuration files.
- `README.md` - Project information and setup instructions.

### Kotlin Package Structure

    com.nookaraju.pennywise/
    |
    |-- data/
    |   |-- local/
    |   |   |-- dao/
    |   |   |-- entity/
    |   |   |-- PennyWiseDatabase.kt
    |   |-- repository/
    |   |   |-- PennyWiseRepository.kt
    |   |-- validation/
    |       |-- FinancialValidator.kt
    |
    |-- ui/
    |   |-- screens/
    |   |-- theme/
    |   |-- viewmodel/
    |       |-- PennyWiseViewModel.kt
    |
    |-- MainActivity.kt

## How to Run the Application

### Requirements

- Android Studio
- Android SDK
- Android emulator or compatible Android device
- Minimum Android SDK: API 24
- Compile SDK: API 37
- Target SDK: API 37

### Installation

1. Clone the GitHub repository.
2. Open the project in Android Studio.
3. Select the required sprint branch.
4. Allow Gradle to sync and download the required dependencies.
5. Create or select an Android emulator.
6. Click the Run button to launch PennyWise.

Repository:

https://github.com/yellanookaraju/PennyWise.git

## Testing

### Sprint 2 Testing

During Sprint 2, I tested the application using the Android Emulator.

The testing included:

- Splash screen and application launch.
- Screen navigation.
- Transaction search and filtering.
- Transaction input validation.
- Transaction preview.
- Spending charts.
- Monthly budget editing.
- Budget calculations.
- Android back navigation.

The following Gradle command was used:

    .\gradlew.bat assembleDebug testDebugUnitTest

Sprint 2 build result:

- Status: BUILD SUCCESSFUL
- Build duration: 12 seconds
- Actionable tasks: 42
- Executed tasks: 13
- Up-to-date tasks: 29

### Sprint 3 Automated Unit Testing

The FinancialValidatorTest class was created to test financial input validation and business rules.

The tests cover:

- Valid and invalid financial amounts.
- Minimum and maximum financial limits.
- Decimal precision.
- Transaction types.
- Transaction categories.
- Description and notes validation.
- Invalid transaction dates.
- Monthly budget validation.

Test command:

    .\gradlew.bat testDebugUnitTest --tests "com.nookaraju.pennywise.data.validation.FinancialValidatorTest"

Test results:

| Metric | Result |
|---|---:|
| Total tests | 30 |
| Passed | 30 |
| Failed | 0 |
| Skipped | 0 |
| Success rate | 100% |

### Sprint 3 Room Database Instrumentation Testing

The PennyWiseDatabaseTest class was created to verify Room database operations and repository behaviour.

The tests use an isolated in-memory Room database.

The tests cover:

- Transaction insertion and retrieval.
- Transaction updating and deletion.
- Income and expense filtering.
- Income and expense totals.
- Balance calculations using database totals.
- Monthly budget insertion and updating.
- Repository-level financial validation.

Test command:

    .\gradlew.bat connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.nookaraju.pennywise.data.local.PennyWiseDatabaseTest"

Test results:

| Metric | Result |
|---|---:|
| Total tests | 20 |
| Passed | 20 |
| Failed | 0 |
| Skipped | 0 |
| Success rate | 100% |

Instrumentation testing build result:

- Status: BUILD SUCCESSFUL

---

## Sprint 4 - Backend Integration, Security and Device Features

**Status:** Implementation completed; extended testing pending.

**Completion date:** 13 December 2026

**Branch:** sprint-4

### Implemented Features

- Firebase Authentication using email and password.
- User registration, login and logout.
- Authentication session persistence.
- Account-specific Room databases.
- Optional Cloud Firestore synchronisation.
- Transaction and budget synchronisation.
- Persistent pending cloud changes and deletions.
- Automatic synchronisation retries.
- Optional biometric authentication.
- Camera-based expense receipt capture.
- Receipt image preview and local persistence.
- Network connectivity monitoring.
- Offline financial operations.
- Automatic synchronisation after reconnection.
- Jetpack Compose previews for multiple screen configurations.

### Security and Privacy

- Account-specific financial data storage.
- Firestore ownership-based security rules.
- Server-side financial data validation.
- Explicit consent before enabling cloud synchronisation.
- Private local receipt storage.
- Restricted application backup and device transfer.
- Cleartext network traffic disabled.
- Release-build screenshot protection.
- Sensitive configuration exclusions through .gitignore.

### Database Improvements

The Room database was upgraded to version 4.

- Migration 2 to 3 introduces cloud identifiers,
  synchronisation states and pending deletions.
- Migration 3 to 4 introduces receipt attachment references.
- Existing database records are preserved through migrations.

### Updated Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Application development |
| Jetpack Compose | User interface |
| Room | Local financial data persistence |
| Firebase Authentication | User authentication |
| Cloud Firestore | Optional cloud synchronisation |
| AndroidX Biometric | Biometric authentication |
| Android Activity Result API | Camera receipt capture |
| Android FileProvider | Controlled receipt file access |
| ConnectivityManager | Network connectivity monitoring |
| Kotlin Coroutines and Flow | Asynchronous operations |
| Git and GitHub | Version control |
| Trello | Agile project management |

### Application Architecture

    Jetpack Compose UI
            |
        ViewModel
            |
        Repository
            |
       Room Database
            |
      Sync Coordinator
            |
      Cloud Firestore

Room remains the local source of truth.

Cloud synchronisation requires user consent and an
authenticated Firebase session.

Receipt images remain stored locally and are not
uploaded to Firestore.

### Firebase Configuration

The google-services.json file is excluded from Git.

To configure Firebase for a local development environment:

1. Create or obtain access to a Firebase project.
2. Register the Android application using the package
   name com.nookaraju.pennywise.
3. Download google-services.json.
4. Place the file inside the app directory.
5. Enable Email/Password authentication.
6. Create a Cloud Firestore database.
7. Review and deploy the supplied firestore.rules.
8. Synchronise Gradle and build the application.

Do not commit private credentials or service account keys.

### Testing Results

| Metric | Result |
|---|---:|
| Unit tests | 31 |
| Passed | 31 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Unit-test pass rate | 100% |
| Sprint 4 evidence files | 21 |

Initial manual integration checks covered authentication,
cloud upload, biometric protection, camera receipt capture
and offline recovery.

Extended integration and security testing remains pending.

### Sprint 4 Documentation

- [Sprint 4 Plan](docs/Agile/Sprint%204/Sprint%204%20Plan.docx)
- [Sprint 4 Testing Report](docs/Agile/Sprint%204/Sprint%204%20Testing%20Report.md)
- [Security and Privacy](docs/Agile/Sprint%204/Security%20and%20Privacy.md)
- [Sprint 4 Evidence](docs/Evidence/Sprint%204/)
- [Firestore Security Rules](firestore.rules)

### Known Limitations

- Application-level database encryption is not implemented.
- Cloud synchronisation operates during active app sessions.
- Multi-device conflict handling remains limited.
- Remote deletion propagation requires improvement.
- Firestore cache security requires further review.
- Extended biometric and camera lifecycle tests are pending.
- Full GDPR compliance has not been established.

### Sprint 5 Objectives

- Final application integration testing.
- Security and privacy verification.
- Application usability improvements.
- Bug fixes and regression testing.
- Final evidence collection.
- Agile documentation completion.
- Presentation and demonstration preparation.
- Final ICA submission preparation.
