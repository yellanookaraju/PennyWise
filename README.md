
# PennyWise - Smart Expense Tracker

## Project Overview

PennyWise is a personal expense tracking Android application that I am developing as part of the Mobile App Development (CIS4034-N) module at Teesside University.

The main aim of this application is to help users manage their income, expenses and monthly budgets in one place. It will also provide spending insights to help users understand their spending habits.

## Technologies

- Kotlin
- Android Studio
- Android SDK
- Jetpack Compose
- Material Design 3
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

## Application Screens

| Screen | Description |
|---|---|
| Splash | Displays the PennyWise branding when the app opens. |
| Dashboard | Displays a summary of balance, income, expenses and budget. |
| Transactions | Displays sample transaction records with search and filters. |
| Add Transaction | Allows users to enter and preview transaction details. |
| Insights | Displays sample spending data using bar and donut charts. |
| Budget | Allows users to view and modify their monthly budget. |

The Add Transaction screen is a supporting form within the transaction management feature.

## Project Structure

- `app/` - Android application source code.
- `app/src/main/` - Main application files and resources.
- `app/src/main/java/` - Kotlin source code.
- `docs/Agile/` - Sprint plans and review documents.
- `docs/Evidence/` - Application screenshots and development evidence.
- `gradle/` - Gradle configuration files.
- `README.md` - Project information and setup instructions.

## How to Run the Application

1. Clone the GitHub repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync and download the required dependencies.
4. Create or select an Android emulator.
5. Click the Run button to launch PennyWise.

Repository:

https://github.com/yellanookaraju/PennyWise.git

## Testing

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

The following Gradle command was used to build the application and run the configured unit tests:

    .\gradlew.bat assembleDebug testDebugUnitTest

Build result:

- Status: BUILD SUCCESSFUL
- Build duration: 12 seconds
- Actionable tasks: 42
- Executed tasks: 13
- Up-to-date tasks: 29

## Security and Privacy

PennyWise currently uses sample financial data for development and testing.

Basic input validation is implemented to prevent incomplete or invalid transaction entries. The application does not require bank passwords, payment card details or unnecessary device permissions at this stage.

Sensitive configuration files and private credentials should not be uploaded to the public GitHub repository.

## Current Limitations

- Financial information is currently based on sample data.
- Transactions can be entered and previewed but are not permanently saved.
- Budget changes are not permanently stored.
- Budget changes are not yet synchronised with the Dashboard.
- Database and backend services are not yet implemented.
- Mobile device features are not yet implemented.
- Further testing on different screen sizes and orientations is required.

These limitations will be addressed in the upcoming development sprints.

## Agile Development

The project follows an Agile development approach using five sprints.

| Sprint | Objective | Development Status |
|---|---|---|
| Sprint 1 | Planning and initial project setup | Completed |
| Sprint 2 | User interface and navigation | Completed |
| Sprint 3 | Database and data persistence | Planned |
| Sprint 4 | Backend, mobile features and security | Planned |
| Sprint 5 | Final testing and documentation | Planned |

Trello is used to organise development tasks, and GitHub is used for source code version control.

Sprint plans, reviews and supporting evidence are maintained in the documentation folder. Sprint review validation is subject to tutor approval.

## Sprint 2 Evidence

The Sprint 2 evidence folder contains screenshots of the application screens, input validation, transaction preview, budget updates and Trello board.

Location:

    docs/Evidence/Sprint 2/

## Academic Information

- University: Teesside University
- Module: Mobile App Development
- Module Code: CIS4034-N
- Project: PennyWise - Smart Expense Tracker
- Tutor: Ranjith Dinakaran

## Developer

Yella Nookaraju

Teesside University

This application is being developed for academic purposes.
