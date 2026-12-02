import React from 'react';
import { 
  Calendar, 
  Clock, 
  CheckCircle2, 
  XCircle, 
  Users, 
  DollarSign, 
  ArrowUpRight, 
  PlusCircle, 
  UserCheck, 
  Sparkles,
  ChevronRight
} from 'lucide-react';
import { LoadingSpinner } from '../components/LoadingSpinner';
import { EmptyState } from '../components/EmptyState';

export const DashboardPage = ({
  stats,
  loading,
  onRefresh,
  onOpenBookModal,
  onNavigate,
  onUpdateStatus,
}) => {
  if (loading && !stats) {
    return <LoadingSpinner text="Loading dashboard metrics..." />;
  }

  const {
    todayAppointmentsCount = 0,
    scheduledCount = 0,
    completedCount = 0,
    cancelledCount = 0,
    totalClients = 0,
    estimatedRevenue = 0,
    projectedRevenue = 0,
    todaySchedule = [],
  } = stats || {};

  const kpis = [
    {
      title: "Today's Appointments",
      value: todayAppointmentsCount,
      icon: Calendar,
      color: 'text-blue-600',
      bg: 'bg-blue-50 border-blue-100',
      badge: 'Active today',
    },
    {
      title: 'Active Scheduled',
      value: scheduledCount,
      icon: Clock,
      color: 'text-amber-600',
      bg: 'bg-amber-50 border-amber-100',
      badge: 'Awaiting completion',
    },
    {
      title: 'Completed',
      value: completedCount,
      icon: CheckCircle2,
      color: 'text-emerald-600',
      bg: 'bg-emerald-50 border-emerald-100',
      badge: 'All time',
    },
    {
      title: 'Cancelled / No-Show',
      value: cancelledCount,
      icon: XCircle,
      color: 'text-rose-600',
      bg: 'bg-rose-50 border-rose-100',
      badge: 'Dropped',
    },
    {
      title: 'Registered Clients',
      value: totalClients,
      icon: Users,
      color: 'text-indigo-600',
      bg: 'bg-indigo-50 border-indigo-100',
      badge: 'Client base',
    },
    {
      title: 'Realized Revenue',
      value: `$${estimatedRevenue.toLocaleString()}`,
      subtext: `+$${projectedRevenue.toLocaleString()} scheduled`,
      icon: DollarSign,
      color: 'text-teal-600',
      bg: 'bg-teal-50 border-teal-100',
      badge: 'Completed jobs',
    },
  ];

  return (
    <div className="space-y-8 animate-fade-in">
      {/* Top Banner / Hero */}
      <div className="bg-gradient-to-r from-blue-700 via-indigo-700 to-slate-900 rounded-3xl p-6 sm:p-8 text-white shadow-xl flex flex-col md:flex-row justify-between items-start md:items-center gap-6">
        <div>
          <div className="inline-flex items-center gap-2 px-3 py-1 rounded-full bg-white/10 text-white text-xs font-semibold backdrop-blur-md mb-3">
            <Sparkles className="w-3.5 h-3.5 text-blue-300" />
            <span>Studio & Clinic Operations Portal</span>
          </div>
          <h1 className="text-2xl sm:text-3xl font-extrabold tracking-tight">
            Appointment Operations Center
          </h1>
          <p className="text-slate-300 text-sm mt-1 max-w-xl">
            Real-time tracking of staff allocation, schedule slot overlap defense, and customer lifecycle management.
          </p>
        </div>
        <div className="flex flex-wrap gap-3">
          <button
            onClick={onOpenBookModal}
            className="flex items-center gap-2 px-5 py-2.5 bg-white text-slate-900 hover:bg-slate-100 font-bold text-sm rounded-xl shadow-lg transition-all transform active:scale-95"
          >
            <PlusCircle className="w-4 h-4 text-blue-600" />
            Book Appointment
          </button>
          <button
            onClick={() => onNavigate('appointments')}
            className="flex items-center gap-2 px-4 py-2.5 bg-white/10 hover:bg-white/20 text-white font-semibold text-sm rounded-xl backdrop-blur-md transition-all"
          >
            View Calendar
            <ChevronRight className="w-4 h-4" />
          </button>
        </div>
      </div>

      {/* KPI Cards Grid */}
      <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-5">
        {kpis.map((kpi, idx) => {
          const Icon = kpi.icon;
          return (
            <div
              key={idx}
              className="bg-white rounded-2xl p-5 border border-slate-200/80 shadow-sm hover:shadow-md transition-shadow flex flex-col justify-between"
            >
              <div className="flex items-start justify-between">
                <div>
                  <p className="text-xs font-semibold uppercase tracking-wider text-slate-500">
                    {kpi.title}
                  </p>
                  <h3 className="text-2xl sm:text-3xl font-bold text-slate-900 mt-1">
                    {kpi.value}
                  </h3>
                  {kpi.subtext && (
                    <p className="text-xs text-slate-500 font-medium mt-0.5">{kpi.subtext}</p>
                  )}
                </div>
                <div className={`p-3 rounded-2xl border ${kpi.bg}`}>
                  <Icon className={`w-6 h-6 ${kpi.color}`} />
                </div>
              </div>
              <div className="mt-4 pt-3 border-t border-slate-100 flex items-center justify-between text-xs text-slate-500">
                <span>{kpi.badge}</span>
                <span className="font-semibold text-blue-600 flex items-center">
                  Live metrics <ArrowUpRight className="w-3 h-3 ml-0.5" />
                </span>
              </div>
            </div>
          );
        })}
      </div>

      {/* Today's Schedule Overview */}
      <div className="bg-white rounded-2xl border border-slate-200 shadow-sm overflow-hidden">
        <div className="px-6 py-5 border-b border-slate-100 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div>
            <h2 className="text-lg font-bold text-slate-900 flex items-center gap-2">
              <Calendar className="w-5 h-5 text-blue-600" />
              Today's Schedule ({todaySchedule.length})
            </h2>
            <p className="text-xs text-slate-500 mt-0.5">
              Live roster of bookings scheduled for today. Complete or cancel slots in one click.
            </p>
          </div>
          <button
            onClick={() => onNavigate('appointments')}
            className="text-sm font-semibold text-blue-600 hover:text-blue-700 flex items-center gap-1 self-start sm:self-auto"
          >
            All Appointments <ChevronRight className="w-4 h-4" />
          </button>
        </div>

        {todaySchedule.length === 0 ? (
          <div className="p-6">
            <EmptyState
              title="No appointments scheduled for today"
              description="Your calendar is completely open for today. Book new clients or schedule consultations."
              actionLabel="Book First Appointment"
              onAction={onOpenBookModal}
            />
          </div>
        ) : (
          <div className="divide-y divide-slate-100">
            {todaySchedule.map((apt) => {
              const start = new Date(apt.appointmentDate);
              const end = new Date(apt.endTime);
              const timeString = `${start.toLocaleTimeString([], {
                hour: '2-digit',
                minute: '2-digit',
              })} - ${end.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' })}`;

              let statusBadgeClass = 'bg-blue-50 text-blue-700 border-blue-200';
              if (apt.status === 'Completed') statusBadgeClass = 'bg-emerald-50 text-emerald-700 border-emerald-200';
              if (apt.status === 'Cancelled') statusBadgeClass = 'bg-rose-50 text-rose-700 border-rose-200';
              if (apt.status === 'No-Show') statusBadgeClass = 'bg-amber-50 text-amber-700 border-amber-200';

              return (
                <div
                  key={apt._id}
                  className="p-5 sm:px-6 flex flex-col md:flex-row md:items-center justify-between gap-4 hover:bg-slate-50/80 transition-colors"
                >
                  <div className="flex items-start gap-4">
                    <div className="w-12 h-12 rounded-xl bg-slate-100 border border-slate-200 flex flex-col items-center justify-center text-slate-700 font-bold shrink-0">
                      <span className="text-[10px] uppercase tracking-wider text-slate-500">
                        {start.toLocaleDateString([], { weekday: 'short' })}
                      </span>
                      <span className="text-sm">
                        {start.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' })}
                      </span>
                    </div>

                    <div>
                      <div className="flex items-center gap-2 flex-wrap">
                        <h4 className="font-bold text-slate-900">
                          {apt.client?.fullName || 'Unknown Client'}
                        </h4>
                        <span className={`text-xs px-2.5 py-0.5 rounded-full border font-semibold ${statusBadgeClass}`}>
                          {apt.status}
                        </span>
                      </div>
                      <p className="text-xs text-slate-600 mt-1 flex items-center gap-2 flex-wrap">
                        <span className="font-medium text-slate-800">{apt.service?.name}</span>
                        <span>•</span>
                        <span>{apt.service?.durationMinutes} mins</span>
                        <span>•</span>
                        <span className="text-emerald-600 font-semibold">${apt.service?.price}</span>
                        <span>•</span>
                        <span className="text-slate-500">Staff: {apt.staffName}</span>
                      </p>
                      {apt.notes && (
                        <p className="text-xs text-slate-500 mt-1 italic">"{apt.notes}"</p>
                      )}
                    </div>
                  </div>

                  {/* Quick Action Toggles */}
                  <div className="flex items-center gap-2 self-end md:self-center">
                    {apt.status === 'Scheduled' && (
                      <>
                        <button
                          onClick={() => onUpdateStatus(apt._id, 'Completed')}
                          className="px-3 py-1.5 bg-emerald-50 hover:bg-emerald-100 text-emerald-700 font-semibold text-xs rounded-lg border border-emerald-200 transition-all flex items-center gap-1.5"
                          title="Mark as Completed"
                        >
                          <CheckCircle2 className="w-3.5 h-3.5 text-emerald-600" />
                          Complete
                        </button>
                        <button
                          onClick={() => onUpdateStatus(apt._id, 'Cancelled')}
                          className="px-3 py-1.5 bg-rose-50 hover:bg-rose-100 text-rose-700 font-semibold text-xs rounded-lg border border-rose-200 transition-all flex items-center gap-1.5"
                          title="Cancel Appointment"
                        >
                          <XCircle className="w-3.5 h-3.5 text-rose-600" />
                          Cancel
                        </button>
                      </>
                    )}
                    {apt.status === 'Cancelled' && (
                      <button
                        onClick={() => onUpdateStatus(apt._id, 'Scheduled')}
                        className="px-3 py-1.5 bg-blue-50 hover:bg-blue-100 text-blue-700 font-semibold text-xs rounded-lg border border-blue-200 transition-all"
                      >
                        Re-open
                      </button>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        )}
      </div>
    </div>
  );
};
