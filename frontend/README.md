# Transactional E-Commerce Frontend

## 1. Project Overview

This is the frontend application for the Transactional E-Commerce project. It was developed using React, TypeScript, Vite, and React Bootstrap.
The frontend communicates with the Spring Boot REST API backend to provide user authentication, product browsing, shopping cart management, payment methods selection, and order checkout functionality.

## 2. Technologies Used

- React 19
- TypeScript
- Vite
- React Bootstrap
- Bootstrap 5
- React Router
- npm

## 3. Main Features

- User login and authentication.
- Session restoration.
- Product catalogue and inventory display.
- Shopping cart and quantity management.
- Credit Card and Bank Transfer payment methods selection.
- Order checkout and processing.
- Order confirmation with Québec GST and QST breakdown.
- Cart and payment selection persistence.
- Backend connection error handling.

## 4. Requirements

The following software is required:

- Node.js
- npm
- A running Spring Boot backend.
- A configured Microsoft SQL Server database.

## 5. Installation

Open a terminal in the `frontend` directory and execute:

```bash
npm install
```

This installs the dependencies listed in `package.json`.

## 6. Running the Application

Start the Vite development server:

```bash
npm run dev
```

Open the application in a browser:

`http://localhost:5173`

The Spring Boot backend must also be running at:

`http://localhost:8081`

The frontend uses the Vite proxy configuration to communicate with the backend REST API.

## 7. Production Build

To compile TypeScript and generate the production build, execute:

```bash
npm run build
```

The generated production files are placed in the `dist` directory.

## 8. Linting

To run ESLint and check the frontend source code, execute:

```bash
npm run lint
```