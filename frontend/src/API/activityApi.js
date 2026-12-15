import axiosClient from "./axiosClient";

const unwrap = (response) => response.data;

export const createActivity = (payload) => axiosClient.post("/api/activities/add", payload).then(unwrap);
export const getActivity = (activityId) => axiosClient.get(`/api/activities/add/${encodeURIComponent(activityId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const getActivitiesByVendor = (vendorId) => axiosClient.get(`/api/activities/add/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const updateActivity = (activityId, payload) => axiosClient.put(`/api/activities/add/${encodeURIComponent(activityId)}`, payload).then(unwrap);
export const deleteActivity = (activityId) => axiosClient.delete(`/api/activities/add/${encodeURIComponent(activityId)}`).then(unwrap);
export const getAllActivityListings = () => axiosClient.get("/api/activities/listing").then(unwrap);
export const searchActivityListings = (payload) => axiosClient.post("/api/activities/listing/search", payload).then(unwrap);
export const getAllActivityTicketCategories = () => axiosClient.get("/api/activities/ticket-categories").then(unwrap);
export const getActivityTicketCategories = (activityId) => axiosClient.get(`/api/activities/ticket-categories/activity/${encodeURIComponent(activityId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const createActivityTicketCategory = (payload) => axiosClient.post("/api/activities/ticket-categories", payload).then(unwrap);
export const updateActivityTicketCategory = (id, payload) => axiosClient.put(`/api/activities/ticket-categories/${encodeURIComponent(id)}`, payload).then(unwrap);
export const deleteActivityTicketCategory = (id) => axiosClient.delete(`/api/activities/ticket-categories/${encodeURIComponent(id)}`).then(unwrap);
export const createActivitySlot = (payload) => axiosClient.post("/api/activities/slots", payload).then(unwrap);
export const getActivitySlots = (activityId) => axiosClient.get(`/api/activities/slots/activity/${encodeURIComponent(activityId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const getActivitySlotById = (slotId) => axiosClient.get(`/api/activities/slots/${encodeURIComponent(slotId)}`).then(unwrap);
export const updateActivitySlot = (slotId, payload) => axiosClient.put(`/api/activities/slots/${encodeURIComponent(slotId)}`, payload).then(unwrap);
export const deleteActivitySlot = (slotId) => axiosClient.delete(`/api/activities/slots/${encodeURIComponent(slotId)}`).then(unwrap);
export const saveActivityPolicies = (payload) => axiosClient.post("/api/activities/policies/save", payload).then(unwrap);
export const getActivityPolicies = (activityId) => axiosClient.get(`/api/activities/policies/${encodeURIComponent(activityId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const createActivityOffer = (payload) => axiosClient.post("/api/activities/offers", payload).then(unwrap);
export const getActivityOffers = (activityId) => axiosClient.get(`/api/activities/offers/activity/${encodeURIComponent(activityId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const getActivityOfferById = (offerId) => axiosClient.get(`/api/activities/offers/${offerId}`).then(unwrap);
export const updateActivityOffer = (offerId, payload) => axiosClient.put(`/api/activities/offers/${offerId}`, payload).then(unwrap);
export const deleteActivityOffer = (offerId) => axiosClient.delete(`/api/activities/offers/${offerId}`).then(unwrap);
export const createActivityImage = (payload) => axiosClient.post("/api/activities/images", payload).then(unwrap);
export const uploadActivityImages = (activityId, files) => {
  const formData = new FormData();
  formData.append("activityId", activityId);
  (files || []).forEach((file) => formData.append("files", file));
  return axiosClient.post("/api/activities/images/upload", formData, {
    headers: { "Content-Type": "multipart/form-data" },
  }).then(unwrap);
};
export const getActivityImages = (activityId) => axiosClient.get(`/api/activities/images/activity/${encodeURIComponent(activityId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const getActivityImageById = (imageId) => axiosClient.get(`/api/activities/images/${imageId}`, { suppressNotFoundLog: true }).then(unwrap);
export const deleteActivityImage = (imageId) => axiosClient.delete(`/api/activities/images/${imageId}`).then(unwrap);
export const getActivityWorkingHours = (activityId) => axiosClient.get(`/api/activities/working-hours/${encodeURIComponent(activityId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const saveActivityWorkingHours = (activityId, payload) => axiosClient.post(`/api/activities/working-hours/${encodeURIComponent(activityId)}`, payload).then(unwrap);
export const getAllActivityBookings = () => axiosClient.get("/api/activities/bookings", { suppressNotFoundLog: true }).then(unwrap);
export const getActivityBookings = (activityId) => axiosClient.post("/api/activities/bookings/search", { activityId }, { suppressNotFoundLog: true }).then(unwrap);
export const getActivityBookingsByVendor = (vendorId) => axiosClient.get(`/api/activities/bookings/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then(unwrap);
export const getAllActivityOverviews = () => axiosClient.get("/api/activities/overview", { suppressNotFoundLog: true }).then(unwrap);
export const getActivityOverview = (activityId) => axiosClient.post("/api/activities/overview/search", { activityId }, { suppressNotFoundLog: true }).then(unwrap);
export const getActivitySettings = (vendorCategoryId) => axiosClient.get(`/api/activities/settings/${vendorCategoryId}`, { suppressNotFoundLog: true }).then(unwrap);
export const saveActivityProfile = (vendorId, payload) => axiosClient.put(`/api/vendor/profile/activities/${encodeURIComponent(vendorId)}`, payload).then(unwrap);

