# jBilling Angular Frontend - Setup Guide

## Components Created

### Customer Module (Complete CRUD)
- **CustomerListComponent** - List all customers with search/filter
- **CustomerEditComponent** - Create/Edit customer with full form
- **CustomerShowComponent** - View customer details

### Mediation Module
- **MediationListComponent** - List all mediation processes
- **MediationUploadComponent** - Upload CDR files for processing

### Notification Module
- **NotificationListComponent** - List all notifications
- **NotificationSendComponent** - Send new notifications

## Routes Configured

```
/customers              → Customer List
/customers/new          → Create New Customer
/customers/:id          → View Customer Details
/customers/:id/edit     → Edit Customer
/mediation              → Mediation Process List
/mediation/upload       → Upload CDR File
/notifications          → Notification List
/notifications/send     → Send Notification
```

## Prerequisites

1. Node.js 18+ and npm
2. Angular CLI 17

```bash
npm install -g @angular/cli@17
```

## Installation

```bash
cd frontend
npm install
```

## Running the Application

### Development Server
```bash
npm start
# or
ng serve
```

Access at: http://localhost:4200

### Production Build
```bash
npm run build
# or
ng build --configuration production
```

## Backend Services Required

Ensure these services are running:

1. **API Gateway** - http://localhost:8080
2. **Customer Service** - http://localhost:8081
3. **Mediation Service** - http://localhost:8082
4. **Notification Service** - http://localhost:8083
5. **Eureka Server** - http://localhost:8761

## Quick Start All Services

```bash
# From microservices root directory
start-all-services.bat
```

## Features Implemented

### Customer Management
✅ List customers with pagination
✅ Create new customer
✅ Edit existing customer
✅ View customer details
✅ Delete customer
✅ Contact information
✅ Account settings (credit limit, auto-recharge)

### Mediation
✅ List mediation processes
✅ Upload CDR files
✅ View process status
✅ Track records processed
✅ Error count display

### Notifications
✅ List all notifications
✅ Send new notifications
✅ Email/SMS support
✅ Template-based messages
✅ Status tracking (SENT/PENDING/FAILED)

## Navigation Structure

```
Header
├── Customers
├── Orders (placeholder)
├── Invoices (placeholder)
├── Payments (placeholder)
├── Mediation
├── Notifications
├── Products (placeholder)
├── Reports (placeholder)
└── Configuration (placeholder)
```

## File Structure

```
frontend/src/app/
├── customer/
│   ├── customer-list.component.ts/html/css
│   ├── customer-edit.component.ts/html/css
│   └── customer-show.component.ts/html/css
├── mediation/
│   ├── mediation-list.component.ts/html/css
│   └── mediation-upload.component.ts/html/css
├── notification/
│   ├── notification-list.component.ts/html/css
│   └── notification-send.component.ts/html/css
├── services/
│   ├── customer.service.ts
│   ├── mediation.service.ts
│   └── notification.service.ts
├── app.component.ts/html/css
└── app.module.ts
```

## API Endpoints Used

### Customer Service
- GET    /api/customers
- GET    /api/customers/{id}
- POST   /api/customers
- PUT    /api/customers/{id}
- DELETE /api/customers/{id}

### Mediation Service
- GET    /api/mediation/processes
- POST   /api/mediation/process/{configId}
- GET    /api/mediation/process/{id}

### Notification Service
- GET    /api/notifications
- GET    /api/notifications/{id}
- POST   /api/notifications/send
- DELETE /api/notifications/{id}

## Troubleshooting

### CORS Issues
If you see CORS errors, ensure API Gateway has CORS configured:

```java
@Bean
public CorsWebFilter corsFilter() {
    CorsConfiguration config = new CorsConfiguration();
    config.addAllowedOrigin("http://localhost:4200");
    config.addAllowedMethod("*");
    config.addAllowedHeader("*");
    // ... rest of config
}
```

### Service Not Found
Check Eureka dashboard: http://localhost:8761

All services should be registered.

### Database Connection
Ensure PostgreSQL is running and jbilling_test database exists.

## Next Steps

To achieve full parity with jBilling GSP, implement:

1. **Orders Module** (10+ components)
2. **Invoices Module** (8+ components)
3. **Payments Module** (8+ components)
4. **Products Module** (12+ components)
5. **Reports Module** (10+ components)
6. **Configuration Module** (15+ components)

## Development Notes

- All components follow Angular best practices
- Reactive forms for complex forms
- Template-driven forms for simple forms
- Services use HttpClient with Observables
- Error handling implemented
- Loading states managed
- Success/Error messages displayed

## Testing

```bash
# Unit tests
ng test

# E2E tests
ng e2e
```

## Build for Production

```bash
ng build --configuration production
```

Output in `dist/` directory, ready for deployment to:
- AWS S3 + CloudFront
- Nginx
- Apache
- Any static hosting

## Support

For issues or questions:
- Check console (F12) for errors
- Verify backend services are running
- Check network tab for API calls
- Review this README

---

**Status**: Customer, Mediation, and Notification modules complete with like-to-like navigation.
