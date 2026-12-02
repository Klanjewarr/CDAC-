import React from 'react';
import { 
  Calendar, 
  Users, 
  Layers, 
  LayoutDashboard, 
  Activity, 
  CheckCircle, 
  AlertTriangle 
} from 'lucide-react';

export const Navbar = ({ currentView, setCurrentView, dbHealthy }) => {
  const navItems = [
    { id: 'dashboard', label: 'Dashboard', icon: LayoutDashboard },
    { id: 'appointments', label: 'Appointments', icon: Calendar },
    { id: 'clients', label: 'Clients', icon: Users },
    { id: 'services', label: 'Services', icon: Layers },
  ];

  return (
    <header className="bg-white border-b border-slate-200 sticky top-0 z-30 shadow-sm">
      <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div className="flex justify-between items-center h-16">
          {/* Brand Logo */}
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-xl bg-gradient-to-tr from-blue-600 to-indigo-600 flex items-center justify-center text-white shadow-md shadow-blue-500/20">
              <Calendar className="w-6 h-6" />
            </div>
            <div>
              <span className="text-xl font-bold tracking-tight text-slate-900 flex items-center gap-1.5">
                Aura<span className="text-blue-600">Sched</span>
              </span>
              <p className="text-xs text-slate-500 hidden sm:block">Clinic & Studio Appointment Manager</p>
            </div>
          </div>

          {/* Navigation Links */}
          <nav className="flex space-x-1 sm:space-x-2">
            {navItems.map((item) => {
              const Icon = item.icon;
              const isActive = currentView === item.id;
              return (
                <button
                  key={item.id}
                  onClick={() => setCurrentView(item.id)}
                  className={`flex items-center gap-2 px-3 py-2 sm:px-4 sm:py-2 rounded-lg text-sm font-semibold transition-all ${
                    isActive
                      ? 'bg-blue-50 text-blue-700 shadow-sm'
                      : 'text-slate-600 hover:text-slate-900 hover:bg-slate-100'
                  }`}
                >
                  <Icon className={`w-4 h-4 ${isActive ? 'text-blue-600' : 'text-slate-400'}`} />
                  <span className="hidden md:inline">{item.label}</span>
                </button>
              );
            })}
          </nav>

          {/* Health Indicator */}
          <div className="flex items-center gap-2">
            <div
              className={`flex items-center gap-1.5 text-xs font-semibold px-2.5 py-1 rounded-full border ${
                dbHealthy === true
                  ? 'bg-emerald-50 text-emerald-700 border-emerald-200'
                  : dbHealthy === false
                  ? 'bg-amber-50 text-amber-700 border-amber-200'
                  : 'bg-slate-100 text-slate-600 border-slate-200'
              }`}
              title={dbHealthy ? 'Database Connected' : 'Checking Connection'}
            >
              <span
                className={`w-2 h-2 rounded-full ${
                  dbHealthy === true
                    ? 'bg-emerald-500 animate-pulse'
                    : dbHealthy === false
                    ? 'bg-amber-500'
                    : 'bg-slate-400'
                }`}
              />
              <span className="hidden sm:inline">
                {dbHealthy === true ? 'Atlas Live' : dbHealthy === false ? 'Connecting...' : 'Status'}
              </span>
            </div>
          </div>
        </div>
      </div>
    </header>
  );
};
