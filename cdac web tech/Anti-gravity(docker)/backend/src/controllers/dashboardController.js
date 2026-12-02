import { Appointment } from '../models/Appointment.js';
import { Client } from '../models/Client.js';
import { Service } from '../models/Service.js';

// GET /api/dashboard/stats
export const getDashboardStats = async (req, res, next) => {
  try {
    const now = new Date();
    const todayStart = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 0, 0, 0, 0);
    const todayEnd = new Date(now.getFullYear(), now.getMonth(), now.getDate(), 23, 59, 59, 999);

    // Queries in parallel
    const [
      todayCount,
      scheduledCount,
      completedCount,
      cancelledCount,
      totalClients,
      totalServices,
      completedAppointmentsWithService,
      todayAppointments,
    ] = await Promise.all([
      Appointment.countDocuments({
        appointmentDate: { $gte: todayStart, $lte: todayEnd },
      }),
      Appointment.countDocuments({ status: 'Scheduled' }),
      Appointment.countDocuments({ status: 'Completed' }),
      Appointment.countDocuments({ status: 'Cancelled' }),
      Client.countDocuments(),
      Service.countDocuments({ isActive: true }),
      Appointment.find({ status: 'Completed' }).populate('service', 'price'),
      Appointment.find({
        appointmentDate: { $gte: todayStart, $lte: todayEnd },
      })
        .populate('client', 'fullName email phone')
        .populate('service', 'name category durationMinutes price')
        .sort({ appointmentDate: 1 }),
    ]);

    // Calculate revenue from completed appointments
    const estimatedRevenue = completedAppointmentsWithService.reduce((acc, curr) => {
      const price = curr.service?.price || 0;
      return acc + price;
    }, 0);

    // Also calculate projected revenue for Scheduled appointments
    const scheduledWithService = await Appointment.find({ status: 'Scheduled' }).populate(
      'service',
      'price'
    );
    const projectedRevenue = scheduledWithService.reduce((acc, curr) => {
      const price = curr.service?.price || 0;
      return acc + price;
    }, 0);

    res.status(200).json({
      success: true,
      data: {
        todayAppointmentsCount: todayCount,
        scheduledCount,
        completedCount,
        cancelledCount,
        totalClients,
        totalServices,
        estimatedRevenue,
        projectedRevenue,
        todaySchedule: todayAppointments,
      },
    });
  } catch (error) {
    next(error);
  }
};
