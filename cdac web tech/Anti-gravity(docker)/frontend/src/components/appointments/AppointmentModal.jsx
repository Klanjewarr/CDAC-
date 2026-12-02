import React, { useState, useEffect } from 'react';
import { Modal } from '../common/Modal';
import { AlertCircle, Clock, Calendar, User, Sparkles, UserCheck } from 'lucide-react';

export const AppointmentModal = ({
  isOpen,
  onClose,
  onSubmit,
  initialData = null,
  clients = [],
  services = [],
  isLoading = false,
  conflictError = null,
  onOpenCreateClient,
}) => {
  const [formData, setFormData] = useState({
    client: '',
    service: '',
    staffName: 'General Staff',
    appointmentDate: '',
    notes: '',
    status: 'Scheduled',
  });

  const [computedEndTime, setComputedEndTime] = useState(null);

  // Format Date for datetime-local input
  const formatDateTimeForInput = (dateString) => {
    if (!dateString) return '';
    const date = new Date(dateString);
    if (isNaN(date.getTime())) return '';
    const pad = (n) => String(n).padStart(2, '0');
    const y = date.getFullYear();
    const m = pad(date.getMonth() + 1);
    const d = pad(date.getDate());
    const h = pad(date.getHours());
    const min = pad(date.getMinutes());
    return `${y}-${m}-${d}T${h}:${min}`;
  };

  useEffect(() => {
    if (initialData) {
      setFormData({
        client: initialData.client?._id || initialData.client || '',
        service: initialData.service?._id || initialData.service || '',
        staffName: initialData.staffName || 'General Staff',
        appointmentDate: formatDateTimeForInput(initialData.appointmentDate),
        notes: initialData.notes || '',
        status: initialData.status || 'Scheduled',
      });
    } else {
      // Default to today + next whole hour
      const nextHour = new Date();
      nextHour.setHours(nextHour.getHours() + 1, 0, 0, 0);
      setFormData({
        client: clients[0]?._id || '',
        service: services[0]?._id || '',
        staffName: 'General Staff',
        appointmentDate: formatDateTimeForInput(nextHour),
        notes: '',
        status: 'Scheduled',
      });
    }
  }, [initialData, isOpen, clients, services]);

  // Recalculate end time whenever service or appointmentDate changes
  useEffect(() => {
    if (!formData.appointmentDate || !formData.service) {
      setComputedEndTime(null);
      return;
    }

    const selectedService = services.find(
      (s) => s._id === formData.service || s._id === formData.service?._id
    );

    if (selectedService && formData.appointmentDate) {
      const start = new Date(formData.appointmentDate);
      if (!isNaN(start.getTime())) {
        const end = new Date(start.getTime() + selectedService.durationMinutes * 60 * 1000);
        setComputedEndTime(end);
      }
    }
  }, [formData.appointmentDate, formData.service, services]);

  const handleChange = (e) => {
    const { name, value } = e.target;
    setFormData((prev) => ({ ...prev, [name]: value }));
  };

  const handleSubmit = (e) => {
    e.preventDefault();
    onSubmit({
      ...formData,
      appointmentDate: new Date(formData.appointmentDate).toISOString(),
    });
  };

  const selectedServiceObj = services.find(
    (s) => s._id === formData.service || s._id === formData.service?._id
  );

  return (
    <Modal
      isOpen={isOpen}
      onClose={onClose}
      title={initialData ? 'Edit Appointment' : 'Book New Appointment'}
      maxWidth="max-w-xl"
    >
      <form onSubmit={handleSubmit} className="space-y-4">
        {/* Conflict Error Banner */}
        {conflictError && (
          <div className="p-3.5 bg-rose-50 border border-rose-200 rounded-xl text-rose-700 text-xs sm:text-sm flex items-start gap-2.5">
            <AlertCircle className="w-5 h-5 shrink-0 text-rose-500 mt-0.5" />
            <div>
              <p className="font-semibold text-rose-800">Booking Conflict Detected</p>
              <p className="mt-0.5 leading-relaxed">{conflictError}</p>
            </div>
          </div>
        )}

        {/* Client Selection */}
        <div>
          <div className="flex items-center justify-between mb-1.5">
            <label className="text-xs font-semibold text-slate-700 uppercase tracking-wider flex items-center gap-1.5">
              <User className="w-3.5 h-3.5 text-teal-600" />
              Client <span className="text-rose-500">*</span>
            </label>
            {onOpenCreateClient && (
              <button
                type="button"
                onClick={onOpenCreateClient}
                className="text-xs text-teal-600 hover:text-teal-700 font-medium hover:underline"
              >
                + New Client
              </button>
            )}
          </div>
          <select
            name="client"
            value={formData.client}
            onChange={handleChange}
            required
            className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:border-transparent transition-all"
          >
            <option value="" disabled>
              Select a client...
            </option>
            {clients.map((c) => (
              <option key={c._id} value={c._id}>
                {c.fullName} ({c.phone || c.email})
              </option>
            ))}
          </select>
        </div>

        {/* Service Selection */}
        <div>
          <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5 flex items-center gap-1.5">
            <Sparkles className="w-3.5 h-3.5 text-teal-600" />
            Service <span className="text-rose-500">*</span>
          </label>
          <select
            name="service"
            value={formData.service}
            onChange={handleChange}
            required
            className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:border-transparent transition-all"
          >
            <option value="" disabled>
              Select a service...
            </option>
            {services.map((s) => (
              <option key={s._id} value={s._id}>
                {s.name} ({s.durationMinutes} mins) - ${s.price} [{s.category}]
              </option>
            ))}
          </select>
        </div>

        {/* Staff Assignment */}
        <div>
          <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5 flex items-center gap-1.5">
            <UserCheck className="w-3.5 h-3.5 text-teal-600" />
            Staff Member <span className="text-rose-500">*</span>
          </label>
          <input
            type="text"
            name="staffName"
            value={formData.staffName}
            onChange={handleChange}
            placeholder="e.g. Dr. Sarah Reed or Elena Rostova"
            required
            className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:border-transparent transition-all"
          />
        </div>

        {/* Start Date & Time + Auto-Calculated End Time */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5 flex items-center gap-1.5">
              <Calendar className="w-3.5 h-3.5 text-teal-600" />
              Start Date & Time <span className="text-rose-500">*</span>
            </label>
            <input
              type="datetime-local"
              name="appointmentDate"
              value={formData.appointmentDate}
              onChange={handleChange}
              required
              className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:border-transparent transition-all"
            />
          </div>

          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5 flex items-center gap-1.5">
              <Clock className="w-3.5 h-3.5 text-teal-600" />
              Calculated End Time
            </label>
            <div className="px-3 py-2 bg-slate-50 border border-slate-200 rounded-lg text-sm text-slate-600 flex items-center justify-between">
              <span>
                {computedEndTime
                  ? computedEndTime.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })
                  : 'Select service & time'}
              </span>
              {selectedServiceObj && (
                <span className="text-xs font-medium text-teal-700 bg-teal-100/70 px-2 py-0.5 rounded">
                  +{selectedServiceObj.durationMinutes}m
                </span>
              )}
            </div>
          </div>
        </div>

        {/* Status (if editing) */}
        {initialData && (
          <div>
            <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
              Status
            </label>
            <select
              name="status"
              value={formData.status}
              onChange={handleChange}
              className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:border-transparent transition-all"
            >
              <option value="Scheduled">Scheduled</option>
              <option value="Completed">Completed</option>
              <option value="Cancelled">Cancelled</option>
              <option value="No-Show">No-Show</option>
            </select>
          </div>
        )}

        {/* Notes */}
        <div>
          <label className="block text-xs font-semibold text-slate-700 uppercase tracking-wider mb-1.5">
            Internal Notes / Instructions
          </label>
          <textarea
            name="notes"
            rows="3"
            value={formData.notes}
            onChange={handleChange}
            placeholder="Special requests, allergies, preparation details..."
            className="w-full px-3 py-2 bg-white border border-slate-200 rounded-lg text-sm text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:border-transparent transition-all"
          />
        </div>

        {/* Modal Actions */}
        <div className="flex justify-end gap-3 pt-4 border-t border-slate-100">
          <button
            type="button"
            onClick={onClose}
            disabled={isLoading}
            className="px-4 py-2 text-sm font-medium text-slate-700 bg-slate-100 hover:bg-slate-200 rounded-lg transition-colors"
          >
            Cancel
          </button>
          <button
            type="submit"
            disabled={isLoading}
            className="px-5 py-2 text-sm font-medium text-white bg-teal-600 hover:bg-teal-700 rounded-lg shadow-sm shadow-teal-600/30 transition-colors flex items-center gap-2 disabled:opacity-50"
          >
            {isLoading && (
              <span className="w-4 h-4 border-2 border-white/30 border-t-white rounded-full animate-spin" />
            )}
            {initialData ? 'Save Changes' : 'Confirm Booking'}
          </button>
        </div>
      </form>
    </Modal>
  );
};
