import React from 'react';
import { Badge } from '../common/Badge';
import { Spinner } from '../common/Spinner';
import {
  Calendar,
  Clock,
  Users,
  CheckCircle2,
  XCircle,
  DollarSign,
  TrendingUp,
  UserCheck,
  ChevronRight,
  Plus,
  AlertCircle
} from 'lucide-react';

export const DashboardView = ({
  stats,
  isLoading = false,
  onOpenBookModal,
  onOpenCreateClient,
  onOpenCreateService,
  onStatusChange,
  onViewAllAppointments,
}) => {
  if (isLoading || !stats) {
    return <Spinner text="Loading dashboard metrics..." />;
  }

  const kpis = [
    {
      label: "Today's Appointments",
      value: stats.todayAppointmentsCount || 0,
      icon: Calendar,
      color: 'teal',
      bg: 'bg-teal-50 text-teal-600',
    },
    {
      label: 'Scheduled (Upcoming)',
      value: stats.scheduledCount || 0,
      icon: Clock,
      color: 'blue',
      bg: 'bg-blue-50 text-blue-600',
    },
    {
      label: 'Completed Sessions',
      value: stats.completedCount || 0,
      icon: CheckCircle2,
      color: 'emerald',
      bg: 'bg-emerald-50 text-emerald-600',
    },
    {
      label: 'Cancelled / No-Show',
      value: stats.cancelledCount || 0,
      icon: XCircle,
      color: 'rose',
      bg: 'bg-rose-50 text-rose-600',
    },
    {
      label: 'Registered Clients',
      value: stats.totalClients || 0,
      icon: Users,
      color: 'purple',
      bg: 'bg-purple-50 text-purple-600',
    },
    {
      label: 'Total Revenue',
      value: `$${(stats.estimatedRevenue || 0).toLocaleString()}`,
      subtext: `+$${(stats.projectedRevenue || 0).toLocaleString()} projected`,
      icon: DollarSign,
      color: 'amber',
      bg: 'bg-amber-50 text-amber-600',
    },
  ];

  const todaySchedule = stats.todaySchedule || [];

  const formatTime = (dateStr) => {
    const d = new Date(dateStr);
    return isNaN(d.getTime())
      ? ''
      : d.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  };

  return (
    <div className="space-y-8">
      {/* Top Banner with Quick Actions */}
      <div className="bg-gradient-to-r from-teal-800 via-teal-700 to-slate-800 rounded-2xl p-6 sm:p-8 text-white shadow-lg shadow-teal-900/10">
        <div className="flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div className="max-w-xl">
            <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">
              Appointment & Booking Hub
            </h1>
            <p className="text-teal-100/90 text-sm sm:text-base mt-2 leading-relaxed">
              Real-time scheduling for your clinic, salon, or studio with automated slot overlap
              protection and client history tracking.
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-3">
            <button
              onClick={onOpenBookModal}
              className="px-4 py-2.5 bg-white text-teal-800 hover:bg-teal-50 text-sm font-semibold rounded-xl shadow-md transition-all active:scale-[0.98] flex items-center gap-2"
            >
              <Plus className="w-4 h-4 text-teal-700" />
              Book Session
            </button>
            <button
              onClick={onOpenCreateClient}
              className="px-3.5 py-2.5 bg-teal-900/60 hover:bg-teal-900/90 text-white text-sm font-medium rounded-xl border border-teal-500/30 transition-all flex items-center gap-2"
            >
              <Users className="w-4 h-4 text-teal-200" />
              Add Client
            </button>
            <button
              onClick={onOpenCreateService}
              className="px-3.5 py-2.5 bg-teal-900/60 hover:bg-teal-900/90 text-white text-sm font-medium rounded-xl border border-teal-500/30 transition-all flex items-center gap-2"
            >
              <TrendingUp className="w-4 h-4 text-teal-200" />
              Add Service
            </button>
          </div>
        </div>
      </div>

      {/* KPI Cards Grid */}
      <div className="grid grid-cols-2 lg:grid-cols-3 xl:grid-cols-6 gap-4">
        {kpis.map((kpi, idx) => {
          const Icon = kpi.icon;
          return (
            <div
              key={idx}
              className="bg-white p-5 rounded-2xl border border-slate-200/80 shadow-xs hover:shadow-md transition-shadow"
            >
              <div className="flex items-center justify-between mb-3">
                <span className="text-xs font-semibold text-slate-500 uppercase tracking-wider">
                  {kpi.label}
                </span>
                <div className={`p-2 rounded-xl ${kpi.bg}`}>
                  <Icon className="w-4 h-4" />
                </div>
              </div>
              <div className="text-2xl font-bold text-slate-900">{kpi.value}</div>
              {kpi.subtext && (
                <div className="text-[11px] font-medium text-slate-400 mt-1">{kpi.subtext}</div>
              )}
            </div>
          );
        })}
      </div>

      {/* Today's Schedule Section */}
      <div className="bg-white rounded-2xl border border-slate-200/80 shadow-xs overflow-hidden">
        <div className="flex items-center justify-between px-6 py-4 border-b border-slate-100 bg-slate-50/50">
          <div>
            <h2 className="text-lg font-bold text-slate-800">Today's Schedule</h2>
            <p className="text-xs text-slate-500 mt-0.5">
              Live queue of all client appointments scheduled for today
            </p>
          </div>
          <button
            onClick={onViewAllAppointments}
            className="text-xs font-semibold text-teal-700 hover:text-teal-800 flex items-center gap-1 hover:underline"
          >
            <span>View All</span>
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>

        {todaySchedule.length === 0 ? (
          <div className="p-8 text-center">
            <Calendar className="w-10 h-10 text-slate-300 mx-auto mb-2" />
            <p className="text-sm font-medium text-slate-600">No appointments scheduled for today</p>
            <p className="text-xs text-slate-400 mt-1">Enjoy the quiet day or schedule a new one!</p>
            <button
              onClick={onOpenBookModal}
              className="mt-4 px-4 py-2 bg-teal-600 hover:bg-teal-700 text-white text-xs font-semibold rounded-lg shadow-xs"
            >
              Schedule an Appointment
            </button>
          </div>
        ) : (
          <div className="divide-y divide-slate-100">
            {todaySchedule.map((app) => (
              <div
                key={app._id}
                className="p-4 sm:px-6 flex flex-col sm:flex-row sm:items-center justify-between gap-4 hover:bg-slate-50/60 transition-colors"
              >
                {/* Time & Client */}
                <div className="flex items-start gap-4">
                  <div className="p-2.5 bg-teal-50 rounded-xl text-teal-700 font-bold text-center shrink-0 min-w-[70px]">
                    <div className="text-xs font-medium text-teal-600">TIME</div>
                    <div className="text-sm">{formatTime(app.appointmentDate)}</div>
                  </div>

                  <div>
                    <div className="flex items-center gap-2">
                      <span className="font-semibold text-slate-900">
                        {app.client?.fullName || 'Walk-in Client'}
                      </span>
                      <Badge status={app.status} />
                    </div>
                    <div className="text-xs text-slate-500 mt-1 flex flex-wrap items-center gap-x-3 gap-y-1">
                      <span className="text-slate-700 font-medium">{app.service?.name}</span>
                      <span>•</span>
                      <span>Staff: {app.staffName}</span>
                      <span>•</span>
                      <span>
                        {formatTime(app.appointmentDate)} - {formatTime(app.endTime)}
                      </span>
                    </div>
                  </div>
                </div>

                {/* Quick Status Buttons */}
                <div className="flex items-center gap-2 self-end sm:self-auto">
                  {app.status === 'Scheduled' && (
                    <>
                      <button
                        onClick={() => onStatusChange(app._id, 'Completed')}
                        className="px-3 py-1.5 text-xs font-medium text-emerald-700 bg-emerald-50 hover:bg-emerald-100 border border-emerald-200 rounded-lg transition-colors flex items-center gap-1.5"
                      >
                        <CheckCircle2 className="w-3.5 h-3.5" />
                        <span>Complete</span>
                      </button>
                      <button
                        onClick={() => onStatusChange(app._id, 'Cancelled')}
                        className="px-3 py-1.5 text-xs font-medium text-rose-700 bg-rose-50 hover:bg-rose-100 border border-rose-200 rounded-lg transition-colors flex items-center gap-1.5"
                      >
                        <XCircle className="w-3.5 h-3.5" />
                        <span>Cancel</span>
                      </button>
                    </>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};
