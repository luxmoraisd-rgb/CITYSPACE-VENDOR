import axiosClient from "./axiosClient";

const post = async (url, data, config) => (await axiosClient.post(url, data, config)).data;
export const API_ORIGIN = axiosClient.defaults.baseURL || "";

export const getPlayOverview = (vendorId, date) =>
  post("/api/play/dashboard/overview", { vendorId, date }, { suppressNotFoundLog: true });
export const getPlayBookings = (vendorId, date) =>
  post("/api/play/bookings/list", { vendorId, date }, { suppressNotFoundLog: true });
export const getPlayVenueProfile = (vendorId) =>
  post("/api/play/venue-profile/details", { vendorId }, { suppressNotFoundLog: true });
export const savePlayVenueProfile = (data) =>
  post("/api/play/venue-profile/update", data);
export const getPlayCourts = (vendorId) =>
  post("/api/play/courts/list", { vendorId }, { suppressNotFoundLog: true });
export const addPlayCourt = (data) => post("/api/play/courts/add", data);
export const updatePlayCourt = (data) => post("/api/play/courts/update", data);
export const deletePlayCourt = (data) => post("/api/play/courts/delete", data);
export const getPlayAmenitiesSafety = (vendorId) =>
  post("/api/play/amenities-safety/details", null, { params: { vendorId }, suppressNotFoundLog: true });
export const savePlayAmenitiesSafety = (data) =>
  post("/api/play/amenities-safety/update", data);
export const getPlayOperatingHours = (vendorId) =>
  post("/api/play/operating-hours/details", null, { params: { vendorId }, suppressNotFoundLog: true });
export const savePlayOperatingHours = (data) =>
  post("/api/play/operating-hours/update", data);
export const getPlayPolicies = (vendorId) =>
  post("/api/play/policies-faqs/details", { vendorId }, { suppressNotFoundLog: true });
export const savePlayPolicies = (data) => post("/api/play/policies-faqs/save", data);
export const getPlayTimeSlots = (vendorId, courtId) => post("/api/play/time-slots/list", { vendorId, courtId }, { suppressNotFoundLog: true });
export const addPlayTimeSlot = (data) => post("/api/play/time-slots/add", data);
export const updatePlayTimeSlot = (data) => post("/api/play/time-slots/update", data);
export const deletePlayTimeSlot = (data) => post("/api/play/time-slots/delete", data);
export const getPlayPhotos = (vendorId) => post("/api/play/photos/list", null, { params: { vendorId }, suppressNotFoundLog: true });
export const deletePlayPhoto = (photoId, vendorId) => post("/api/play/photos/delete", null, { params: { photoId, vendorId } });
export const uploadPlayPhotos = (vendorId, files) => {
  const form = new FormData();
  form.append("vendorId", vendorId);
  files.forEach((file) => form.append("files", file));
  return axiosClient.post("/api/play/photos/upload", form, { headers: { "Content-Type": "multipart/form-data" } }).then((response) => response.data);
};

