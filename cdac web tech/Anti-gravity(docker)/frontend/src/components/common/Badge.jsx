import React from 'react';

export const Badge = ({ status, type = 'status' }) => {
  const getBadgeStyle = () => {
    if (type === 'active') {
      return status
        ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
        : 'bg-slate-100 text-slate-600 border-slate-200';
    }

    switch (status) {
      case 'Scheduled':
        return 'bg-blue-50 text-blue-700 border-blue-200';
      case 'Completed':
        return 'bg-emerald-50 text-emerald-700 border-emerald-200';
      case 'Cancelled':
        return 'bg-rose-50 text-rose-700 border-rose-200';
      case 'No-Show':
        return 'bg-amber-50 text-amber-700 border-amber-200';
      default:
        return 'bg-slate-100 text-slate-700 border-slate-200';
    }
  };

  const getDotStyle = () => {
    if (type === 'active') {
      return status ? 'bg-emerald-500' : 'bg-slate-400';
    }

    switch (status) {
      case 'Scheduled':
        return 'bg-blue-500';
      case 'Completed':
        return 'bg-emerald-500';
      case 'Cancelled':
        return 'bg-rose-500';
      case 'No-Show':
        return 'bg-amber-500';
      default:
        return 'bg-slate-400';
    }
  };

  const label = type === 'active' ? (status ? 'Active' : 'Inactive') : status;

  return (
    <span
      className={`inline-flex items-center gap-1.5 px-2.5 py-1 rounded-full text-xs font-semibold border ${getBadgeStyle()}`}
    >
      <span className={`w-1.5 h-1.5 rounded-full ${getDotStyle()}`} />
      {label}
    </span>
  );
};
