# Angular Frontend - Quick Start

## Prerequisites
- Node.js 18+ installed
- npm installed

## Run Angular App

### Option 1: Using Script (Easiest)
```bash
cd frontend
run-frontend.bat
```

### Option 2: Manual Steps
```bash
cd frontend

# Install dependencies (first time only)
npm install

# Start development server
npm start
```

## Access Application
- Frontend: http://localhost:4200
- API Gateway: http://localhost:8080 (must be running)

## Build for Production
```bash
npm run build
```
Output will be in `dist/jbilling-frontend/`

## Troubleshooting

### Port 4200 already in use
```bash
# Windows
netstat -ano | findstr :4200
taskkill /PID <PID> /F
```

### Module not found errors
```bash
npm install
```

### API connection errors
- Ensure API Gateway is running on port 8080
- Check `src/environments/environment.ts` for correct API URL
