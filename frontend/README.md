# React + Vite Vendor Portal

This template provides a minimal setup to get React working in Vite with HMR.

## Getting Started

Run the frontend:

```sh
npm run dev
```

The app will start on `http://localhost:5174`.

The Spring Boot backend runs separately on `http://localhost:8081`. If either
port is already occupied, stop the process using it before starting the app;
Vite is configured to fail instead of silently switching frontend ports.

- Sign In and Sign Up work client-side with persistent session storage.
- The Vendor Dashboard displays overview, orders, products, inventory, earnings, and settings with local data persistence.

## Local API and Google Sign-In

The Vite development server proxies `/api` and `/uploads` to the backend at
`http://localhost:8081`. Start the Spring Boot backend before using features
that require the API.

For Google Sign-In, configure a Google OAuth 2.0 **Web application** client:

1. Add `http://localhost:5174` to its **Authorized JavaScript origins** in
   Google Cloud Console. If Vite starts on a different port, add that origin
   instead.
2. Set `VITE_GOOGLE_CLIENT_ID` in the frontend environment to that client ID.
3. Set `GOOGLE_CLIENT_ID` in the backend environment to the same client ID.

Google's origin allowlist is managed in Google Cloud Console and cannot be
changed by this application.
