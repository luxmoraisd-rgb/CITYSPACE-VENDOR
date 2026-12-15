import axiosClient from "./axiosClient";

export const API_ORIGIN = axiosClient.defaults.baseURL || "";
const vendorUrl = (path, vendorId) => `${path}?vendorId=${encodeURIComponent(vendorId)}`;

export const getDiningOverview = (vendorId, date) =>
  axiosClient.get("/api/vendor/dining-overview", { params: { vendorId, date }, suppressNotFoundLog: true }).then((response) => response.data);
export const getDiningBookings = (vendorId, date) =>
  axiosClient
    .get(
      date
        ? `/api/vendor/bookings/vendor/${encodeURIComponent(vendorId)}/date/${date}`
        : `/api/vendor/bookings/vendor/${encodeURIComponent(vendorId)}`,
      { suppressNotFoundLog: true }
    )
    .then((response) => response.data);
export const getDiningSettings = (vendorId) =>
  axiosClient.get("/api/vendor/dining-settings", { params: { vendorId }, suppressNotFoundLog: true }).then((response) => response.data);
export const getDiningProfile = (vendorId) =>
  axiosClient
    .get(`/api/vendor/profile/dining/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true })
    .then((response) => response.data || null);
export const saveDiningProfile = (vendorId, data) =>
  axiosClient.put(`/api/vendor/profile/dining/${encodeURIComponent(vendorId)}`, data).then((response) => response.data);

export const getDiningTables = (vendorId) =>
  axiosClient.get(vendorUrl("/api/vendor/tables", vendorId), { suppressNotFoundLog: true }).then((response) => response.data);
export const createDiningTable = (vendorId, data) =>
  axiosClient.post(vendorUrl("/api/vendor/tables", vendorId), data).then((response) => response.data);
export const updateDiningTable = (vendorId, tableId, data) =>
  axiosClient.put(vendorUrl(`/api/vendor/table/${encodeURIComponent(tableId)}`, vendorId), data).then((response) => response.data);
export const deleteDiningTable = (vendorId, tableId) =>
  axiosClient.delete(vendorUrl(`/api/vendor/table/${encodeURIComponent(tableId)}`, vendorId)).then((response) => response.data);

export const getDiningDetails = (vendorId) =>
  axiosClient
    .get(vendorUrl("/api/vendor/restaurant-details", vendorId), { suppressNotFoundLog: true })
    .then((response) => response.data || null);
export const createDiningDetails = (vendorId, data) =>
  axiosClient.post(vendorUrl("/api/vendor/registerrestaurant-details", vendorId), data).then((response) => response.data);
export const updateDiningDetails = (vendorId, data) =>
  axiosClient.put(vendorUrl("/api/vendor/updaterestaurant-details", vendorId), data).then((response) => response.data);

export const getDiningOpeningHours = (vendorId) =>
  axiosClient.get(vendorUrl("/api/vendor/opening-hours", vendorId), { suppressNotFoundLog: true }).then((response) => response.data);
export const saveDiningOpeningHours = (vendorId, data) =>
  axiosClient.post(vendorUrl("/api/vendor/opening-hours", vendorId), data).then((response) => response.data);

export const getDiningSlots = (vendorId) =>
  axiosClient.get(vendorUrl("/api/vendor/dining-slots", vendorId), { suppressNotFoundLog: true }).then((response) => response.data);
export const createDiningSlot = (vendorId, data) =>
  axiosClient.post(vendorUrl("/api/vendor/dining-slots", vendorId), data).then((response) => response.data);
export const updateDiningSlot = (vendorId, slotId, data) =>
  axiosClient.put(vendorUrl(`/api/vendor/dining-slots/${encodeURIComponent(slotId)}`, vendorId), data).then((response) => response.data);
export const deleteDiningSlot = (vendorId, slotId) =>
  axiosClient.delete(vendorUrl(`/api/vendor/dining-slots/${encodeURIComponent(slotId)}`, vendorId)).then((response) => response.data);

export const getDiningOffers = (vendorId) =>
  axiosClient.get("/api/vendor/offers", { params: { vendorId }, suppressNotFoundLog: true }).then((response) => response.data);
export const getDiningEvents = (vendorId) =>
  axiosClient.get(`/api/vendor/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((response) => response.data);
export const createDiningEvent = (data) =>
  axiosClient.post("/api/vendor/save", data).then((response) => response.data);
export const createDiningOffer = (vendorId, data) =>
  axiosClient.post("/api/vendor/offer", data, { params: { vendorId } }).then((response) => response.data);
export const updateDiningOffer = (vendorId, offerId, data) =>
  axiosClient.put(`/api/vendor/offer/${encodeURIComponent(offerId)}`, data, { params: { vendorId } }).then((response) => response.data);
export const deleteDiningOffer = (vendorId, offerId) =>
  axiosClient.delete(`/api/vendor/offer/${encodeURIComponent(offerId)}`, { params: { vendorId } }).then((response) => response.data);

export const getDiningMenuImages = (vendorId) =>
  axiosClient
    .get("/api/vendor/menu-images", { params: { vendorId }, suppressNotFoundLog: true })
    .then((response) => response.data || { vendorId, menuImages: [] });
export const deleteDiningMenuImage = (vendorId, imagePath) =>
  axiosClient.delete("/api/vendor/menu-images", { params: { vendorId, imagePath } }).then((response) => response.data);
export const uploadDiningMenuImages = (vendorId, files) => {
  const form = new FormData();
  files.forEach((file) => form.append("files", file));
  return axiosClient.patch("/api/vendor/menu-images", form, {
    params: { vendorId },
    headers: { "Content-Type": "multipart/form-data" },
  }).then((response) => response.data);
};

const toDiningCategoryFormData = (data) => {
  if (data instanceof FormData) return data;
  const form = new FormData();
  if (data?.vendorId != null) form.append("vendorId", String(data.vendorId));
  if (data?.name != null) form.append("name", String(data.name));
  if (data?.description != null) form.append("description", String(data.description));
  if (data?.location != null) form.append("location", String(data.location));
  if (data?.status != null) form.append("status", String(data.status));
  if (data?.image instanceof Blob) form.append("image", data.image);
  return form;
};

export const getDiningCategories = (vendorId) =>
  axiosClient.get(`/api/dining-categories/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((response) => response.data);
export const createDiningCategory = (data) =>
  axiosClient.post("/api/dining-categories", toDiningCategoryFormData(data), {
    headers: { "Content-Type": "multipart/form-data" },
  }).then((response) => response.data);
export const updateDiningCategory = (categoryId, data) =>
  axiosClient.put(`/api/dining-categories/${encodeURIComponent(categoryId)}`, toDiningCategoryFormData(data), {
    headers: { "Content-Type": "multipart/form-data" },
  }).then((response) => response.data);
export const deleteDiningCategory = (categoryId) =>
  axiosClient.delete(`/api/dining-categories/${encodeURIComponent(categoryId)}`).then((response) => response.data);
