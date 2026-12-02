import React, { useState } from 'react';
import { Badge } from '../common/Badge';
import { Spinner } from '../common/Spinner';
import {
  Calendar,
  Clock,
  User,
  Sparkles,
  Search,
  Filter,
  Plus,
  Trash2,
  Edit2,
  CheckCircle,
  XCircle,
  AlertCircle
} from 'lucide-react';

export const AppointmentsView = ({
  appointments = [],
  isLoading = false,
  onOpenCreateModal,
  onOpenEditModal,
  onDeleteAppointment,
  onStatusChange,
}) => {
  const [filterDate, setFilterDate] = useState('All');
  const [filterStatus, setFilterStatus] = useState('All');
  const [filterStaff, setFilterStaff] = useState('All');
  const [searchQuery, setSearchQuery] = useState('');

  // Extract unique staff names for filter dropdown
  const staffList = Array.from(
    new Set(appointments.map((a) => a.staffName).filter(Boolean))
  );

  // Filter appointments
  const filteredAppointments = appointments.filter((app) => {
    // Staff filter
    if (filterStaff !== 'All' && app.staffName !== filterStaff) return false;

    // Status filter
    if (filterStatus !== 'All' && app.status !== filterStatus) return false;

    // Date filter
    if (filterDate !== 'All') {
      const appDate = new Date(app.appointmentDate);
      const today = new Date();
      today.setHours(0, 0, 0, 0);

      const tomorrow = new Date(today);
      tomorrow.setDate(tomorrow.getDate() + 1);

      const dayAfterTomorrow = new Date(tomorrow);
      dayAfterTomorrow.setDate(dayAfterTomorrow.getDate() + 1);

      if (filterDate === 'Today') {
        const endToday = new Date(today);
        endToday.setHours(23, 59, 59, 999);
        if (appDate < today || appDate > endToday) return false;
      } else if (filterDate === 'Tomorrow') {
        const endTomorrow = new Date(tomorrow);
        endTomorrow.setHours(23, 59, 59, 999);
        if (appDate < tomorrow || appDate > endTomorrow) return false;
      } else if (filterDate === 'Upcoming') {
        if (appDate < today) return false;
      }
    }

    // Search query (matches client name, email, service name, or staff)
    if (searchQuery.trim() !== '') {
      const q = searchQuery.toLowerCase();
      const clientName = app.client?.fullName?.toLowerCase() || '';
      const clientEmail = app.client?.email?.toLowerCase() || '';
      const serviceName = app.service?.name?.toLowerCase() || '';
      const staff = app.staffName?.toLowerCase() || '';
      return (
        clientName.includes(q) ||
        clientEmail.includes(q) ||
        serviceName.includes(q) ||
        staff.includes(q)
      );
    }

    return true;
  });

  const formatTime = (dateStr) => {
    const d = new Date(dateStr);
    return isNaN(d.getTime())
      ? ''
      : d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  };

  const formatDate = (dateStr) => {
    const d = new Date(dateStr);
    return isNaN(d.getTime())
      ? ''
      : d.toLocaleDateString([], {
          weekday: 'short',
          month: 'short',
          day: 'numeric',
          year: 'numeric',
        });
  };

  return (
    <div className="space-y-6">
      {/* Header with Title and Create Button */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-800">Appointments Manager</h2>
          <p className="text-sm text-slate-500 mt-1">
            Track, filter, and schedule client sessions with automatic overlap prevention.
          </p>
        </div>
        <button
          onClick={onOpenCreateModal}
          className="flex items-center gap-2 px-4 py-2.5 bg-teal-600 hover:bg-teal-700 text-white text-sm font-semibold rounded-xl shadow-sm shadow-teal-600/30 transition-all self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>New Appointment</span>
        </button>
      </div>

      {/* Filter and Search Bar */}
      <div className="p-4 bg-white rounded-2xl border border-slate-200/80 shadow-xs space-y-3">
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
          {/* Search */}
          <div className="relative">
            <Search className="w-4 h-4 absolute left-3 top-3 text-slate-400" />
            <input
              type="text"
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              placeholder="Search client, service, staff..."
              className="w-full pl-9 pr-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg text-slate-800 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:bg-white"
            />
          </div>

          {/* Date Filter */}
          <div>
            <select
              value={filterDate}
              onChange={(e) => setFilterDate(e.target.value)}
              className="w-full px-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:bg-white"
            >
              <option value="All">All Dates</option>
              <option value="Today">Today Only</option>
              <option value="Tomorrow">Tomorrow</option>
              <option value="Upcoming">Upcoming (Today & Future)</option>
            </select>
          </div>

          {/* Status Filter */}
          <div>
            <select
              value={filterStatus}
              onChange={(e) => setFilterStatus(e.target.value)}
              className="w-full px-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:bg-white"
            >
              <option value="All">All Statuses</option>
              <option value="Scheduled">Scheduled</option>
              <option value="Completed">Completed</option>
              <option value="Cancelled">Cancelled</option>
              <option value="No-Show">No-Show</option>
            </select>
          </div>

          {/* Staff Filter */}
          <div>
            <select
              value={filterStaff}
              onChange={(e) => setFilterStaff(e.target.value)}
              className="w-full px-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg text-slate-800 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:bg-white"
            >
              <option value="All">All Staff Members</option>
              {staffList.map((st) => (
                <option key={st} value={st}>
                  {st}
                </option>
              ))}
            </select>
          </div>
        </div>
      </div>

      {/* Appointments List / Table */}
      {isLoading ? (
        <Spinner text="Loading appointments..." />
      ) : filteredAppointments.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-2xl border border-slate-200 p-8">
          <Calendar className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <h3 className="text-base font-semibold text-slate-700">No appointments found</h3>
          <p className="text-sm text-slate-500 mt-1">
            Try adjusting your search criteria or book a new appointment.
          </p>
          <button
            onClick={onOpenCreateModal}
            className="mt-4 px-4 py-2 bg-teal-600 hover:bg-teal-700 text-white text-sm font-medium rounded-lg shadow-sm"
          >
            Create Appointment
          </button>
        </div>
      ) : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-xs overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left border-collapse">
              <thead>
                <tr className="bg-slate-50/75 border-b border-slate-200 text-xs font-semibold uppercase tracking-wider text-slate-500">
                  <th className="px-6 py-3.5">Client</th>
                  <th className="px-6 py-3.5">Service</th>
                  <th className="px-6 py-3.5">Date & Time</th>
                  <th className="px-6 py-3.5">Staff</th>
                  <th className="px-6 py-3.5">Status</th>
                  <th className="px-6 py-3.5 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100 text-sm">
                {filteredAppointments.map((app) => (
                  <tr key={app._id} className="hover:bg-slate-50/50 transition-colors">
                    {/* Client */}
                    <td className="px-6 py-4">
                      <div className="font-semibold text-slate-900">
                        {app.client?.fullName || 'Unknown Client'}
                      </div>
                      <div className="text-xs text-slate-500 mt-0.5">
                        {app.client?.phone || app.client?.email || 'No contact'}
                      </div>
                    </td>

                    {/* Service */}
                    <td className="px-6 py-4">
                      <div className="font-medium text-slate-800">
                        {app.service?.name || 'Unspecified Service'}
                      </div>
                      <div className="text-xs text-slate-500 flex items-center gap-2 mt-0.5">
                        <span>{app.service?.durationMinutes || 0} mins</span>
                        <span>•</span>
                        <span className="font-medium text-teal-700">
                          ${app.service?.price || 0}
                        </span>
                      </div>
                    </td>

                    {/* Date & Time */}
                    <td className="px-6 py-4">
                      <div className="text-slate-800 font-medium">
                        {formatDate(app.appointmentDate)}
                      </div>
                      <div className="text-xs text-slate-500 flex items-center gap-1 mt-0.5">
                        <Clock className="w-3.5 h-3.5 text-slate-400" />
                        <span>
                          {formatTime(app.appointmentDate)} - {formatTime(app.endTime)}
                        </span>
                      </div>
                    </td>

                    {/* Staff */}
                    <td className="px-6 py-4">
                      <span className="inline-flex items-center gap-1.5 text-slate-700 font-medium text-xs bg-slate-100 px-2.5 py-1 rounded-md">
                        <User className="w-3 h-3 text-slate-400" />
                        {app.staffName}
                      </span>
                    </td>

                    {/* Status */}
                    <td className="px-6 py-4">
                      <Badge status={app.status} />
                    </td>

                    {/* Actions */}
                    <td className="px-6 py-4 text-right">
                      <div className="flex items-center justify-end gap-1.5">
                        {/* Quick complete */}
                        {app.status === 'Scheduled' && (
                          <button
                            onClick={() => onStatusChange(app._id, 'Completed')}
                            title="Mark as Completed"
                            className="p-1.5 text-emerald-600 hover:bg-emerald-50 rounded-lg transition-colors"
                          >
                            <CheckCircle className="w-4 h-4" />
                          </button>
                        )}

                        {/* Quick cancel */}
                        {app.status === 'Scheduled' && (
                          <button
                            onClick={() => onStatusChange(app._id, 'Cancelled')}
                            title="Cancel Appointment"
                            className="p-1.5 text-amber-600 hover:bg-amber-50 rounded-lg transition-colors"
                          >
                            <XCircle className="w-4 h-4" />
                          </button>
                        )}

                        {/* Edit */}
                        <button
                          onClick={() => onOpenEditModal(app)}
                          title="Edit"
                          className="p-1.5 text-slate-600 hover:bg-slate-100 rounded-lg transition-colors"
                        >
                          <Edit2 className="w-4 h-4" />
                        </button>

                        {/* Delete */}
                        <button
                          onClick={() => onDeleteAppointment(app)}
                          title="Delete"
                          className="p-1.5 text-rose-600 hover:bg-rose-50 rounded-lg transition-colors"
                        >
                          <Trash2 className="w-4 h-4" />
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
};
