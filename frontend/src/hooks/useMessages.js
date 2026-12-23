import { useEffect, useRef } from 'react';
import { API_PATHS, MESSAGE_CHECK_TIME } from '../utils/constants.js';
import { useLoad } from './useLoad.js';

// Loads a claim's messages, and checks for new ones while the claim is open.
// "onReply" runs when a repairer has replied. Returns the same as useLoad.
export function useMessages(claimId, onReply) {
  const messages = useLoad(API_PATHS.MESSAGES(claimId));
  const { data, loading, reload } = messages;

  // Each check is planned after the one before it has finished, so slow checks never pile up.
  // Leaving the claim cancels the next one.
  useEffect(() => {
    if (loading) return;
    const nextCheck = setTimeout(reload, MESSAGE_CHECK_TIME);
    return () => clearTimeout(nextCheck);
  }, [loading]);

  const replyCount = data?.filter((message) => message.direction === 'RECEIVED').length;
  const lastReplyCount = useRef(undefined);

  useEffect(() => {
    // The first load has nothing to compare with, so replies that were already there are not new.
    if (replyCount > lastReplyCount.current) onReply();
    lastReplyCount.current = replyCount;
  }, [replyCount]);

  return messages;
}
