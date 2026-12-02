import mongoose from 'mongoose';

let isConnecting = false;

export const connectDB = async (retryCount = 5, retryDelayMs = 3000) => {
  if (mongoose.connection.readyState === 1) {
    return;
  }

  const mongoUri = process.env.MONGODB_URI;

  if (!mongoUri) {
    console.error('CRITICAL: MONGODB_URI environment variable is not defined.');
    return;
  }

  isConnecting = true;

  for (let attempt = 1; attempt <= retryCount; attempt++) {
    try {
      console.log(`[MongoDB] Connecting to database (Attempt ${attempt}/${retryCount})...`);
      await mongoose.connect(mongoUri, {
        serverSelectionTimeoutMS: 5000,
        socketTimeoutMS: 45000,
      });
      console.log('[MongoDB] Connected successfully to MongoDB Atlas.');
      isConnecting = false;
      return;
    } catch (error) {
      console.error(`[MongoDB] Connection attempt ${attempt} failed: ${error.message}`);
      if (attempt < retryCount) {
        console.log(`[MongoDB] Retrying in ${retryDelayMs / 1000} seconds...`);
        await new Promise((resolve) => setTimeout(resolve, retryDelayMs));
      } else {
        console.error('[MongoDB] All connection attempts failed.');
        isConnecting = false;
      }
    }
  }
};

mongoose.connection.on('disconnected', () => {
  console.warn('[MongoDB] Lost connection to MongoDB.');
});

mongoose.connection.on('reconnected', () => {
  console.log('[MongoDB] Reconnected to MongoDB.');
});

mongoose.connection.on('error', (err) => {
  console.error('[MongoDB] Connection error:', err.message);
});

export const closeDB = async () => {
  try {
    await mongoose.connection.close(false);
    console.log('[MongoDB] Connection closed through app termination.');
  } catch (err) {
    console.error('[MongoDB] Error during connection closure:', err.message);
  }
};
