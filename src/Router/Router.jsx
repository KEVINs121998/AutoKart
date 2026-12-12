import { lazy, Suspense } from "react";
import { createBrowserRouter } from "react-router-dom";
import Layout from "../Common/Layout";
import AuthLayout from "../Common/AuthLayout";
import ProtectedRoute from "../Component/ProtectedRoute";

const page = (loadPage) => {
  const LazyPage = lazy(loadPage);
  return (
    <Suspense
      fallback={
        <div className="page-loader" role="status" aria-label="Loading page">
          <span className="spinner-border" aria-hidden="true" />
        </div>
      }
    >
      <LazyPage />
    </Suspense>
  );
};

const router = createBrowserRouter([
  {
    path: "/",
    element: <Layout />,
    children: [
      { path: "register", element: page(() => import("../Pages/Register")) },
      { path: "login", element: page(() => import("../Pages/Login")) },
      { index: true, element: page(() => import("../Pages/Home")) },
      { path: "cars", element: page(() => import("../Pages/Cars")) },
      { path: "cardetails/:id", element: page(() => import("../Pages/CarDetails")) },
      { path: "services", element: page(() => import("../Pages/Services")) },
      { path: "emi", element: page(() => import("../Pages/Emi")) },
      { path: "contact", element: page(() => import("../Pages/Contact")) },
      { path: "payment", element: page(() => import("../Pages/Payment")) },
      {
        path: "sell",
        element: (
          <ProtectedRoute role="user">
            {page(() => import("../Pages/SellCar"))}
          </ProtectedRoute>
        ),
      },
      {
        path: "inventory",
        element: (
          <ProtectedRoute role="user">
            {page(() => import("../Pages/Inventory"))}
          </ProtectedRoute>
        ),
      },
      {
        path: "profile",
        element: (
          <ProtectedRoute role="user">
            {page(() => import("../Pages/UserDashboard"))}
          </ProtectedRoute>
        ),
      },
    ],
  },
  {
    path: "/admin",
    element: <AuthLayout />,
    children: [
      {
        index: true,
        element: (
          <ProtectedRoute role="admin">
            {page(() => import("../Pages/Admin/AdminDashboard"))}
          </ProtectedRoute>
        ),
      },
      {
        path: "manage-cars",
        element: (
          <ProtectedRoute role="admin">
            {page(() => import("../Pages/Admin/ManageCars"))}
          </ProtectedRoute>
        ),
      },
      {
        path: "manage-users",
        element: (
          <ProtectedRoute role="admin">
            {page(() => import("../Pages/Admin/ManageUsers"))}
          </ProtectedRoute>
        ),
      },
      {
        path: "manage-bookings",
        element: (
          <ProtectedRoute role="admin">
            {page(() => import("../Pages/Admin/ManageBookings"))}
          </ProtectedRoute>
        ),
      },
      {
        path: "manage-sell",
        element: (
          <ProtectedRoute role="admin">
            {page(() => import("../Pages/Admin/ManageSellReuests"))}
          </ProtectedRoute>
        ),
      },
      {
        path: "manage-enquiries",
        element: (
          <ProtectedRoute role="admin">
            {page(() => import("../Pages/Admin/ManageEnquiries"))}
          </ProtectedRoute>
        ),
      },
    ],
  },
]);

export default router;
