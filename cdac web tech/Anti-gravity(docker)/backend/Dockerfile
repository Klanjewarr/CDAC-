# Multi-stage production build for Node.js backend
FROM node:20-alpine AS base

# Install curl/wget for healthchecks and dependencies
RUN apk add --no-cache curl

WORKDIR /usr/src/app

# Copy dependency manifests
COPY package*.json ./

# Install only production dependencies
RUN npm ci --only=production && npm cache clean --force

# Copy application source code
COPY . .

# Create non-root user and set permissions
RUN addgroup -S appgroup && adduser -S appuser -G appgroup && \
    chown -R appuser:appgroup /usr/src/app

USER appuser

ENV NODE_ENV=production
ENV PORT=5000

EXPOSE 5000

# Docker Healthcheck targeting /api/health
HEALTHCHECK --interval=30s --timeout=10s --start-period=15s --retries=3 \
  CMD curl -f http://localhost:5000/api/health || exit 1

CMD ["node", "src/server.js"]
