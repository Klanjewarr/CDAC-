import { Appointment } from '../models/Appointment.js';
import { Service } from '../models/Service.js';
import { Client } from '../models/Client.js';

/**
 * Check if the staff member has an overlapping 'Scheduled' appointment
 * Condition for overlap: (newStart < existingEnd) AND (newEnd > existingStart)
 */
const checkSlotOverlap = async (staffName, startTime, endTime, excludeAppointmentId = null) => {
  const query = {
    staffName: staffName.trim(),
    status: 'Scheduled',
    appointmentDate: { $lt: endTime },
    endTime: { $gt: startTime },
  };

  if (excludeAppointmentId) {
    query._id = { $ne: excludeAppointmentId };
  }

  const conflict = await Appointment.findOne(query)
    .populate('client', 'fullName email phone')
    .populate('service', 'name category durationMinutes price');

  return conflict;
};

// GET /api/appointments
export const getAppointments = async (req, res, next) => {
  try {
    const { date, startDate, endDate, status, staffName, clientId, serviceId } = req.query;
    const filter = {};

    if (date) {
      const dayStart = new Date(date);
      dayStart.setHours(0, 0, 0, 0);
      const dayEnd = new Date(date);
      dayEnd.setHours(23, 59, 59, 999);
      filter.appointmentDate = { $gte: dayStart, $lte: dayEnd };
    } else if (startDate || endDate) {
      filter.appointmentDate = {};
      if (startDate) {
        filter.appointmentDate.$gte = new Date(startDate);
      }
      if (endDate) {
        filter.appointmentDate.$lte = new Date(endDate);
      }
    }

    if (status) {
      filter.status = status;
    }

    if (staffName && staffName !== 'All') {
      filter.staffName = staffName;
    }

    if (clientId) {
      filter.client = clientId;
    }

    if (serviceId) {
      filter.service = serviceId;
    }

    const appointments = await Appointment.find(filter)
      .populate('client', 'fullName email phone notes')
      .populate('service', 'name category durationMinutes price isActive')
      .sort({ appointmentDate: 1 });

    res.status(200).json({
      success: true,
      count: appointments.length,
      data: appointments,
    });
  } catch (error) {
    next(error);
  }
};

// GET /api/appointments/:id
export const getAppointmentById = async (req, res, next) => {
  try {
    const appointment = await Appointment.findById(req.params.id)
      .populate('client', 'fullName email phone notes')
      .populate('service', 'name category durationMinutes price');

    if (!appointment) {
      return res.status(404).json({
        success: false,
        message: `Appointment not found with id ${req.params.id}`,
      });
    }

    res.status(200).json({
      success: true,
      data: appointment,
    });
  } catch (error) {
    next(error);
  }
};

// POST /api/appointments
export const createAppointment = async (req, res, next) => {
  try {
    const { client, service, staffName, appointmentDate, status, notes } = req.body;

    if (!client || !service || !appointmentDate) {
      return res.status(400).json({
        success: false,
        message: 'Please provide client, service, and appointmentDate',
      });
    }

    const clientDoc = await Client.findById(client);
    if (!clientDoc) {
      return res.status(404).json({
        success: false,
        message: `Client not found with id ${client}`,
      });
    }

    const serviceDoc = await Service.findById(service);
    if (!serviceDoc) {
      return res.status(404).json({
        success: false,
        message: `Service not found with id ${service}`,
      });
    }

    const startTime = new Date(appointmentDate);
    if (isNaN(startTime.getTime())) {
      return res.status(400).json({
        success: false,
        message: 'Invalid appointmentDate provided',
      });
    }

    const endTime = new Date(startTime.getTime() + serviceDoc.durationMinutes * 60 * 1000);
    const assignedStaff = (staffName && staffName.trim()) || 'General Staff';
    const initialStatus = status || 'Scheduled';

    // Only verify overlap if creating as Scheduled
    if (initialStatus === 'Scheduled') {
      const conflict = await checkSlotOverlap(assignedStaff, startTime, endTime);
      if (conflict) {
        const conflictStart = conflict.appointmentDate.toLocaleTimeString([], {
          hour: '2-digit',
          minute: '2-digit',
        });
        const conflictEnd = conflict.endTime.toLocaleTimeString([], {
          hour: '2-digit',
          minute: '2-digit',
        });
        const clientName = conflict.client?.fullName || 'another client';

        return res.status(409).json({
          success: false,
          message: `Slot Conflict: Staff '${assignedStaff}' already has an active appointment for ${clientName} between ${conflictStart} and ${conflictEnd}.`,
          conflictDetails: {
            staffName: assignedStaff,
            conflictStart: conflict.appointmentDate,
            conflictEnd: conflict.endTime,
            clientName,
            existingAppointmentId: conflict._id,
          },
        });
      }
    }

    const appointment = await Appointment.create({
      client,
      service,
      staffName: assignedStaff,
      appointmentDate: startTime,
      endTime,
      status: initialStatus,
      notes: notes || '',
    });

    const populatedAppointment = await Appointment.findById(appointment._id)
      .populate('client', 'fullName email phone')
      .populate('service', 'name category durationMinutes price');

    res.status(201).json({
      success: true,
      message: 'Appointment booked successfully',
      data: populatedAppointment,
    });
  } catch (error) {
    next(error);
  }
};

// PUT /api/appointments/:id
export const updateAppointment = async (req, res, next) => {
  try {
    const { client, service, staffName, appointmentDate, status, notes } = req.body;

    const appointment = await Appointment.findById(req.params.id);
    if (!appointment) {
      return res.status(404).json({
        success: false,
        message: `Appointment not found with id ${req.params.id}`,
      });
    }

    let serviceDoc = null;
    const targetServiceId = service || appointment.service;
    serviceDoc = await Service.findById(targetServiceId);
    if (!serviceDoc) {
      return res.status(404).json({
        success: false,
        message: `Service not found with id ${targetServiceId}`,
      });
    }

    if (client) {
      const clientDoc = await Client.findById(client);
      if (!clientDoc) {
        return res.status(404).json({
          success: false,
          message: `Client not found with id ${client}`,
        });
      }
      appointment.client = client;
    }

    appointment.service = targetServiceId;

    const startTime = appointmentDate ? new Date(appointmentDate) : appointment.appointmentDate;
    if (isNaN(startTime.getTime())) {
      return res.status(400).json({
        success: false,
        message: 'Invalid appointmentDate provided',
      });
    }

    const endTime = new Date(startTime.getTime() + serviceDoc.durationMinutes * 60 * 1000);
    const assignedStaff = staffName !== undefined ? staffName.trim() : appointment.staffName;
    const targetStatus = status !== undefined ? status : appointment.status;

    // Overlap prevention check
    if (targetStatus === 'Scheduled') {
      const conflict = await checkSlotOverlap(assignedStaff, startTime, endTime, appointment._id);
      if (conflict) {
        const conflictStart = conflict.appointmentDate.toLocaleTimeString([], {
          hour: '2-digit',
          minute: '2-digit',
        });
        const conflictEnd = conflict.endTime.toLocaleTimeString([], {
          hour: '2-digit',
          minute: '2-digit',
        });
        const clientName = conflict.client?.fullName || 'another client';

        return res.status(409).json({
          success: false,
          message: `Slot Conflict: Staff '${assignedStaff}' already has an active appointment for ${clientName} between ${conflictStart} and ${conflictEnd}.`,
          conflictDetails: {
            staffName: assignedStaff,
            conflictStart: conflict.appointmentDate,
            conflictEnd: conflict.endTime,
            clientName,
            existingAppointmentId: conflict._id,
          },
        });
      }
    }

    appointment.staffName = assignedStaff;
    appointment.appointmentDate = startTime;
    appointment.endTime = endTime;
    appointment.status = targetStatus;
    if (notes !== undefined) appointment.notes = notes;

    await appointment.save();

    const updated = await Appointment.findById(appointment._id)
      .populate('client', 'fullName email phone')
      .populate('service', 'name category durationMinutes price');

    res.status(200).json({
      success: true,
      message: 'Appointment updated successfully',
      data: updated,
    });
  } catch (error) {
    next(error);
  }
};

// PATCH /api/appointments/:id/status
export const updateAppointmentStatus = async (req, res, next) => {
  try {
    const { status } = req.body;
    const allowed = ['Scheduled', 'Completed', 'Cancelled', 'No-Show'];

    if (!status || !allowed.includes(status)) {
      return res.status(400).json({
        success: false,
        message: `Status must be one of: ${allowed.join(', ')}`,
      });
    }

    const appointment = await Appointment.findById(req.params.id);
    if (!appointment) {
      return res.status(404).json({
        success: false,
        message: `Appointment not found with id ${req.params.id}`,
      });
    }

    // If changing back to Scheduled from Cancelled/No-Show, check overlap
    if (status === 'Scheduled' && appointment.status !== 'Scheduled') {
      const conflict = await checkSlotOverlap(
        appointment.staffName,
        appointment.appointmentDate,
        appointment.endTime,
        appointment._id
      );

      if (conflict) {
        return res.status(409).json({
          success: false,
          message: `Cannot reschedule: Staff '${appointment.staffName}' has another active appointment at this time.`,
        });
      }
    }

    appointment.status = status;
    await appointment.save();

    const populated = await Appointment.findById(appointment._id)
      .populate('client', 'fullName email phone')
      .populate('service', 'name category durationMinutes price');

    res.status(200).json({
      success: true,
      message: `Appointment status updated to ${status}`,
      data: populated,
    });
  } catch (error) {
    next(error);
  }
};

// DELETE /api/appointments/:id
export const deleteAppointment = async (req, res, next) => {
  try {
    const appointment = await Appointment.findById(req.params.id);
    if (!appointment) {
      return res.status(404).json({
        success: false,
        message: `Appointment not found with id ${req.params.id}`,
      });
    }

    await appointment.deleteOne();

    res.status(200).json({
      success: true,
      message: 'Appointment cancelled/deleted successfully',
      data: {},
    });
  } catch (error) {
    next(error);
  }
};
