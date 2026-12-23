import { useState } from 'react';
import { postJson } from '../api/api.js';
import { API_PATHS, DOUBLE_CLICK_TIME, NOT_CONFIRMED } from '../utils/constants.js';
import { STATUSES } from '../utils/labels.js';
import { wait } from '../utils/wait.js';

// Sends a status change and remembers how it went, until the next one or clearResult().
// "reload" loads the claim and its history again. It runs after every answer, good or bad.
export function useStatusChange(claimId, reload) {
  const [sending, setSending] = useState(false);
  const [result, setResult] = useState(null); // { saved, message }

  async function changeStatus(toStatus, version) {
    setSending(true);
    setResult(null);

    // The next buttons appear in the same place. After a quick answer, the second click of a double
    // click would press one of them, so the buttons stay disabled for at least this long.
    const doubleClickTime = wait(DOUBLE_CLICK_TIME);
    const newResult = await send(toStatus, version);
    await doubleClickTime;

    setResult(newResult);
    setSending(false);
    reload();
  }

  async function send(toStatus, version) {
    try {
      const claim = await postJson(API_PATHS.STATUS_CHANGES(claimId), { toStatus, version });
      return { saved: true, message: `Saved. The claim is now ${STATUSES[claim.status]}.` };
    } catch (error) {
      return { saved: false, message: describeError(error) };
    }
  }

  function clearResult() {
    setResult(null);
  }

  return { sending, result, changeStatus, clearResult };
}

function describeError(error) {
  if (NOT_CONFIRMED.includes(error.code)) {
    return 'We could not confirm this was saved. Check the status and history before you try again.';
  }
  if (error.code === 'UNEXPECTED') return `This was not saved. ${error.message}`;
  return error.message;
}
