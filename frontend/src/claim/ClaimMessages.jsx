import { useMessages } from '../hooks/useMessages.js';
import { formatDateTime } from '../utils/format.js';
import { DELIVERY_STATUSES } from '../utils/labels.js';
import { LoadError } from './LoadError.jsx';
import { MessageForm } from './MessageForm.jsx';

export function ClaimMessages({ claimId, reloadHistory }) {
  const messages = useMessages(claimId, reloadHistory);
  const { data, error, loading } = messages;

  function reload() {
    messages.reload();
    reloadHistory();
  }

  return (
    <section className="messages">
      <h2>Messages</h2>
      <MessageForm claimId={claimId} reload={reload} />

      {error && (
        <LoadError title="We could not load the messages." name="conversation" result={messages} />
      )}
      {/* Only for the first load. The repeated checks are silent. */}
      <p role="status">{loading && !data && !error && 'Loading messages...'}</p>

      {data?.length === 0 && <p>No messages yet.</p>}
      {data?.length > 0 && (
        <ol>
          {data.map((message) => (
            <Message key={message.id} message={message} />
          ))}
        </ol>
      )}
    </section>
  );
}

function Message({ message }) {
  const { repairer, direction, simulated, deliveryStatus } = message;
  const sender = direction === 'SENT' ? `You to ${repairer.name}` : repairer.name;

  return (
    <li>
      <p className="message-facts">
        <strong>
          {sender} {simulated && '(simulated reply)'}
        </strong>
        <span>{formatDateTime(message.at)}</span>
        {deliveryStatus && <span>{DELIVERY_STATUSES[deliveryStatus]}</span>}
      </p>
      <p className="message-text">{message.text}</p>
    </li>
  );
}
