#!/usr/bin/env bash
# =============================================================================
# Production Deployment Automation Script for AWS EC2 (Ubuntu 24.04 LTS)
# Application: Appointment & Booking Scheduler (React + Express + MongoDB Atlas)
# =============================================================================

set -e # Exit immediately on error

echo "====================================================================="
echo "   Starting AWS EC2 Deployment: Appointment & Booking Scheduler"
echo "====================================================================="

# Step 1: Update System Packages
echo "[1/6] Updating system packages..."
sudo apt-get update -y && sudo apt-get upgrade -y
sudo apt-get install -y ca-certificates curl gnupg lsb-release git ufw

# Step 2: Install Docker and Docker Compose Plugin
if ! command -v docker &> /dev/null; then
    echo "[2/6] Installing Docker Engine & Docker Compose Plugin..."
    sudo install -m 0755 -d /etc/apt/keyrings
    curl -fsSL https://download.docker.com/linux/ubuntu/gpg | sudo gpg --dearmor -o /etc/apt/keyrings/docker.gpg
    sudo chmod a+r /etc/apt/keyrings/docker.gpg

    echo \
      "deb [arch=$(dpkg --print-architecture) signed-by=/etc/apt/keyrings/docker.gpg] https://download.docker.com/linux/ubuntu \
      $(lsb_release -cs) stable" | sudo tee /etc/apt/sources.list.d/docker.list > /dev/null

    sudo apt-get update -y
    sudo apt-get install -y docker-ce docker-ce-cli containerd.io docker-buildx-plugin docker-compose-plugin

    # Enable and start Docker service
    sudo systemctl enable docker
    sudo systemctl start docker

    # Add current user to docker group to avoid requiring sudo
    sudo usermod -aG docker "$USER"
    echo "Docker installed successfully."
else
    echo "[2/6] Docker is already installed."
fi

# Step 3: Configure Firewall (UFW)
echo "[3/6] Configuring Ubuntu UFW firewall..."
sudo ufw allow 22/tcp   # SSH
sudo ufw allow 80/tcp   # HTTP
sudo ufw allow 443/tcp  # HTTPS
sudo ufw --force enable

# Step 4: Validate Environment Variables File
echo "[4/6] Checking .env configuration..."
if [ ! -f ".env" ]; then
    if [ -f ".env.example" ]; then
        echo "Creating .env from .env.example..."
        cp .env.example .env
        echo "IMPORTANT: Please edit .env with your MongoDB Atlas connection string before continuing."
    else
        echo "Error: Neither .env nor .env.example found. Aborting."
        exit 1
    fi
fi

# Step 5: Stop Existing Containers and Rebuild
echo "[5/6] Building and running Docker containers via Docker Compose..."
sudo docker compose down --remove-orphans || true
sudo docker compose pull || true
sudo docker compose up -d --build

# Step 6: Verify Container Health
echo "[6/6] Verifying container health..."
sleep 10
sudo docker compose ps

echo "====================================================================="
echo "   Deployment Complete!"
echo "   Access your scheduler at: http://$(curl -s http://checkip.amazonaws.com || echo 'YOUR_EC2_PUBLIC_IP')"
echo "====================================================================="
