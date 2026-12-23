import { MARKETS, STATUSES, TYPES } from '../utils/labels.js';

export function FilterBar({ address, searchText, onSearchTextChange, onChange, onClear }) {
  function submitSearch(event) {
    event.preventDefault();
    onChange('search', searchText.trim());
  }

  function changeDropdown(event) {
    onChange(event.target.name, event.target.value);
  }

  return (
    <div className="filters">
      <form role="search" onSubmit={submitSearch}>
        <label htmlFor="search">Search</label>
        <input
          id="search"
          type="search"
          placeholder="Claim number or claimant"
          value={searchText}
          onChange={(event) => onSearchTextChange(event.target.value)}
        />
        <button>Search</button>
      </form>

      <div className="dropdowns">
        <label>
          Status
          <select name="status" value={address.get('status') || ''} onChange={changeDropdown}>
            <option value="">All</option>
            <Options labels={STATUSES} />
          </select>
        </label>
        <label>
          Type
          <select name="type" value={address.get('type') || ''} onChange={changeDropdown}>
            <option value="">All</option>
            <Options labels={TYPES} />
          </select>
        </label>
        <label>
          Market
          <select name="market" value={address.get('market') || ''} onChange={changeDropdown}>
            <option value="">All</option>
            <Options labels={MARKETS} />
          </select>
        </label>
        <label>
          Sort
          <select name="sort" value={address.get('sort') || 'urgency'} onChange={changeDropdown}>
            <option value="urgency">Most urgent</option>
            <option value="newest">Newest</option>
          </select>
        </label>
        <button onClick={onClear}>Clear filters</button>
      </div>
    </div>
  );
}

function Options({ labels }) {
  return Object.entries(labels).map(([value, label]) => (
    <option key={value} value={value}>
      {label}
    </option>
  ));
}
