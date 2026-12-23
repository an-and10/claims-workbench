import { useEffect, useState } from 'react';
import { getJson } from '../api/api.js';

// Loads data from the API, and loads again when the path changes or reload() is called.
// The last loaded data stays available while loading again and after an error.
export function useLoad(path) {
  const [data, setData] = useState(null);
  const [updatedAt, setUpdatedAt] = useState(null);
  const [error, setError] = useState(null);
  const [loading, setLoading] = useState(true);
  const [reloadCount, setReloadCount] = useState(0);

  useEffect(() => {
    let ignore = false;

    async function load() {
      setLoading(true);
      try {
        const newData = await getJson(path);
        if (ignore) return;
        setData(newData);
        setUpdatedAt(new Date());
        setError(null);
      } catch (newError) {
        if (ignore) return;
        setError(newError);
      }
      setLoading(false);
    }

    load();

    // Runs when a newer request starts, so a late reply to this one is ignored.
    return () => {
      ignore = true;
    };
  }, [path, reloadCount]);

  function reload() {
    setLoading(true); // At once, so buttons that wait for the new data stay disabled.
    setReloadCount((count) => count + 1);
  }

  return { data, updatedAt, error, loading, reload };
}
