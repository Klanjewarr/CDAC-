import express from 'express';
import mongoose from 'mongoose';

const router = express.Router();

// GET /api/health
router.get('/', (req, res) => {
  const dbState = mongoose.connection.readyState;
  const stateMap = {
    0: 'disconnected',
    1: 'connected',
    2: 'connecting',
    3: 'disconnecting',
  };

  const isHealthy = dbState === 1;
  const status = isHealthy ? 200 : 503;

  return res.status(status).json({
    status: isHealthy ? 'healthy' : 'unhealthy',
    timestamp: new Date().toISOString(),
    uptimeSeconds: Math.floor(process.uptime()),
    database: {
      state: stateMap[dbState] || 'unknown',
      connected: isHealthy,
    },
    environment: process.env.NODE_ENV || 'development',
  });
});

export default router;
