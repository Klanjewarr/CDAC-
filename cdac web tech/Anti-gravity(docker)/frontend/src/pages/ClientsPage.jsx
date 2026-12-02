import React, { useState, useEffect } from 'react';
import { 
  Users, 
  Plus, 
  Search, 
  Mail, 
  Phone, 
  Calendar, 
  Edit, 
  Trash2, 
  History, 
  FileText,
  Clock,
  DollarSign
} from 'lucide-react';
import { Modal } from '../components/Modal';
import { ConfirmDialog } from '../components/ConfirmDialog';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { EmptyState } from '../components/EmptyState';
import { api } from '../api/client';

export const ClientsPage = ({
  clients,
  loading,
  searchTerm,
  setSearchTerm,
  onSaveClient,
  onDeleteClient,
}) => {
  // Modal states
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [editingClient, setEditingClient] = useState(null);
  const [deleteCandidate, setDeleteCandidate] = useState(null);
  const [isDeleting, setIsDeleting] = useState(false);
  const [formError, setFormError] = useState(null);

  // Booking History Modal state
  const [historyClient, setHistoryClient] = useState(null);
  const [clientHistory, setClientHistory] = useState([]);
  const [loadingHistory, setLoadingHistory] = useState(false);

  // Form fields
  const [formData, setFormData] = useState({
    fullName: '',
    email: '',
    phone: '',
    notes: '',
  });

  const openCreateModal = () => {
    setEditingClient(null);
    setFormError(null);
    setFormData({
      fullName: '',
      email: '',
      phone: '',
      notes: '',
    });
    setIsModalOpen(true);
  };

  const openEditModal = (client) => {
    setEditingClient(client);
    setFormError(null);
    setFormData({
      fullName: client.fullName || '',
      email: client.email || '',
      phone: client.phone || '',
      notes: client.notes || '',
    });
    setIsModalOpen(true);
  };

  const viewHistory = async (client) => {
    setHistoryClient(client);
    setLoadingHistory(true);
    setClientHistory([]);
    try {
      const res = await api.getClientAppointments(client._id);
      setClientHistory(res.data || []);
    } catch (err) {
      console.error('Failed to load client history:', err);
    } finally {
      setLoadingHistory(false);
    }
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setFormError(null);

    if (!formData.fullName || !formData.email || !formData.phone) {
      setFormError('Please fill out all required fields (Name, Email, Phone).');
      return;
    }

    try {
      await onSaveClient(formData, editingClient?._id);
      setIsModalOpen(false);
    } catch (err) {
      setFormError(err.message || 'Failed to save client profile');
    }
  };

  const confirmDelete = async () => {
    if (!deleteCandidate) return;
    setIsDeleting(true);
    try {
      await onDeleteClient(deleteCandidate._id);
      setDeleteCandidate(null);
    } finally {
      setIsDeleting(false);
    }
  };

  return (
    <div className="space-y-6">
      {/* Top Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h1 className="text-2xl font-bold text-slate-900">Clients Directory</h1>
          <p className="text-xs text-slate-500 mt-0.5">
            Maintain client records, communication notes, and comprehensive appointment histories.
          </p>
        </div>
        <button
          onClick={openCreateModal}
          className="inline-flex items-center gap-2 px-4 py-2.5 bg-blue-600 hover:bg-blue-700 text-white font-bold text-sm rounded-xl shadow-md shadow-blue-500/20 transition-all self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          Add Client
        </button>
      </div>

      {/* Search Bar */}
      <div className="bg-white p-4 rounded-2xl border border-slate-200 shadow-sm flex items-center gap-3">
        <Search className="w-4 h-4 text-slate-400 shrink-0" />
        <input
          type="text"
          value={searchTerm}
          onChange={(e) => setSearchTerm(e.target.value)}
          placeholder="Search clients by name, email, or telephone number..."
          className="w-full text-sm text-slate-700 placeholder-slate-400 focus:outline-none"
        />
        {searchTerm && (
          <button
            onClick={() => setSearchTerm('')}
            className="text-xs text-slate-400 hover:text-slate-600 font-semibold px-2 py-1"
          >
            Clear
          </button>
        )}
      </div>

      {/* Clients Table / Cards */}
      {loading ? (
        <LoadingSpinner text="Loading clients directory..." />
      ) : clients.length === 0 ? (
        <EmptyState
          title={searchTerm ? 'No matching clients found' : 'No clients registered yet'}
          description={
            searchTerm
              ? `No client profiles match "${searchTerm}". Check the spelling or add a new record.`
              : 'Start by registering your first client to schedule appointments.'
          }
          actionLabel="Add New Client"
          onAction={openCreateModal}
        />
      ) : (
        <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
          <div className="overflow-x-auto">
            <table className="w-full text-left text-sm">
              <thead className="bg-slate-50/80 border-b border-slate-200 text-xs font-bold uppercase tracking-wider text-slate-500">
                <tr>
                  <th className="py-3.5 px-4 sm:px-6">Full Name</th>
                  <th className="py-3.5 px-4">Contact Details</th>
                  <th className="py-3.5 px-4">Internal Notes</th>
                  <th className="py-3.5 px-4">Since</th>
                  <th className="py-3.5 px-4 text-right">Actions</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-slate-100">
                {clients.map((c) => (
                  <tr key={c._id} className="hover:bg-slate-50/80 transition-colors">
                    {/* Name */}
                    <td className="py-4 px-4 sm:px-6">
                      <div className="flex items-center gap-3">
                        <div className="w-9 h-9 rounded-xl bg-blue-100 text-blue-700 font-bold flex items-center justify-center text-xs shrink-0">
                          {c.fullName
                            .split(' ')
                            .map((n) => n[0])
                            .slice(0, 2)
                            .join('')
                            .toUpperCase()}
                        </div>
                        <div>
                          <div className="font-bold text-slate-900">{c.fullName}</div>
                          <span className="text-[11px] text-slate-400">ID: {c._id.slice(-6)}</span>
                        </div>
                      </div>
                    </td>

                    {/* Contacts */}
                    <td className="py-4 px-4">
                      <div className="flex items-center gap-1.5 text-xs text-slate-700">
                        <Mail className="w-3.5 h-3.5 text-slate-400" />
                        <a href={`mailto:${c.email}`} className="hover:underline">
                          {c.email}
                        </a>
                      </div>
                      <div className="flex items-center gap-1.5 text-xs text-slate-500 mt-1">
                        <Phone className="w-3.5 h-3.5 text-slate-400" />
                        <span>{c.phone}</span>
                      </div>
                    </td>

                    {/* Notes */}
                    <td className="py-4 px-4 max-w-xs">
                      {c.notes ? (
                        <p className="text-xs text-slate-600 truncate" title={c.notes}>
                          {c.notes}
                        </p>
                      ) : (
                        <span className="text-xs text-slate-400 italic">No notes</span>
                      )}
                    </td>

                    {/* Member Since */}
                    <td className="py-4 px-4 text-xs text-slate-500">
                      {new Date(c.createdAt || Date.now()).toLocaleDateString([], {
                        month: 'short',
                        year: 'numeric',
                      })}
                    </td>

                    {/* Actions */}
                    <td className="py-4 px-4 text-right space-x-1">
                      <button
                        onClick={() => viewHistory(c)}
                        className="p-1.5 text-slate-400 hover:text-indigo-600 hover:bg-indigo-50 rounded-lg transition-colors"
                        title="View Booking History"
                      >
                        <History className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => openEditModal(c)}
                        className="p-1.5 text-slate-400 hover:text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                        title="Edit Client"
                      >
                        <Edit className="w-4 h-4" />
                      </button>
                      <button
                        onClick={() => setDeleteCandidate(c)}
                        className="p-1.5 text-slate-400 hover:text-rose-600 hover:bg-rose-50 rounded-lg transition-colors"
                        title="Delete Client"
                      >
                        <Trash2 className="w-4 h-4" />
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Create / Edit Modal */}
      <Modal
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        title={editingClient ? 'Edit Client Profile' : 'Add New Client'}
        subtitle="Customer contact and clinical record information"
      >
        <form onSubmit={handleSubmit} className="space-y-4">
          {formError && (
            <div className="p-3 rounded-xl bg-amber-50 border border-amber-200 text-amber-800 text-xs">
              {formError}
            </div>
          )}

          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
              Full Name <span className="text-rose-500">*</span>
            </label>
            <input
              type="text"
              value={formData.fullName}
              onChange={(e) => setFormData({ ...formData, fullName: e.target.value })}
              placeholder="e.g. John Doe"
              className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2.5 focus:outline-none focus:ring-2 focus:ring-blue-500"
              required
            />
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                Email Address <span className="text-rose-500">*</span>
              </label>
              <input
                type="email"
                value={formData.email}
                onChange={(e) => setFormData({ ...formData, email: e.target.value })}
                placeholder="client@example.com"
                className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>

            <div>
              <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
                Phone Number <span className="text-rose-500">*</span>
              </label>
              <input
                type="tel"
                value={formData.phone}
                onChange={(e) => setFormData({ ...formData, phone: e.target.value })}
                placeholder="+1 (555) 123-4567"
                className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
                required
              />
            </div>
          </div>

          <div>
            <label className="block text-xs font-bold uppercase tracking-wider text-slate-600 mb-1">
              Client Notes & Preferences
            </label>
            <textarea
              rows={3}
              value={formData.notes}
              onChange={(e) => setFormData({ ...formData, notes: e.target.value })}
              placeholder="e.g. Preferred treatments, allergies, or past medical/styling notes"
              className="w-full text-sm border border-slate-200 rounded-xl px-3 py-2 focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>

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
              {editingClient ? 'Save Profile' : 'Register Client'}
            </button>
          </div>
        </form>
      </Modal>

      {/* Booking History Modal */}
      <Modal
        isOpen={Boolean(historyClient)}
        onClose={() => setHistoryClient(null)}
        title={`Booking History: ${historyClient?.fullName || ''}`}
        subtitle="Chronological record of past and upcoming appointments"
      >
        {loadingHistory ? (
          <LoadingSpinner text="Retrieving appointment history..." />
        ) : clientHistory.length === 0 ? (
          <div className="py-8 text-center text-slate-500 text-sm">
            <Calendar className="w-8 h-8 text-slate-300 mx-auto mb-2" />
            No bookings recorded for this client yet.
          </div>
        ) : (
          <div className="space-y-3 max-h-96 overflow-y-auto pr-1">
            {clientHistory.map((h) => {
              const start = new Date(h.appointmentDate);
              const end = new Date(h.endTime);

              let badge = 'bg-blue-50 text-blue-700 border-blue-200';
              if (h.status === 'Completed') badge = 'bg-emerald-50 text-emerald-700 border-emerald-200';
              if (h.status === 'Cancelled') badge = 'bg-rose-50 text-rose-700 border-rose-200';

              return (
                <div
                  key={h._id}
                  className="p-3.5 rounded-xl border border-slate-200 bg-slate-50 flex items-center justify-between gap-4"
                >
                  <div>
                    <div className="flex items-center gap-2">
                      <span className="font-bold text-slate-900 text-sm">
                        {h.service?.name || 'Service'}
                      </span>
                      <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full border ${badge}`}>
                        {h.status}
                      </span>
                    </div>
                    <div className="text-xs text-slate-500 flex items-center gap-2 mt-1">
                      <span>{start.toLocaleDateString()}</span>
                      <span>•</span>
                      <span>
                        {start.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })} -{' '}
                        {end.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}
                      </span>
                      <span>•</span>
                      <span>Staff: {h.staffName}</span>
                    </div>
                  </div>

                  <div className="text-right shrink-0">
                    <span className="text-sm font-bold text-emerald-600">
                      ${h.service?.price || 0}
                    </span>
                    <p className="text-[10px] text-slate-400">{h.service?.durationMinutes} mins</p>
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </Modal>

      {/* Delete Confirmation */}
      <ConfirmDialog
        isOpen={Boolean(deleteCandidate)}
        onClose={() => setDeleteCandidate(null)}
        onConfirm={confirmDelete}
        title="Delete Client Profile"
        message={`Are you sure you want to delete "${deleteCandidate?.fullName}" and all associated appointment records? This action cannot be reverted.`}
        isDeleting={isDeleting}
      />
    </div>
  );
};
