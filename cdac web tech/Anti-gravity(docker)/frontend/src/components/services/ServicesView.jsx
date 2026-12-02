import React, { useState } from 'react';
import { Badge } from '../common/Badge';
import { Spinner } from '../common/Spinner';
import {
  Scissors,
  Plus,
  Clock,
  DollarSign,
  Tag,
  Edit2,
  Trash2,
  Check,
  X
} from 'lucide-react';

export const ServicesView = ({
  services = [],
  isLoading = false,
  onOpenCreateModal,
  onOpenEditModal,
  onDeleteService,
  onToggleActive,
}) => {
  const [selectedCategory, setSelectedCategory] = useState('All');

  // Extract categories
  const categories = ['All', ...Array.from(new Set(services.map((s) => s.category).filter(Boolean)))];

  const filteredServices = services.filter((s) => {
    if (selectedCategory !== 'All' && s.category !== selectedCategory) return false;
    return true;
  });

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div>
          <h2 className="text-2xl font-bold text-slate-800">Services Catalog</h2>
          <p className="text-sm text-slate-500 mt-1">
            Manage offerings, configure service durations, pricing, and active status.
          </p>
        </div>
        <button
          onClick={onOpenCreateModal}
          className="flex items-center gap-2 px-4 py-2.5 bg-teal-600 hover:bg-teal-700 text-white text-sm font-semibold rounded-xl shadow-sm shadow-teal-600/30 transition-all self-start sm:self-auto"
        >
          <Plus className="w-4 h-4" />
          <span>New Service</span>
        </button>
      </div>

      {/* Category Filter Pills */}
      <div className="flex flex-wrap items-center gap-2">
        {categories.map((cat) => (
          <button
            key={cat}
            onClick={() => setSelectedCategory(cat)}
            className={`px-3 py-1.5 rounded-full text-xs font-semibold transition-all ${
              selectedCategory === cat
                ? 'bg-teal-600 text-white shadow-xs'
                : 'bg-white text-slate-600 hover:bg-slate-100 border border-slate-200'
            }`}
          >
            {cat}
          </button>
        ))}
      </div>

      {/* Services Grid */}
      {isLoading ? (
        <Spinner text="Loading services catalog..." />
      ) : filteredServices.length === 0 ? (
        <div className="text-center py-12 bg-white rounded-2xl border border-slate-200 p-8">
          <Scissors className="w-12 h-12 text-slate-300 mx-auto mb-3" />
          <h3 className="text-base font-semibold text-slate-700">No services found</h3>
          <p className="text-sm text-slate-500 mt-1">
            Create your first service offering to start scheduling appointments.
          </p>
          <button
            onClick={onOpenCreateModal}
            className="mt-4 px-4 py-2 bg-teal-600 hover:bg-teal-700 text-white text-sm font-medium rounded-lg shadow-sm"
          >
            Create Service
          </button>
        </div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-5">
          {filteredServices.map((service) => (
            <div
              key={service._id}
              className={`bg-white rounded-2xl border p-5 shadow-xs transition-all flex flex-col justify-between ${
                service.isActive
                  ? 'border-slate-200/80 hover:shadow-md'
                  : 'border-slate-200 opacity-60 bg-slate-50/50'
              }`}
            >
              <div>
                {/* Category & Status */}
                <div className="flex items-center justify-between gap-2 mb-2">
                  <span className="text-[11px] font-semibold text-teal-700 bg-teal-50 px-2 py-0.5 rounded-md border border-teal-100 uppercase tracking-wider">
                    {service.category}
                  </span>
                  <Badge status={service.isActive ? 'Active' : 'Inactive'} size="xs" />
                </div>

                {/* Name */}
                <h3 className="text-base font-bold text-slate-900 mt-1">{service.name}</h3>

                {/* Duration & Price pills */}
                <div className="flex items-center gap-3 mt-4">
                  <div className="flex items-center gap-1.5 text-xs text-slate-600 bg-slate-100 px-2.5 py-1 rounded-lg">
                    <Clock className="w-3.5 h-3.5 text-slate-400" />
                    <span className="font-medium">{service.durationMinutes} mins</span>
                  </div>
                  <div className="flex items-center gap-1.5 text-xs text-emerald-700 bg-emerald-50 px-2.5 py-1 rounded-lg border border-emerald-100">
                    <DollarSign className="w-3.5 h-3.5 text-emerald-600" />
                    <span className="font-bold">${service.price}</span>
                  </div>
                </div>
              </div>

              {/* Actions Footer */}
              <div className="mt-5 pt-3 border-t border-slate-100 flex items-center justify-between">
                <button
                  onClick={() => onToggleActive(service)}
                  className={`text-xs font-semibold px-2.5 py-1 rounded-md transition-colors ${
                    service.isActive
                      ? 'text-amber-700 hover:bg-amber-50'
                      : 'text-teal-700 hover:bg-teal-50'
                  }`}
                >
                  {service.isActive ? 'Deactivate' : 'Activate'}
                </button>

                <div className="flex items-center gap-1">
                  <button
                    onClick={() => onOpenEditModal(service)}
                    title="Edit Service"
                    className="p-1.5 text-slate-500 hover:text-slate-700 hover:bg-slate-100 rounded-lg transition-colors"
                  >
                    <Edit2 className="w-4 h-4" />
                  </button>
                  <button
                    onClick={() => onDeleteService(service)}
                    title="Delete Service"
                    className="p-1.5 text-rose-500 hover:text-rose-700 hover:bg-rose-50 rounded-lg transition-colors"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};
