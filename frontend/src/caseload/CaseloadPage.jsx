import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router';
import { useLoad } from '../hooks/useLoad.js';
import { API_PATHS } from '../utils/constants.js';
import { formatTime } from '../utils/format.js';
import { ClaimsTable } from './ClaimsTable.jsx';
import { FilterBar } from './FilterBar.jsx';
import { LiabilitySummary } from './LiabilitySummary.jsx';

export function CaseloadPage() {
  // The page address holds the filters, sort and page number.
  const [address, setAddress] = useSearchParams();
  const page = Number(address.get('page') || 1);
  const search = address.get('search') || '';
  const [searchText, setSearchText] = useState(search);

  // Pages start at 1 on the screen and at 0 in the API.
  const query = new URLSearchParams(address);
  query.set('page', page - 1);
  const { data, updatedAt, error, loading, reload } = useLoad(`${API_PATHS.CLAIMS}?${query}`);

  // Loaded separately, so the claims still work if this fails.
  const liability = useLoad(API_PATHS.LIABILITY_SUMMARY);

  // Keeps the search box right after Back or Forward.
  useEffect(() => setSearchText(search), [search]);

  function refresh() {
    reload();
    liability.reload();
  }

  function changeFilter(name, value) {
    const newAddress = new URLSearchParams(address);
    newAddress.set(name, value);
    if (!value) newAddress.delete(name);
    newAddress.delete('page');

    // Searching again for the same text loads the claims again.
    if (newAddress.toString() === address.toString()) reload();
    else setAddress(newAddress);
  }

  function changePage(newPage) {
    const newAddress = new URLSearchParams(address);
    newAddress.set('page', newPage);
    setAddress(newAddress);
  }

  function clearFilters() {
    setSearchText('');
    setAddress({});
  }

  return (
    <>
      <h1>Your caseload</h1>

      <LiabilitySummary liability={liability} />

      <FilterBar
        address={address}
        searchText={searchText}
        onSearchTextChange={setSearchText}
        onChange={changeFilter}
        onClear={clearFilters}
      />

      {error && (
        <div className="error" role="alert">
          <p>We could not load your claims. {error.message}</p>
          {data && (
            <p>
              The claims below were loaded at {formatTime(updatedAt)}. They may be out of date and
              may not match the filters or page number.
            </p>
          )}
          {error.code === 'INVALID_INPUT' ? (
            <button onClick={clearFilters}>Clear filters</button>
          ) : (
            <button onClick={reload}>Try again</button>
          )}
        </div>
      )}

      <div className="summary">
        <p role="status">
          {data && <strong>{data.totalItems === 1 ? '1 claim' : `${data.totalItems} claims`}</strong>}
          {loading && <span>{data ? 'Updating...' : 'Loading claims...'}</span>}
        </p>
        {data && (
          <p>
            Updated {formatTime(updatedAt)} <button onClick={refresh}>Refresh</button>
          </p>
        )}
      </div>

      {data?.items.length > 0 && <ClaimsTable claims={data.items} now={updatedAt} />}

      {data?.items.length === 0 && !loading && !error && (
        <EmptyMessage address={address} total={data.totalItems} onClear={clearFilters} />
      )}

      {data?.totalItems > 0 && (
        <Paging page={page} pageCount={Math.ceil(data.totalItems / data.size)} onChange={changePage} />
      )}
    </>
  );
}

function EmptyMessage({ address, total, onClear }) {
  if (total > 0) {
    return <p className="empty">There are no claims on this page.</p>;
  }

  const isFiltered = ['search', 'status', 'type', 'market'].some((name) => address.get(name));
  if (!isFiltered) {
    return <p className="empty">You have no claims.</p>;
  }

  return (
    <div className="empty">
      <p>No claims match these filters.</p>
      <button onClick={onClear}>Clear filters</button>
    </div>
  );
}

function Paging({ page, pageCount, onChange }) {
  return (
    <nav className="paging" aria-label="Pages">
      {/* An old link can point past the last page, so Previous never goes further than that. */}
      <button disabled={page <= 1} onClick={() => onChange(Math.min(page - 1, pageCount))}>
        Previous
      </button>
      <span>
        Page {page} of {pageCount}
      </span>
      <button disabled={page >= pageCount} onClick={() => onChange(page + 1)}>
        Next
      </button>
    </nav>
  );
}
