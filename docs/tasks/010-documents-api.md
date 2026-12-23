# 010: Documents API

- **Side:** backend
- **Depends on:** 004
- **Status:** Designed, not built, for lack of time ([decision 024](../decisions/024-documents-designed-not-built.md))

## Goal

Documents can be attached to a claim and downloaded.

## In scope

- A document table holding the relative file path
- List, upload and download endpoints
- One small storage class, so S3 can replace the disk later
- File saved first, then the record and history line together
- Checks for size, type and file name

## Out of scope

- Deleting documents
- Virus scanning
- S3 itself

## Read first

- `../api-contract.md`: documents
- `../architecture.md`, sections 5 and 9
- Decisions 008 and 017

## Done when

- [ ] An uploaded file downloads with the same content
- [ ] Tests cover a file that is too large and a type that is not allowed
- [ ] A test shows a file name such as `../../x.pdf` cannot escape the storage folder
- [ ] A test shows that if the record fails, the file is removed
- [ ] Uploading does not change the claim version
- [ ] Reviewer agent has no open blocking findings
