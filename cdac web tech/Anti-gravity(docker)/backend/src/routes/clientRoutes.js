import express from 'express';
import {
  getClients,
  getClientById,
  getClientAppointments,
  createClient,
  updateClient,
  deleteClient,
} from '../controllers/clientController.js';
import { validateObjectId } from '../middleware/validator.js';

const router = express.Router();

router.route('/')
  .get(getClients)
  .post(createClient);

router.route('/:id')
  .get(validateObjectId('id'), getClientById)
  .put(validateObjectId('id'), updateClient)
  .delete(validateObjectId('id'), deleteClient);

router.route('/:id/appointments')
  .get(validateObjectId('id'), getClientAppointments);

export default router;
