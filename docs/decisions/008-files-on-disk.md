# 008: Uploaded files on disk, with the path in the database

- **Date:** 2026-12-24
- **Decided by:** Anand, against the AI's recommendation

## Context

Adjusters attach documents to claims. A failure during upload must not leave a broken record.

## Options

- **A. In the database.** File, details and history line save together or not at all, but
  the database grows quickly.
- **B. In a folder on disk,** with the details in the database. Closer to production file
  storage, but a failure can leave a file without a record.

## Decision

Option B, with the path saved in the table. Anand's reason: quick access for now, with S3
highlighted as the choice for production. The AI had recommended option A.

## Consequences

- File and record cannot be saved in one transaction, so the failure design (topic 9) must
  cover it.
- File access sits behind one small storage class, so moving to S3 changes one place.
- The README must name S3 as the production choice.
