import { useLoad } from '../hooks/useLoad.js';
import { useSendMessage } from '../hooks/useSendMessage.js';
import { API_PATHS } from '../utils/constants.js';
import { LoadError } from './LoadError.jsx';

export function MessageForm({ claimId, reload }) {
  const repairers = useLoad(API_PATHS.REPAIRERS);
  const message = useSendMessage(claimId, reload);

  function submit(event) {
    event.preventDefault();
    message.send();
  }

  return (
    <>
      {repairers.error && (
        <LoadError title="We could not load the repairers." name="list" result={repairers} />
      )}

      <form onSubmit={submit}>
        <label htmlFor="repairer">Repairer</label>
        <select
          id="repairer"
          value={message.repairerId}
          disabled={message.sending}
          onChange={(event) => message.changeRepairer(event.target.value)}
        >
          <option value="">{repairers.loading ? 'Loading repairers...' : 'Choose a repairer'}</option>
          {repairers.data?.map((repairer) => (
            <option key={repairer.id} value={repairer.id}>
              {repairer.name}
            </option>
          ))}
        </select>

        <label htmlFor="message">Message</label>
        <textarea
          id="message"
          rows="3"
          aria-describedby="message-error"
          value={message.text}
          readOnly={message.sending}
          onChange={(event) => message.changeText(event.target.value)}
        />

        {message.error && (
          <p id="message-error" className="error" role="alert">
            {message.error}
          </p>
        )}

        <div className="send">
          <button disabled={message.sending}>Send</button>
          <p role="status">{message.sending && 'Sending...'}</p>
        </div>
      </form>
    </>
  );
}
