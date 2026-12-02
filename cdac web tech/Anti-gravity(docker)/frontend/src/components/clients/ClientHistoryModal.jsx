import React from 'react';
import { Modal } from '../common/Modal';
import { Badge } from '../common/Badge';
import { Spinner } from '../common/Spinner';
import { Calendar, Clock, DollarSign, UserCheck, AlertCircle } from 'lucide-react';

export const ClientHistoryModal = ({
  isOpen,
  onClose,
  client,
  history = [],
  isLoading = false,
}) => {
  if (!client) return null;

  const formatDate = (dateStr) => {
    const d = new Date(dateStr);
    return isNaN(d.getTime())
      ? ''
      : d.toLocaleDateString([], {
          month: 'short',
          day: 'numeric',
          year: 'numeric',
        });
  };

  const formatTime = (dateStr) => {
    const d = new Date(dateStr);
    return isNaN(d.getTime())
      ? ''
      : d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  };

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={`${client.fullName}'s Booking History`}
      subtitle={`Email: ${client.email} | Phone: ${client.phone}`}
      maxWidth="max-w-2xl"
    >
      <div className="space-y-4">
        {isLoading ? (
          <Spinner text="Loading appointment history..." />
        ) : history.length === 0 ? (
          <div className="text-center py-8 text-slate-500">
            <Calendar className="w-10 h-10 mx-auto text-slate-300 mb-2" />
            <p className="text-sm">No appointment history found for this client.</p>
          </div>
        ) : (
          <div className="divide-y divide-slate-100 max-h-96 overflow-y-auto pr-1">
            {history.map((app) => (
              <div key={app._id} className="py-3 flex items-start justify-between gap-4">
                <div>
                  <div className="flex items-center gap-2">
                    <span className="font-semibold text-slate-900 text-sm">
                      {app.service?.name || 'General Service'}
                    </span>
                    <Badge status={app.status} size="xs" />
                  </div>
                  <div className="text-xs text-slate-500 mt-1 flex items-center gap-3">
                    <span className="flex items-center gap-1">
                      <Calendar className="w-3 h-3 text-slate-400" />
                      {formatDate(app.appointmentDate)}
                    </span>
                    <span className="flex items-center gap-1">
                      <Clock className="w-3 h-3 text-slate-400" />
                      {formatTime(app.appointmentDate)} - {formatTime(app.endTime)}
                    </span>
                    <span className="flex items-center gap-1">
                      <UserCheck className="w-3 h-3 text-slate-400" />
                      {app.staffName}
                    </span>
                  </div>
                  {app.notes && (
                    <p className="text-xs text-slate-600 bg-slate-50 p-1.5 rounded mt-1.5 italic">
                      "{app.notes}"
                    </p>
                  )}
                </div>

                <div className="text-right shrink-0">
                  <span className="text-sm font-semibold text-slate-800">
                    ${app.service?.price || 0}
                  </span>
                  <div className="text-[11px] text-slate-400">
                    {app.service?.durationMinutes || 0} mins
                  </div>
                </div>
              </div>
            ))}
          </div>
        )}

        <div className="flex justify-end pt-3 border-t border-slate-100">
          <button
            onClick={onClose}
            className="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 hover:bg-slate-200 rounded-lg transition-colors"
          >
            Close
          </button>
        </div>
      </div>
    </Modal>
  );
};
