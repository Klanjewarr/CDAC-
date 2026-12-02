import { Client } from '../models/Client.js';
import { Appointment } from '../models/Appointment.js';

// GET /api/clients
export const getClients = async (req, res, next) => {
  try {
    const { search } = req.query;
    const filter = {};

    if (search && search.trim() !== '') {
      const term = search.trim();
      const regex = new RegExp(term, 'i');
      filter.$or = [
        { fullName: regex },
        { email: regex },
        { phone: regex },
      ];
    }

    const clients = await Client.find(filter).sort({ fullName: 1 });
    res.status(200).json({
      success: true,
      count: clients.length,
      data: clients,
    });
  } catch (error) {
    next(error);
  }
};

// GET /api/clients/:id
export const getClientById = async (req, res, next) => {
  try {
    const client = await Client.findById(req.params.id);
    if (!client) {
      return res.status(404).json({
        success: false,
        message: `Client not found with id ${req.params.id}`,
      });
    }

    res.status(200).json({
      success: true,
      data: client,
    });
  } catch (error) {
    next(error);
  }
};

// GET /api/clients/:id/appointments (Booking history)
export const getClientAppointments = async (req, res, next) => {
  try {
    const appointments = await Appointment.find({ client: req.params.id })
      .populate('service', 'name category durationMinutes price')
      .sort({ appointmentDate: -1 });

    res.status(200).json({
      success: true,
      count: appointments.length,
      data: appointments,
    });
  } catch (error) {
    next(error);
  }
};

// POST /api/clients
export const createClient = async (req, res, next) => {
  try {
    const { fullName, email, phone, notes } = req.body;

    if (!fullName || !email || !phone) {
      return res.status(400).json({
        success: false,
        message: 'Please provide fullName, email, and phone',
      });
    }

    const existingClient = await Client.findOne({ email: email.toLowerCase().trim() });
    if (existingClient) {
      return res.status(400).json({
        success: false,
        message: `A client with email '${email}' already exists`,
      });
    }

    const client = await Client.create({
      fullName,
      email: email.toLowerCase().trim(),
      phone,
      notes: notes || '',
    });

    res.status(201).json({
      success: true,
      message: 'Client created successfully',
      data: client,
    });
  } catch (error) {
    next(error);
  }
};

// PUT /api/clients/:id
export const updateClient = async (req, res, next) => {
  try {
    const { fullName, email, phone, notes } = req.body;

    const client = await Client.findById(req.params.id);
    if (!client) {
      return res.status(404).json({
        success: false,
        message: `Client not found with id ${req.params.id}`,
      });
    }

    if (email && email.toLowerCase().trim() !== client.email) {
      const emailExists = await Client.findOne({
        email: email.toLowerCase().trim(),
        _id: { $ne: client._id },
      });
      if (emailExists) {
        return res.status(400).json({
          success: false,
          message: `A client with email '${email}' already exists`,
        });
      }
      client.email = email.toLowerCase().trim();
    }

    if (fullName !== undefined) client.fullName = fullName;
    if (phone !== undefined) client.phone = phone;
    if (notes !== undefined) client.notes = notes;

    const updated = await client.save();

    res.status(200).json({
      success: true,
      message: 'Client updated successfully',
      data: updated,
    });
  } catch (error) {
    next(error);
  }
};

// DELETE /api/clients/:id
export const deleteClient = async (req, res, next) => {
  try {
    const client = await Client.findById(req.params.id);
    if (!client) {
      return res.status(404).json({
        success: false,
        message: `Client not found with id ${req.params.id}`,
      });
    }

    const activeAppointments = await Appointment.countDocuments({
      client: client._id,
      status: 'Scheduled',
    });

    if (activeAppointments > 0) {
      return res.status(400).json({
        success: false,
        message: `Cannot delete client: ${activeAppointments} scheduled appointment(s) active. Cancel them first.`,
      });
    }

    // Delete past appointments or decouple
    await Appointment.deleteMany({ client: client._id });
    await client.deleteOne();

    res.status(200).json({
      success: true,
      message: 'Client and associated appointment history removed successfully',
      data: {},
    });
  } catch (error) {
    next(error);
  }
};
