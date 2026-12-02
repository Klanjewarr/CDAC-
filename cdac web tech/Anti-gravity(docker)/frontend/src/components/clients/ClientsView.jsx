import React, { useState } from 'react';
import { Spinner } from '../common/Spinner';
import {
  Users,
  Search,
  Plus,
  Mail,
  Phone,
  Calendar,
  History,
  Edit2,
  Trash2,
  FileText
} from 'lucide-react';

export const ClientsView = ({
  clients = [],
  isLoading = false,
  onOpenCreateModal,
  onOpenEditModal,
  onOpenHistoryModal,
  onDeleteClient,
  searchQuery,
  setSearchQuery,
}) => {
  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-800">Clients Directory</h2>
          <p className="text-sm text-slate-500 mt-1">
            Maintain customer records, appointment preferences, and historical bookings.
          </p>
        </div>
        <button
          onClick={onOpenCreateModal}
          className="flex items-center gap-2 px-4 py-2.5 bg-teal-600 hover:bg-teal-700 text-white text-sm font-semibold rounded-xl shadow-sm shadow-teal-600/30 transition-all self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>New Client</span>
        </button>
      </div>

      {/* Search Input */}
      <div className="p-4 bg-white rounded-2xl border border-slate-200/80 shadow-xs">
        <div className="relative max-w-md">
          <Search className="w-4 h-4 absolute left-3 top-3 text-slate-400" />
          <input
            type="text"
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            placeholder="Search by client name, email, or phone number..."
            className="w-full pl-9 pr-3 py-2 text-sm bg-slate-50 border border-slate-200 rounded-lg text-slate-800 placeholder-slate-400 focus:outline-none focus:ring-2 focus:ring-teal-500 focus:bg-white"
          />
        </div>
      </div>

      {/* Client List / Cards Grid */}
      {isLoading ? (
        <Spinner text="Loading client records..." />
      ) : clients.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-2xl border border-slate-200 p-8">
          <Users className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <h3 className="text-base font-semibold text-slate-700">No clients found</h3>
          <p className="text-sm text-slate-500 mt-1">
            {searchQuery
              ? 'No matching clients found for your search query.'
              : 'Add your first client to get started booking appointments.'}
          </p>
          <button
            onClick={onOpenCreateModal}
            className="mt-4 px-4 py-2 bg-teal-600 hover:bg-teal-700 text-white text-sm font-medium rounded-lg shadow-sm"
          >
            Register Client
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {clients.map((client) => (
            <div
              key={client._id}
              className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs hover:shadow-md transition-all flex flex-col justify-between"
            >
              <div>
                {/* Name & Quick Actions */}
                <div className="flex items-start justify-between gap-2 mb-3">
                  <div>
                    <h3 className="font-bold text-slate-900 text-base">{client.fullName}</h3>
                    <span className="text-xs text-teal-700 bg-teal-50 font-medium px-2 py-0.5 rounded-full inline-block mt-0.5">
                      Client ID: {client._id.substring(client._id.length - 6)}
                    </span>
                  </div>
                  <div className="flex items-center gap-1">
                    <button
                      onClick={() => onOpenEditModal(client)}
                      title="Edit Client"
                      className="p-1.5 text-slate-500 hover:text-slate-700 hover:bg-slate-100 rounded-lg transition-colors"
                    >
                      <Edit2 className="w-4 h-4" />
                    </button>
                    <button
                      onClick={() => onDeleteClient(client)}
                      title="Delete Client"
                      className="p-1.5 text-rose-500 hover:text-rose-700 hover:bg-rose-50 rounded-lg transition-colors"
                    >
                      <Trash2 className="w-4 h-4" />
                    </button>
                  </div>
                </div>

                {/* Contact details */}
                <div className="space-y-1.5 text-xs text-slate-600">
                  <div className="flex items-center gap-2">
                    <Mail className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                    <span className="truncate">{client.email}</span>
                  </div>
                  <div className="flex items-center gap-2">
                    <Phone className="w-3.5 h-3.5 text-slate-400 shrink-0" />
                    <span>{client.phone}</span>
                  </div>
                  {client.notes && (
                    <div className="flex items-start gap-2 pt-1 text-slate-500">
                      <FileText className="w-3.5 h-3.5 text-slate-400 shrink-0 mt-0.5" />
                      <span className="line-clamp-2 italic">{client.notes}</span>
                    </div>
                  )}
                </div>
              </div>

              {/* View History Button */}
              <div className="mt-4 pt-3 border-t border-slate-100 flex justify-end">
                <button
                  onClick={() => onOpenHistoryModal(client)}
                  className="flex items-center gap-1.5 text-xs font-semibold text-teal-700 hover:text-teal-800 py-1 px-2.5 rounded-lg hover:bg-teal-50 transition-colors"
                >
                  <History className="w-3.5 h-3.5" />
                  <span>Booking History</span>
                </button>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
