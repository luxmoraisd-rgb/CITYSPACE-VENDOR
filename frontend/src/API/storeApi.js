import axiosClient from "./axiosClient";

export const API_ORIGIN = axiosClient.defaults.baseURL || "";

// Store Overview
export const getStoreOverview = (vendorId) =>
  axiosClient.get(`/api/store-overview/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

// Store Registration & Details
export const getStoreByVendorId = (vendorId) =>
  axiosClient.get(`/api/stores/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

export const createStore = (data) =>
  axiosClient.post("/api/stores", data).then((res) => res.data);

export const updateStore = (vendorId, data) =>
  axiosClient.put(`/api/stores/${encodeURIComponent(vendorId)}`, data).then((res) => res.data);

export const updateStoreDetails = (vendorId, data) =>
  axiosClient.put(`/api/vendor/profile/stores/${encodeURIComponent(vendorId)}`, data).then((res) => res.data);

// Store Orders
export const getStoreOrders = (vendorId) =>
  axiosClient.get(`/api/orders/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

export const createStoreOrder = (data) =>
  axiosClient.post("/api/orders", data).then((res) => res.data);

export const updateStoreOrder = (orderId, data) =>
  axiosClient.put(`/api/orders/${encodeURIComponent(orderId)}`, data).then((res) => res.data);

export const deleteStoreOrder = (orderId) =>
  axiosClient.delete(`/api/orders/${encodeURIComponent(orderId)}`).then((res) => res.data);

// Products
export const getStoreProducts = (vendorId) =>
  axiosClient.get(`/api/products/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

export const createStoreProduct = (data) =>
  axiosClient.post("/api/products", data).then((res) => res.data);

export const updateStoreProduct = (productId, data) =>
  axiosClient.put(`/api/products/${encodeURIComponent(productId)}`, data).then((res) => res.data);

export const deleteStoreProduct = (productId) =>
  axiosClient.delete(`/api/products/${encodeURIComponent(productId)}`).then((res) => res.data);

// Product Categories
export const getStoreCategories = (vendorId) =>
  axiosClient.get(`/api/product-categories/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

export const createStoreCategory = (data) =>
  axiosClient.post("/api/product-categories", data).then((res) => res.data);

export const updateStoreCategory = (categoryId, data) =>
  axiosClient.put(`/api/product-categories/${encodeURIComponent(categoryId)}`, data).then((res) => res.data);

export const deleteStoreCategory = (categoryId) =>
  axiosClient.delete(`/api/product-categories/${encodeURIComponent(categoryId)}`).then((res) => res.data);

// Store Hours
export const getStoreHours = (vendorId) =>
  axiosClient.get(`/api/store-hours/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

export const saveStoreHours = (vendorId, hoursList) =>
  axiosClient.post(`/api/store-hours/${encodeURIComponent(vendorId)}`, hoursList).then((res) => res.data);

export const deleteStoreHours = (vendorId) =>
  axiosClient.delete(`/api/store-hours/${encodeURIComponent(vendorId)}`).then((res) => res.data);

// Store Policies
export const getStorePolicies = (vendorId) =>
  axiosClient.get(`/api/store-policies/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

export const createStorePolicy = (data) =>
  axiosClient.post("/api/store-policies", data).then((res) => res.data);

export const updateStorePolicy = (policyId, data) =>
  axiosClient.put(`/api/store-policies/${encodeURIComponent(policyId)}`, data).then((res) => res.data);

export const deleteStorePolicy = (policyId) =>
  axiosClient.delete(`/api/store-policies/${encodeURIComponent(policyId)}`).then((res) => res.data);

// Store Offers
export const getStoreOffers = (vendorId) =>
  axiosClient.get(`/api/offers/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

export const createStoreOffer = (data) =>
  axiosClient.post("/api/offers", data).then((res) => res.data);

export const updateStoreOffer = (offerId, data) =>
  axiosClient.put(`/api/offers/${encodeURIComponent(offerId)}`, data).then((res) => res.data);

export const deleteStoreOffer = (offerId) =>
  axiosClient.delete(`/api/offers/${encodeURIComponent(offerId)}`).then((res) => res.data);

// Store Photos
export const getStorePhotos = (vendorId) =>
  axiosClient.get(`/api/store-photos/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((res) => res.data);

export const createStorePhoto = (data) =>
  axiosClient.post("/api/store-photos", data).then((res) => res.data);

export const uploadStorePhotos = (vendorId, photoType, files, displayOrder, status = "ACTIVE") => {
  const formData = new FormData();
  formData.append("vendorId", vendorId);
  formData.append("photoType", photoType);
  if (displayOrder !== undefined && displayOrder !== null) {
    formData.append("displayOrder", String(displayOrder));
  }
  if (status) {
    formData.append("status", status);
  }
  (files || []).forEach((file) => formData.append("files", file));
  return axiosClient.post("/api/store-photos", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  }).then((res) => res.data);
};

export const updateStorePhoto = (photoId, data) =>
  axiosClient.put(`/api/store-photos/${encodeURIComponent(photoId)}`, data).then((res) => res.data);

export const deleteStorePhoto = (photoId) =>
  axiosClient.delete(`/api/store-photos/${encodeURIComponent(photoId)}`).then((res) => res.data);
