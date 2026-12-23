# 015: Save messages first, deliver them in the background

- **Date:** 2026-12-24
- **Decided by:** Anand

## Context

Delivering a message depends on a repairer's system, which may be slow or unavailable. In this
project the repairer is simulated.

## Options

- **A. Save first, deliver in the background.** A slow repairer never blocks the adjuster, and
  messages survive a restart. Needs a delivery status and a background job.
- **B. Deliver during the request.** Simpler, but a slow or broken repairer system makes
  sending slow or fail.

## Decision

Option A. Anand accepted the AI's recommendation: a slow repairer never blocks the adjuster, and
messages survive a restart.

## Consequences

- The database table acts as the queue, so no separate message queue is needed at this size.
- The adjuster must be able to see that a message is still sending or has failed.
- If the app stops after delivering but before marking the message Sent, it is delivered again.
  A real repairer system would use the message ID to ignore the second copy.
