import { formatTime } from '../utils/format.js';

// Says why loading failed. "name" is the part of the page, "result" is what useLoad returned.
export function LoadError({ title, name, result }) {
  return (
    <div className="error" role="alert">
      <p>
        {title} {result.error.message}
      </p>
      {result.data && (
        <p>
          The {name} below was loaded at {formatTime(result.updatedAt)}. It may be out of date.
        </p>
      )}
      <button onClick={result.reload}>Try again</button>
    </div>
  );
}
