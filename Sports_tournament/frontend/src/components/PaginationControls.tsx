import React from 'react';

interface PaginationControlsProps {
  page: number;
  totalPages: number;
  totalItems: number;
  onPageChange: (page: number) => void;
}

export const PaginationControls: React.FC<PaginationControlsProps> = ({
  page,
  totalPages,
  totalItems,
  onPageChange,
}) => {
  const pageCount = Math.max(1, totalPages);

  return (
    <div className="flex items-center justify-between gap-3 text-xs text-slate-400">
      <span>{totalItems} items</span>
      <div className="flex items-center gap-2">
        <button
          type="button"
          onClick={() => onPageChange(page - 1)}
          disabled={page <= 0}
          className="rounded-lg border border-slate-700 px-3 py-1.5 disabled:cursor-not-allowed disabled:opacity-40 hover:bg-slate-800"
        >
          Previous
        </button>
        <span>Page {page + 1} of {pageCount}</span>
        <button
          type="button"
          onClick={() => onPageChange(page + 1)}
          disabled={page + 1 >= pageCount}
          className="rounded-lg border border-slate-700 px-3 py-1.5 disabled:cursor-not-allowed disabled:opacity-40 hover:bg-slate-800"
        >
          Next
        </button>
      </div>
    </div>
  );
};
