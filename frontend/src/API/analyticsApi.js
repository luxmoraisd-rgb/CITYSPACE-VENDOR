import axiosClient from "./axiosClient";

export const getAnalyticsVendorId = () =>
  sessionStorage.getItem("cityspaceVendorId") ||
  localStorage.getItem("cityspaceVendorId") ||
  sessionStorage.getItem("memberProfileId") ||
  localStorage.getItem("memberProfileId") ||
  "";

export const getRevenue = (vendorId, period = "6months") => {
  return axiosClient.get("/api/vendor/analytics/revenue", {
    params: { vendorId, period },
    suppressNotFoundLog: true,
  }).then((response) => response.data);
};

export const getBookings = (vendorId, period = "monthly") => {
  return axiosClient.get("/api/vendor/analytics/bookings", {
    params: { vendorId, period },
    suppressNotFoundLog: true,
  }).then((response) => response.data);
};

export const getCustomerGrowth = (vendorId, period = "monthly") => {
  return axiosClient.get("/api/vendor/analytics/customers", {
    params: { vendorId, period },
    suppressNotFoundLog: true,
  }).then((response) => response.data);
};