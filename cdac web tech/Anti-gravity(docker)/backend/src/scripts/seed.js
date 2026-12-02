import dotenv from 'dotenv';
import path from 'path';
import { fileURLToPath } from 'url';

const __filename = fileURLToPath(import.meta.url);
const __dirname = path.dirname(__filename);

// Load .env from backend directory, root directory, or current working directory
dotenv.config({ path: path.resolve(__dirname, '../../.env') });
dotenv.config({ path: path.resolve(__dirname, '../../../.env') });
dotenv.config();

import mongoose from 'mongoose';
import { connectDB, closeDB } from '../config/db.js';
import { Service } from '../models/Service.js';
import { Client } from '../models/Client.js';
import { Appointment } from '../models/Appointment.js';

const sampleServices = [
  {
    name: 'General Consultation',
    category: 'Medical / Wellness',
    durationMinutes: 30,
    price: 65,
    isActive: true,
  },
  {
    name: 'Comprehensive Health Checkup',
    category: 'Medical / Wellness',
    durationMinutes: 60,
    price: 150,
    isActive: true,
  },
  {
    name: 'Dental Cleaning & Polishing',
    category: 'Dental',
    durationMinutes: 45,
    price: 90,
    isActive: true,
  },
  {
    name: 'Teeth Whitening Express',
    category: 'Dental',
    durationMinutes: 45,
    price: 130,
    isActive: true,
  },
  {
    name: 'Haircut & Styling',
    category: 'Salon & Spa',
    durationMinutes: 45,
    price: 45,
    isActive: true,
  },
  {
    name: 'Deep Tissue Massage Therapy',
    category: 'Salon & Spa',
    durationMinutes: 60,
    price: 110,
    isActive: true,
  },
  {
    name: 'Rejuvenating Facial Treatment',
    category: 'Salon & Spa',
    durationMinutes: 60,
    price: 85,
    isActive: true,
  },
  {
    name: 'Chiropractic Adjustment',
    category: 'Therapy & Rehab',
    durationMinutes: 30,
    price: 75,
    isActive: true,
  },
];

const sampleClients = [
  {
    fullName: 'Sophia Martinez',
    email: 'sophia.martinez@example.com',
    phone: '+1 (555) 234-5678',
    notes: 'Prefers morning appointments. Allergic to latex.',
  },
  {
    fullName: 'Liam Johnson',
    email: 'liam.johnson@example.com',
    phone: '+1 (555) 345-6789',
    notes: 'Regular client. Prefers Dr. Reed or stylist Elena.',
  },
  {
    fullName: 'Aaliyah Patel',
    email: 'aaliyah.patel@example.com',
    phone: '+1 (555) 456-7890',
    notes: 'First-time visitor. Inquired about dental services.',
  },
  {
    fullName: 'Marcus Vance',
    email: 'marcus.vance@example.com',
    phone: '+1 (555) 567-8901',
    notes: 'Requests quiet sessions.',
  },
  {
    fullName: 'Emma Watson',
    email: 'emma.w@example.com',
    phone: '+1 (555) 678-9012',
    notes: 'VIP client discount 10%.',
  },
];

const seedDatabase = async () => {
  try {
    console.log('[Seed] Initializing database seeding...');
    await connectDB();

    if (mongoose.connection.readyState !== 1) {
      console.error('[Seed] Database not connected. Check MONGODB_URI.');
      process.exit(1);
    }

    console.log('[Seed] Clearing existing collections...');
    await Promise.all([
      Appointment.deleteMany({}),
      Client.deleteMany({}),
      Service.deleteMany({}),
    ]);

    console.log('[Seed] Inserting sample services...');
    const insertedServices = await Service.insertMany(sampleServices);

    console.log('[Seed] Inserting sample clients...');
    const insertedClients = await Client.insertMany(sampleClients);

    console.log('[Seed] Generating sample appointments...');
    const now = new Date();

    // Helper for today's dates at specific hours
    const getTodayAt = (hour, minute = 0) => {
      const d = new Date(now);
      d.setHours(hour, minute, 0, 0);
      return d;
    };

    // Helper for past/future days
    const getDateOffset = (dayOffset, hour, minute = 0) => {
      const d = new Date(now);
      d.setDate(d.getDate() + dayOffset);
      d.setHours(hour, minute, 0, 0);
      return d;
    };

    const appointmentsData = [
      // Today appointments
      {
        client: insertedClients[0]._id,
        service: insertedServices[0]._id, // General Consultation (30m)
        staffName: 'Dr. Sarah Reed',
        appointmentDate: getTodayAt(9, 30),
        endTime: new Date(getTodayAt(9, 30).getTime() + 30 * 60 * 1000),
        status: 'Completed',
        notes: 'Routine checkup completed. Follow up in 6 months.',
      },
      {
        client: insertedClients[1]._id,
        service: insertedServices[4]._id, // Haircut & Styling (45m)
        staffName: 'Elena Rostova',
        appointmentDate: getTodayAt(11, 0),
        endTime: new Date(getTodayAt(11, 0).getTime() + 45 * 60 * 1000),
        status: 'Scheduled',
        notes: 'Client requested modern pompadour trim.',
      },
      {
        client: insertedClients[2]._id,
        service: insertedServices[2]._id, // Dental Cleaning (45m)
        staffName: 'Dr. Alex Miller',
        appointmentDate: getTodayAt(14, 0),
        endTime: new Date(getTodayAt(14, 0).getTime() + 45 * 60 * 1000),
        status: 'Scheduled',
        notes: 'Routine dental hygiene appointment.',
      },
      {
        client: insertedClients[3]._id,
        service: insertedServices[5]._id, // Deep Tissue Massage (60m)
        staffName: 'Michael Chang',
        appointmentDate: getTodayAt(16, 0),
        endTime: new Date(getTodayAt(16, 0).getTime() + 60 * 60 * 1000),
        status: 'Scheduled',
        notes: 'Focus on lower back and shoulder tension.',
      },
      // Past appointments
      {
        client: insertedClients[4]._id,
        service: insertedServices[1]._id, // Comprehensive Health Checkup (60m)
        staffName: 'Dr. Sarah Reed',
        appointmentDate: getDateOffset(-2, 10, 0),
        endTime: new Date(getDateOffset(-2, 10, 0).getTime() + 60 * 60 * 1000),
        status: 'Completed',
        notes: 'Full bloodwork and physical exam performed.',
      },
      {
        client: insertedClients[0]._id,
        service: insertedServices[6]._id, // Facial (60m)
        staffName: 'Elena Rostova',
        appointmentDate: getDateOffset(-4, 15, 0),
        endTime: new Date(getDateOffset(-4, 15, 0).getTime() + 60 * 60 * 1000),
        status: 'Cancelled',
        notes: 'Client had a scheduling conflict and cancelled 24 hours prior.',
      },
      // Upcoming appointments tomorrow
      {
        client: insertedClients[1]._id,
        service: insertedServices[3]._id, // Teeth Whitening (45m)
        staffName: 'Dr. Alex Miller',
        appointmentDate: getDateOffset(1, 10, 30),
        endTime: new Date(getDateOffset(1, 10, 30).getTime() + 45 * 60 * 1000),
        status: 'Scheduled',
        notes: 'Pre-whitening shade matched.',
      },
      {
        client: insertedClients[3]._id,
        service: insertedServices[7]._id, // Chiropractic (30m)
        staffName: 'Dr. Sarah Reed',
        appointmentDate: getDateOffset(2, 13, 0),
        endTime: new Date(getDateOffset(2, 13, 0).getTime() + 30 * 60 * 1000),
        status: 'Scheduled',
        notes: 'Post-marathon recovery session.',
      },
    ];

    await Appointment.insertMany(appointmentsData);

    console.log('--------------------------------------------------');
    console.log(`[Seed] Successfully seeded:`);
    console.log(`  - ${insertedServices.length} Services`);
    console.log(`  - ${insertedClients.length} Clients`);
    console.log(`  - ${appointmentsData.length} Appointments`);
    console.log('--------------------------------------------------');

    await closeDB();
    process.exit(0);
  } catch (error) {
    console.error('[Seed Error]:', error);
    process.exit(1);
  }
};

seedDatabase();
