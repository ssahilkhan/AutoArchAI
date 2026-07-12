import { MagnifyingGlassIcon, FunnelIcon } from "@heroicons/react/24/outline";

interface SearchBarProps {
  search: string;
  onSearchChange: (v: string) => void;
  typeFilter: string;
  onTypeFilterChange: (v: string) => void;
  nodeTypes: string[];
}

export function SearchBar({
  search,
  onSearchChange,
  typeFilter,
  onTypeFilterChange,
  nodeTypes,
}: SearchBarProps) {
  return (
    <div className="flex items-center gap-2 p-3 border-b border-gray-800">
      <div className="relative flex-1">
        <MagnifyingGlassIcon className="pointer-events-none absolute left-2.5 top-1/2 h-3.5 w-3.5 -translate-y-1/2 text-gray-500" />
        <input
          type="text"
          value={search}
          onChange={(e) => onSearchChange(e.target.value)}
          placeholder="Search elements..."
          className="w-full rounded-md border border-gray-700 bg-gray-800 py-1.5 pl-8 pr-3 text-xs text-gray-100 placeholder-gray-500 focus:border-primary-500 focus:outline-none focus:ring-1 focus:ring-primary-500"
        />
      </div>
      <div className="flex items-center gap-1">
        <FunnelIcon className="h-3.5 w-3.5 text-gray-500" />
        <select
          value={typeFilter}
          onChange={(e) => onTypeFilterChange(e.target.value)}
          className="rounded-md border border-gray-700 bg-gray-800 py-1.5 px-2 text-xs text-gray-300 focus:border-primary-500 focus:outline-none"
        >
          <option value="ALL">All Types</option>
          {nodeTypes.map((t) => (
            <option key={t} value={t}>{t}</option>
          ))}
        </select>
      </div>
    </div>
  );
}
