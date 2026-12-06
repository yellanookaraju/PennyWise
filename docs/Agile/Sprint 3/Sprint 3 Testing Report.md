\# PennyWise â€“ Sprint 3 Testing Report



\## 1. Project Information



| Field | Details |

|---|---|

| Project | PennyWise â€“ Smart Expense Tracker |

| Student | Yella Nookaraju |

| Module | CIS4034-N â€“ Mobile App Development |

| Tutor | Ranjith Dinakaran |

| Sprint | Sprint 3 |

| Date | 06 December 2026 |

| Platform | Android |

| Programming Language | Kotlin |

| User Interface | Jetpack Compose |

| Database | Room Database |

| Testing Device | Medium Phone API 37 Emulator |



\## 2. Sprint Objective



The main objective of Sprint 3 was to convert the existing PennyWise user interface into a functional expense tracking application using a local Room database.



The sprint focused on storing financial transactions, implementing CRUD operations, calculating financial summaries, displaying dynamic spending insights, storing monthly budgets and improving data validation and security.



\## 3. Implemented User Stories



| ID | User Story | Status |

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



\## 4. Testing Methodology



The application was tested using three main testing approaches:



\- Automated unit testing using JUnit.

\- Android instrumentation testing using Room and AndroidJUnitRunner.

\- Manual functional, regression and persistence testing using the Android emulator.



Automated tests were implemented separately from the application code. An in-memory Room database was used for instrumentation tests to isolate database operations from the normal application database.



\## 5. Automated Unit Testing



The FinancialValidatorTest class was developed to test financial input validation and business rules.



| Testing Category | Tests | Passed | Failed |

|---|---:|---:|---:|

| Amount validation | 10 | 10 | 0 |

| Transaction type validation | 2 | 2 | 0 |

| Category validation | 3 | 3 | 0 |

| Transaction data validation | 9 | 9 | 0 |

| Budget validation | 6 | 6 | 0 |

| Total | 30 | 30 | 0 |



All 30 unit tests passed successfully, with no failed or skipped tests.



The tests covered valid financial amounts, minimum and maximum limits, invalid inputs, decimal precision, transaction categories, description length, notes length and budget validation.



\## 6. Room Database Instrumentation Testing



The PennyWiseDatabaseTest class was developed to verify database operations and repository behaviour on an Android emulator.



| Testing Category | Tests | Passed | Failed |

|---|---:|---:|---:|

| Database CRUD and retrieval | 6 | 6 | 0 |

| Transaction filtering | 2 | 2 | 0 |

| Financial calculations | 4 | 4 | 0 |

| Budget database operations | 2 | 2 | 0 |

| Repository validation and storage | 6 | 6 | 0 |

| Total | 20 | 20 | 0 |



All 20 instrumentation tests passed successfully, with no failed or skipped tests.



\## 7. Automated Testing Summary



| Metric | Result |

|---|---|

| Total automated tests | 50 |

| Passed | 50 |

| Failed | 0 |

| Skipped | 0 |

| Test success rate | 100% |



The success rate represents the selected automated test cases and does not represent complete application code coverage.



\## 8. Manual Regression Testing



A final regression test was performed using a recreated development dataset containing Â£3,000 income and a monthly budget of Â£1,500.



| Test Scenario | Expected Result | Result |

|---|---|---|

| Add expense | Â£150 expense saved successfully | Passed |

| Dashboard balance | Â£2,850 | Passed |

| Budget usage | 10% | Passed |

| Remaining budget | Â£1,350 | Passed |

| Spending insights | Â£150 monthly spending | Passed |

| Category distribution | Food represents 100% of spending | Passed |

| Search and filtering | Correct transaction displayed | Passed |

| Edit expense | Expense updated to Â£300 | Passed |

| Updated balance | Â£2,700 | Passed |

| Updated budget usage | 20% | Passed |

| Application restart | Transaction and budget retained | Passed |

| Delete transaction | Test expense removed | Passed |

| Restored balance | Â£3,000 | Passed |

| Restored budget | Â£1,500 remaining | Passed |

| Deletion persistence | Deleted transaction does not reappear | Passed |



All 31 final regression checklist checks were completed successfully.



\## 9. Security and Privacy Testing



The following security measures were implemented and reviewed during Sprint 3:



\- Financial input validation using a shared validator.

\- Repository-level validation before database operations.

\- Financial amounts stored as integer pence to avoid floating-point precision errors.

\- Generic application error messages and logging.

\- No unnecessary sensitive permissions detected in the installed application.

\- Android backup restrictions configured for local application data.

\- Cleartext network traffic restricted in the Android Manifest.

\- Sensitive configuration filenames and signing keys excluded from Git tracking.



The security checks were preliminary. The Room database is stored in application-private storage but is not independently encrypted. Actual backup behaviour and secure backend communication have not yet been verified.



\## 10. Defect Investigation



\### BUG-S3-001 â€“ Local Data Missing After Instrumentation Testing



During final regression testing, the previously stored transactions were missing and the monthly budget had returned to its default value.



Database Inspector confirmed that the transactions table was empty. Application installation timestamps showed that PennyWise had been freshly installed on 06 December 2026.



The database configuration was inspected, and no explicit database deletion or destructive migration configuration was identified in the reviewed Kotlin source files.



The probable cause was application reinstallation during or following the instrumentation testing process. However, the exact trigger was not confirmed.



The development test dataset was recreated, and six normal restart persistence checks were completed successfully. Further regression testing confirmed that updated transactions, deleted transactions and the monthly budget were retained correctly during normal application restarts.



The original data-loss incident remains documented. Recreating the test dataset did not recover the original records.



\*\*Defect status:\*\* Normal restart persistence retest passed. Reinstallation trigger remains unconfirmed.



\*\*Preventive action:\*\* Use a separate Android emulator for future instrumentation testing.



\## 11. Testing Evidence



A total of 64 testing and development evidence screenshots were collected during Sprint 3.



The evidence includes:



\- Room database insertion, updating and deletion.

\- Transaction search and filtering.

\- Dashboard financial calculations.

\- Dynamic spending charts.

\- Budget storage and persistence.

\- Financial input validation.

\- Security configuration and verification.

\- Automated unit test reports.

\- Room instrumentation test reports.

\- Defect investigation.

\- Final application regression testing.



Evidence is stored in:



`docs/Evidence/Sprint 3/`



\## 12. Current Limitations and Future Improvements



The following areas require further development or verification:



\- Secure backend service integration.

\- Mobile device feature integration.

\- Database schema migration testing.

\- Additional security and privacy testing.

\- Screen responsiveness and orientation testing.

\- Further usability and performance testing.



These areas will be considered during the remaining development sprints.



\## 13. Conclusion



Sprint 3 successfully implemented the core financial functionality of PennyWise using Kotlin, Jetpack Compose and Room Database.



All 50 selected automated tests passed, and the final manual regression testing confirmed that transaction management, financial calculations, spending insights and budget storage worked correctly within the tested scenarios.



The testing process also helped identify and investigate an unexpected data-loss incident associated with a fresh application installation. Normal restart persistence was successfully retested.



The application is now ready to progress towards mobile feature integration, backend services and further security improvements in Sprint 4.
