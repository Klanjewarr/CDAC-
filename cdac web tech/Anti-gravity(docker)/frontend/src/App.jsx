import React, { useState, useEffect, useCallback } from 'react';
import { Navbar } from './components/Navbar';
import { DashboardPage } from './pages/DashboardPage';
import { AppointmentsPage } from './pages/AppointmentsPage';
import { ClientsPage } from './pages/ClientsPage';
import { ServicesPage } from './pages/ServicesPage';
import { useToast } from './context/ToastContext';
import { api } from './api/client';

export function App() {
  const { showToast } = useToast();

  const [activeTab, setActiveTab] = useState('dashboard');
  const [systemStatus, setSystemStatus] = useState({ connected: false, checking: true });

  // Core Data States
  const [stats, setStats] = useState(null);
  const [appointments, setAppointments] = useState([]);
  const [clients, setClients] = useState([]);
  const [services, setServices] = useState([]);
  const [clientSearchTerm, setClientSearchTerm] = useState('');

  // Loading States
  const [loadingStats, setLoadingStats] = useState(true);
  const [loadingAppointments, setLoadingAppointments] = useState(true);
  const [loadingClients, setLoadingClients] = useState(true);
  const [loadingServices, setLoadingServices] = useState(true);

  // Global appointment modal trigger
  const [isAppointmentModalOpen, setIsAppointmentModalOpen] = useState(false);

  // Health Check Ping
  const checkHealth = useCallback(async () => {
    try {
      const data = await api.getHealth();
      setSystemStatus({
        connected: data.database?.connected || false,
        checking: false,
      });
    } catch (err) {
      setSystemStatus({ connected: false, checking: false });
    }
  }, []);

  // Fetch Dashboard Stats
  const fetchDashboardStats = useCallback(async () => {
    try {
      setLoadingStats(true);
      const res = await api.getDashboardStats();
      setStats(res.data);
    } catch (err) {
      console.error('Error fetching dashboard stats:', err);
    } finally {
      setLoadingStats(false);
    }
  }, []);

  // Fetch Appointments
  const fetchAppointments = useCallback(async () => {
    try {
      setLoadingAppointments(true);
      const res = await api.getAppointments();
      setAppointments(res.data || []);
    } catch (err) {
      showToast(err.message || 'Failed to fetch appointments', 'error');
    } finally {
      setLoadingAppointments(false);
    }
  }, [showToast]);

  // Fetch Clients
  const fetchClients = useCallback(async () => {
    try {
      setLoadingClients(true);
      const res = await api.getClients(clientSearchTerm);
      setClients(res.data || []);
    } catch (err) {
      showToast(err.message || 'Failed to fetch clients', 'error');
    } finally {
      setLoadingClients(false);
    }
  }, [clientSearchTerm, showToast]);

  // Fetch Services
  const fetchServices = useCallback(async () => {
    try {
      setLoadingServices(true);
      const res = await api.getServices();
      setServices(res.data || []);
    } catch (err) {
      showToast(err.message || 'Failed to fetch services', 'error');
    } finally {
      setLoadingServices(false);
    }
  }, [showToast]);

  // Initial load & periodic health ping
  useEffect(() => {
    checkHealth();
    fetchDashboardStats();
    fetchAppointments();
    fetchClients();
    fetchServices();

    const interval = setInterval(checkHealth, 30000);
    return () => clearInterval(interval);
  }, [checkHealth, fetchDashboardStats, fetchAppointments, fetchClients, fetchServices]);

  // Debounced search for clients
  useEffect(() => {
    const timer = setTimeout(() => {
      fetchClients();
    }, 300);
    return () => clearTimeout(timer);
  }, [clientSearchTerm, fetchClients]);

  // --- CRUD Handlers ---

  // Appointment Save (Create or Update)
  const handleSaveAppointment = async (formData, id) => {
    if (id) {
      const res = await api.updateAppointment(id, formData);
      showToast('Appointment updated successfully', 'success');
      fetchAppointments();
      fetchDashboardStats();
      return res;
    } else {
      const res = await api.createAppointment(formData);
      showToast('Appointment booked successfully', 'success');
      fetchAppointments();
      fetchDashboardStats();
      return res;
    }
  };

  // Appointment Delete
  const handleDeleteAppointment = async (id) => {
    try {
      await api.deleteAppointment(id);
      showToast('Appointment removed successfully', 'success');
      fetchAppointments();
      fetchDashboardStats();
    } catch (err) {
      showToast(err.message || 'Failed to delete appointment', 'error');
    }
  };

  // Appointment Status Quick Toggle
  const handleUpdateStatus = async (id, status) => {
    try {
      await api.updateAppointmentStatus(id, status);
      showToast(`Appointment status changed to ${status}`, 'success');
      fetchAppointments();
      fetchDashboardStats();
    } catch (err) {
      showToast(err.message || 'Failed to update status', 'error');
    }
  };

  // Client Save
  const handleSaveClient = async (formData, id) => {
    if (id) {
      const res = await api.updateClient(id, formData);
      showToast('Client profile updated', 'success');
      fetchClients();
      return res;
    } else {
      const res = await api.createClient(formData);
      showToast('Client registered successfully', 'success');
      fetchClients();
      fetchDashboardStats();
      return res;
    }
  };

  // Client Delete
  const handleDeleteClient = async (id) => {
    try {
      await api.deleteClient(id);
      showToast('Client record deleted', 'success');
      fetchClients();
      fetchAppointments();
      fetchDashboardStats();
    } catch (err) {
      showToast(err.message || 'Failed to delete client', 'error');
    }
  };

  // Service Save
  const handleSaveService = async (formData, id) => {
    if (id) {
      const res = await api.updateService(id, formData);
      showToast('Service updated successfully', 'success');
      fetchServices();
      return res;
    } else {
      const res = await api.createService(formData);
      showToast('Service created successfully', 'success');
      fetchServices();
      return res;
    }
  };

  // Service Delete
  const handleDeleteService = async (id) => {
    try {
      await api.deleteService(id);
      showToast('Service removed from catalog', 'success');
      fetchServices();
    } catch (err) {
      showToast(err.message || 'Failed to delete service', 'error');
    }
  };

  // Service Toggle Active Status
  const handleToggleServiceActive = async (service) => {
    try {
      await api.updateService(service._id, { isActive: !service.isActive });
      showToast(
        `Service "${service.name}" marked as ${!service.isActive ? 'Active' : 'Inactive'}`,
        'success'
      );
      fetchServices();
    } catch (err) {
      showToast(err.message || 'Failed to update service status', 'error');
    }
  };

  return (
    <div className="min-h-screen flex flex-col bg-slate-50 font-sans text-slate-800">
      {/* Top Navigation */}
      <Navbar
        activeTab={activeTab}
        setActiveTab={setActiveTab}
        onOpenBookModal={() => setIsAppointmentModalOpen(true)}
        systemStatus={systemStatus}
      />

      {/* Main Content Area */}
      <main className="flex-1 max-w-7xl w-full mx-auto px-4 sm:px-6 lg:px-8 py-8">
        {activeTab === 'dashboard' && (
          <DashboardPage
            stats={stats}
            loading={loadingStats}
            onRefresh={fetchDashboardStats}
            onOpenBookModal={() => setIsAppointmentModalOpen(true)}
            onNavigate={setActiveTab}
            onUpdateStatus={handleUpdateStatus}
          />
        )}

        {activeTab === 'appointments' && (
          <AppointmentsPage
            appointments={appointments}
            clients={clients}
            services={services}
            loading={loadingAppointments}
            onSaveAppointment={handleSaveAppointment}
            onDeleteAppointment={handleDeleteAppointment}
            onUpdateStatus={handleUpdateStatus}
            isModalOpen={isAppointmentModalOpen}
            setIsModalOpen={setIsAppointmentModalOpen}
          />
        )}

        {activeTab === 'clients' && (
          <ClientsPage
            clients={clients}
            loading={loadingClients}
            searchTerm={clientSearchTerm}
            setSearchTerm={setClientSearchTerm}
            onSaveClient={handleSaveClient}
            onDeleteClient={handleDeleteClient}
          />
        )}

        {activeTab === 'services' && (
          <ServicesPage
            services={services}
            loading={loadingServices}
            onSaveService={handleSaveService}
            onDeleteService={handleDeleteService}
            onToggleActive={handleToggleServiceActive}
          />
        )}
      </main>

      {/* Footer */}
      <footer className="border-t border-slate-200 bg-white py-6 mt-auto">
        <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 flex flex-col sm:flex-row items-center justify-between gap-4 text-xs text-slate-500">
          <div className="flex items-center gap-2">
            <span className="font-bold text-slate-700">Schedula Pro</span>
            <span>—</span>
            <span>Production Clinic, Salon & Studio Scheduling System</span>
          </div>
          <div>
            Built with React, Express, MongoDB Atlas & Docker • AWS Deployment Ready
          </div>
        </div>
      </footer>
    </div>
  );
}

export default App;
