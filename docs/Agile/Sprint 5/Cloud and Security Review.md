# PennyWise - Sprint 5 Cloud and Security Review

Module: CIS4034-N Mobile App Development
Sprint: 5
Date: 13 December 2026
User Stories: US35 and US36

## Cloud Synchronisation

- Firestore connectivity: Passed.
- Income transaction upload: Passed.
- Expense transaction upload: Passed.
- Existing transaction update: Passed.
- Document identity retained during editing: Passed.
- Monthly budget synchronisation: Passed.

The Firestore console confirmed six transaction documents
after editing the existing expense from GBP 75 to GBP 125.

## Security Configuration Review

- Authenticated account ownership rules verified.
- Server-side financial input validation verified.
- Default-deny Firestore rules verified.
- Biometric permission configured.
- Cleartext network traffic disabled.
- Application backup restrictions configured.
- Non-exported receipt FileProvider configured.
- No sensitive filenames matched the Git inspection.
- Firebase configuration excluded through .gitignore.

## Testing Limitations

- Separate offline transaction creation and restart were
  not verified during the final testing session.
- Automatic reconnection synchronisation was not
  independently distinguished from manual synchronisation.
- Cloud deletion was not independently verified.
- Runtime cross-account access denial remains unverified.
- Extended biometric and camera tests were not repeated.
- Local database and receipt files are not independently
  encrypted by the application.
- Configuration review does not establish full GDPR compliance.
- Git filename inspection is not a complete secret audit.

## Conclusion

Core cloud operations have been verified using Firebase
Firestore. Security configurations were reviewed against
the application requirements. Outstanding verification
and security limitations are documented for transparency.