import { Service } from '../models/Service.js';
import { Appointment } from '../models/Appointment.js';

// GET /api/services
export const getServices = async (req, res, next) => {
  try {
    const { active, category } = req.query;
    const filter = {};

    if (active === 'true') {
      filter.isActive = true;
    } else if (active === 'false') {
      filter.isActive = false;
    }

    if (category) {
      filter.category = category;
    }

    const services = await Service.find(filter).sort({ category: 1, name: 1 });
    res.status(200).json({
      success: true,
      count: services.length,
      data: services,
    });
  } catch (error) {
    next(error);
  }
};

// GET /api/services/:id
export const getServiceById = async (req, res, next) => {
  try {
    const service = await Service.findById(req.params.id);
    if (!service) {
      return res.status(404).json({
        success: false,
        message: `Service not found with id ${req.params.id}`,
      });
    }

    res.status(200).json({
      success: true,
      data: service,
    });
  } catch (error) {
    next(error);
  }
};

// POST /api/services
export const createService = async (req, res, next) => {
  try {
    const { name, category, durationMinutes, price, isActive } = req.body;

    if (!name || !category || durationMinutes === undefined || price === undefined) {
      return res.status(400).json({
        success: false,
        message: 'Please provide name, category, durationMinutes, and price',
      });
    }

    const service = await Service.create({
      name,
      category,
      durationMinutes: Number(durationMinutes),
      price: Number(price),
      isActive: isActive !== undefined ? Boolean(isActive) : true,
    });

    res.status(201).json({
      success: true,
      message: 'Service created successfully',
      data: service,
    });
  } catch (error) {
    next(error);
  }
};

// PUT /api/services/:id
export const updateService = async (req, res, next) => {
  try {
    const { name, category, durationMinutes, price, isActive } = req.body;

    const service = await Service.findById(req.params.id);
    if (!service) {
      return res.status(404).json({
        success: false,
        message: `Service not found with id ${req.params.id}`,
      });
    }

    if (name !== undefined) service.name = name;
    if (category !== undefined) service.category = category;
    if (durationMinutes !== undefined) service.durationMinutes = Number(durationMinutes);
    if (price !== undefined) service.price = Number(price);
    if (isActive !== undefined) service.isActive = Boolean(isActive);

    const updated = await service.save();

    res.status(200).json({
      success: true,
      message: 'Service updated successfully',
      data: updated,
    });
  } catch (error) {
    next(error);
  }
};

// DELETE /api/services/:id
export const deleteService = async (req, res, next) => {
  try {
    const service = await Service.findById(req.params.id);
    if (!service) {
      return res.status(404).json({
        success: false,
        message: `Service not found with id ${req.params.id}`,
      });
    }

    // Check if there are active Scheduled appointments for this service
    const activeAppointmentsCount = await Appointment.countDocuments({
      service: service._id,
      status: 'Scheduled',
    });

    if (activeAppointmentsCount > 0) {
      return res.status(400).json({
        success: false,
        message: `Cannot delete service: ${activeAppointmentsCount} scheduled appointment(s) depend on it. Deactivate the service instead.`,
      });
    }

    await service.deleteOne();

    res.status(200).json({
      success: true,
      message: 'Service deleted successfully',
      data: {},
    });
  } catch (error) {
    next(error);
  }
};
