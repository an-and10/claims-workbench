# 011: Documents on the claim screen

- **Side:** frontend
- **Depends on:** 005, 010
- **Status:** Designed, not built, for lack of time ([decision 024](../decisions/024-documents-designed-not-built.md))

## Goal

An adjuster can attach a document to a claim and open it later.

## In scope

- Document list with download
- Upload with progress shown and clear errors
- Refresh documents and history after an upload

## Out of scope

- Previewing files in the page

## Read first

- `../screens/claim.md`
- `../api-contract.md`: documents and slow responses

## Done when

- [ ] An upload appears in the list and in history
- [ ] A file that is too large or the wrong type shows what is accepted
- [ ] If documents fail to load, the rest of the claim still works
- [ ] Reviewer agent has no open blocking findings
