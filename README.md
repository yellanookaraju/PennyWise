# PennyWise - Smart Expense Tracker

## Project Information

- Student: Yella Nookaraju
- University: Teesside University
- Module: CIS4034-N Mobile App Development
- Tutor: Ranjith Dinakaran
- Development method: Scrum-based Agile
- Final development branch: sprint-5
- Application package: com.nookaraju.pennywise

## Project Overview

PennyWise is a personal expense tracking Android
application developed as part of the Mobile App
Development ICA.

The application helps students, working professionals
and other individuals manage their income, expenses
and monthly budgets through a simple and consistent
mobile interface.

## Application Features

### Financial Management

- Record income and expenses.
- View, edit and delete transactions.
- Search and filter financial records.
- Calculate income, expenses and balance.
- Set and update monthly budgets.
- Monitor remaining budget and spending warnings.
- View monthly and category-based spending charts.

### Mobile Device Features

- Optional biometric application protection.
- Camera-based expense receipt capture.
- Local receipt image storage and preview.
- Network connectivity monitoring.

### Backend and Persistence

- Firebase email and password authentication.
- Account-specific Room databases.
- Optional Cloud Firestore synchronisation.
- Persistent pending cloud operations.
- Local financial operations during offline use.
- Synchronisation retries during active app sessions.

### User Experience

- Custom launcher icon and branded splash screen.
- Material Design 3 interface.
- Connected application screens.
- Light and dark theme support.
- Input validation and error feedback.
- Compact and landscape Compose previews.

## Application Screens

| Screen | Purpose |
|---|---|
| Splash | Application launch and branding |
| Authentication | Registration and login |
| Dashboard | Financial overview and recent transactions |
| Transactions | Search, filter and manage records |
| Add/Edit Transaction | Supporting transaction form |
| Insights | Spending charts and category analysis |
| Budget | Monthly budget management |
| Biometric Lock | Optional application protection |

The four core financial areas are Dashboard,
Transactions, Insights and Budget. Authentication,
splash, biometric protection and transaction forms
support these areas.

## Technology Stack

| Technology | Purpose |
|---|---|
| Kotlin | Application development |
| Android SDK | Mobile platform |
| Jetpack Compose | Declarative user interface |
| Material 3 | UI components and styling |
| ViewModel | Application state management |
| Coroutines and Flow | Asynchronous and reactive operations |
| Room and SQLite | Local data persistence |
| Firebase Authentication | Account authentication |
| Cloud Firestore | Optional cloud data storage |
| AndroidX Biometric | Device authentication |
| Activity Result API | Camera integration |
| FileProvider | Controlled receipt file access |
| ConnectivityManager | Network monitoring |
| JUnit | Automated unit testing |
| AndroidJUnitRunner | Instrumentation testing |
| Gradle and KSP | Build and code generation |
| Git and GitHub | Source control |
| Trello | Agile project management |
| Figma | Interface design |

## Application Architecture

PennyWise follows a layered architecture with
separation between the user interface, application
state, business rules and data storage.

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

Firebase Authentication manages user identity.

Room acts as the local source of truth. Kotlin Flow
observes database changes and updates the interface.

Cloud synchronisation is optional and requires an
authenticated account and explicit user consent.

## Database Design

Room database version: 4

Account-specific databases are identified using
a hashed Firebase user identifier.

### Transactions

| Field | Type |
|---|---|
| id | Long - Primary key |
| type | String |
| amountInPence | Long |
| description | String |
| category | String |
| notes | String |
| date | Long |
| cloudId | String - Unique |
| syncState | String |
| updatedAt | Long |
| receiptFileName | Nullable String |

### Budgets

| Field | Type |
|---|---|
| id | Int - Primary key |
| monthlyBudgetInPence | Long |
| updatedAt | Long |
| syncState | String |

### Pending Deletions

| Field | Type |
|---|---|
| cloudId | String - Primary key |
| deletedAt | Long |

Financial amounts are stored as integer pence to
avoid floating-point rounding errors.

The application stores a recurring monthly budget
limit and calculates spending for the current month.

Database migrations from version 2 to 3 and
version 3 to 4 are implemented.

## Development Progress

### Sprint 1 - Project Foundation

- Requirements and initial planning.
- Android Studio project configuration.
- GitHub repository and Trello workspace.
- Initial application design.

### Sprint 2 - User Interface and Navigation

- Jetpack Compose application screens.
- Splash screen and navigation.
- Transaction forms and input validation.
- Initial charts and budget interface.

### Sprint 3 - Database and Persistence

- Room database integration.
- Transaction CRUD operations.
- Reactive financial calculations.
- Dynamic charts and persistent budgets.
- Unit and database instrumentation testing.

### Sprint 4 - Backend and Device Features

- Firebase authentication.
- Account-specific local databases.
- Optional cloud synchronisation.
- Biometric protection.
- Camera receipt capture.
- Offline functionality.
- Security and privacy configuration.

### Sprint 5 - Final Refinement

- Functional and integration checks.
- Firestore creation and update verification.
- Security configuration review.
- Launcher icon and splash refinement.
- Final APK generation.
- Automated unit-test regression.
- Final documentation and submission preparation.

Extended verification limitations are documented
in the relevant sprint testing reports.

## Setup Instructions

### Requirements

- Android Studio with compatible Gradle support.
- Android SDK API 37.
- Android emulator or compatible Android device.
- Minimum Android version: API 24.
- Compile SDK: API 37.
- Target SDK: API 37.
- Internet access for dependencies and Firebase setup.

### Clone the Repository

    git clone --branch sprint-5 https://github.com/yellanookaraju/PennyWise.git
    cd PennyWise

Alternatively, open the supplied Source directory
from the ICA submission in Android Studio.

### Firebase Configuration

The google-services.json file is excluded from
the public GitHub repository.

To configure a development environment:

1. Create or obtain access to a Firebase project.
2. Register an Android application with package
   name com.nookaraju.pennywise.
3. Download google-services.json.
4. Place the file in the app directory.
5. Enable Email/Password authentication.
6. Create a Cloud Firestore database.
7. Review and deploy the supplied firestore.rules.
8. Synchronise the Android Studio project.

Do not include private service account keys or
personal account credentials in the repository.

### Build the Application

From the project root on Windows:

    .\gradlew.bat :app:assembleDebug

APK output:

    app/build/outputs/apk/debug/app-debug.apk

Select an emulator or compatible Android device
in Android Studio and click Run.

Create a test account using the registration screen.

Use fictional financial records for demonstration.

Biometric functionality requires a compatible
device with biometric authentication or supported
device credentials configured.

## Testing

### Automated Test Results

| Test stage | Total | Passed |
|---|---:|---:|
| Sprint 3 financial validation | 30 | 30 |
| Sprint 3 database instrumentation | 20 | 20 |
| Sprint 4 unit tests | 31 | 31 |
| Sprint 5 final unit tests | 31 | 31 |

These are separate test runs and should not be
interpreted as 112 unique automated tests.

Final Sprint 5 unit-test results:

- Total: 31
- Passed: 31
- Failures: 0
- Errors: 0
- Skipped: 0

Final debug APK:

- Size: 18,693,139 bytes
- Generated: 13 December 2026

### Unit Test Command

    .\gradlew.bat :app:testDebugUnitTest

### Database Instrumentation Test Command

    .\gradlew.bat connectedDebugAndroidTest "-Pandroid.testInstrumentationRunnerArguments.class=com.nookaraju.pennywise.data.local.PennyWiseDatabaseTest"

Instrumentation tests should be performed on a
separate test emulator where possible.

## Security and Privacy

- Firebase authentication manages account identity.
- Firestore rules restrict access by account owner.
- Financial input is validated locally and in rules.
- Cloud synchronisation requires user consent.
- Receipt images remain in private local storage.
- Biometric protection is optional.
- Cleartext network traffic is disabled.
- Application backup and transfer are restricted.
- Screenshot protection is configured for non-debug builds.

These controls are intended to reduce privacy and
security risks in the academic prototype.

## Known Limitations

- Application-level database encryption is not implemented.
- Cloud synchronisation operates during active app sessions.
- Multi-device conflict handling remains limited.
- Remote deletion propagation requires improvement.
- Extended offline and account-isolation tests remain pending.
- Firestore cache security requires further review.
- Extended biometric and camera lifecycle tests remain pending.
- Release-build security behaviour is not fully verified.
- Full GDPR compliance has not been established.

PennyWise is an academic prototype and is not
intended to be treated as a production-ready
financial application.

## Project Structure

    app/
        src/main/
        src/test/
        src/androidTest/
        schemas/
    docs/
        Agile/
        Evidence/
    gradle/
    firestore.rules
    README.md

## Documentation

- [Sprint 1](docs/Agile/Sprint%201/)
- [Sprint 2](docs/Agile/Sprint%202/)
- [Sprint 3](docs/Agile/Sprint%203/)
- [Sprint 4](docs/Agile/Sprint%204/)
- [Sprint 5](docs/Agile/Sprint%205/)
- [Development Evidence](docs/Evidence/)
- [Security and Privacy](docs/Agile/Sprint%204/Security%20and%20Privacy.md)
- [Final Build Report](docs/Agile/Sprint%205/Final%20Build%20and%20Regression%20Report.md)
- [Firestore Security Rules](firestore.rules)

## Project Management

GitHub:
https://github.com/yellanookaraju/PennyWise

Trello:
https://trello.com/b/YTF6FwRn/pennywise-mobile-app-development

The project follows five Scrum-based development
iterations supported by sprint planning, task
tracking, source control and testing evidence.

## Acknowledgements

PennyWise was developed for the Mobile App
Development module at Teesside University using
Android development tools and third-party libraries.

Third-party dependencies remain subject to their
respective licences and terms of use.

## Technical Design Documentation

- [System Architecture](docs/Design/System%20Architecture.md)
- [Application Navigation](docs/Design/Application%20Navigation.md)
- [Database Design](docs/Design/Database%20Design.md)
- [Development Evidence Index](docs/Evidence/README.md)


## Recommended Demonstration Environment

The final application was successfully launched using
the following Android emulator:

- Device: Pixel 8 Pro
- Android version: Android 16
- System image: API 36, Google Play
- Emulator name: PennyWise API 36

The project uses compile SDK 37 and target SDK 37.
The minimum supported Android SDK is API 24.

## Final Demonstration Videos

The following feature-specific recordings are prepared
for the ICA presentation:

| Video | Demonstrated functionality |
|---|---|
| 01_Core_Functionality.mp4 | Financial management and navigation |
| 02_Camera_Receipt.mp4 | Camera receipt capture and storage |
| 03_Biometric_Security.mp4 | Optional biometric protection |
| 04_Offline_Cloud_Sync.mp4 | Offline operations and cloud synchronisation |

The recordings are supplied separately with the ICA
submission rather than being required to build the app.

## Final Supporting Documentation

The supporting documentation includes:

- Five sprint plans in Word format.
- Five sprint review drafts in Word format.
- Six supporting testing and security reports.
- Three technical design documents with rendered diagrams.
- 112 development evidence screenshots from Sprints 2 to 5.
- Four feature-specific demonstration recordings.

Sprint 1 development history is supported by the
initial sprint plan and GitHub commit history.

Sprint review drafts remain subject to tutor validation.

## ICA Submission Organisation

The intended submission package contains:

- README: Project information and setup instructions.
- Source: Android application source and build configuration.
- Documentation: Agile records, technical design and evidence.
- Presentation: Microsoft PowerPoint presentation.
- Demonstrations: Feature-specific MP4 recordings.

The Firebase client configuration is required for a
successful build. If it is not supplied with the
submission, follow the Firebase Configuration section.

Private service account keys, passwords and personal
credentials must not be included in the submission.

## Figma UI Design Evidence

The Figma design evidence includes seven screenshots covering
the interface overview, core financial screens, transaction
entry and interactive prototype navigation.

- [Figma Design Evidence](docs/Design/Figma/)
- [Figma Design Documentation](docs/Design/Figma/Figma%20UI%20Design.docx)
- [Original Figma Project](https://www.figma.com/design/WCApCDPhRRWco2TkaL7yPN/Pennywise?node-id=1-3)
