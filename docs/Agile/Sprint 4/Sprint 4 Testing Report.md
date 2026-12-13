# PennyWise - Sprint 4 Testing Report

## 1. Sprint Information

- Project: PennyWise - Smart Expense Tracker
- Module: CIS4034-N Mobile App Development
- Student: Yella Nookaraju
- University: Teesside University
- Tutor: Ranjith Dinakaran
- Sprint: 4
- Date: 13 December 2026
- Branch: sprint-4

## 2. Testing Objectives

The main objective of Sprint 4 testing was to check the
integration of Firebase Authentication, Cloud Firestore,
local data synchronisation, biometric authentication,
camera receipt capture and offline functionality.

## 3. Automated Unit Testing

Command:

    gradlew.bat testDebugUnitTest

Results:

| Metric | Result |
|---|---:|
| Total tests | 31 |
| Passed | 31 |
| Failed | 0 |
| Errors | 0 |
| Skipped | 0 |
| Pass rate | 100% |

All recorded unit tests passed successfully.

These results do not establish complete test coverage of
Firebase, biometric authentication, camera functionality
or network synchronisation.

## 4. Functional Integration Testing

| Feature | Test | Result |
|---|---|---|
| Firebase SDK | Application integration | Passed |
| Authentication | Empty field validation | Passed |
| Authentication | Invalid email validation | Passed |
| Authentication | Weak password validation | Passed |
| Authentication | Password mismatch validation | Passed |
| Authentication | User registration | Passed |
| Authentication | Incorrect password handling | Passed |
| Authentication | User login | Passed |
| Authentication | User logout | Passed |
| Authentication | Session persistence | Passed |
| Room database | Existing financial data retrieval | Passed |
| Cloud Firestore | Initial financial record upload | Passed |
| Cloud Firestore | Initial budget upload | Passed |
| Biometrics | Enable biometric protection | User-confirmed |
| Biometrics | Application unlock | User-confirmed |
| Camera | Receipt image capture | Passed |
| Camera | Receipt preview | Passed |
| Camera | Receipt attachment persistence | Passed |
| Camera and biometrics | Authentication after capture | User-confirmed |
| Offline functionality | Offline expense creation and reconnection | User-confirmed |

User-confirmed results represent manual checks reported
during development. They are not automated test results.

## 5. Security Configuration Review

The following security configurations were reviewed:

- Firebase authenticated account ownership rules.
- Server-side transaction and budget validation.
- Default denial of unauthorised document access.
- Account-specific local databases.
- Private receipt storage.
- Android backup and device transfer restrictions.
- Cleartext network communication restrictions.
- Git exclusions for sensitive configuration files.
- Optional biometric authentication.
- Release-build screen privacy protection.

Detailed runtime security verification remains pending.

## 6. Defects Identified and Resolved

### BUG-S4-001 - Firebase dependency compatibility

Issue:
The selected Firebase dependency version was incompatible
with the Kotlin metadata version used by the project.

Resolution:
A compatible Firebase BoM version was selected.

Status: Resolved.

### BUG-S4-002 - Camera launch failure

Issue:
The camera could not be launched because of a requestCode
compatibility issue involving an older AndroidX Fragment
dependency.

Resolution:
AndroidX Fragment was explicitly updated to version 1.8.9.

The camera was subsequently launched successfully and
receipt capture and persistence were demonstrated.

Status: Resolved for the tested scenario.

## 7. Build Verification

- Debug build and unit-test task: Successful.
- APK filename: app-debug.apk
- APK size: 18,726,106 bytes.
- Final clean-build console output: Not retained in this report.
- Active development branch: sprint-4.

## 8. Testing Evidence

Evidence directory:

    docs/Evidence/Sprint 4/

A total of 21 evidence files were present at the time of
this report.

The existing screenshots primarily cover Firebase setup,
authentication, validation and session persistence.

Additional evidence for cloud synchronisation, biometrics,
camera capture and offline functionality remains to be
collected.

## 9. Outstanding Tests for Sprint 5

- Complete cross-account data isolation testing.
- Unauthenticated Firestore access rejection.
- Invalid Firestore document rejection.
- Cloud transaction editing and deletion.
- Offline transaction editing and deletion.
- Offline budget updates.
- Verification of synchronised records in Firestore.
- Extended network interruption and recovery.
- Multi-device synchronisation and conflict handling.
- Biometric cancellation and recovery scenarios.
- Camera cancellation, replacement and removal.
- Receipt cleanup and lifecycle edge cases.
- Release-build screen privacy verification.
- Database migration regression testing.
- Final application usability and regression testing.

## 10. Known Limitations

- Local financial records and receipts are not independently
  encrypted at the application level.
- Cloud synchronisation operates during an active app session.
- Multi-device conflict resolution remains limited.
- Remote deletion propagation requires further improvement.
- Firestore cache behaviour requires further security review.
- Complete GDPR compliance has not been established.

## 11. Conclusion

Sprint 4 introduced the main backend integration, security,
device functionality and offline capabilities of PennyWise.

All 31 recorded unit tests passed. Initial functional
integration checks were also completed.

Further integration, security and regression testing will
be carried forward to Sprint 5 before final submission.