import axiosClient from "./axiosClient";

const BASE = "/api/vendor/events";
const unwrap = (promise) => promise.then(({ data }) => data?.data ?? data);
const listParams = (vendorId, eventId) => ({ vendorId, ...(eventId ? { eventId } : {}) });
const recordParams = (vendorId, eventId, recordId) => ({ vendorId, eventId, ...(recordId ? { recordId } : {}) });
const multipart = (request, files = []) => {
  const form = new FormData();
  form.append("request", new Blob([JSON.stringify(request)], { type: "application/json" }));
  files.forEach((file) => form.append("files", file));
  return form;
};

export const getEventOverview = (vendorId) => unwrap(axiosClient.get(`${BASE}/overview/list`, { params: { vendorId }, suppressNotFoundLog: true }));
export const getEventBookings = (vendorId, eventId) => unwrap(axiosClient.get(`${BASE}/bookings/list`, { params: listParams(vendorId, eventId), suppressNotFoundLog: true }));
export const getEvents = (vendorId, eventId) => unwrap(axiosClient.get(`${BASE}/my-events/list`, { params: listParams(vendorId, eventId), suppressNotFoundLog: true }));
const multipartConfig = { headers: { "Content-Type": "multipart/form-data" } };
export const createEvent = (vendorId, request, files = []) => unwrap(axiosClient.post(`${BASE}/my-events/save`, multipart(request, files), { params: { vendorId }, ...multipartConfig }));
export const updateEvent = (vendorId, eventId, request, files = []) => unwrap(axiosClient.put(`${BASE}/my-events/save`, multipart(request, files), { params: { vendorId, eventId }, ...multipartConfig }));
export const deleteEvent = (vendorId, eventId) => unwrap(axiosClient.delete(`${BASE}/my-events/delete`, { params: { vendorId, eventId } }));

const resource = (name) => ({
  list: (vendorId, eventId) => unwrap(axiosClient.get(`${BASE}/${name}/list`, { params: listParams(vendorId, eventId), suppressNotFoundLog: true })),
  create: (vendorId, eventId, body) => unwrap(axiosClient.post(`${BASE}/${name}/save`, body, { params: recordParams(vendorId, eventId) })),
  update: (vendorId, eventId, recordId, body) => unwrap(axiosClient.put(`${BASE}/${name}/save`, body, { params: recordParams(vendorId, eventId, recordId) })),
  delete: (vendorId, eventId, recordId) => unwrap(axiosClient.delete(`${BASE}/${name}/delete`, { params: recordParams(vendorId, eventId, recordId) })),
});

const ticketCategories = resource("ticket-categories");
export const getEventTicketCategories = ticketCategories.list;
export const createEventTicketCategory = ticketCategories.create;
export const updateEventTicketCategory = ticketCategories.update;
export const deleteEventTicketCategory = ticketCategories.delete;

const slots = resource("slots");
export const getEventSlots = slots.list;
export const createEventSlot = slots.create;
export const updateEventSlot = slots.update;
export const deleteEventSlot = slots.delete;

export const getEventArtists = (vendorId, eventId) => unwrap(axiosClient.get(`${BASE}/artists/list`, { params: listParams(vendorId, eventId), suppressNotFoundLog: true }));
export const createEventArtist = (vendorId, eventId, request, files = []) => unwrap(axiosClient.post(`${BASE}/artists/save`, multipart(request, files), { params: recordParams(vendorId, eventId), ...multipartConfig }));
export const updateEventArtist = (vendorId, eventId, recordId, request, files = []) => unwrap(axiosClient.put(`${BASE}/artists/save`, multipart(request, files), { params: recordParams(vendorId, eventId, recordId), ...multipartConfig }));
export const deleteEventArtist = (vendorId, eventId, recordId) => unwrap(axiosClient.delete(`${BASE}/artists/delete`, { params: recordParams(vendorId, eventId, recordId) }));

export const getEventGuidelines = (vendorId, eventId) => unwrap(axiosClient.get(`${BASE}/guidelines/list`, { params: { vendorId, eventId }, suppressNotFoundLog: true }));
export const saveEventGuidelines = (vendorId, eventId, body) => unwrap(axiosClient.put(`${BASE}/guidelines/save`, body, { params: { vendorId, eventId } }));

const offers = resource("offers");
export const getEventOffers = offers.list;
export const createEventOffer = offers.create;
export const updateEventOffer = offers.update;
export const deleteEventOffer = offers.delete;

export const getEventPhotos = (vendorId, eventId) => unwrap(axiosClient.get(`${BASE}/photos/list`, { params: listParams(vendorId, eventId), suppressNotFoundLog: true }));
export const createEventPhotos = (vendorId, eventId, files) => {
  const form = new FormData();
  files.forEach((file) => form.append("files", file));
  return unwrap(axiosClient.post(`${BASE}/photos/save`, form, { params: recordParams(vendorId, eventId), ...multipartConfig }));
};
export const updateEventPhoto = (vendorId, eventId, recordId, files) => {
  const form = new FormData();
  files.forEach((file) => form.append("files", file));
  return unwrap(axiosClient.put(`${BASE}/photos/save`, form, { params: recordParams(vendorId, eventId, recordId), ...multipartConfig }));
};
export const deleteEventPhoto = (vendorId, eventId, recordId) => unwrap(axiosClient.delete(`${BASE}/photos/delete`, { params: recordParams(vendorId, eventId, recordId) }));
export const getEventSettings = (vendorId) => unwrap(axiosClient.get(`${BASE}/settings/list`, { params: { vendorId }, suppressNotFoundLog: true }));

const toEventCategoryFormData = (data) => {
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

export const getEventCategories = (vendorId) =>
  axiosClient.get(`/api/event-categories/vendor/${encodeURIComponent(vendorId)}`, { suppressNotFoundLog: true }).then((response) => response.data);
export const createEventCategory = (data) =>
  axiosClient.post("/api/event-categories", toEventCategoryFormData(data), multipartConfig).then((response) => response.data);
export const updateEventCategory = (categoryId, data) =>
  axiosClient.put(`/api/event-categories/${encodeURIComponent(categoryId)}`, toEventCategoryFormData(data), multipartConfig).then((response) => response.data);
export const deleteEventCategory = (categoryId) =>
  axiosClient.delete(`/api/event-categories/${encodeURIComponent(categoryId)}`).then((response) => response.data);
