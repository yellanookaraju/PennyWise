# PennyWise - Security and Privacy

## 1. Introduction

PennyWise handles personal financial transactions, monthly budgets
and receipt images. Security and privacy have been considered
throughout the application development process.

## 2. Authentication and Access Control

- Firebase Authentication provides email and password authentication.
- Each authenticated user has a separate local Room database.
- Firestore security rules restrict access to the account owner.
- Optional biometric authentication protects access to the app.
- Fingerprint information is managed by Android, not PennyWise.

## 3. Data Protection

- Financial amounts are stored as integer pence.
- Financial inputs are validated locally and through Firestore rules.
- Receipt images are stored in private account-specific directories.
- FileProvider provides temporary access for camera capture.
- Sensitive application data is excluded from Android backups.
- Cleartext network communication is disabled.
- Release builds include FLAG_SECURE screen protection.

## 4. Cloud Synchronisation and Privacy

Cloud synchronisation is optional and requires user agreement.

Transaction and budget information can be synchronised with
Firebase Cloud Firestore. Receipt images remain on the device
and are not uploaded to Firestore.

Disabling synchronisation does not automatically delete
previously uploaded cloud records.

## 5. Credential Protection

Firebase local configuration, signing keys, environment files
and common private credential files are excluded from Git.

Administrative credentials must never be included in the
Android application or public repository.

## 6. Legal Considerations

The application considers the principles of the UK GDPR
and Data Protection Act 2018, including:

- Lawfulness, fairness and transparency.
- Purpose limitation.
- Data minimisation.
- Accuracy.
- Storage limitation.
- Integrity and confidentiality.
- Accountability.

Only fictional financial records should be used for academic
testing and demonstration.

The Firestore database uses a US-based region. International
data transfer requirements would need to be assessed before
commercial deployment involving real personal information.

## 7. Social and Ethical Considerations

PennyWise aims to support responsible financial management.

The application does not provide professional financial advice.
Users remain responsible for their financial decisions.

The interface uses clear financial summaries and avoids
misleading financial recommendations.

## 8. Known Limitations

- Local Room databases and receipt files are not independently
  encrypted at the application level.
- Debug builds permit screenshots for academic evidence.
- Release screen protection requires runtime verification.
- Full account deletion and data export are not implemented.
- Cloud retention and deletion policies require further development.
- Firebase App Check is not configured.
- Cloud conflict resolution has limitations.
- Firestore local cache behaviour requires further security review.
- Biometric and camera lifecycle edge cases require further testing.
- Security measures do not establish complete GDPR compliance.

## 9. Security Testing

Configuration reviews have been completed for Firestore rules,
Android backup restrictions and Git exclusions.

Authentication, biometric protection and camera receipt capture
have undergone initial functional checks.

Detailed unauthorised access, cross-account isolation, offline
synchronisation and security regression testing remain pending.

## 10. Conclusion

PennyWise implements several security and privacy measures
appropriate for an academic mobile application prototype.

Further testing and security improvements are required before
deployment as a production financial application.