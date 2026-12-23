# 017: Save an uploaded file before its record

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

Files are on disk and their records are in the database (decision 008), so one transaction
cannot cover both.

## Options

- **A. File first, then the record.** If the record fails, delete the file. A crash can leave an
  unused file on disk, which adjusters never see.
- **B. Record first, marked "uploading", then the file.** A crash can leave a record without a
  file, which every screen must handle.

## Decision

Option A. Anand gave no reason. The AI recommended it because the worst case only wastes space.

## Consequences

- There is no automatic clean-up of unused files. This is a known gap.
- Retrying an upload after a lost reply can add the same document twice. This is a known gap.
