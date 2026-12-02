import React, { useState, useMemo } from 'react';
import { 
  Calendar, 
  Plus, 
  Search, 
  Filter, 
  Clock, 
  User, 
  Tag, 
  Edit, 
  Trash2, 
  AlertCircle, 
  Check, 
  X, 
  CheckCircle2, 
  AlertTriangle 
} from 'lucide-react';
import { Modal } from '../components/Modal';
import { ConfirmDialog } from '../components/ConfirmDialog';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { EmptyState } from '../components/EmptyState';

export const AppointmentsPage = ({
  appointments,
  clients,
  services,
  loading,
  onSaveAppointment,
  onDeleteAppointment,
  onUpdateStatus,
  isModalOpen,
  setIsModalOpen,
}) => {
  // Filters
  const [selectedStatus, setSelectedStatus] = useState('All');
  const [selectedStaff, setSelectedStaff] = useState('All');
  const [dateFilter, setDateFilter] = useState('');

  // Editing state
  const [editingAppointment, setEditingAppointment] = useState(null);
  const [deleteCandidate, setDeleteCandidate] = useState(null);
  const [isDeleting, setIsDeleting] = useState(false);
  const [formError, setFormError] = useState(null);
  const [conflictAlert, setConflictAlert] = useState(null);

  // Form State
  const [formData, setFormData] = useState({
    client: '',
    service: '',
    staffName: 'Dr. Sarah Reed',
    appointmentDate: '',
    status: 'Scheduled',
    notes: '',
  });

  // Extract distinct staff members for filtering
  const staffList = useMemo(() => {
    const set = new Set();
    appointments.forEach((a) => {
      if (a.staffName) set.add(a.staffName);
    });
    set.add('Dr. Sarah Reed');
    set.add('Dr. Alex Miller');
    set.add('Elena Rostova');
    set.add('Michael Chang');
    return Array.from(set);
  }, [appointments]);

  // Selected Service for duration calculation
  const selectedServiceObj = useMemo(() => {
    return services.find((s) => s._id === formData.service);
  }, [services, formData.service]);

  // Auto-calculated End Time formatted string
  const computedEndTime = useMemo(() => {
    if (!formData.appointmentDate || !selectedServiceObj) return null;
    const start = new Date(formData.appointmentDate);
    if (isNaN(start.getTime())) return null;
    const end = new Date(start.getTime() + selectedServiceObj.durationMinutes * 60 * 1000);
    return end.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }, [formData.appointmentDate, selectedServiceObj]);

  const openCreateModal = () => {
    setEditingAppointment(null);
    setFormError(null);
    setConflictAlert(null);

    // Default to tomorrow 10:00 AM or today 2 hours from now
    const now = new Date();
    now.setHours(now.getHours() + 1, 0, 0, 0);
    const localDatetime = new Date(now.getTime() - now.getTimezoneOffset() * 60000)
      .toISOString()
      .slice(0, 16);

    setFormData({
      client: clients[0]?._id || '',
      service: services[0]?._id || '',
      staffName: 'Dr. Sarah Reed',
      appointmentDate: localDatetime,
      status: 'Scheduled',
      notes: '',
    });
    setIsModalOpen(true);
  };

  const openEditModal = (apt) => {
    setEditingAppointment(apt);
    setFormError(null);
    setConflictAlert(null);

    const start = new Date(apt.appointmentDate);
    const localDatetime = new Date(start.getTime() - start.getTimezoneOffset() * 60000)
      .toISOString()
      .slice(0, 16);

    setFormData({
      client: apt.client?._id || apt.client || '',
      service: apt.service?._id || apt.service || '',
      staffName: apt.staffName || 'General Staff',
      appointmentDate: localDatetime,
      status: apt.status || 'Scheduled',
      notes: apt.notes || '',
    });
    setIsModalOpen(true);
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setFormError(null);
    setConflictAlert(null);

    if (!formData.client || !formData.service || !formData.appointmentDate) {
      setFormError('Please select a client, service, and valid date/time.');
      return;
    }

    try {
      await onSaveAppointment(formData, editingAppointment?._id);
      setIsModalOpen(false);
    } catch (err) {
      if (err.status === 409) {
        setConflictAlert(err.data?.message || err.message);
      } else {
        setFormError(err.message || 'Failed to save appointment');
      }
    }
  };

  const confirmDelete = async () => {
    if (!deleteCandidate) return;
    setIsDeleting(true);
    try {
      await onDeleteAppointment(deleteCandidate._id);
      setDeleteCandidate(null);
    } finally {
      setIsDeleting(false);
    }
  };

  // Filtered Appointments
  const filteredAppointments = useMemo(() => {
    return appointments.filter((apt) => {
      // Status filter
      if (selectedStatus !== 'All' && apt.status !== selectedStatus) {
        return false;
      }
      // Staff filter
      if (selectedStaff !== 'All' && apt.staffName !== selectedStaff) {
        return false;
      }
      // Date filter
      if (dateFilter) {
        const aptDate = new Date(apt.appointmentDate).toISOString().slice(0, 10);
        if (aptDate !== dateFilter) return false;
      }
      return true;
    });
  }, [appointments, selectedStatus, selectedStaff, dateFilter]);

  return (
    <div className="space-y-6">
      {/* Top Header & Action */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Appointments Manager</h1>
          <p className="text-xs text-slate-500 mt-0.5">
            Real-time schedule grid with automatic slot overlap detection and staff balancing.
          </p>
        </div>
        <button
          onClick={openCreateModal}
          className="inline-flex items-center gap-2 px-4 py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-bold text-sm rounded-xl shadow-md shadow-blue-500/20 transition-all self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          New Appointment
        </button>
      </div>

      {/* Filter Controls Bar */}
      <div className="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm flex flex-wrap gap-4 items-center justify-between">
        <div className="flex flex-wrap items-center gap-3">
          {/* Date Picker Filter */}
          <div className="flex items-center gap-2">
            <span className="text-xs font-semibold text-slate-500">Date:</span>
            <input
              type="date"
              value={dateFilter}
              onChange={(e) => setDateFilter(e.target.value)}
              className="text-xs border border-slate-200 rounded-lg px-2.5 py-1.5 focus:outline-none focus:ring-2 focus:ring-blue-500 text-slate-700"
            />
            {dateFilter && (
              <button
                onClick={() => setDateFilter('')}
                className="text-xs text-slate-400 hover:text-slate-600"
                title="Clear date"
              >
                <X className="w-3.5 h-3.5" />
              </button>
            )}
          </div>

          {/* Status Filter */}
          <div className="flex items-center gap-2">
            <span className="text-xs font-semibold text-slate-500">Status:</span>
            <select
              value={selectedStatus}
              onChange={(e) => setSelectedStatus(e.target.value)}
              className="text-xs border border-slate-200 rounded-lg px-2.5 py-1.5 focus:outline-none focus:ring-2 focus:ring-blue-500 text-slate-700 font-medium bg-white"
            >
              <option value="All">All Statuses</option>
              <option value="Scheduled">Scheduled</option>
              <option value="Completed">Completed</option>
              <option value="Cancelled">Cancelled</option>
              <option value="No-Show">No-Show</option>
            </select>
          </div>

          {/* Staff Filter */}
          <div className="flex items-center gap-2">
            <span className="text-xs font-semibold text-slate-500">Staff:</span>
            <select
              value={selectedStaff}
              onChange={(e) => setSelectedStaff(e.target.value)}
              className="text-xs border border-slate-200 rounded-lg px-2.5 py-1.5 focus:outline-none focus:ring-2 focus:ring-blue-500 text-slate-700 font-medium bg-white"
            >
              <option value="All">All Staff</option>
              {staffList.map((st) => (
                <option key={st} value={st}>
                  {st}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div className="text-xs text-slate-500 font-medium">
          Showing <span className="font-bold text-slate-800">{filteredAppointments.length}</span> of{' '}
          {appointments.length} appointments
        </div>
      </div>

      {/* Main List / Table */}
      {loading ? (
        <LoadingSpinner text="Loading appointments list..." />
      ) : filteredAppointments.length === 0 ? (
        <EmptyState
          title="No appointments match your filters"
          description="Try clearing the selected filters or add a new appointment slot."
          actionLabel="Schedule New Appointment"
          onAction={openCreateModal}
        />
      ) : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50/80 border-b border-slate-200 text-xs font-bold uppercase tracking-wider text-slate-500">
                <tr>
                  <th className="py-3.5 px-4 sm:px-6">Client</th>
                  <th className="py-3.5 px-4">Service & Duration</th>
                  <th className="py-3.5 px-4">Staff</th>
                  <th className="py-3.5 px-4">Date & Time Slot</th>
                  <th className="py-3.5 px-4">Status</th>
                  <th className="py-3.5 px-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {filteredAppointments.map((apt) => {
                  const start = new Date(apt.appointmentDate);
                  const end = new Date(apt.endTime);
                  const dateStr = start.toLocaleDateString([], {
                    month: 'short',
                    day: 'numeric',
                    year: 'numeric',
                  });
                  const timeSlot = `${start.toLocaleTimeString([], {
                    hour: '2-digit',
                    minute: '2-digit',
                  })} - ${end.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;

                  let statusBadge = 'bg-blue-50 text-blue-700 border-blue-200';
                  if (apt.status === 'Completed') statusBadge = 'bg-emerald-50 text-emerald-700 border-emerald-200';
                  if (apt.status === 'Cancelled') statusBadge = 'bg-rose-50 text-rose-700 border-rose-200';
                  if (apt.status === 'No-Show') statusBadge = 'bg-amber-50 text-amber-700 border-amber-200';

                  return (
                    <tr key={apt._id} className="hover:bg-slate-50/80 transition-colors">
                      {/* Client */}
                      <td className="py-4 px-4 sm:px-6">
                        <div className="font-bold text-slate-900">
                          {apt.client?.fullName || 'N/A'}
                        </div>
                        <div className="text-xs text-slate-500 mt-0.5">
                          {apt.client?.phone || apt.client?.email || ''}
                        </div>
                      </td>

                      {/* Service */}
                      <td className="py-4 px-4">
                        <div className="font-semibold text-slate-800">
                          {apt.service?.name || 'Unknown'}
                        </div>
                        <div className="text-xs text-slate-500 flex items-center gap-1.5 mt-0.5">
                          <span>{apt.service?.durationMinutes} min</span>
                          <span>•</span>
                          <span className="text-emerald-600 font-bold">${apt.service?.price}</span>
                        </div>
                      </td>

                      {/* Staff */}
                      <td className="py-4 px-4">
                        <span className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-lg bg-slate-100 text-slate-700 text-xs font-semibold">
                          <User className="w-3.5 h-3.5 text-slate-400" />
                          {apt.staffName}
                        </span>
                      </td>

                      {/* Date & Time Slot */}
                      <td className="py-4 px-4">
                        <div className="font-semibold text-slate-900">{dateStr}</div>
                        <div className="text-xs text-slate-500 flex items-center gap-1 mt-0.5">
                          <Clock className="w-3.5 h-3.5 text-slate-400" />
                          {timeSlot}
                        </div>
                      </td>

                      {/* Status */}
                      <td className="py-4 px-4">
                        <span className={`inline-block px-2.5 py-1 rounded-full text-xs font-bold border ${statusBadge}`}>
                          {apt.status}
                        </span>
                      </td>

                      {/* Actions */}
                      <td className="py-4 px-4 text-right space-x-1">
                        <button
                          onClick={() => openEditModal(apt)}
                          className="p-1.5 text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                          title="Edit Appointment"
                        >
                          <Edit className="w-4 h-4" />
                        </button>
                        <button
                          onClick={() => setDeleteCandidate(apt)}
                          className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition-colors"
                          title="Cancel/Delete"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Create / Edit Appointment Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingAppointment ? 'Edit Appointment' : 'Book New Appointment'}
        subtitle="Automatic slot calculation and real-time double-booking prevention"
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          {/* Overlap Conflict Alert */}
          {conflictAlert && (
            <div className="p-3.5 rounded-xl bg-rose-50 border border-rose-200 flex items-start gap-3 text-rose-800 text-xs">
              <AlertTriangle className="w-5 h-5 text-rose-600 shrink-0 mt-0.5" />
              <div>
                <p className="font-bold">Slot Overlap Conflict Detected (409)</p>
                <p className="mt-0.5 leading-relaxed">{conflictAlert}</p>
                <p className="mt-1 text-rose-600 font-semibold">
                  Please adjust the staff member or choose an alternative start time.
                </p>
              </div>
            </div>
          )}

          {formError && (
            <div className="p-3 rounded-xl bg-amber-50 border border-amber-200 text-amber-800 text-xs flex items-center gap-2">
              <AlertCircle className="w-4 h-4 text-amber-600 shrink-0" />
              <span>{formError}</span>
            </div>
          )}

          {/* Client Selection */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
              Client <span className="text-rose-500">*</span>
            </label>
            <select
              value={formData.client}
              onChange={(e) => setFormData({ ...formData, client: e.target.value })}
              className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
              required
            >
              <option value="">Select a client...</option>
              {clients.map((c) => (
                <option key={c._id} value={c._id}>
                  {c.fullName} ({c.email})
                </option>
              ))}
            </select>
          </div>

          {/* Service Selection */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
              Service <span className="text-rose-500">*</span>
            </label>
            <select
              value={formData.service}
              onChange={(e) => setFormData({ ...formData, service: e.target.value })}
              className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
              required
            >
              <option value="">Select a service...</option>
              {services.map((s) => (
                <option key={s._id} value={s._id}>
                  {s.name} ({s.durationMinutes} mins - ${s.price})
                </option>
              ))}
            </select>
          </div>

          {/* Staff Allocation */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
              Staff Member <span className="text-rose-500">*</span>
            </label>
            <input
              type="text"
              value={formData.staffName}
              onChange={(e) => setFormData({ ...formData, staffName: e.target.value })}
              placeholder="e.g. Dr. Sarah Reed or Elena Rostova"
              className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-blue-500"
              required
            />
          </div>

          {/* Appointment Date & Auto End Time */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                Start Date & Time <span className="text-rose-500">*</span>
              </label>
              <input
                type="datetime-local"
                value={formData.appointmentDate}
                onChange={(e) => setFormData({ ...formData, appointmentDate: e.target.value })}
                className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>

            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                Calculated End Time
              </label>
              <div className="w-full text-sm border border-slate-100 bg-slate-50 text-slate-700 font-semibold rounded-xl px-3 py-2 flex items-center justify-between">
                <span>{computedEndTime ? computedEndTime : 'Auto calculated'}</span>
                {selectedServiceObj && (
                  <span className="text-xs text-blue-600 font-bold bg-blue-50 px-2 py-0.5 rounded-full">
                    +{selectedServiceObj.durationMinutes}m
                  </span>
                )}
              </div>
            </div>
          </div>

          {/* Status Selection */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
              Status
            </label>
            <select
              value={formData.status}
              onChange={(e) => setFormData({ ...formData, status: e.target.value })}
              className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500 bg-white"
            >
              <option value="Scheduled">Scheduled</option>
              <option value="Completed">Completed</option>
              <option value="Cancelled">Cancelled</option>
              <option value="No-Show">No-Show</option>
            </select>
          </div>

          {/* Notes */}
          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
              Notes / Special Instructions
            </label>
            <textarea
              rows={2}
              value={formData.notes}
              onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
              placeholder="e.g., Client requested window booth, first consultation"
              className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

          {/* Form Actions */}
          <div className="flex items-center justify-end gap-3 pt-4 border-t border-slate-100">
            <button
              type="button"
              onClick={() => setIsModalOpen(false)}
              className="px-4 py-2 text-sm font-semibold text-slate-600 hover:bg-slate-100 rounded-xl transition-all"
            >
              Cancel
            </button>
            <button
              type="submit"
              className="px-5 py-2 text-sm font-bold text-white bg-blue-600 hover:bg-blue-700 rounded-xl shadow-md shadow-blue-500/20 transition-all"
            >
              {editingAppointment ? 'Save Changes' : 'Confirm Booking'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Delete / Cancel Confirmation */}
      <ConfirmDialog
        isOpen={Boolean(deleteCandidate)}
        onClose={() => setDeleteCandidate(null)}
        onConfirm={confirmDelete}
        title="Cancel Appointment"
        message={`Are you sure you want to remove the appointment for "${deleteCandidate?.client?.fullName}" on ${
          deleteCandidate ? new Date(deleteCandidate.appointmentDate).toLocaleString() : ''
        }?`}
        isDeleting={isDeleting}
      />
    </div>
  );
};
