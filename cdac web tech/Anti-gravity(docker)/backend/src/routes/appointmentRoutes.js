import express from 'express';
import {
  getAppointments,
  getAppointmentById,
  createAppointment,
  updateAppointment,
  updateAppointmentStatus,
  deleteAppointment,
} from '../controllers/appointmentController.js';
import { validateObjectId } from '../middleware/validator.js';

const router = express.Router();

router.route('/')
  .get(getAppointments)
  .post(createAppointment);

router.route('/:id')
  .get(validateObjectId('id'), getAppointmentById)
  .put(validateObjectId('id'), updateAppointment)
  .delete(validateObjectId('id'), deleteAppointment);

router.route('/:id/status')
  .patch(validateObjectId('id'), updateAppointmentStatus);

export default router;
