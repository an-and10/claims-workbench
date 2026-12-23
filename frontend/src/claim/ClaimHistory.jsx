import { formatDateTime } from '../utils/format.js';
import { LoadError } from './LoadError.jsx';

export function ClaimHistory({ history }) {
  const { data, error, loading } = history;

  return (
    <section className="history">
      <h2>History</h2>

      {error && <LoadError title="We could not load the history." name="history" result={history} />}
      <p role="status">{loading && (data ? 'Updating...' : 'Loading history...')}</p>

      {data?.length === 0 && <p>Nothing has happened on this claim yet.</p>}
      {data?.length > 0 && (
        <ol>
          {data.map((event) => (
            <li key={event.id}>
              <span>{formatDateTime(event.at)}</span>
              <div>
                <p>{event.summary}</p>
                {event.reason && <p>Reason: {event.reason}</p>}
              </div>
              <span>{event.by}</span>
            </li>
          ))}
        </ol>
      )}
    </section>
  );
}
