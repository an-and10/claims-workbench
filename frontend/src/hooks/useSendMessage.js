import { useRef, useState } from 'react';
import { postJson } from '../api/api.js';
import { API_PATHS, DOUBLE_CLICK_TIME, NOT_CONFIRMED } from '../utils/constants.js';
import { wait } from '../utils/wait.js';

// Holds the message being written, and sends it. The text is kept until the message is saved.
// "reload" loads the messages and the history again. It runs after every answer, good or bad.
export function useSendMessage(claimId, reload) {
  const [repairerId, setRepairerId] = useState('');
  const [text, setText] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');
  const lastTry = useRef(null); // The last message sent, until we know it was saved.

  function changeRepairer(newRepairerId) {
    setRepairerId(newRepairerId);
    setError('');
  }

  function changeText(newText) {
    setText(newText);
    setError('');
  }

  async function send() {
    if (!repairerId) return setError('Choose a repairer.');
    if (!text.trim()) return setError('Write a message.');

    // Sending the same message again keeps its ID, so the backend never sends it twice.
    // With another text or repairer it is a new message, and gets a new ID.
    const message = { repairerId: Number(repairerId), text };
    const isRetry =
      lastTry.current?.repairerId === message.repairerId && lastTry.current.text === text;
    if (!isRetry) lastTry.current = { requestId: crypto.randomUUID(), ...message };

    setSending(true);
    setError('');
    // After a quick answer, the second click of a double click would send again,
    // or complain about the empty box.
    const doubleClickTime = wait(DOUBLE_CLICK_TIME);

    try {
      await postJson(API_PATHS.MESSAGES(claimId), lastTry.current);
      lastTry.current = null;
      setText('');
    } catch (newError) {
      setError(describeError(newError));
    }
    reload();

    await doubleClickTime;
    setSending(false);
  }

  return { repairerId, text, sending, error, changeRepairer, changeText, send };
}

function describeError(error) {
  if (NOT_CONFIRMED.includes(error.code)) {
    return 'We could not confirm this was sent. Send it again: it will not be sent twice.';
  }
  if (error.code === 'UNEXPECTED') return `This was not sent. ${error.message}`;
  return error.fieldErrors[0]?.message || error.message;
}
