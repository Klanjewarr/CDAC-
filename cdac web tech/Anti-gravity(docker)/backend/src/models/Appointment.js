import mongoose from 'mongoose';

const appointmentSchema = new mongoose.Schema(
  {
    client: {
      type: mongoose.Schema.Types.ObjectId,
      ref: 'Client',
      required: [true, 'Client reference is required'],
    },
    service: {
      type: mongoose.Schema.Types.ObjectId,
      ref: 'Service',
      required: [true, 'Service reference is required'],
    },
    staffName: {
      type: String,
      required: [true, 'Staff name is required'],
      trim: true,
      default: 'General Staff',
      maxlength: [100, 'Staff name cannot exceed 100 characters'],
    },
    appointmentDate: {
      type: Date,
      required: [true, 'Appointment start date & time is required'],
    },
    endTime: {
      type: Date,
      required: [true, 'End time is required'],
    },
    status: {
      type: String,
      enum: {
        values: ['Scheduled', 'Completed', 'Cancelled', 'No-Show'],
        message: '{VALUE} is not a valid appointment status',
      },
      default: 'Scheduled',
    },
    notes: {
      type: String,
      trim: true,
      default: '',
      maxlength: [1000, 'Notes cannot exceed 1000 characters'],
    },
  },
  {
    timestamps: true,
  }
);

// Indexes for fast lookups and overlap prevention queries
appointmentSchema.index({ staffName: 1, appointmentDate: 1, endTime: 1 });
appointmentSchema.index({ client: 1, appointmentDate: -1 });
appointmentSchema.index({ status: 1, appointmentDate: 1 });

export const Appointment = mongoose.model('Appointment', appointmentSchema);
