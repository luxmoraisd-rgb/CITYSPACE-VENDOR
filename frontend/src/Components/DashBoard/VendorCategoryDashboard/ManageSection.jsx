import { useEffect, useId, useRef, useState } from "react";
import { Plus, Pencil, Trash2, X, Upload, Sunrise, Sunset, Check, MapPin, LoaderCircle, CalendarDays, Clock3 } from "lucide-react";
import "./ManageSection.css";
import LocationPickerModal, { DINING_CATEGORY_LOCATIONS } from "./LocationPickerModal";
import CalendarDatePicker from "./CalendarDatePicker";
import {
  addPlayCourt, addPlayTimeSlot, API_ORIGIN, deletePlayCourt, deletePlayPhoto, deletePlayTimeSlot,
  getPlayAmenitiesSafety, getPlayCourts, getPlayOperatingHours, getPlayPhotos,
  getPlayPolicies, getPlayTimeSlots, getPlayVenueProfile,
  savePlayAmenitiesSafety, savePlayOperatingHours, savePlayPolicies,
  savePlayVenueProfile, updatePlayCourt, updatePlayTimeSlot, uploadPlayPhotos,
} from "../../../API/playApi";
import {
  API_ORIGIN as DINING_API_ORIGIN, createDiningCategory, createDiningDetails, createDiningEvent, createDiningOffer, createDiningSlot, deleteDiningCategory, deleteDiningMenuImage, deleteDiningSlot, getDiningEvents,
  createDiningTable, deleteDiningOffer, deleteDiningTable, getDiningCategories, getDiningDetails,
  getDiningMenuImages, getDiningOffers, getDiningOpeningHours, getDiningSlots, getDiningTables,
  getDiningProfile, saveDiningProfile, saveDiningOpeningHours, updateDiningCategory, updateDiningDetails, updateDiningOffer,
  updateDiningSlot, updateDiningTable, uploadDiningMenuImages,
} from "../../../API/diningApi";
import {
  createEvent, createEventArtist, createEventCategory, createEventOffer, createEventPhotos, createEventSlot,
  createEventTicketCategory, deleteEvent, deleteEventArtist, deleteEventCategory, deleteEventOffer, deleteEventPhoto,
  deleteEventSlot, deleteEventTicketCategory, getEventArtists, getEventCategories, getEventGuidelines,
  getEventOffers, getEventPhotos, getEventSlots, getEventTicketCategories, getEvents,
  saveEventGuidelines, updateEvent, updateEventArtist, updateEventCategory, updateEventOffer,
  updateEventSlot, updateEventTicketCategory,
} from "../../../API/eventApi";
import {
  createActivity, createActivityImage, createActivityOffer, createActivitySlot, createActivityTicketCategory,
  deleteActivity, deleteActivityImage, deleteActivityOffer, deleteActivitySlot, deleteActivityTicketCategory,
  getActivitiesByVendor, getActivity, getActivityImages, getActivityOffers, getActivityPolicies,
  getActivitySlots, getActivityTicketCategories, getActivityWorkingHours, saveActivityPolicies,
  saveActivityWorkingHours, updateActivity, updateActivityOffer, updateActivitySlot, updateActivityTicketCategory,
  uploadActivityImages,
} from "../../../API/activityApi";
import {
  createStore, createStoreCategory, createStoreOffer, createStorePolicy, createStoreProduct,
  deleteStoreCategory, deleteStoreOffer, deleteStorePhoto, deleteStoreProduct,
  getStoreByVendorId, getStoreCategories, getStoreHours, getStoreOffers, getStorePhotos,
  getStorePolicies, getStoreProducts, saveStoreHours, updateStore, updateStoreCategory, updateStoreDetails,
  updateStoreOffer, updateStorePolicy, updateStoreProduct, uploadStorePhotos,
} from "../../../API/storeApi";
import {
  acceptEventAgeLimitInput,
  acceptEventDurationInput,
  acceptFourDigitISODateInput,
  formatEventDurationHours,
  formatEventDateForDisplay,
  isValidISODate,
  parseEventDurationMinutes,
  validateEventForSave,
} from "./eventFieldValidation";

const DAYS = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
const PLAY_VENUE_PHOTO_SCOPE = "venue";
const STORE_GALLERY_PHOTO_SCOPE = "gallery";
const DEFAULT_DINING_CUISINES = ["South Indian", "North Indian", "Chettinad", "Chinese", "Italian", "Seafood", "Desserts"];
const DEFAULT_DINING_FOOD_PREFERENCES = ["Veg", "Non-veg", "Veg & Non-veg"];
const DEFAULT_DINING_FACILITIES = ["Air conditioning", "Parking", "Wi-Fi", "Live music", "Kids area", "Valet", "Home delivery", "Takeaway"];

const parseDiningArray = (value, fallback) => {
  if (Array.isArray(value)) return value.length ? value : fallback;
  if (typeof value === "string" && value.trim()) {
    try {
      const parsed = JSON.parse(value);
      if (Array.isArray(parsed) && parsed.length) return parsed;
    } catch {
      const split = value.split(",").map((s) => s.trim()).filter(Boolean);
      if (split.length) return split;
    }
  }
  return fallback;
};

const ensureDiningRestaurantDetails = async (vendorId, profileHint = null) => {
  let existingDetails = null;
  try {
    existingDetails = await getDiningDetails(vendorId);
  } catch (error) {
    if (error.response?.status !== 404) throw error;
  }
  if (existingDetails?.detailsId || existingDetails?.id) {
    return existingDetails;
  }

  const profile = profileHint || (await getDiningProfile(vendorId).catch(() => null)) || {};
  const cuisine = parseDiningArray(profile.cuisineTypes, ["Multi-cuisine"]);
  const facilities = parseDiningArray(profile.diningServices, ["Dine-in"]);
  try {
    return await createDiningDetails(vendorId, { cuisine, facilities });
  } catch (error) {
    if (error.response?.status === 409) {
      return getDiningDetails(vendorId);
    }
    throw error;
  }
};

const resolveDiningListingEventId = async (vendorId, preferredEventId) => {
  let events = await getDiningEvents(vendorId).catch(() => []);
  if (!Array.isArray(events)) events = [];
  if (preferredEventId && events.some((item) => item?.id === preferredEventId)) {
    return preferredEventId;
  }
  const existing =
    events.find((item) => String(item?.id || "").startsWith("CSDIN") || String(item?.id || "").startsWith("DIN_")) ||
    events[0];
  if (existing?.id) return existing.id;

  const profile = (await getDiningProfile(vendorId).catch(() => null)) || {};
  await createDiningEvent({
    vendorId,
    eventName: profile.restaurantName || "Dining Venue",
    eventLocation: profile.restaurantAddress || profile.city || "City",
    eventDescription: profile.businessDescription || "Dining experience",
    eventStatus: "ACTIVE",
    categoryName: "Dining",
  });
  let refreshed = await getDiningEvents(vendorId).catch(() => []);
  if (!Array.isArray(refreshed)) refreshed = [];
  if (refreshed[0]?.id) return refreshed[0].id;
  throw new Error("Could not find or create a dining listing for this vendor.");
};
const formatDateYYYYMMDD = (value, fallback = "") => {
  if (Array.isArray(value) && value.length >= 3) {
    return `${String(value[0]).padStart(4, "0")}-${String(value[1]).padStart(2, "0")}-${String(value[2]).padStart(2, "0")}`;
  }
  const str = String(value || "").trim();
  if (!str) return fallback;
  const commaMatch = str.match(/^(\d{4}),\s*(\d{1,2}),\s*(\d{1,2})/);
  if (commaMatch) {
    return `${commaMatch[1]}-${commaMatch[2].padStart(2, "0")}-${commaMatch[3].padStart(2, "0")}`;
  }
  const isoMatch = str.match(/^(\d{4})-(\d{1,2})-(\d{1,2})/);
  if (isoMatch) {
    return `${isoMatch[1]}-${isoMatch[2].padStart(2, "0")}-${isoMatch[3].padStart(2, "0")}`;
  }
  return fallback;
};
const getTodayLocalDate = () => {
  const today = new Date();
  const month = String(today.getMonth() + 1).padStart(2, "0");
  const day = String(today.getDate()).padStart(2, "0");
  return `${today.getFullYear()}-${month}-${day}`;
};
const formatTimeHHMM = (value, fallback = "") => {
  if (Array.isArray(value) && value.length >= 2) {
    return `${String(value[0]).padStart(2, "0")}:${String(value[1]).padStart(2, "0")}`;
  }
  const str = String(value || "").trim();
  if (!str) return fallback;
  const commaMatch = str.match(/^(\d{1,2}),(\d{1,2})/);
  if (commaMatch) {
    return `${commaMatch[1].padStart(2, "0")}:${commaMatch[2].padStart(2, "0")}`;
  }
  const colonMatch = str.match(/^(\d{1,2}):(\d{2})/);
  if (colonMatch) {
    return `${colonMatch[1].padStart(2, "0")}:${colonMatch[2]}`;
  }
  return fallback;
};
const defHours = () => DAYS.map((d) => ({ day: d, closed: d === "Sun", open: "09:00", close: "22:00" }));
const normalizeHourRange = (row) => {
  if (row.closed) return row;
  const toMinutes = (value) => {
    const match = /^(\d{1,2}):(\d{2})$/.exec(String(value || ""));
    return match ? Number(match[1]) * 60 + Number(match[2]) : NaN;
  };
  return toMinutes(row.open) < toMinutes(row.close)
    ? row
    : { ...row, open: "09:00", close: "22:00" };
};
const dataUrlsToFiles = async (values, prefix) => Promise.all(
  (Array.isArray(values) ? values : [values])
    .filter((value) => typeof value === "string" && value.startsWith("data:"))
    .map(async (value, index) => {
      const blob = await (await fetch(value)).blob();
      const extension = blob.type.split("/")[1] || "png";
      return new File([blob], `${prefix}-${Date.now()}-${index}.${extension}`, { type: blob.type });
    }),
);
const normalizeDiningCategoryLocation = (value) => {
  const normalizedValue = String(value ?? "").trim().toLowerCase();
  return DINING_CATEGORY_LOCATIONS.find(
    (location) => location.toLowerCase() === normalizedValue
  ) || "";
};
const syncMultipartCategories = async ({
  previous,
  current,
  vendorId,
  filePrefix,
  missingImageMessage,
  createCategory,
  updateCategory,
  deleteCategory,
  getCategories,
}) => {
  for (const row of current) {
    const name = String(row.name || "").trim();
    if (!name) throw new Error("Category name is required.");
    const enteredLocation = String(row.location || "").trim();
    const location = normalizeDiningCategoryLocation(enteredLocation);
    if (enteredLocation && !location) {
      throw new Error("Please select a valid location.");
    }
    const rawImage = Array.isArray(row.image) ? (row.image[0] || "") : (row.image || "");
    const files = typeof rawImage === "string" && rawImage.startsWith("data:")
      ? await dataUrlsToFiles([rawImage], filePrefix)
      : rawImage instanceof File || rawImage instanceof Blob
        ? [rawImage]
        : [];
    if (!row.categoryId && files.length === 0) {
      throw new Error(missingImageMessage);
    }
    const prevRow = row.categoryId
      ? previous.find((item) => item.categoryId === row.categoryId)
      : null;
    const prevImage = prevRow
      ? (Array.isArray(prevRow.image) ? (prevRow.image[0] || "") : (prevRow.image || ""))
      : "";
    const unchanged = Boolean(
      prevRow &&
      String(prevRow.name || "") === String(row.name || "") &&
      String(prevRow.description || "") === String(row.description || "") &&
      String(prevRow.location || "") === String(row.location || "") &&
      String(prevImage || "") === String(rawImage || "") &&
      files.length === 0
    );
    if (unchanged) continue;
    const formData = new FormData();
    formData.append("vendorId", vendorId);
    formData.append("name", name);
    formData.append("description", row.description || "");
    formData.append("location", location);
    formData.append("status", row.status || "ACTIVE");
    if (files[0]) {
      formData.append("image", files[0]);
    }
    if (row.categoryId) await updateCategory(row.categoryId, formData);
    else await createCategory(formData);
  }
  for (const row of previous) {
    if (row.categoryId && !current.some((item) => item.categoryId === row.categoryId)) {
      await deleteCategory(row.categoryId);
    }
  }
  const rows = await getCategories(vendorId);
  return (Array.isArray(rows) ? rows : []).map((c) => ({
    ...c,
    categoryId: c.categoryId,
    name: c.name || "",
    description: c.description || "",
    location: c.location || "",
    image: c.image ? [toEventImageUrl(c.image)] : [],
  }));
};
const eventStatusLabel = (status) => ({ DRAFT: "Draft", LIVE: "Live", ACTIVE: "Live", SOLD_OUT: "Sold out", CANCELLED: "Cancelled" }[String(status || "DRAFT").toUpperCase()] || status);
const ALL_EVENTS = "__all_events__";
const offerStatusLabel = (status) => ({ ACTIVE: "Active", PAUSED: "Paused", EXPIRED: "Expired" }[String(status || "ACTIVE").toUpperCase()] || status);
const load = (k, d) => { try { return JSON.parse(localStorage.getItem(k)) ?? d; } catch { return d; } };
const activityIdsKey = (vendorId) => `cityspace_vendor_${vendorId}_activity_ids`;
const activityMetaKey = (vendorId) => `cityspace_vendor_${vendorId}_activity_meta`;
const activitySelectionKey = (vendorId) => `cityspace_vendor_${vendorId}_selected_activity`;
const activityTiersKey = (vendorId) => `cityspace_vendor_${vendorId || "anon"}_activity_tiers`;
const readActivityTiers = (vendorId) => {
  try {
    const raw = JSON.parse(localStorage.getItem(activityTiersKey(vendorId)) || "[]");
    return Array.isArray(raw) ? raw : [];
  } catch {
    return [];
  }
};
const parseActivityDurationMinutes = (raw) => {
  if (raw === "" || raw == null) return null;
  if (typeof raw === "number") return Number.isFinite(raw) ? Math.round(raw) : null;
  const str = String(raw).trim().toLowerCase();
  if (!str) return null;
  const num = parseFloat(str);
  if (!Number.isFinite(num)) return null;
  if (str.includes("hour") || str.includes("hr")) return Math.round(num * 60);
  return Math.round(num);
};
const activityWeekday = (isoDate) => {
  if (!isoDate) return null;
  const parsed = new Date(`${isoDate}T00:00:00`);
  if (Number.isNaN(parsed.getTime())) return null;
  return ["Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"][parsed.getDay()];
};
const mapActivityRow = (activity, metaById = {}) => {
  const meta = metaById[activity.activityId] || {};
  const tagText = String(activity.tags || "");
  const ageMatch = /(?:^|,)\s*Age\s+([^,]+)/i.exec(tagText);
  const orgMatch = /(?:^|,)\s*Organizer:\s*([^,]+)/i.exec(tagText);
  return {
    ...activity,
    title: activity.activityTitle || "",
    category: activity.category || "",
    description: activity.description || "",
    date: activity.date ? String(activity.date).slice(0, 10) : (meta.date || ""),
    startTime: meta.startTime || "",
    duration: meta.durationText || (activity.duration != null ? String(activity.duration) : ""),
    ageLimit: meta.ageLimit || (ageMatch ? ageMatch[1].trim() : ""),
    organizer: meta.organizer || (orgMatch ? orgMatch[1].trim() : ""),
    venue: activity.venue || "",
    location: activity.location || activity.venue || "",
    address: activity.meetingPoint || meta.address || "",
    price: activity.price ?? "",
    status: meta.status || activity.locationType || "Live",
    image: activity.image ? [activity.image] : [],
  };
};
const computeActivitySlotEndTime = (startTime, durationRaw) => {
  const match = /^(\d{1,2}):(\d{2})/.exec(String(startTime || "").trim());
  if (!match) return "";
  const startMins = Number(match[1]) * 60 + Number(match[2]);
  const durMins = parseActivityDurationMinutes(durationRaw) || 60;
  const endMins = Math.min(startMins + durMins, 23 * 60 + 59);
  return `${String(Math.floor(endMins / 60)).padStart(2, "0")}:${String(endMins % 60).padStart(2, "0")}`;
};
const buildActivityRequestPayload = (vendorId, row) => {
  const image = (Array.isArray(row.image) ? row.image : [row.image])
    .map((value) => (typeof value === "string" ? value : value?.url || ""))
    .find(Boolean) || "";
  const tags = [
    row.ageLimit ? `Age ${row.ageLimit}` : "",
    row.organizer ? `Organizer: ${row.organizer}` : "",
  ].filter(Boolean).join(", ");
  return {
    vendorId,
    activityTitle: row.title,
    category: row.category,
    description: row.description,
    tags,
    duration: parseActivityDurationMinutes(row.duration),
    minParticipants: null,
    maxParticipants: null,
    price: row.price === "" || row.price == null ? null : Number(row.price),
    date: row.date || null,
    day: activityWeekday(row.date),
    venue: row.venue,
    location: row.location || row.venue,
    meetingPoint: row.address || "",
    locationType: row.status || "Live",
    image,
  };
};
const loadAllActivityTicketCategories = async (activities = []) => {
  const list = Array.isArray(activities) ? activities.filter((a) => a?.activityId) : [];
  const groups = await Promise.all(
    list.map(async (act) => {
      const tiers = await getActivityTicketCategories(act.activityId).catch(() => []);
      return (Array.isArray(tiers) ? tiers : []).map((item) => ({
        ...item,
        ticketCategoryId: item.id,
        activityId: item.activityId || act.activityId,
        activity: item.activityName || act.title || "",
        tier: item.tier || "",
        price: item.price ?? "",
        capacity: item.capacity ?? "",
        perks: item.perks || "",
      }));
    })
  );
  return groups.flat();
};
const activityRowsForVendor = async (vendorId) => {
  const [backendRows, localIds] = await Promise.all([
    getActivitiesByVendor(vendorId).catch(() => []),
    Promise.resolve(load(activityIdsKey(vendorId), [])),
  ]);
  const metaById = load(activityMetaKey(vendorId), {});
  const byId = new Map();
  (Array.isArray(backendRows) ? backendRows : []).forEach((row) => {
    if (row?.activityId) byId.set(row.activityId, mapActivityRow(row, metaById));
  });
  const missingIds = (Array.isArray(localIds) ? localIds : []).filter((id) => id && !byId.has(id));
  if (missingIds.length > 0) {
    const extra = (await Promise.all(missingIds.map((activityId) => getActivity(activityId).catch(() => null)))).filter(Boolean);
    extra.forEach((row) => {
      if (row?.activityId) byId.set(row.activityId, mapActivityRow(row, metaById));
    });
  }
  const mergedIds = [...new Set([...(Array.isArray(localIds) ? localIds : []), ...byId.keys()])];
  if (mergedIds.length > 0) {
    try { localStorage.setItem(activityIdsKey(vendorId), JSON.stringify(mergedIds)); } catch { /* ignore */ }
  }
  return [...byId.values()];
};
const loadAllActivitySlots = async (activities = []) => {
  const list = Array.isArray(activities) ? activities.filter((a) => a?.activityId) : [];
  const groups = await Promise.all(
    list.map(async (act) => {
      const slots = await getActivitySlots(act.activityId).catch(() => []);
      return (Array.isArray(slots) ? slots : []).map((slot) => ({
        ...slot,
        activity: act.title || "",
        date: slot.slotDate || "",
        time: formatTimeHHMM(slot.startTime),
        endTime: formatTimeHHMM(slot.endTime),
        capacity: slot.capacity ?? "",
      }));
    })
  );
  return groups.flat();
};
const loadAllActivityOffers = async (activities = []) => {
  const list = Array.isArray(activities) ? activities.filter((a) => a?.activityId) : [];
  const groups = await Promise.all(
    list.map(async (act) => {
      const offers = await getActivityOffers(act.activityId).catch(() => []);
      return (Array.isArray(offers) ? offers : []).map((offer) => ({
        ...offer,
        activityId: offer.activityId || act.activityId,
        title: offer.offerTitle || act.title || "",
        status: offer.status || "Active",
      }));
    })
  );
  return groups.flat();
};
const blank = (fields) => Object.fromEntries(fields.map((f) => [f.k, f.t === "hours" ? defHours() : f.t === "checks" || f.t === "images" ? [] : ""]));
const readImages = (files, done) =>
  Promise.all([...files].filter((f) => f.size < 2 * 1024 * 1024).map((f) => new Promise((r) => { const x = new FileReader(); x.onload = () => r(x.result); x.readAsDataURL(f); }))).then(done);
const show = (v) => (Array.isArray(v) ? (typeof v[0] === "string" && v[0].startsWith("data:") ? `${v.length} image(s)` : v.join(", ")) : typeof v === "boolean" ? (v ? "Yes" : "No") : v === "" || v == null ? "—" : String(v));
const formatIndianPrice = (value) => {
  const raw = String(value ?? "").replace(/,/g, "");
  if (!raw) return "";
  const [integer, fraction] = raw.split(".");
  const prefix = integer.slice(0, -3);
  let groupedPrefix = "";
  for (let index = prefix.length; index > 0; index -= 2) {
    const start = Math.max(0, index - 2);
    groupedPrefix = `${prefix.slice(start, index)}${groupedPrefix ? `,${groupedPrefix}` : ""}`;
  }
  const lastThree = integer.slice(-3);
  const formattedInteger = `${groupedPrefix}${groupedPrefix && lastThree ? "," : ""}${lastThree}`;
  return `${formattedInteger}${raw.includes(".") ? `.${fraction ?? ""}` : ""}`;
};
const normalizeIndianPriceInput = (value) => value.replace(/[^\d.]/g, "").replace(/(\..*)\./g, "$1");
const countPriceCharacters = (value) => (value.match(/[\d.]/g) || []).length;
const getFormattedPriceCursor = (value, characterCount) => {
  if (characterCount === 0) return 0;
  let count = 0;
  for (let index = 0; index < value.length; index += 1) {
    if (/[\d.]/.test(value[index])) count += 1;
    if (count === characterCount) return index + 1;
  }
  return value.length;
};

const CategoryImage = ({ src, alt, className = "" }) => {
  const [loaded, setLoaded] = useState(false);

  const handleLoad = async (event) => {
    try {
      await event.currentTarget.decode();
    } catch {
      // The browser can still render the image when decode is unavailable.
    }
    setLoaded(true);
  };

  return (
    <span className={`vm-category-image ${className}${loaded ? " is-loaded" : ""}`}>
      <img
        src={src}
        alt={alt}
        loading="eager"
        decoding="sync"
        onLoad={handleLoad}
      />
    </span>
  );
};

const toPhotoUrl = (pathOrUrl) => {
  if (!pathOrUrl || typeof pathOrUrl !== "string") return "";
  if (/^(data:|https?:\/\/|blob:)/i.test(pathOrUrl.trim())) return pathOrUrl.trim();
  if (pathOrUrl.includes("/uploads/play-venue/") || pathOrUrl.includes("/uploads/menus/") || pathOrUrl.includes("/uploads/dining/")) return pathOrUrl;
  if (pathOrUrl.includes("/uploads/")) {
    return pathOrUrl.replace("/uploads/", "/uploads/play-venue/");
  }
  const cleanPath = pathOrUrl.replace(/^\/+/, "");
  const withPrefix = cleanPath.startsWith("play-venue/") || cleanPath.startsWith("menus/") || cleanPath.startsWith("dining/") ? cleanPath : `play-venue/${cleanPath}`;
  return `${API_ORIGIN}/uploads/${withPrefix}`;
};

const filterCategoryPhotos = (photos, category) => {
  const list = Array.isArray(photos) ? photos : [];
  if (category === "play") {
    return list.filter((photo) => !String(photo?.imageName || "").startsWith("dining-photo-"));
  }
  if (category === "dining") {
    return list.filter((photo) => !String(photo?.imageName || "").startsWith("play-venue-"));
  }
  return list;
};

const filterPlayPhotosForScope = (photos, courtId) => {
  const list = filterCategoryPhotos(photos, "play");
  return courtId === PLAY_VENUE_PHOTO_SCOPE
    ? list.filter((photo) => !String(photo?.imageName || "").startsWith("play-court-"))
    : list.filter((photo) => String(photo?.imageName || "").startsWith(`play-court-${courtId}-`));
};

const parseSlotTimingPair = (raw = "") => {
  const matches = [...String(raw || "").matchAll(/(\d{1,2})(?::(\d{2}))?\s*(AM|PM)?/gi)]
    .filter((m) => m[2] != null || m[3] != null);
  const toMinutes = (match) => {
    if (!match) return NaN;
    let hour = Number(match[1]);
    const minute = Number(match[2] ?? 0);
    const meridiem = (match[3] || "").toUpperCase();
    if (Number.isNaN(hour) || Number.isNaN(minute) || hour > 23 || minute > 59) return NaN;
    if (meridiem === "PM" && hour < 12) hour += 12;
    if (meridiem === "AM" && hour === 12) hour = 0;
    return hour * 60 + minute;
  };
  const fmt = (mins) => {
    if (!Number.isFinite(mins)) return "";
    const wrapped = ((mins % 1440) + 1440) % 1440;
    return `${String(Math.floor(wrapped / 60)).padStart(2, "0")}:${String(wrapped % 60).padStart(2, "0")}`;
  };
  const startMins = toMinutes(matches[0]);
  if (!Number.isFinite(startMins)) return ["", ""];
  const endMins = Number.isFinite(toMinutes(matches[1])) ? toMinutes(matches[1]) : startMins + 60;
  return [fmt(startMins), fmt(endMins)];
};

function PlaySlotTimeControl({ label, value, unavailableValue = "", minimumValue = "", maximumValue = "", onChange }) {
  const [draft, setDraft] = useState(value);
  const [open, setOpen] = useState(false);
  const controlRef = useRef(null);
  const hourScrollRef = useRef(null);
  const minuteScrollRef = useRef(null);
  const hourScrollTimerRef = useRef(null);
  const minuteScrollTimerRef = useRef(null);
  const [hour, minute] = String(draft || ":").split(":");

  useEffect(() => setDraft(value), [value]);
  useEffect(() => {
    const closeOutside = (event) => {
      if (controlRef.current && !controlRef.current.contains(event.target)) setOpen(false);
    };
    document.addEventListener("mousedown", closeOutside);
    return () => document.removeEventListener("mousedown", closeOutside);
  }, []);

  const applyTime = (nextHour, nextMinute) => {
    const time = `${String(nextHour).padStart(2, "0")}:${String(nextMinute).padStart(2, "0")}`;
    const toMinutes = (current) => {
      const match = /^([01]\d|2[0-3]):([0-5]\d)$/.exec(current);
      return match ? (Number(match[1]) * 60) + Number(match[2]) : NaN;
    };
    const minutesValue = toMinutes(time);
    if (time === unavailableValue) return;
    if (minimumValue && (Number.isNaN(minutesValue) || minutesValue < toMinutes(minimumValue))) return;
    if (maximumValue && (Number.isNaN(minutesValue) || minutesValue >= toMinutes(maximumValue))) return;
    setDraft(time);
    onChange(time);
  };

  const hours = Array.from({ length: 24 }, (_, index) => String(index).padStart(2, "0"));
  const minutes = Array.from({ length: 60 }, (_, index) => String(index).padStart(2, "0"));

  return (
    <div className="vm-play-slot-time-control" ref={controlRef}>
      <div className="vm-play-slot-time-input">
        <input
          type="text"
          inputMode="numeric"
          value={draft}
          placeholder="HH:mm"
          aria-label={label}
          onChange={(event) => {
            const digits = event.target.value.replace(/\D/g, "").slice(0, 4);
            if (digits.length >= 2 && Number(digits.slice(0, 2)) > 23) return;
            if (digits.length === 4 && Number(digits.slice(2)) > 59) return;
            const next = digits.length > 2
              ? `${digits.slice(0, 2)}:${digits.slice(2)}`
              : digits;
            setDraft(next);
            const valid = /^([01]\d|2[0-3]):[0-5]\d$/.test(next);
            const [hoursPart, minutesPart] = next.split(":").map(Number);
            const nextMinutes = valid ? (hoursPart * 60) + minutesPart : NaN;
            const minimumMinutes = minimumValue ? (() => { const [h, m] = minimumValue.split(":").map(Number); return (h * 60) + m; })() : NaN;
            const maximumMinutes = maximumValue ? (() => { const [h, m] = maximumValue.split(":").map(Number); return (h * 60) + m; })() : NaN;
            const allowed = valid
              && next !== unavailableValue
              && (Number.isNaN(minimumMinutes) || nextMinutes >= minimumMinutes)
              && (Number.isNaN(maximumMinutes) || nextMinutes < maximumMinutes);
            if (allowed) onChange(next);
            else if (valid) setDraft(value);
          }}
          pattern="([01][0-9]|2[0-3]):[0-5][0-9]"
          maxLength={5}
          onFocus={() => setOpen(true)}
        />
        <button type="button" aria-label={`Open ${label.toLowerCase()} picker`} onClick={() => setOpen((current) => !current)}>
          <Clock3 size={17} />
        </button>
      </div>
      {open && (
        <div className="vm-play-slot-time-popover">
          <div className="vm-play-slot-time-columns">
            <div
              ref={hourScrollRef}
              className="vm-play-slot-time-column"
              aria-label="Hour"
              onScroll={(event) => {
                clearTimeout(hourScrollTimerRef.current);
                const scrollTop = event.currentTarget.scrollTop;
                hourScrollTimerRef.current = setTimeout(() => {
                  const index = Math.min(hours.length - 1, Math.max(0, Math.round(scrollTop / 32)));
                  applyTime(hours[index], minute || "00");
                }, 180);
              }}
            >
              {hours.map((item) => (
                <button type="button" key={item} className={item === hour ? "is-selected" : ""} onClick={() => applyTime(item, minute || "00")}>{item}</button>
              ))}
            </div>
            <div
              ref={minuteScrollRef}
              className="vm-play-slot-time-column"
              aria-label="Minute"
              onScroll={(event) => {
                clearTimeout(minuteScrollTimerRef.current);
                const scrollTop = event.currentTarget.scrollTop;
                minuteScrollTimerRef.current = setTimeout(() => {
                  const index = Math.min(minutes.length - 1, Math.max(0, Math.round(scrollTop / 32)));
                  applyTime(hour || "00", minutes[index]);
                }, 180);
              }}
            >
              {minutes.map((item) => (
                <button
                  type="button"
                  key={item}
                  className={item === minute ? "is-selected" : ""}
                  onClick={() => {
                    applyTime(hour || "00", item);
                    setOpen(false);
                  }}
                >
                  {item}
                </button>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}

function PlaySlotTimeRange({ value, onChange }) {
  const [startTime, endTime] = parseSlotTimingPair(value);
  const [startDraft, setStartDraft] = useState(startTime);
  const [endDraft, setEndDraft] = useState(endTime);

  useEffect(() => {
    setStartDraft(startTime);
    setEndDraft(endTime);
  }, [value]);

  return (
    <div className="vm-play-slot-time-range">
      <PlaySlotTimeControl
        label="Start time"
        value={startDraft}
        unavailableValue={endDraft}
        maximumValue={endDraft}
        onChange={(next) => {
          setStartDraft(next);
          onChange(`${next} - ${endDraft}`);
        }}
      />
      <span aria-hidden="true">–</span>
      <PlaySlotTimeControl
        label="End time"
        value={endDraft}
        unavailableValue={startDraft}
        minimumValue={startDraft}
        onChange={(next) => {
          setEndDraft(next);
          onChange(`${startDraft} - ${next}`);
        }}
      />
    </div>
  );
}

const toEventImageUrl = (pathOrUrl) => {
  if (!pathOrUrl || typeof pathOrUrl !== "string") return "";
  const value = pathOrUrl.trim().replace(/\\/g, "/");
  const origin = API_ORIGIN.replace(/\/+$/, "");
  const legacyUploadMatch = value.match(/^https?:\/\/(?:localhost|127\.0\.0\.1):8081\/uploads\/(.+)$/i);
  if (legacyUploadMatch) {
    return `${origin}/uploads/${legacyUploadMatch[1].replace(/^\/+/, "")}`;
  }
  if (/^(data:|https?:\/\/|blob:)/i.test(value)) return value;

  // The API may return a filename, a relative upload path, or an already
  // prefixed /uploads URL. Normalize each form to the same public URL.
  const uploadPath = value.replace(/^\/?uploads\//i, "").replace(/^\/+/, "");
  return `${origin}/uploads/${uploadPath}`;
};

const getInitialData = (key, cat, section) => {
  const stored = load(key, null);
  if (section.kind === "list") {
    return Array.isArray(stored) ? stored : [];
  }
  if (stored && typeof stored === "object" && Object.keys(stored).length > 0) {
    const hasValue = Object.values(stored).some(
      (v) => v !== "" && v !== null && (!Array.isArray(v) || v.length > 0)
    );
    if (hasValue) {
      const merged = { ...blank(section.fields), ...stored };
      if (section.path === "photos" && Array.isArray(merged.photos)) {
        merged.photos = merged.photos.map(toPhotoUrl);
      }
      return merged;
    }
  }
  return blank(section.fields);
};

function Field({ f, v, set, showImagePreview = true, onImageRemove, allowCustom = false, customValue = "", onCustomTextChange, onCustomAdd, onCustomRemove, dynamicOptions, emptyOptionsMessage, renderCompleteImage = false, validateLocationSelection = false, isStoreBookingToggle = false }) {
  const [isDragging, setIsDragging] = useState(false);
  const [locationPickerOpen, setLocationPickerOpen] = useState(false);
  const fileInputRef = useRef(null);
  const priceInputRef = useRef(null);
  const switchId = useId();
  const isWide = f.wide || f.t === "textarea" || f.t === "images" || f.t === "hours" || f.t === "checks";
  const wideClass = isWide ? " vm-wide" : "";
  const invalidLocation =
    validateLocationSelection &&
    String(v ?? "").trim() &&
    !normalizeDiningCategoryLocation(v);

  if (f.t === "checks") {
    const options = [...f.o, ...(allowCustom ? (v || []).filter((item) => !f.o.includes(item)) : [])];
    const addCustom = () => {
      const item = customValue.trim();
      if (!item || (v || []).some((value) => value.toLowerCase() === item.toLowerCase())) return;
      const updated = [...(v || []), item];
      set(updated);
      onCustomTextChange?.("");
      onCustomAdd?.(updated);
    };
    return (
      <div className={`vm-field${wideClass}`}>
        <label>{f.l}</label>
        <div className="vm-checks">
          {options.map((o) => {
            const on = (v || []).includes(o);
            if (allowCustom && on) {
              const remove = () => {
                const updated = (v || []).filter((item) => item !== o);
                set(updated);
                onCustomRemove?.(updated);
              };
              return (
                <span className="vm-custom-chip" key={o}>
                  <span className="vm-chip on">
                    <Check size={13} className="vm-chip-icon" />
                    {o}
                  </span>
                  <button type="button" aria-label={`Remove ${o}`} onClick={remove}><X size={12} /></button>
                </span>
              );
            }
            return (
              <button
                type="button"
                key={o}
                className={`vm-chip${on ? " on" : ""}`}
                onClick={() => set(on ? (v || []).filter((x) => x !== o) : [...(v || []), o])}
              >
                {on && <Check size={13} className="vm-chip-icon" />}
                {o}
              </button>
            );
          })}
        </div>
        {allowCustom && (
          <div className="vm-custom-add-row">
            {Array.isArray(f.dropdown) && f.dropdown.length > 0 && (
              <select
                value=""
                aria-label={`Select ${f.l}`}
                onChange={(event) => {
                  const chosen = event.target.value;
                  if (!chosen) return;
                  const current = v || [];
                  if (!current.some((item) => String(item).toLowerCase() === chosen.toLowerCase())) {
                    const nextItems = [...current, chosen];
                    if (onCustomAdd) onCustomAdd(nextItems);
                    else set(nextItems);
                  }
                }}
              >
                <option value="">Select {f.l.toLowerCase()}…</option>
                {f.dropdown
                  .filter((opt) => !(v || []).some((item) => String(item).toLowerCase() === opt.toLowerCase()))
                  .map((opt) => (
                    <option key={opt} value={opt}>{opt}</option>
                  ))}
              </select>
            )}
            {!(Array.isArray(f.dropdown) && f.dropdown.length > 0) && (<>
              {!(Array.isArray(f.dropdown) && f.dropdown.length > 0) && (<>
              <input
                value={customValue}
                onChange={(event) => onCustomTextChange?.(event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === "Enter") {
                    event.preventDefault();
                    addCustom();
                  }
                }}
                placeholder={`Add custom ${f.l.toLowerCase()}…`}
              />
              <button type="button" className="vm-btn vm-custom-add-btn" onClick={addCustom}>
                <Plus size={14} /> Add
              </button>
              </>)} 
            </>)}
          </div>
        )}
      </div>
    );
  }

  if (f.t === "toggle" && isStoreBookingToggle)
    return (
      <div className="vm-field vm-toggle-field vm-store-booking-toggle">
        <div className="vm-toggle-control">
          <label className={`vm-switch-track ${v ? "is-on" : ""}`}>
            <input
              id={switchId}
              type="checkbox"
              className="vm-switch-input"
              checked={!!v}
              onChange={(e) => set(e.target.checked)}
            />
            <span className="vm-switch-handle" />
          </label>
          <label className="vm-toggle-title" htmlFor={switchId}>{f.l}</label>
        </div>
      </div>
    );

  if (f.t === "toggle")
    return (
      <div className={`vm-field vm-toggle-field${wideClass}`}>
        <label className="vm-toggle-control">
          <span className={`vm-switch-track ${v ? "is-on" : ""}`}>
            <input
              type="checkbox"
              className="vm-switch-input"
              checked={!!v}
              onChange={(e) => set(e.target.checked)}
            />
            <span className="vm-switch-handle" />
          </span>
          <span className="vm-toggle-title">{f.l}</span>
        </label>
      </div>
    );

  if (f.t === "images") {
    const isSingleImage = ["logo", "image", "banner"].includes(f.k) || f.singleImage;
    const previewLabel = f.previewLabel || "Photo";
    const applyImages = (imgs) => {
      if (!Array.isArray(imgs) || imgs.length === 0) return;
      if (isSingleImage) {
        set([imgs[imgs.length - 1]]);
      } else {
        set([...(v || []), ...imgs]);
      }
    };
    const handleDragOver = (e) => {
      e.preventDefault();
      setIsDragging(true);
    };
    const handleDragLeave = (e) => {
      e.preventDefault();
      setIsDragging(false);
    };
    const handleDrop = (e) => {
      e.preventDefault();
      setIsDragging(false);
      if (e.dataTransfer.files && e.dataTransfer.files.length > 0) {
        readImages(e.dataTransfer.files, applyImages);
      }
    };

    return (
      <div className={`vm-field${wideClass}`}>
        <div className="vm-field-header">
          <label>{f.l}</label>
          {(v || []).length > 0 && (
            <span className="vm-badge-counter">{(v || []).length} added</span>
          )}
        </div>
        <div className="vm-upload-wrapper">
          <div
            className={`vm-upload-dropzone ${isDragging ? "is-dragging" : ""}`}
            onDragOver={handleDragOver}
            onDragLeave={handleDragLeave}
            onDrop={handleDrop}
          >
            <input
              ref={fileInputRef}
              type="file"
              accept="image/*"
              multiple={!isSingleImage}
              className="vm-hidden-file"
              onChange={(e) => {
                const files = e.target.files;
                readImages(files, applyImages);
                e.target.value = "";
              }}
            />
            <div className="vm-upload-content">
              <button
                type="button"
                className="vm-upload-icon-bubble"
                aria-label={`Upload ${f.l}`}
                onClick={() => fileInputRef.current?.click()}
              >
                <Upload size={20} />
              </button>
              <div className="vm-upload-texts">
                <p className="vm-upload-title">
                  <button
                    type="button"
                    className="vm-upload-browse"
                    onClick={() => fileInputRef.current?.click()}
                  >
                    Click to browse
                  </button>{" "}
                  or drag & drop photos here
                </p>
                <span className="vm-upload-meta">{f.uploadHint || "PNG, JPG, WEBP • Max 2MB each"}</span>
              </div>
            </div>
          </div>
          {showImagePreview && (v || []).length > 0 && (
            <div className="vm-thumbs">
              {(v || []).map((src, i) => (
                <div key={src} className="vm-thumb-card">
                  {renderCompleteImage
                    ? <CategoryImage src={src} alt={`Upload ${i + 1}`} className="vm-category-thumb-image" />
                    : <img src={src} alt={`Upload ${i + 1}`} />}
                  {i === 0 && <span className="vm-thumb-cover-badge">Cover</span>}
                  <button
                    type="button"
                    className="vm-thumb-remove-btn"
                    aria-label={`Remove ${previewLabel.toLowerCase()}`}
                    onClick={() => onImageRemove ? onImageRemove(src) : set(v.filter((_, j) => j !== i))}
                  >
                    <X size={14} />
                  </button>
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    );
  }

  if (f.t === "hours") {
    const rows = Array.isArray(v) && v.length ? v : defHours();
    const list = [...rows].sort((a, b) => DAYS.indexOf(a.day) - DAYS.indexOf(b.day));
    return (
      <div className={`vm-field${wideClass}`}>
        <div className="vm-field-header">
          <label>{f.l}</label>
        </div>
        <div className="vm-hours-card">
          <div className="vm-hours-list">
            {list.map((r, i) => {
              const up = (p) => set(list.map((x, j) => (j === i ? { ...x, ...p } : x)));
              const isClosed = !!r.closed;
              return (
                <div key={r.day} className={`vm-hour-row ${isClosed ? "is-closed-row" : "is-open-row"}`}>
                  <div className="vm-hour-day-badge">
                    <span>{r.day}</span>
                  </div>

                  <div className="vm-hour-time-range">
                    <div className={`vm-time-box ${isClosed ? "is-disabled" : ""}`}>
                      <Sunrise size={14} className="vm-time-icon" />
                      <input
                        type="time"
                        value={r.open || "09:00"}
                        disabled={isClosed}
                        onChange={(e) => up({ open: e.target.value })}
                        className="vm-time-input"
                      />
                    </div>
                    <span className="vm-hour-sep">to</span>
                    <div className={`vm-time-box ${isClosed ? "is-disabled" : ""}`}>
                      <Sunset size={14} className="vm-time-icon" />
                      <input
                        type="time"
                        value={r.close || "22:00"}
                        disabled={isClosed}
                        onChange={(e) => up({ close: e.target.value })}
                        className="vm-time-input"
                      />
                    </div>
                  </div>

                  <label className="vm-hour-toggle">
                    <input
                      type="checkbox"
                      checked={isClosed}
                      onChange={(e) => up({ closed: e.target.checked })}
                    />
                    <span className={`vm-hour-status-pill ${isClosed ? "closed-pill" : "open-pill"}`}>
                      <span className="vm-status-dot" />
                      {isClosed ? "Closed" : "Open"}
                    </span>
                  </label>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className={`vm-field${wideClass}`}>
      <label>{f.l}</label>
      {f.t === "textarea" ? (
        <textarea rows={3} value={v ?? ""} placeholder={f.placeholder || `Enter ${f.l.toLowerCase()}…`} onChange={(e) => set(e.target.value)} />
      ) : f.t === "select" ? (
        <>
          {!allowCustom && (
            <div className="vm-select-wrapper">
              <select value={v ?? ""} required={f.required} onChange={(e) => set(e.target.value)}>
                <option value="">{f.placeholder || `Select ${f.l.toLowerCase()}…`}</option>
                {(dynamicOptions || f.o).map((o) => (
                  <option key={typeof o === "string" ? o : o.value} value={typeof o === "string" ? o : o.value}>
                    {typeof o === "string" ? o : o.label}
                  </option>
                ))}
              </select>
              {emptyOptionsMessage && Array.isArray(dynamicOptions) && dynamicOptions.length === 0 && (
                <p className="category-description">{emptyOptionsMessage}</p>
              )}
            </div>
          )}
          {allowCustom && v && (
            <div className="vm-checks">
              <span className="vm-custom-chip">
                <span className="vm-chip on">{v}</span>
                <button type="button" aria-label={`Remove ${v}`} onClick={() => { set(""); onCustomRemove?.(""); }}>
                  <X size={12} />
                </button>
              </span>
            </div>
          )}
          {allowCustom && (
            <div className="vm-custom-add-row">
              {Array.isArray(f.dropdown) && f.dropdown.length > 0 && (
                <select
                  value=""
                  aria-label={`Select ${f.l}`}
                  onChange={(event) => {
                    const chosen = event.target.value;
                    if (!chosen) return;
                    set(chosen);
                    onCustomAdd?.(chosen);
                  }}
                >
                  <option value="">Select {f.l.toLowerCase()}…</option>
                  {f.dropdown.map((opt) => (
                    <option key={opt} value={opt}>{opt}</option>
                  ))}
                </select>
              )}
              {!(Array.isArray(f.dropdown) && f.dropdown.length > 0) && (<>
              <input
                value={customValue}
                onChange={(event) => onCustomTextChange?.(event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === "Enter") {
                    event.preventDefault();
                    if (customValue.trim()) {
                      const item = customValue.trim();
                      set(item);
                      onCustomTextChange?.("");
                      onCustomAdd?.(item);
                    }
                  }
                }}
                placeholder={`Add ${f.l.toLowerCase()}…`}
              />
              <button
                type="button"
                className="vm-btn vm-custom-add-btn"
                onClick={() => {
                  if (customValue.trim()) {
                    const item = customValue.trim();
                    set(item);
                    onCustomTextChange?.("");
                    onCustomAdd?.(item);
                  }
                }}
              >
                <Plus size={14} /> Add
              </button>
              </>)} 
            </div>
          )}
        </>
      ) : (
        <div className="vm-input-wrapper">
          {f.k === "location" ? (
            <>
              <div className="vm-loc-field-row">
                <input
                  type={f.t}
                  value={v ?? ""}
                  maxLength={f.maxLength}
                  placeholder={`Enter ${f.l.toLowerCase()}…`}
                  aria-invalid={invalidLocation || undefined}
                  onChange={(e) => set(e.target.value)}
                />
                <button
                  type="button"
                  className="vm-loc-trigger-btn"
                  onClick={() => setLocationPickerOpen(true)}
                >
                  <MapPin size={14} /> Select Location
                </button>
              </div>
              {invalidLocation && (
                <p className="vm-location-validation-error" role="alert">
                  Please select a valid location
                </p>
              )}
              <LocationPickerModal
                open={locationPickerOpen}
                onClose={() => setLocationPickerOpen(false)}
                onSelect={(loc) => set(loc)}
              />
            </>
          ) : (
            f.format === "YYYY-MM-DD" ? (
              <CalendarDatePicker
                format={f.format}
                value={v ?? ""}
                onChange={set}
                min={f.min}
                max={f.max}
                required={f.required}
                placeholder={f.placeholder || "YYYY-MM-DD"}
                ariaLabel={f.l}
              />
            ) : f.t === "date" ? (
              <CalendarDatePicker
                value={v ?? ""}
                onChange={(nextValue) => {
                  if (f.fourDigitYear) {
                    set(acceptFourDigitISODateInput(nextValue, String(v ?? "")));
                  } else {
                    set(nextValue);
                  }
                }}
                min={f.min}
                max={f.max}
                required={f.required}
                ariaLabel={f.l}
              />
            ) : (
              <input
                ref={f.commaSeparated ? priceInputRef : undefined}
                type={f.commaSeparated || f.duration || f.digitsOnly ? "text" : f.t}
                value={f.commaSeparated ? formatIndianPrice(v) : v ?? ""}
                required={f.required}
                placeholder={f.placeholder || `Enter ${f.l.toLowerCase()}…`}
                maxLength={f.maxLength}
                min={f.min}
                max={f.max}
                inputMode={f.commaSeparated || f.duration ? "decimal" : f.digitsOnly ? "numeric" : undefined}
                onChange={(e) => {
                  const nextValue = e.target.value;
                  if (f.commaSeparated) {
                    const cursorStart = countPriceCharacters(nextValue.slice(0, e.target.selectionStart ?? nextValue.length));
                    const cursorEnd = countPriceCharacters(nextValue.slice(0, e.target.selectionEnd ?? nextValue.length));
                    const normalizedValue = normalizeIndianPriceInput(nextValue);
                    set(normalizedValue);
                    requestAnimationFrame(() => {
                      const input = priceInputRef.current;
                      if (input) {
                        input.setSelectionRange(
                          getFormattedPriceCursor(formatIndianPrice(normalizedValue), cursorStart),
                          getFormattedPriceCursor(formatIndianPrice(normalizedValue), cursorEnd)
                        );
                      }
                    });
                  } else if (f.duration) {
                    set(acceptEventDurationInput(nextValue, String(v ?? "")));
                  } else if (f.digitsOnly) {
                    set(acceptEventAgeLimitInput(nextValue, String(v ?? "")));
                  } else {
                    set(f.t === "number" ? (nextValue === "" ? "" : Number(nextValue)) : nextValue);
                  }
                }}
              />
            )
          )}
        </div>
      )}
    </div>
  );
}


const getVendorId = () => sessionStorage.getItem("cityspaceVendorId") || localStorage.getItem("cityspaceVendorId") || sessionStorage.getItem("memberProfileId") || localStorage.getItem("memberProfileId") || "";
const yesNo = (value) => value === true || /^yes|true|required$/i.test(String(value || ""));

export default function ManageSection({ cat, section, vendorId = getVendorId() }) {
  const key = vendorId
    ? `cityspace_vendor_${vendorId}_${cat}_${section.path}`
    : `cityspace_vendor_${cat}_${section.path}`;
  const isList = section.kind === "list";
  const [data, setData] = useState(() => cat === "events" || cat === "activities"
    ? (isList ? [] : blank(section.fields))
    : getInitialData(key, cat, section));
  const [edit, setEdit] = useState(null); // { index, draft }
  const [saved, setSaved] = useState(false);
  const [savedHours, setSavedHours] = useState(null);
  const [diningSlots, setDiningSlots] = useState([]);
  const [diningSlotEdit, setDiningSlotEdit] = useState(null);
  const startTimeChangeCountRef = useRef(0);
  const endTimeChangeCountRef = useRef(0);
  const [storeCategoryOptions, setStoreCategoryOptions] = useState([]);
  const [diningCategoryOptions, setDiningCategoryOptions] = useState([]);
  const [eventCategoryOptions, setEventCategoryOptions] = useState([]);
  const [eventCategoryLoading, setEventCategoryLoading] = useState(false);
  const [eventCategoryError, setEventCategoryError] = useState("");
  const [savedRestaurantProfile, setSavedRestaurantProfile] = useState(() => {
    if (section.path !== "profile") return null;
    if (cat === "dining" || cat === "store") return load(key, null);
    if (cat === "play") {
      const cached = load(key, null);
      return cached && (cached.venueName || cached.sport || cached.location || cached.address) ? cached : null;
    }
    return null;
  });
  const [editingProfile, setEditingProfile] = useState(() => {
    if (section.path !== "profile") return true;
    if (cat === "dining" || cat === "store") return !load(key, null);
    if (cat === "play") {
      const cached = load(key, null);
      return !(cached && (cached.venueName || cached.sport || cached.location || cached.address));
    }
    return true;
  });
  const hasGuidelineValues = (item) =>
    Boolean(item && ["highlights", "faqs"].some((k) => String(item[k] || "").trim()));
  const [savedEventGuidelines, setSavedEventGuidelines] = useState(null);
  const [savedEventGuidelinesEventId, setSavedEventGuidelinesEventId] = useState("");
  const [editingGuidelines, setEditingGuidelines] = useState(true);
  const hasActivityPolicyValues = (item) =>
    Boolean(
      item &&
      (
        String(item.highlights || "").trim() ||
        String(item.guidelines || "").trim() ||
        (item.cancelHours !== "" && item.cancelHours != null) ||
        (item.refundPercent !== "" && item.refundPercent != null)
      )
    );
  const [savedActivityPolicies, setSavedActivityPolicies] = useState(null);
  const [editingActivityPolicies, setEditingActivityPolicies] = useState(true);
  const hasPlaySectionData = (path, item) => {
    if (!item || typeof item !== "object") return false;
    if (path === "amenities") {
      return (
        (Array.isArray(item.amenities) && item.amenities.length > 0) ||
        (Array.isArray(item.safety) && item.safety.length > 0) ||
        Boolean(String(item.supervision || "").trim()) ||
        Boolean(String(item.ageRange || "").trim())
      );
    }
    if (path === "policies") {
      return Boolean(
        String(item.cancellation || "").trim() ||
        String(item.reschedule || "").trim() ||
        String(item.faqs || "").trim()
      );
    }
    if (path === "hours") {
      return Boolean(item._hasSavedHours) && Array.isArray(item.hours) && item.hours.length > 0;
    }
    return false;
  };
  const [savedPlaySection, setSavedPlaySection] = useState(() => {
    if (cat !== "play" || !["amenities", "hours", "policies"].includes(section.path)) return null;
    const cached = load(key, null);
    return hasPlaySectionData(section.path, cached) ? cached : null;
  });
  const [editingPlaySection, setEditingPlaySection] = useState(() => {
    if (cat !== "play" || !["amenities", "hours", "policies"].includes(section.path)) return true;
    const cached = load(key, null);
    return !hasPlaySectionData(section.path, cached);
  });
  const [eventOptions, setEventOptions] = useState([]);
  const [eventOptionsLoading, setEventOptionsLoading] = useState(cat === "events");
  const [selectedEventId, setSelectedEventId] = useState(() => localStorage.getItem("cityspace_selected_event_id") || "");
  const selectedEventIsAvailable = eventOptions.some(
    (event) => String(event.eventId || "").trim().toLowerCase() === String(selectedEventId || "").trim().toLowerCase()
  );
  const [playCourtOptions, setPlayCourtOptions] = useState([]);
  const [selectedPlayCourtId, setSelectedPlayCourtId] = useState(PLAY_VENUE_PHOTO_SCOPE);
  const [storeProductOptions, setStoreProductOptions] = useState([]);
  const [selectedStoreProductId, setSelectedStoreProductId] = useState(STORE_GALLERY_PHOTO_SCOPE);
  const [activityOptions, setActivityOptions] = useState([]);
  const [selectedActivityId, setSelectedActivityId] = useState(() => load(activitySelectionKey(vendorId), ""));
  const eventPhotoVisibleStorageKey = `${key}_saved_photo_previews_${selectedEventId}`;
  const [savedEventPhotoPreviews, setSavedEventPhotoPreviews] = useState([]);
  const showAllEvents = false;
  const [apiError, setApiError] = useState("");
  const [loading, setLoading] = useState(cat === "play");
  const [saving, setSaving] = useState(false);
  const [deletingMenuImage, setDeletingMenuImage] = useState("");
  const persistingRef = useRef(false);

  useEffect(() => {
    if (cat !== "activities" || !vendorId) {
      setActivityOptions([]);
      setSelectedActivityId("");
      return undefined;
    }
    let active = true;
    activityRowsForVendor(vendorId).then((rows) => {
      if (!active) return;
      setActivityOptions(rows);
      setSelectedActivityId((current) => rows.some((row) => row.activityId === current) ? current : (rows[0]?.activityId || ""));
    }).catch((error) => { if (active) setApiError(error.response?.data?.message || error.message || "Unable to load activities."); });
    return () => { active = false; };
  }, [cat, vendorId, section.path]);

  useEffect(() => {
    if (
      cat !== "activities" ||
      !vendorId ||
      !selectedActivityId ||
      !activityOptions.some((activity) => activity.activityId === selectedActivityId)
    ) return;
    try {
      localStorage.setItem(activitySelectionKey(vendorId), JSON.stringify(selectedActivityId));
    } catch (error) {
      console.warn("Could not save selected activity:", error);
    }
  }, [cat, vendorId, selectedActivityId, activityOptions]);

  useEffect(() => {
    if (cat !== "events" || !vendorId) {
      setEventOptions([]);
      setEventOptionsLoading(false);
      return undefined;
    }
    let active = true;
    setEventOptionsLoading(true);
    getEvents(vendorId).then((events) => {
      if (!active) return;
      const list = Array.isArray(events) ? events : [];
      setEventOptions(list);
      const allEventsAllowed = isList && selectedEventId === ALL_EVENTS;
      const selectedEventExists = list.some((event) => String(event.eventId || "").trim().toLowerCase() === String(selectedEventId || "").trim().toLowerCase());
      if (!allEventsAllowed && !selectedEventExists) {
        const initialId = section.path === "guidelines" ? "" : (list[0]?.eventId || "");
        setSelectedEventId(initialId);
        if (initialId) localStorage.setItem("cityspace_selected_event_id", initialId);
        else localStorage.removeItem("cityspace_selected_event_id");
      }
    }).catch((error) => {
      if (!active) return;
      setEventOptions([]);
      if (section.path === "guidelines" || error.response?.status !== 404) {
        setApiError(error.response?.data?.message || error.message || "Unable to load your events.");
      }
      if (section.path === "guidelines") {
        setSelectedEventId("");
        localStorage.removeItem("cityspace_selected_event_id");
      }
    }).finally(() => {
      if (active) setEventOptionsLoading(false);
    });
    return () => { active = false; };
  }, [cat, isList, section.path, vendorId, selectedEventId]);

  useEffect(() => {
    if (cat !== "play" || section.path !== "photos" || !vendorId) {
      return undefined;
    }
    let active = true;
    getPlayCourts(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))).then((response) => {
      if (!active) return;
      const courts = Array.isArray(response) ? response : [];
      setPlayCourtOptions(courts);
      setSelectedPlayCourtId((current) => current === PLAY_VENUE_PHOTO_SCOPE || courts.some((court) => String(court.courtId) === current)
        ? current
        : PLAY_VENUE_PHOTO_SCOPE);
    }).catch((error) => {
      if (active) setApiError(error.response?.data?.message || error.message || "Unable to load Play courts.");
    });
    return () => { active = false; };
  }, [cat, section.path, vendorId]);

  useEffect(() => {
    if (cat !== "store" || section.path !== "photos" || !vendorId) {
      return undefined;
    }
    let active = true;
    getStoreProducts(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))).then((response) => {
      if (!active) return;
      const products = Array.isArray(response) ? response : [];
      setStoreProductOptions(products);
      setSelectedStoreProductId((current) => products.some((product) => String(product.productId) === current)
        ? current
        : STORE_GALLERY_PHOTO_SCOPE);
    }).catch((error) => {
      if (active) setApiError(error.response?.data?.message || error.message || "Unable to load Store products.");
    });
    return () => { active = false; };
  }, [cat, section.path, vendorId]);

  useEffect(() => {
    if (cat !== "play" && cat !== "dining" && cat !== "events" && cat !== "activities" && cat !== "store") { setLoading(false); return; }
    if (!vendorId) {
      setLoading(false);
      setApiError("Vendor ID is missing. Please sign in again to load business settings.");
      return;
    }
    if (cat === "events" && section.path === "guidelines" && (
      eventOptionsLoading ||
      !selectedEventId ||
      selectedEventId === ALL_EVENTS ||
      !selectedEventIsAvailable
    )) {
      setLoading(false);
      setData(blank(section.fields));
      setSavedEventGuidelines(null);
      setSavedEventGuidelinesEventId("");
      setEditingGuidelines(true);
      return;
    }
    if (cat === "events" && section.path === "photos" && !selectedEventId) {
      setLoading(false);
      return;
    }
    if (cat === "activities" && section.path !== "listing" && section.path !== "tiers" && section.path !== "offers" && !selectedActivityId) {
      setData(section.kind === "list" ? [] : blank(section.fields));
      setLoading(false);
      return;
    }
    let active = true;
    setApiError("");
    setData(getInitialData(key, cat, section));
    if (cat === "events" && section.path === "guidelines") {
      setSavedEventGuidelines(null);
      setSavedEventGuidelinesEventId("");
      setEditingGuidelines(true);
    }
    if (section.path === "profile" && (cat === "dining" || cat === "store" || cat === "play")) {
      const cachedProfile = load(key, null);
      const hasCached = cat === "play"
        ? Boolean(cachedProfile && (cachedProfile.venueName || cachedProfile.sport || cachedProfile.location || cachedProfile.address))
        : Boolean(cachedProfile && (cachedProfile.name || cachedProfile.storeName));
      setSavedRestaurantProfile(hasCached ? cachedProfile : null);
      setEditingProfile(!hasCached);
    }
    const eventFilterId = selectedEventId === ALL_EVENTS ? undefined : selectedEventId;
    const loaders = {
      listing: async () => activityRowsForVendor(vendorId),
      slots: async () => loadAllActivitySlots(activityOptions),
      inclusions: async () => {
        const policies = await getActivityPolicies(selectedActivityId).catch((error) => {
          const status = error?.response?.status;
          const message = String(error?.response?.data?.message || error?.message || "").toLowerCase();
          if (status === 404 || (status === 400 && message.includes("not found"))) return null;
          return Promise.reject(error);
        });
        return { highlights: (policies?.inclusions || []).join("\n"), guidelines: (policies?.guidelines || []).join("\n"), cancelHours: policies?.freeCancellationHours ?? "", refundPercent: policies?.refundPercentage ?? "" };
      },
      offers: async () => (await getActivityOffers(selectedActivityId)).map((offer) => ({ ...offer, title: offer.offerTitle || "", status: offer.status || "Active" })),
      photos: async () => {
        const images = await getActivityImages(selectedActivityId);
        const rows = Array.isArray(images) ? images : [];
        return { photos: rows.map((image) => image.imageUrl), photoIdsByUrl: Object.fromEntries(rows.map((image) => [image.imageUrl, image.imageId])) };
      },
      tables: async () => (await getDiningTables(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)))).map((table) => ({
        ...table,
        seats: table.capacity,
        zone: table.zoneName || "",
        status: table.tableStatus || "Available",
      })),
      categories: async () => {
        const rows = cat === "events"
          ? await getEventCategories(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)))
          : await getDiningCategories(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
        return (Array.isArray(rows) ? rows : []).map((c) => ({
          ...c,
          categoryId: c.categoryId,
          name: c.name || "",
          description: c.description || "",
          location: c.location || "",
          image: c.image ? [toEventImageUrl(c.image)] : [],
        }));
      },
      hours: async () => {
        if (cat === "dining") {
          let rows = [];
          try {
            rows = await getDiningOpeningHours(vendorId);
          } catch (error) {
            if (error.response?.status !== 404) {
              console.error("Error loading dining hours:", error);
            }
          }
          if (!rows || rows.length === 0) {
            const cached = load(key, null);
            if (Array.isArray(cached?.hours) && cached.hours.length > 0) {
              return { hours: cached.hours.map(normalizeHourRange) };
            }
          }
          const dayNames = { MONDAY: "Mon", TUESDAY: "Tue", WEDNESDAY: "Wed", THURSDAY: "Thu", FRIDAY: "Fri", SATURDAY: "Sat", SUNDAY: "Sun" };
          const current = new Map((rows || []).map((row) => [String(row.dayOfWeek || "").toUpperCase(), row]));
          const order = ["SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY"];
          return { hours: order.map((day) => {
            const row = current.get(day);
            if (!row) {
              const cached = (load(key, null)?.hours || []).find((h) => h.day === dayNames[day]);
              return cached || { day: dayNames[day], open: "09:00", close: "22:00", closed: dayNames[day] === "Sun" };
            }
            const open = String(row.slotStartTime || "09:00").slice(0, 5);
            const close = String(row.slotEndTime || "22:00").slice(0, 5);
            const [openHour, openMinute] = open.split(":").map(Number);
            const [closeHour, closeMinute] = close.split(":").map(Number);
            const invalidRange = openHour * 60 + openMinute >= closeHour * 60 + closeMinute;
            const closed = String(row.status || "OPEN").toUpperCase() === "CLOSED";
            return {
              day: dayNames[day],
              open: invalidRange && !closed ? "09:00" : open,
              close: invalidRange && !closed ? "22:00" : close,
              closed,
            };
          }) };
        }
        const result = (await getPlayOperatingHours(vendorId).catch((error) => (error.response?.status === 404 ? {} : Promise.reject(error)))) || {};
        const availability = result.weeklyAvailability || {};
        const byDay = Array.isArray(availability)
          ? Object.fromEntries(availability.map((h) => [String(h.day || h.dayOfWeek || "").slice(0, 3), h]))
          : Object.fromEntries(Object.entries(availability).map(([d, h]) => [String(d).slice(0, 3), h]));
        const hasAny = Object.keys(byDay).length > 0;
        const hours = hasAny
          ? DAYS.map((day) => {
              const h = byDay[day];
              return h
                ? { day, open: h.open || h.openTime || "09:00", close: h.close || h.closeTime || "22:00", closed: !!h.closed }
                : { day, open: "09:00", close: "22:00", closed: day === "Sun" };
            })
          : defHours();
        return { hours, _hasSavedHours: hasAny };
      },
      offers: async () => {
        const rows = await getDiningOffers(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
        return (rows || []).map((offer) => ({
          offerId: offer.offerId,
          id: offer.id || `DIN_${vendorId}`,
          title: offer.offerTitle || "",
          description: offer.offerDescription || "",
          startDate: offer.startDate || "",
          endDate: offer.endDate || "",
          slotsLeft: offer.slotsLeft ?? "",
          bookingRequired: Boolean(offer.bookingRequired),
          status: offer.status === "INACTIVE" ? "PAUSED" : offer.status || "ACTIVE",
        }));
      },
      menu: async () => {
        let response;
        try {
          response = await getDiningMenuImages(vendorId);
        } catch (error) {
          if (error.response?.status !== 404) throw error;
          response = { menuImages: [] };
        }
        return { menuImages: (response?.menuImages || []).map(toEventImageUrl) };
      },
      profile: async () => {
        if (cat === "dining") {
          let savedProfile = {};
          try { savedProfile = JSON.parse(localStorage.getItem(key) || "{}"); } catch {}
          let profile = null;
          try { profile = await getDiningProfile(vendorId); } catch (error) {
            if (error.response?.status !== 404) throw error;
          }
          const catRows = await getDiningCategories(vendorId).catch(() => []);
          const catNames = [...new Set([
            ...(Array.isArray(catRows) ? catRows : []).map((c) => String(c.name || "").trim()),
            String(profile?.restaurantType || "").trim(),
          ].filter(Boolean))];
          setDiningCategoryOptions(catNames);
          try {
            localStorage.removeItem(
              vendorId ? `cityspace_dining_profile_inputs_blank_${vendorId}` : "cityspace_dining_profile_inputs_blank"
            );
          } catch {}
          return {
            name: profile?.restaurantName || savedProfile.name || "",
            category: profile?.restaurantType || savedProfile.category || "",
            shortDescription: savedProfile.shortDescription || "",
            keywords: savedProfile.keywords || "",
            location: profile?.restaurantAddress || profile?.city || savedProfile.location || savedProfile.address || "",
            description: profile?.businessDescription || savedProfile.description || "",
            logo: profile?.restaurantLogo ? [profile.restaurantLogo] : (Array.isArray(savedProfile.logo) ? savedProfile.logo : []),
            _diningDetails: profile,
          };
        }
        const p = (await getPlayVenueProfile(vendorId).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error)))) || {};
        return { venueName: p.venueName || "", sport: p.sport || "", indoorOutdoor: p.venueType || "", phone: p.phone || "", location: p.address || "", description: p.description || "" };
      },
      courts: async () => (await getPlayCourts(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)))).map((c) => ({ ...c, court: c.courtName })),
      slots: async () => {
        if (cat === "dining") {
          const rows = await getDiningSlots(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          return (rows || []).map((slot) => ({
            slotId: slot.slotId,
            slotDate: slot.slotDate || "",
            startTime: String(slot.slotStartTime || "").slice(0, 5),
            endTime: String(slot.slotEndTime || "").slice(0, 5),
            status: slot.status || "ACTIVE",
          }));
        }
        const courts = await getPlayCourts(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
        const slots = (await Promise.all(courts.map((court) => getPlayTimeSlots(vendorId, court.courtId).catch(() => [])))).flat();
        return slots.map((slot) => ({
          ...slot,
          date: formatDateYYYYMMDD(slot.slotDate),
          slotTiming: [formatTimeHHMM(slot.startTime), formatTimeHHMM(slot.endTime)].filter(Boolean).join(" - "),
        }));
      },
      photos: async () => {
        try {
          const photos = filterPlayPhotosForScope(await getPlayPhotos(vendorId), selectedPlayCourtId);
          return {
            photos: photos.map((photo) => toPhotoUrl(photo.imagePath)),
            photoIdsByUrl: Object.fromEntries(photos.map((photo) => [toPhotoUrl(photo.imagePath), photo.photoId])),
          };
        } catch (error) {
          console.warn("Could not load photos from server:", error);
          const cached = load(key, null);
          return {
            photos: (Array.isArray(cached?.photos) ? cached.photos : []).map(toPhotoUrl),
            photoIdsByUrl: cached?.photoIdsByUrl || {},
          };
        }
      },
      amenities: async () => {
        const a = (await getPlayAmenitiesSafety(vendorId).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error)))) || {};
        const flagAmenities = [["parkingAvailable", "Free parking"], ["restroomsAvailable", "Toilets"], ["foodBeveragesAvailable", "Food & beverages"], ["lockerFacility", "Lockers"], ["seatingWaitingArea", "Seating area"], ["birthdayPartyBookings", "Birthday bookings"]].filter(([key]) => yesNo(a[key])).map(([, label]) => label);
        const amenities = Array.isArray(a.amenities) && a.amenities.length > 0
          ? [...new Set([...a.amenities, ...flagAmenities])]
          : flagAmenities;
        const safety = [["firstAidAvailable", "First aid"], ["trainedStaffAvailable", "Trained staff"], ["safetyInstructionsProvided", "Safety instructions"]].filter(([key]) => yesNo(a[key])).map(([, label]) => label).concat(a.safetyEquipment || []);
        return { amenities, safety, supervision: a.adultSupervisionRequired || "", ageRange: a.suitableAges || "" };
      },
      policies: async () => {
        const p = (await getPlayPolicies(vendorId).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error)))) || {};
        return {
          cancellation: p.cancellationPolicy || "",
          reschedule: p.reschedulePolicy || "",
          faqs: (p.faqs || [])
            .map((faq) => {
              const q = String(faq?.question || "").trim();
              const a = String(faq?.answer || "").trim();
              if (!q) return "";
              return a ? `${q}: ${a}` : q;
            })
            .filter(Boolean)
            .join("\n"),
        };
      },
    };
    if (cat === "events") {
      Object.assign(loaders, {
        events: async () => {
          const evRows = await getEvents(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          return (evRows || []).map((event) => ({
            ...event,
            category: event.categoryName || "",
            description: event.eventDescription || "",
            date: formatDateYYYYMMDD(event.eventDate),
            startTime: event.eventTime || "",
            duration: formatEventDurationHours(event.durationMinutes),
            venue: event.venueName || "",
            location: event.eventLocation || "",
            price: event.eventPrice ?? "",
            status: eventStatusLabel(event.eventStatus),
            banner: (event.eventImages || []).map(toEventImageUrl),
          }));
        },
        tiers: async () => (await getEventTicketCategories(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)))).map((item) => ({ ...item, event: item.eventName || "" })),
        slots: async () => (await getEventSlots(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)))).map((item) => ({ ...item, event: item.eventName || "", date: item.slotDate || "", startTime: item.slotTime || "", endTime: item.endTime || "", capacity: item.totalCapacity ?? "" })),
        artists: async () => (await getEventArtists(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)))).map((item) => ({ ...item, name: item.artistName || "", bio: item.artistBio || "", image: item.artistImage ? [toEventImageUrl(item.artistImage)] : [] })),
        guidelines: async () => {
          const item = await getEventGuidelines(vendorId, selectedEventId).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error)));
          return { highlights: item?.inclusions || "", guidelines: item?.guidelines || "", cancellation: item?.cancellationPolicy || "", faqs: item?.faqs || "" };
        },
        offers: async () => (await getEventOffers(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)))).map((item) => ({ ...item, title: item.offerTitle || "", status: offerStatusLabel(item.status) })),
        photos: async () => {
          const response = await getEventPhotos(vendorId, eventFilterId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          const rows = Array.isArray(response) ? response : [];
          const storedVisibleIds = load(eventPhotoVisibleStorageKey, []);
          const visibleIds = new Set((Array.isArray(storedVisibleIds) ? storedVisibleIds : []).map(String));
          return {
            photos: rows.map((photo) => toEventImageUrl(photo.photoPath)),
            photoIdsByUrl: Object.fromEntries(rows.map((photo) => [toEventImageUrl(photo.photoPath), photo.photoId])),
            visiblePhotos: rows.filter((photo) => visibleIds.has(String(photo.photoId))).map((photo) => toEventImageUrl(photo.photoPath)),
          };
        },
      });
    }
    if (cat === "activities") {
      Object.assign(loaders, {
        tiers: async () => loadAllActivityTicketCategories(activityOptions),
        slots: async () => loadAllActivitySlots(activityOptions),
        inclusions: async () => {
          const policies = await getActivityPolicies(selectedActivityId).catch((error) => {
            const status = error?.response?.status;
            const message = String(error?.response?.data?.message || error?.message || "").toLowerCase();
            if (status === 404 || (status === 400 && message.includes("not found"))) return null;
            return Promise.reject(error);
          });
          return { highlights: (policies?.inclusions || []).join("\n"), guidelines: (policies?.guidelines || []).join("\n"), cancelHours: policies?.freeCancellationHours ?? "", refundPercent: policies?.refundPercentage ?? "" };
        },
        offers: async () => loadAllActivityOffers(activityOptions),
        photos: async () => {
          const images = await getActivityImages(selectedActivityId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          const rows = Array.isArray(images) ? images : [];
          return { photos: rows.map((image) => image.imageUrl), photoIdsByUrl: Object.fromEntries(rows.map((image) => [image.imageUrl, image.imageId])) };
        },
        hours: async () => {
          const response = await getActivityWorkingHours(selectedActivityId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          const dayNames = { MONDAY: "Mon", TUESDAY: "Tue", WEDNESDAY: "Wed", THURSDAY: "Thu", FRIDAY: "Fri", SATURDAY: "Sat", SUNDAY: "Sun" };
          const rows = Array.isArray(response) ? response : [];
          if (!rows.length) return { hours: defHours() };
          const byDay = new Map(rows.map((row) => [dayNames[String(row.dayOfWeek || "").toUpperCase()] || row.dayOfWeek, row]));
          return {
            hours: DAYS.map((day) => {
              const row = byDay.get(day);
              if (!row) return { day, open: "09:00", close: "22:00", closed: day === "Sun" };
              return {
                day,
                open: formatTimeHHMM(row.openTime, "09:00"),
                close: formatTimeHHMM(row.closeTime, "22:00"),
                closed: !!row.closed,
              };
            }),
          };
        },
      });
    }
    if (cat === "store") {
      const storeDayNames = { MONDAY: "Mon", TUESDAY: "Tue", WEDNESDAY: "Wed", THURSDAY: "Thu", FRIDAY: "Fri", SATURDAY: "Sat", SUNDAY: "Sun" };
      const dayOrder = DAYS;
      Object.assign(loaders, {
        profile: async () => {
          const [store, catRows] = await Promise.all([
            getStoreByVendorId(vendorId).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error))),
            getStoreCategories(vendorId).catch(() => []),
          ]);
          const catNames = [...new Set((Array.isArray(catRows) ? catRows : []).map((c) => String(c.categoryName || "").trim()).filter(Boolean))];
          setStoreCategoryOptions(catNames);
          const cached = load(key, {}) || {};
          if (!store) return cached;
          return {
            ...cached,
            storeName: store.storeName || cached.storeName || "",
            category: store.storeCategory || store.mainCategory || cached.category || "",
            shortDescription: store.businessType || cached.shortDescription || "",
            location: [store.streetAddress, store.area, store.city, store.state, store.postalCode].filter(Boolean).join(", ") || cached.location || "",
            about: store.storeDescription || cached.about || "",
            logo: store.storeLogo ? [store.storeLogo] : [],
            _storeRecord: store,
          };
        },
        products: async () => {
          const [rows, catRows] = await Promise.all([
            getStoreProducts(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))),
            getStoreCategories(vendorId).catch(() => []),
          ]);
          const catNames = [...new Set((Array.isArray(catRows) ? catRows : []).map((c) => String(c.categoryName || "").trim()).filter(Boolean))];
          setStoreCategoryOptions(catNames);
          return (Array.isArray(rows) ? rows : []).map((p) => ({
            ...p,
            quantity: p.stockQuantity ?? 0,
            location: p.productLocation || "",
            image: p.productImage ? [p.productImage] : [],
          }));
        },
        categories: async () => {
          const rows = await getStoreCategories(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          const catNames = [...new Set((Array.isArray(rows) ? rows : []).map((c) => String(c.categoryName || "").trim()).filter(Boolean))];
          setStoreCategoryOptions(catNames);
          return (Array.isArray(rows) ? rows : []).map((c) => ({
            ...c,
            name: c.categoryName || "",
            description: c.description || "",
            location: c.location || "",
            image: c.image ? [c.image] : [],
          }));
        },
        policies: async () => {
          const rows = await getStorePolicies(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          const byType = Object.fromEntries((Array.isArray(rows) ? rows : []).map((p) => [String(p.policyType || "").toUpperCase(), p]));
          return {
            processingTime: byType.PROCESSING_TIME?.policyDescription || "",
            returnPolicy: byType.RETURN_POLICY?.policyDescription || "",
            cancellationPolicy: byType.CANCELLATION_POLICY?.policyDescription || "",
            shipping: byType.SHIPPING?.policyDescription || "",
            _policyIdsByType: {
              PROCESSING_TIME: byType.PROCESSING_TIME?.policyId || "",
              RETURN_POLICY: byType.RETURN_POLICY?.policyId || "",
              CANCELLATION_POLICY: byType.CANCELLATION_POLICY?.policyId || "",
              SHIPPING: byType.SHIPPING?.policyId || "",
            },
          };
        },
        hours: async () => {
          const rows = await getStoreHours(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          const list = Array.isArray(rows) ? rows : [];
          if (!list.length) return { hours: defHours() };
          const byDay = new Map(list.map((row) => [storeDayNames[String(row.dayOfWeek || "").toUpperCase()] || row.dayOfWeek, row]));
          return {
            hours: dayOrder.map((day) => {
              const row = byDay.get(day);
              if (!row) return { day, open: "09:00", close: "22:00", closed: day === "Sun" };
              return {
                day,
                open: formatTimeHHMM(row.openingTime, "09:00"),
                close: formatTimeHHMM(row.closingTime, "22:00"),
                closed: !!row.closed,
              };
            }),
          };
        },
        offers: async () => {
          const rows = await getStoreOffers(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          return (Array.isArray(rows) ? rows : []).map((offer) => ({
            ...offer,
            title: offer.offerTitle || "",
            description: offer.offerDescription || "",
            startDate: offer.startDate ? String(offer.startDate).slice(0, 10) : "",
            endDate: offer.endDate ? String(offer.endDate).slice(0, 10) : "",
            slotsLeft: offer.slotsLeft ?? "",
            bookingRequired: Boolean(offer.bookingRequired),
            status: offerStatusLabel(offer.status),
          }));
        },
        photos: async () => {
          if (selectedStoreProductId !== STORE_GALLERY_PHOTO_SCOPE) {
            const products = await getStoreProducts(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
            const product = (Array.isArray(products) ? products : []).find((item) => String(item.productId) === selectedStoreProductId);
            if (!product) throw new Error("The selected product could not be found.");
            return { photos: product.productImage ? [product.productImage] : [], photoIdsByUrl: {} };
          }
          const rows = await getStorePhotos(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          const list = (Array.isArray(rows) ? rows : []).filter(
            (p) => String(p.photoType || "GALLERY").toUpperCase() !== "CATALOGUE"
          );
          return {
            photos: list.map((p) => p.photoUrl),
            photoIdsByUrl: Object.fromEntries(list.map((p) => [p.photoUrl, p.photoId])),
          };
        },
        catalogue: async () => {
          const rows = await getStorePhotos(vendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error)));
          const list = (Array.isArray(rows) ? rows : []).filter(
            (p) => String(p.photoType || "").toUpperCase() === "CATALOGUE"
          );
          return {
            photos: list.map((p) => p.photoUrl),
            photoIdsByUrl: Object.fromEntries(list.map((p) => [p.photoUrl, p.photoId])),
          };
        },
      });
    }
    if (!loaders[section.path]) { setLoading(false); return; }
    setLoading(true);
    loaders[section.path]().then((remote) => {
      if (!active || !remote) return;
      if (cat === "dining" && section.path === "hours") {
        setSavedHours(remote.hours || []);
      }
      if (cat === "store" && section.path === "profile") {
        if (remote.storeName) {
          setSavedRestaurantProfile(remote);
          setEditingProfile(false);
        } else {
          setSavedRestaurantProfile(null);
          setEditingProfile(true);
        }
      }
      if (cat === "dining" && section.path === "profile") {
        if (remote.name) {
          setSavedRestaurantProfile(remote);
          setEditingProfile(false);
        } else {
          setSavedRestaurantProfile(null);
          setEditingProfile(true);
        }
      }
      if (cat === "play" && section.path === "profile") {
        if (remote.venueName || remote.sport || remote.location) {
          setSavedRestaurantProfile(remote);
          setEditingProfile(false);
        } else {
          setSavedRestaurantProfile(null);
          setEditingProfile(true);
        }
      }
      if (cat === "play" && ["amenities", "hours", "policies"].includes(section.path)) {
        if (hasPlaySectionData(section.path, remote)) {
          setSavedPlaySection(remote);
          setEditingPlaySection(false);
        } else {
          setSavedPlaySection(null);
          setEditingPlaySection(true);
        }
      }
      if (cat === "events" && section.path === "guidelines") {
        if (hasGuidelineValues(remote)) {
          setSavedEventGuidelines(remote);
          setSavedEventGuidelinesEventId(selectedEventId);
          setEditingGuidelines(false);
        } else {
          setSavedEventGuidelines(null);
          setSavedEventGuidelinesEventId("");
          setEditingGuidelines(true);
        }
      }
      if (cat === "activities" && section.path === "inclusions") {
        if (hasActivityPolicyValues(remote)) {
          setSavedActivityPolicies(remote);
          setEditingActivityPolicies(false);
        } else {
          setSavedActivityPolicies(null);
          setEditingActivityPolicies(true);
        }
      }
      if (cat === "events" && section.path === "photos") {
        setSavedEventPhotoPreviews(remote.visiblePhotos || []);
      }
      setData(section.kind === "list"
        ? (Array.isArray(remote) ? remote : [])
        : { ...blank(section.fields), ...remote });
    }).catch((error) => {
      if (active) {
        const responseData = error.response?.data;
        const message = responseData?.message || responseData?.error || (typeof responseData === "string" ? responseData : "") || error.message || `Unable to load ${cat} settings.`;
        const status = error.response?.status;
        setApiError(
          cat === "events" && section.path === "events"
            ? `Unable to load My events${status ? ` (HTTP ${status})` : ""}: ${message}`
            : message
        );
      }
    }).finally(() => { if (active) setLoading(false); });
    return () => { active = false; };
  }, [cat, section, vendorId, selectedEventId, selectedEventIsAvailable, eventOptionsLoading, selectedActivityId, selectedPlayCourtId, selectedStoreProductId, activityOptions]);

  useEffect(() => {
    if (cat === "dining" && section.path === "tables" && vendorId) {
      getDiningSlots(vendorId)
        .then((rows) => setDiningSlots((rows || []).map((slot) => ({
          slotId: slot.slotId,
          slotDate: slot.slotDate || "",
          startTime: String(slot.slotStartTime || "").slice(0, 5),
          endTime: String(slot.slotEndTime || "").slice(0, 5),
          status: slot.status || "ACTIVE",
        }))))
        .catch(() => setDiningSlots([]));
    } else {
      setDiningSlots([]);
      setDiningSlotEdit(null);
    }
  }, [cat, section.path, vendorId]);

  useEffect(() => {
    if (cat !== "events" || section.path !== "events" || !vendorId) {
      setEventCategoryOptions([]);
      setEventCategoryLoading(false);
      setEventCategoryError("");
      return undefined;
    }

    let active = true;
    setEventCategoryLoading(true);
    setEventCategoryError("");
    getEventCategories(vendorId)
      .then((rows) => {
        if (!active) return;
        if (!Array.isArray(rows)) {
          throw new Error("The event categories API returned an unexpected response.");
        }
        setEventCategoryOptions([...new Set(
          rows
            .map((category) => String(category.name || "").trim())
            .filter(Boolean)
        )]);
      })
      .catch((error) => {
        if (active) {
          const responseData = error.response?.data;
          const message = responseData?.message || responseData?.error || (typeof responseData === "string" ? responseData : "") || error.message || "Request failed.";
          const status = error.response?.status;
          setEventCategoryOptions([]);
          setEventCategoryError(`Unable to load event categories${status ? ` (HTTP ${status})` : ""}: ${message}`);
        }
      })
      .finally(() => {
        if (active) setEventCategoryLoading(false);
      });

    return () => {
      active = false;
    };
  }, [cat, section.path, vendorId]);

  useEffect(() => {
    if (cat !== "store" || !["profile", "categories", "products"].includes(section.path) || !vendorId) {
      return undefined;
    }

    let active = true;
    getStoreCategories(vendorId)
      .then((rows) => {
        if (!active) return;
        setStoreCategoryOptions([...new Set(
          (Array.isArray(rows) ? rows : [])
            .map((category) => String(category.categoryName || "").trim())
            .filter(Boolean)
        )]);
      })
      .catch((error) => {
        if (active && error.response?.status !== 404) {
          setApiError(error.response?.data?.message || error.message || "Unable to load store categories.");
        }
      });

    return () => {
      active = false;
    };
  }, [cat, section.path, vendorId]);

  const persistDiningSlots = async (nextSlots) => {
    if (persistingRef.current) return false;
    persistingRef.current = true;
    setSaving(true);
    setApiError("");
    try {
      if (!vendorId) throw new Error("Vendor ID is missing. Please sign in again.");
      const previous = diningSlots;
      const createdSlots = [];
      for (const slot of nextSlots) {
        if (!isValidISODate(String(slot.slotDate || ""))) {
          throw new Error("Enter a valid date in YYYY-MM-DD format.");
        }
        if (slot.slotDate < getTodayLocalDate()) {
          throw new Error("Time slot date cannot be in the past.");
        }
        if (!slot.startTime || !slot.endTime) {
          throw new Error("Start time and end time are required.");
        }
        if (slot.startTime >= slot.endTime) {
          throw new Error("Start time must be before end time.");
        }
        const prevSlot = slot.slotId
          ? previous.find((item) => item.slotId === slot.slotId)
          : null;
        if (
          prevSlot &&
          (prevSlot.slotDate || "") === (slot.slotDate || "") &&
          prevSlot.startTime === slot.startTime &&
          prevSlot.endTime === slot.endTime &&
          (prevSlot.status || "ACTIVE") === (slot.status || "ACTIVE")
        ) {
          continue;
        }
        const payload = {
          slotDate: slot.slotDate,
          slotStartTime: slot.startTime,
          slotEndTime: slot.endTime,
          status: slot.status || "ACTIVE",
        };
        if (slot.slotId) await updateDiningSlot(vendorId, slot.slotId, payload);
        else {
          const created = await createDiningSlot(vendorId, payload);
          createdSlots.push({ ...slot, slotId: created?.slotId });
        }
      }
      for (const slot of previous) {
        if (slot.slotId && !nextSlots.some((item) => item.slotId === slot.slotId)) {
          await deleteDiningSlot(vendorId, slot.slotId);
        }
      }
      const refreshed = await getDiningSlots(vendorId);
      const refreshedSlots = (refreshed || []).map((slot) => ({
        slotId: slot.slotId,
        slotDate: slot.slotDate || "",
        startTime: String(slot.slotStartTime || "").slice(0, 5),
        endTime: String(slot.slotEndTime || "").slice(0, 5),
        status: slot.status || "ACTIVE",
      }));

      // Some API responses omit slots whose dates have already passed.
      // Keep every slot that was just saved so editing a past-date slot
      // does not make it disappear from the table after a successful update.
      const refreshedIds = new Set(
        refreshedSlots.filter((slot) => slot.slotId != null).map((slot) => String(slot.slotId))
      );
      const savedSlots = nextSlots.map((slot) => {
        if (slot.slotId != null) return slot;
        const created = createdSlots.find((createdSlot) =>
          createdSlot.slotDate === slot.slotDate &&
          createdSlot.startTime === slot.startTime &&
          createdSlot.endTime === slot.endTime
        );
        return created?.slotId != null ? { ...slot, slotId: created.slotId } : slot;
      });
      const savedButNotReturned = savedSlots.filter((slot) => {
        if (slot.slotId != null) return !refreshedIds.has(String(slot.slotId));
        return !refreshedSlots.some((savedSlot) =>
          savedSlot.slotDate === slot.slotDate &&
          savedSlot.startTime === slot.startTime &&
          savedSlot.endTime === slot.endTime
        );
      });

      const visibleSlots = [...refreshedSlots, ...savedButNotReturned]
        .sort((a, b) =>
          String(a.slotDate || "").localeCompare(String(b.slotDate || "")) ||
          String(a.startTime || "").localeCompare(String(b.startTime || ""))
        );

      setDiningSlots(visibleSlots);
      return true;
    } catch (error) {
      setApiError(error?.response?.data?.message || error?.response?.data || error?.message || "Unable to save time slot.");
      return false;
    } finally {
      persistingRef.current = false;
      setSaving(false);
    }
  };

  const persist = async (next) => {
    if (persistingRef.current) return false;
    persistingRef.current = true;
    setSaving(true);
    const prevSnapshot = data;
    if (cat === "dining" && section.path === "hours") {
      next = { ...next, hours: (next.hours || []).map(normalizeHourRange) };
    }
    if (!isList) {
      setData(next);
    }
    setApiError("");
    try {
      if (cat === "activities") {
        if (!vendorId) throw new Error("Vendor ID is missing. Please sign in again.");
        if (section.path === "listing") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const prev of previous) {
            if (prev.activityId && !current.some((item) => item.activityId === prev.activityId)) {
              await deleteActivity(prev.activityId);
              const ids = load(activityIdsKey(vendorId), []).filter((id) => id !== prev.activityId);
              try { localStorage.setItem(activityIdsKey(vendorId), JSON.stringify(ids)); } catch { /* ignore */ }
              const metaMap = load(activityMetaKey(vendorId), {});
              delete metaMap[prev.activityId];
              try { localStorage.setItem(activityMetaKey(vendorId), JSON.stringify(metaMap)); } catch { /* ignore */ }
            }
          }
          for (const row of current) {
            if (!String(row.title || "").trim()) throw new Error("Activity name is required.");
            const payload = buildActivityRequestPayload(vendorId, row);
            const metaEntry = {
              date: row.date || "",
              startTime: row.startTime || "",
              durationText: row.duration || "",
              ageLimit: row.ageLimit || "",
              organizer: row.organizer || "",
              address: row.address || "",
              status: row.status || "Live",
            };
            if (!row.activityId) {
              const created = await createActivity(payload);
              if (created?.activityId) {
                const ids = load(activityIdsKey(vendorId), []);
                if (!ids.includes(created.activityId)) {
                  localStorage.setItem(activityIdsKey(vendorId), JSON.stringify([...ids, created.activityId]));
                }
                const metaMap = load(activityMetaKey(vendorId), {});
                metaMap[created.activityId] = metaEntry;
                try { localStorage.setItem(activityMetaKey(vendorId), JSON.stringify(metaMap)); } catch { /* ignore */ }
                const listingSeats = row.seats === "" || row.seats == null ? NaN : Number(row.seats);
                if (row.date && row.startTime && Number.isFinite(listingSeats) && listingSeats >= 1) {
                  await createActivitySlot({
                    activityId: created.activityId,
                    slotDate: row.date,
                    startTime: row.startTime,
                    endTime: computeActivitySlotEndTime(row.startTime, row.duration) || row.startTime,
                    capacity: listingSeats,
                    status: "ACTIVE",
                  }).catch(() => null);
                }
              }
            } else {
              const prev = previous.find((item) => item.activityId === row.activityId);
              const changed = !prev || JSON.stringify(prev) !== JSON.stringify(row);
              if (changed) {
                await updateActivity(row.activityId, payload);
                const metaMap = load(activityMetaKey(vendorId), {});
                metaMap[row.activityId] = metaEntry;
                try { localStorage.setItem(activityMetaKey(vendorId), JSON.stringify(metaMap)); } catch { /* ignore */ }
              }
            }
          }
          next = await activityRowsForVendor(vendorId);
          setActivityOptions(next);
        } else if (section.path === "slots") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const prev of previous) {
            if (prev.slotId && !current.some((item) => String(item.slotId) === String(prev.slotId))) {
              await deleteActivitySlot(prev.slotId);
            }
          }
          for (const slot of current) {
            const matchedAct = activityOptions.find(
              (item) => String(item.title || "").trim().toLowerCase() === String(slot.activity || "").trim().toLowerCase()
            );
            const targetActivityId = matchedAct?.activityId || slot.activityId || selectedActivityId;
            if (!targetActivityId) throw new Error("Create an activity before adding schedule slots.");
            if (!slot.date || !slot.time) throw new Error("Date and start time are required for schedule slots.");
            if (!Number.isFinite(Number(slot.capacity)) || Number(slot.capacity) < 1) {
              throw new Error("Capacity must be at least 1 for schedule slots.");
            }
            const startHHMM = formatTimeHHMM(slot.time);
            const endHHMM = formatTimeHHMM(slot.endTime);
            if (endHHMM && endHHMM <= startHHMM) {
              throw new Error("End time must be after start time.");
            }
            const resolvedEnd = endHHMM
              || (computeActivitySlotEndTime(startHHMM, matchedAct?.duration) || startHHMM);
            const slotPayload = {
              activityId: targetActivityId,
              slotDate: slot.date,
              startTime: startHHMM,
              endTime: resolvedEnd,
              capacity: Number(slot.capacity),
              status: slot.status || "ACTIVE",
            };
            if (!slot.slotId) {
              await createActivitySlot(slotPayload);
            } else {
              const prev = previous.find((item) => String(item.slotId) === String(slot.slotId));
              if (!prev || JSON.stringify(prev) !== JSON.stringify(slot)) {
                await updateActivitySlot(slot.slotId, slotPayload);
              }
            }
          }
          next = await loadAllActivitySlots(activityOptions);
        } else if (section.path === "tiers") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const prev of previous) {
            const prevKey = prev.id || prev.ticketCategoryId;
            if (prevKey && !current.some((row) => (row.id || row.ticketCategoryId) === prevKey)) {
              await deleteActivityTicketCategory(prevKey);
            }
          }
          for (const row of current) {
            const rowKey = row.id || row.ticketCategoryId;
            const matchedAct = activityOptions.find(
              (item) => String(item.title || "").trim().toLowerCase() === String(row.activity || "").trim().toLowerCase()
            );
            const targetActivityId = matchedAct?.activityId || row.activityId || selectedActivityId;
            if (!targetActivityId) throw new Error("Create an activity before adding ticket categories.");
            if (!String(row.tier || "").trim()) throw new Error("Tier is required.");
            if (row.price === "" || row.price == null || !Number.isFinite(Number(row.price)) || Number(row.price) < 0) {
              throw new Error("Enter a valid ticket price.");
            }
            if (row.capacity === "" || row.capacity == null || !Number.isFinite(Number(row.capacity)) || Number(row.capacity) < 1) {
              throw new Error("Enter a valid capacity (at least 1).");
            }
            const tierPayload = {
              activityId: targetActivityId,
              tier: String(row.tier).trim(),
              price: Number(row.price),
              capacity: Number(row.capacity),
              perks: String(row.perks || "").trim(),
            };
            if (!rowKey) {
              await createActivityTicketCategory(tierPayload);
            } else {
              const prev = previous.find((item) => (item.id || item.ticketCategoryId) === rowKey);
              if (!prev || JSON.stringify(prev) !== JSON.stringify(row)) {
                await updateActivityTicketCategory(rowKey, tierPayload);
              }
            }
          }
          next = await loadAllActivityTicketCategories(activityOptions);
        } else if (section.path === "inclusions") {
          if (!selectedActivityId) throw new Error("Create an activity before saving its policies.");
          await saveActivityPolicies({
            activityId: selectedActivityId,
            inclusions: String(next.highlights || "").split("\n").map((value) => value.trim()).filter(Boolean),
            guidelines: String(next.guidelines || "").split("\n").map((value) => value.trim()).filter(Boolean),
            freeCancellationHours: next.cancelHours === "" ? null : Number(next.cancelHours),
            refundPercentage: next.refundPercent === "" ? null : Number(next.refundPercent),
          });
        } else if (section.path === "offers") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const offer of current) {
            const matchedAct = activityOptions.find(
              (item) => String(item.title || "").trim().toLowerCase() === String(offer.title || "").trim().toLowerCase()
            );
            const targetActivityId = matchedAct?.activityId || offer.activityId || selectedActivityId;
            if (!targetActivityId) throw new Error("Create an activity before adding offers.");
            if (!String(offer.title || "").trim()) throw new Error("Offer title is required.");
            if (!offer.startDate || !offer.endDate) throw new Error("Start date and end date are required for offers.");
            const payload = { activityId: targetActivityId, offerTitle: offer.title, description: offer.description || "", startDate: offer.startDate, endDate: offer.endDate, slotsLeft: offer.slotsLeft === "" ? 0 : Number(offer.slotsLeft), bookingRequired: Boolean(offer.bookingRequired), status: offer.status || "Active" };
            if (offer.offerId) {
              const prev = previous.find((item) => item.offerId === offer.offerId);
              const unchanged = prev &&
                String(prev.activityId || "") === String(targetActivityId) &&
                String(prev.title || "") === String(offer.title || "") &&
                String(prev.description || "") === String(offer.description || "") &&
                String(prev.startDate || "") === String(offer.startDate || "") &&
                String(prev.endDate || "") === String(offer.endDate || "") &&
                String(prev.slotsLeft ?? "") === String(offer.slotsLeft ?? "") &&
                Boolean(prev.bookingRequired) === Boolean(offer.bookingRequired) &&
                String(prev.status || "Active") === String(offer.status || "Active");
              if (!unchanged) await updateActivityOffer(offer.offerId, payload);
            } else {
              await createActivityOffer(payload);
            }
          }
          for (const offer of previous) if (offer.offerId && !current.some((item) => item.offerId === offer.offerId)) await deleteActivityOffer(offer.offerId);
          next = await loadAllActivityOffers(activityOptions);
        } else if (section.path === "hours") {
          if (!selectedActivityId) throw new Error("Select an activity before saving working hours.");
          const dayNames = { Mon: "MONDAY", Tue: "TUESDAY", Wed: "WEDNESDAY", Thu: "THURSDAY", Fri: "FRIDAY", Sat: "SATURDAY", Sun: "SUNDAY" };
          const payload = (next.hours || []).map((row) => ({
            dayOfWeek: dayNames[row.day] || row.day,
            openTime: row.closed ? null : (formatTimeHHMM(row.open, "09:00") || "09:00"),
            closeTime: row.closed ? null : (formatTimeHHMM(row.close, "22:00") || "22:00"),
            closed: !!row.closed,
          }));
          const rows = await saveActivityWorkingHours(selectedActivityId, payload);
          const mappedRows = (Array.isArray(rows) ? rows : []).map((row) => ({
            day: Object.entries(dayNames).find(([, day]) => day === String(row.dayOfWeek || "").toUpperCase())?.[0] || row.dayOfWeek,
            open: formatTimeHHMM(row.openTime, "09:00"),
            close: formatTimeHHMM(row.closeTime, "22:00"),
            closed: !!row.closed,
          }));
          setSavedHours(mappedRows);
          if (mappedRows.length) {
            const byDay = new Map(mappedRows.map((row) => [row.day, row]));
            next = { ...next, hours: DAYS.map((day) => byDay.get(day) || { day, open: "09:00", close: "22:00", closed: day === "Sun" }) };
          }
        } else if (section.path === "photos") {
          if (!selectedActivityId) throw new Error("Create an activity before adding photos.");
          const rawPhotos = Array.isArray(next.photos) ? next.photos : [];
          const files = await dataUrlsToFiles(rawPhotos, "activity-photo");
          const previous = new Set(Object.keys(data.photoIdsByUrl || data.imageIdsByUrl || {}));
          const pending = rawPhotos.filter((url) => typeof url === "string" && !url.startsWith("data:") && !previous.has(url));
          if (!files.length && !pending.length) throw new Error("Choose at least one new photo to upload.");
          if (files.length) await uploadActivityImages(selectedActivityId, files);
          for (const imageUrl of pending) await createActivityImage({ activityId: selectedActivityId, imageUrl });
          const images = await getActivityImages(selectedActivityId);
          const rows = Array.isArray(images) ? images : [];
          next = { photos: rows.map((image) => image.imageUrl), photoIdsByUrl: Object.fromEntries(rows.map((image) => [image.imageUrl, image.imageId])) };
        }
        setData(next);
      } else if (cat === "events") {
        if (!vendorId) throw new Error("Vendor ID is missing. Please sign in again.");
        if (section.path !== "events" && section.path !== "categories" && section.path !== "artists" && (!selectedEventId || selectedEventId === ALL_EVENTS)) throw new Error("Select a specific event before managing its details.");
        if (section.path === "guidelines" && !selectedEventIsAvailable) throw new Error("Select an event belonging to your vendor before saving guidelines.");
        if (section.path === "categories") {
          next = await syncMultipartCategories({
            previous: Array.isArray(data) ? data : [],
            current: Array.isArray(next) ? next : [],
            vendorId,
            filePrefix: "event-category",
            missingImageMessage: "Event category image is required.",
            createCategory: createEventCategory,
            updateCategory: updateEventCategory,
            deleteCategory: deleteEventCategory,
            getCategories: getEventCategories,
          });
          setEventCategoryOptions([
            ...new Set(next.map((c) => String(c.name || "").trim()).filter(Boolean)),
          ]);
        } else if (section.path === "events") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const row of current) {
            const validationMessage = validateEventForSave(row);
            if (validationMessage) throw new Error(validationMessage);
            const files = await dataUrlsToFiles(row.banner, "event-banner");
            const dto = {
              eventName: row.eventName,
              categoryName: row.category,
              eventDescription: row.description,
              eventDate: row.date || null,
              eventTime: row.startTime || null,
              durationMinutes: parseEventDurationMinutes(row.duration),
              ageLimit: row.ageLimit === "" ? null : Number(row.ageLimit),
              organizer: row.organizer,
              venueName: row.venue,
              eventLocation: row.location || "",
              address: row.address,
              eventPrice: row.price === "" ? null : Number(row.price),
              eventStatus: String(row.status || "DRAFT").toUpperCase(),
              eventImages: (row.banner || []).filter((image) => typeof image === "string" && !image.startsWith("data:")),
            };
            if (row.eventId) await updateEvent(vendorId, row.eventId, dto, files);
            else await createEvent(vendorId, dto, files);
          }
          for (const row of previous) if (row.eventId && !current.some((item) => item.eventId === row.eventId)) await deleteEvent(vendorId, row.eventId);
          const refreshed = (await getEvents(vendorId)).map((event) => ({
            ...event,
            category: event.categoryName || "",
            description: event.eventDescription || "",
            date: formatDateYYYYMMDD(event.eventDate),
            startTime: event.eventTime || "",
            duration: formatEventDurationHours(event.durationMinutes),
            venue: event.venueName || "",
            location: event.eventLocation || "",
            price: event.eventPrice ?? "",
            status: eventStatusLabel(event.eventStatus),
            banner: (event.eventImages || []).map(toEventImageUrl),
          }));
          next = refreshed;
          setEventOptions(await getEvents(vendorId));
          if (!refreshed.some((event) => event.eventId === selectedEventId)) {
            const newId = refreshed[0]?.eventId || "";
            setSelectedEventId(newId);
            if (newId) localStorage.setItem("cityspace_selected_event_id", newId);
          }
        } else if (section.path === "tiers") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const row of current) {
            const matchedEvent = (eventOptions || []).find((ev) => String(ev.eventName || "").trim().toLowerCase() === String(row.event || "").trim().toLowerCase());
            const targetEventId = matchedEvent?.eventId || selectedEventId;
            const dto = { tier: row.tier, price: Number(row.price) || 0, capacity: Number(row.capacity) || 0, perks: row.perks || "", status: row.status || "ACTIVE" };
            if (row.ticketCategoryId) await updateEventTicketCategory(vendorId, targetEventId, row.ticketCategoryId, dto);
            else await createEventTicketCategory(vendorId, targetEventId, dto);
          }
          for (const row of previous) if (row.ticketCategoryId && !current.some((item) => item.ticketCategoryId === row.ticketCategoryId)) await deleteEventTicketCategory(vendorId, row.eventId || selectedEventId, row.ticketCategoryId);
          next = (await getEventTicketCategories(vendorId)).map((item) => ({ ...item, event: item.eventName || "" }));
        } else if (section.path === "slots") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const row of current) {
            const matchedEvent = (eventOptions || []).find((ev) => String(ev.eventName || "").trim().toLowerCase() === String(row.event || "").trim().toLowerCase());
            const targetEventId = matchedEvent?.eventId || selectedEventId;
            if (!targetEventId || targetEventId === ALL_EVENTS) {
              throw new Error("Select an event before saving schedule slots.");
            }
            if (!row.date) {
              throw new Error("Date is required for schedule slots.");
            }
            const startTime = String(row.startTime || "").slice(0, 5);
            const endTime = String(row.endTime || "").slice(0, 5);
            if (!startTime || !endTime) {
              throw new Error("Start time and end time are required for schedule slots.");
            }
            if (endTime <= startTime) {
              throw new Error("End time must be after start time.");
            }
            const capacity = Number(row.capacity);
            if (!Number.isFinite(capacity) || capacity < 1) {
              throw new Error("Capacity must be at least 1 for schedule slots.");
            }
            const dto = { slotDate: row.date, slotTime: startTime, endTime, totalCapacity: capacity, availableCapacity: capacity, status: row.status || "ACTIVE" };
            if (row.slotId) await updateEventSlot(vendorId, targetEventId, row.slotId, dto);
            else await createEventSlot(vendorId, targetEventId, dto);
          }
          for (const row of previous) if (row.slotId && !current.some((item) => item.slotId === row.slotId)) await deleteEventSlot(vendorId, row.eventId || selectedEventId, row.slotId);
          next = (await getEventSlots(vendorId)).map((item) => ({ ...item, event: item.eventName || "", date: item.slotDate || "", startTime: item.slotTime || "", endTime: item.endTime || "", capacity: item.totalCapacity ?? "" }));
        } else if (section.path === "artists") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          const targetEventId = selectedEventId && selectedEventId !== ALL_EVENTS ? selectedEventId : "";
          for (const row of current) {
            const files = await dataUrlsToFiles(row.image, "event-artist");
            const dto = { artistName: row.name, artistBio: row.bio || "", highlights: row.highlights || "", artistImage: (row.image || []).find((image) => typeof image === "string" && !image.startsWith("data:")) || null };
            if (row.id) await updateEventArtist(vendorId, targetEventId, row.id, dto, files);
            else await createEventArtist(vendorId, targetEventId, dto, files);
          }
          for (const row of previous) if (row.id && !current.some((item) => item.id === row.id)) await deleteEventArtist(vendorId, targetEventId, row.id);
          next = (await getEventArtists(vendorId)).map((item) => ({ ...item, name: item.artistName || "", bio: item.artistBio || "", image: item.artistImage ? [toEventImageUrl(item.artistImage)] : [] }));
        } else if (section.path === "guidelines") {
          await saveEventGuidelines(vendorId, selectedEventId, { inclusions: next.highlights, guidelines: "", cancellationPolicy: "", faqs: next.faqs });
        } else if (section.path === "offers") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const row of current) {
            const dto = { offerTitle: row.title, description: row.description || "", startDate: row.startDate || null, endDate: row.endDate || null, slotsLeft: row.slotsLeft === "" ? null : Number(row.slotsLeft), bookingRequired: Boolean(row.bookingRequired), status: String(row.status || "ACTIVE").toUpperCase() };
            if (row.offerId) await updateEventOffer(vendorId, selectedEventId, row.offerId, dto);
            else await createEventOffer(vendorId, selectedEventId, dto);
          }
          for (const row of previous) if (row.offerId && !current.some((item) => item.offerId === row.offerId)) await deleteEventOffer(vendorId, selectedEventId, row.offerId);
          next = (await getEventOffers(vendorId, selectedEventId)).map((item) => ({ ...item, title: item.offerTitle || "", status: offerStatusLabel(item.status) }));
        } else if (section.path === "photos") {
          const files = await dataUrlsToFiles(next.photos, "event-photo");
          if (!files.length) {
            setSaved(false);
            throw new Error("Choose at least one new photo to upload.");
          }
          await createEventPhotos(vendorId, selectedEventId, files);
          const response = await getEventPhotos(vendorId, selectedEventId);
          const rows = Array.isArray(response) ? response : [];
          if (rows.length < (next.photos || []).length) {
            throw new Error("Photos were not returned by the server after saving. Check the backend event photo save endpoint.");
          }
          const previousPhotoIds = new Set(Object.values(data.photoIdsByUrl || {}).map(String));
          const storedVisibleIds = load(eventPhotoVisibleStorageKey, []);
          const visibleIds = new Set(Array.isArray(storedVisibleIds) ? storedVisibleIds.map(String) : []);
          rows.filter((photo) => !previousPhotoIds.has(String(photo.photoId))).forEach((photo) => visibleIds.add(String(photo.photoId)));
          const visiblePhotoIds = [...visibleIds];
          localStorage.setItem(eventPhotoVisibleStorageKey, JSON.stringify(visiblePhotoIds));
          setSavedEventPhotoPreviews(rows.filter((photo) => visibleIds.has(String(photo.photoId))).map((photo) => toEventImageUrl(photo.photoPath)));
          next = { photos: rows.map((photo) => toEventImageUrl(photo.photoPath)), photoIdsByUrl: Object.fromEntries(rows.map((photo) => [toEventImageUrl(photo.photoPath), photo.photoId])) };
        }
        setData(next);
      } else if (cat === "play") {
        if (!vendorId) throw new Error("Vendor ID is missing. Please sign in again.");
        if (section.path === "profile") await savePlayVenueProfile({ vendorId, venueName: next.venueName, sport: next.sport, venueType: next.indoorOutdoor, phone: next.phone, address: next.location || next.address || "", latitude: null, longitude: null, description: next.description });
        else if (section.path === "courts") {
          const previous = data || [];
          const current = Array.isArray(next) ? next : [];
          for (const court of current) {
            const courtName = String(court.court || court.courtName || "").trim();
            if (!courtName) throw new Error("Court / net name is required.");
            const payload = {
              vendorId,
              courtId: court.courtId,
              courtName,
              pricePerHour: court.pricePerHour === "" || court.pricePerHour == null ? 0 : Number(court.pricePerHour),
              peakPrice: court.peakPrice === "" || court.peakPrice == null ? 0 : Number(court.peakPrice),
              weekendPrice: court.weekendPrice === "" || court.weekendPrice == null ? 0 : Number(court.weekendPrice),
            };
            if (court.courtId) await updatePlayCourt(payload); else await addPlayCourt(payload);
          }
          for (const court of previous) if (court.courtId && !current.some((item) => item.courtId === court.courtId)) await deletePlayCourt({ vendorId, courtId: court.courtId });
          const refreshed = await getPlayCourts(vendorId);
          next = refreshed.map((c) => ({ ...c, court: c.courtName }));
          setData(next);
        } else if (section.path === "slots") {
          const courts = await getPlayCourts(vendorId);
          if (!courts.length) throw new Error("Add a court before creating time slots.");
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          const todayIso = new Date().toISOString().slice(0, 10);
          for (const slot of current) {
            const [startTime = "", endTime = ""] = parseSlotTimingPair(slot.slotTiming);
            if (!startTime || !endTime) {
              throw new Error("Enter slot timing like 06:00 AM - 07:00 AM.");
            }
            const toMinutes = (time) => {
              const [hours, minutes] = time.split(":").map(Number);
              return (hours * 60) + minutes;
            };
            if (toMinutes(endTime) <= toMinutes(startTime)) {
              throw new Error("End time must be after start time.");
            }
            const slotDate = formatDateYYYYMMDD(slot.date || slot.slotDate) || todayIso;
            const payload = {
              vendorId,
              courtId: slot.courtId || courts[0].courtId,
              slotId: slot.slotId,
              slotDate,
              startTime,
              endTime,
              price: slot.price === "" || slot.price == null ? Number(courts[0].pricePerHour || 0) : Number(slot.price),
              availability: slot.availability || "Available",
            };
            if (slot.slotId) await updatePlayTimeSlot(payload); else await addPlayTimeSlot(payload);
          }
          for (const slot of previous) if (slot.slotId && !current.some((item) => item.slotId === slot.slotId)) await deletePlayTimeSlot({ vendorId, slotId: slot.slotId });
          const refreshed = (await Promise.all(courts.map((court) => getPlayTimeSlots(vendorId, court.courtId)))).flat();
          next = refreshed.map((slot) => ({
            ...slot,
            date: formatDateYYYYMMDD(slot.slotDate),
            slotTiming: [formatTimeHHMM(slot.startTime), formatTimeHHMM(slot.endTime)].filter(Boolean).join(" - "),
          }));
          setData(next);
        } else if (section.path === "photos") {
          const newImages = (next.photos || []).filter((image) => typeof image === "string" && image.startsWith("data:"));
          if (!newImages.length) throw new Error("Choose at least one new photo to upload.");
          const files = await Promise.all(newImages.map(async (dataUrl, index) => {
            const blob = await (await fetch(dataUrl)).blob();
            const extension = blob.type.split("/")[1] || "png";
            const prefix = selectedPlayCourtId === PLAY_VENUE_PHOTO_SCOPE
              ? "play-venue"
              : `play-court-${selectedPlayCourtId}`;
            return new File([blob], `${prefix}-${Date.now()}-${index}.${extension}`, { type: blob.type });
          }));
          await uploadPlayPhotos(vendorId, files);
          const photos = filterPlayPhotosForScope(await getPlayPhotos(vendorId), selectedPlayCourtId);
          next = { photos: photos.map((photo) => toPhotoUrl(photo.imagePath)), photoIdsByUrl: Object.fromEntries(photos.map((photo) => [toPhotoUrl(photo.imagePath), photo.photoId])) };
          setData(next);
        } else if (section.path === "amenities") {
          const has = (label) => (next.amenities || []).includes(label);
          const safe = (label) => (next.safety || []).includes(label);
          await savePlayAmenitiesSafety({
            vendorId,
            adultSupervisionRequired: next.supervision,
            firstAidAvailable: safe("First aid") ? "Yes" : "No",
            trainedStaffAvailable: safe("Trained staff") ? "Yes" : "No",
            safetyInstructionsProvided: safe("Safety instructions") ? "Yes" : "No",
            safetyEquipment: (next.safety || []).filter((item) => !["First aid", "Trained staff", "Safety instructions"].includes(item)),
            parkingAvailable: has("Free parking") ? "Yes" : "No",
            restroomsAvailable: has("Toilets") ? "Yes" : "No",
            foodBeveragesAvailable: has("Food & beverages") ? "Yes" : "No",
            seatingWaitingArea: has("Seating area") ? "Yes" : "No",
            birthdayPartyBookings: has("Birthday bookings") ? "Yes" : "No",
            lockerFacility: has("Lockers") ? "Yes" : "No",
            amenities: Array.isArray(next.amenities) ? next.amenities : [],
            suitableAges: next.ageRange || "",
          });
        } else if (section.path === "hours") {
          const weeklyAvailability = Object.fromEntries((next.hours || []).map((h) => [h.day, { open: h.open, close: h.close, closed: h.closed }]));
          await savePlayOperatingHours({ vendorId, weeklyAvailability });
        } else if (section.path === "policies") {
          const lines = String(next.faqs || "")
            .split("\n")
            .map((rawLine) => rawLine.trim())
            .filter(Boolean);
          const faqs = [];
          for (const line of lines) {
            if (/^q\s*:/i.test(line)) {
              const question = line.replace(/^q\s*:\s*/i, "").trim();
              if (question) faqs.push({ question, answer: "", _fromQPrefix: true });
              continue;
            }
            if (/^a\s*:/i.test(line) && faqs.length > 0) {
              const answer = line.replace(/^a\s*:\s*/i, "").trim();
              const prev = faqs[faqs.length - 1];
              prev.answer = prev.answer ? `${prev.answer} ${answer}` : answer;
              continue;
            }
            const prev = faqs[faqs.length - 1];
            if (prev && (prev._fromQPrefix || prev.question.endsWith("?")) && !prev.answer && !line.includes(":")) {
              prev.answer = line;
              continue;
            }
            const colonIdx = line.indexOf(":");
            if (colonIdx > 0) {
              faqs.push({
                question: line.slice(0, colonIdx).trim(),
                answer: line.slice(colonIdx + 1).trim(),
              });
              continue;
            }
            const qMarkIdx = line.indexOf("?");
            if (qMarkIdx > 0 && qMarkIdx < line.length - 1) {
              faqs.push({
                question: line.slice(0, qMarkIdx + 1).trim(),
                answer: line.slice(qMarkIdx + 1).trim(),
              });
              continue;
            }
            faqs.push({ question: line, answer: "" });
          }
          const cleanFaqs = faqs
            .map(({ question, answer }) => ({ question, answer }))
            .filter((faq) => faq.question);
          await savePlayPolicies({ vendorId, cancellationPolicy: next.cancellation || "", reschedulePolicy: next.reschedule || "", faqs: cleanFaqs });
        }
      } else if (cat === "dining") {
        if (!vendorId) throw new Error("Vendor ID is missing. Please sign in again.");
        if (section.path === "profile") {
          const existing = next._diningDetails || {};
          const restaurantName = String(next.name || existing.restaurantName || "").trim();
          if (!restaurantName) throw new Error("Restaurant name is required.");
          const parseJson = (value, fallback) => {
            if (value == null || value === "") return fallback;
            if (typeof value !== "string") return value;
            try { return JSON.parse(value); } catch { return fallback; }
          };
          const payload = {
            restaurantName,
            restaurantType: next.category || existing.restaurantType || "",
            airConditioning: existing.airConditioning || "No",
            tableBookingCharges: next.tableBookingCharge == null || next.tableBookingCharge === "" ? (existing.tableBookingCharges ?? null) : Number(next.tableBookingCharge),
            businessDescription: next.description || existing.businessDescription || "",
            cuisineTypes: parseJson(existing.cuisineTypes, []),
            foodPreference: existing.foodPreference || "",
            diningServices: parseJson(existing.diningServices, []),
            restaurantAddress: next.location || next.address || existing.restaurantAddress || "",
            city: next.location || existing.city || "",
            area: existing.area || "",
            state: existing.state || "",
            pinCode: existing.pinCode || "",
            latitude: next.latitude == null || next.latitude === "" ? (existing.latitude ?? null) : Number(next.latitude),
            longitude: next.longitude == null || next.longitude === "" ? (existing.longitude ?? null) : Number(next.longitude),
            tableConfiguration: parseJson(existing.tableConfiguration, []),
            openingDaysHours: parseJson(existing.openingDaysHours, {}),
            shortDescription: next.shortDescription || "",
            restaurantLogo: Array.isArray(next.logo) ? (next.logo[next.logo.length - 1] || "") : (next.logo || existing.restaurantLogo || ""),
          };
          await saveDiningProfile(vendorId, payload);
          await resolveDiningListingEventId(vendorId, null);
          try {
            await ensureDiningRestaurantDetails(vendorId, payload);
          } catch {}
          let savedProfile = null;
          try { savedProfile = await getDiningProfile(vendorId); } catch {}
          next = {
            ...next,
            logo: savedProfile?.restaurantLogo ? [savedProfile.restaurantLogo] : (next.logo || []),
            _diningDetails: savedProfile || existing,
          };
          localStorage.setItem(key, JSON.stringify(next));
          setData(next);
        } else if (section.path === "tables") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const table of current) {
            const tableNumber = String(table.tableNumber || "").trim();
            if (!tableNumber) throw new Error("Table number is required.");
            if (!(Number(table.seats) > 0)) throw new Error("Seats must be greater than zero.");
            if (!String(table.zone || "").trim()) throw new Error("Seating zone is required.");
            if (!String(table.status || "").trim()) throw new Error("Table status is required.");
            const prevTable = table.tableId
              ? previous.find((item) => item.tableId === table.tableId)
              : null;
            if (
              prevTable &&
              String(prevTable.tableNumber || "").trim() === tableNumber &&
              Number(prevTable.seats) === Number(table.seats) &&
              String(prevTable.zone || "") === String(table.zone || "") &&
              String(prevTable.status || "") === String(table.status || "")
            ) {
              continue;
            }
            const payload = { tableNumber, capacity: Number(table.seats) || 0, zoneName: table.zone, tableStatus: table.status };
            if (table.tableId) await updateDiningTable(vendorId, table.tableId, payload);
            else await createDiningTable(vendorId, payload);
          }
          for (const table of previous) if (table.tableId && !current.some((item) => item.tableId === table.tableId)) await deleteDiningTable(vendorId, table.tableId);
          next = (await getDiningTables(vendorId)).map((table) => ({ ...table, seats: table.capacity, zone: table.zoneName || "", status: table.tableStatus || "Available" }));
          setData(next);
        } else if (section.path === "categories") {
          next = await syncMultipartCategories({
            previous: Array.isArray(data) ? data : [],
            current: Array.isArray(next) ? next : [],
            vendorId,
            filePrefix: "dining-category",
            missingImageMessage: "Dining category image is required.",
            createCategory: createDiningCategory,
            updateCategory: updateDiningCategory,
            deleteCategory: deleteDiningCategory,
            getCategories: getDiningCategories,
          });
          setData(next);
        } else if (section.path === "slots") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const slot of current) {
            const payload = {
              slotDate: slot.slotDate || null,
              slotStartTime: slot.startTime,
              slotEndTime: slot.endTime,
              status: slot.status || "ACTIVE",
            };
            if (slot.slotId) await updateDiningSlot(vendorId, slot.slotId, payload);
            else await createDiningSlot(vendorId, payload);
          }
          for (const slot of previous) if (slot.slotId && !current.some((item) => item.slotId === slot.slotId)) await deleteDiningSlot(vendorId, slot.slotId);
          next = (await getDiningSlots(vendorId)).map((slot) => ({
            slotId: slot.slotId,
            slotDate: slot.slotDate || "",
            startTime: String(slot.slotStartTime || "").slice(0, 5),
            endTime: String(slot.slotEndTime || "").slice(0, 5),
            status: slot.status || "ACTIVE",
          }));
          setData(next);
        } else if (section.path === "hours") {
          const fullDay = { Mon: "MONDAY", Tue: "TUESDAY", Wed: "WEDNESDAY", Thu: "THURSDAY", Fri: "FRIDAY", Sat: "SATURDAY", Sun: "SUNDAY" };
          const hours = (next.hours || []).map((row) => ({
            dayOfWeek: fullDay[row.day] || row.day,
            slotStartTime: row.closed ? null : row.open,
            slotEndTime: row.closed ? null : row.close,
            status: row.closed ? "CLOSED" : "OPEN",
          }));
          await saveDiningOpeningHours(vendorId, hours);
          setSavedHours(next.hours || []);
        } else if (section.path === "offers") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          let resolvedEventId = "";
          for (const offer of current) {
            const previousOffer = previous.find((item) => item.offerId && item.offerId === offer.offerId);
            const offerTitle = String(offer.title || "").trim();
            if (!offerTitle) throw new Error("Offer title is required.");
            if (!offer.startDate || !offer.endDate) throw new Error("Start date and end date are required.");
            if (offer.startDate > offer.endDate) throw new Error("Start date cannot be after end date.");
            if (
              previousOffer &&
              String(previousOffer.title || "") === String(offer.title || "") &&
              String(previousOffer.description || "") === String(offer.description || "") &&
              String(previousOffer.startDate || "") === String(offer.startDate || "") &&
              String(previousOffer.endDate || "") === String(offer.endDate || "") &&
              String(previousOffer.slotsLeft ?? "") === String(offer.slotsLeft ?? "") &&
              Boolean(previousOffer.bookingRequired) === Boolean(offer.bookingRequired) &&
              String(previousOffer.status || "ACTIVE") === String(offer.status || "ACTIVE")
            ) {
              continue;
            }
            const eventId = await resolveDiningListingEventId(vendorId, offer.id || resolvedEventId);
            resolvedEventId = eventId;
            const payload = {
              id: eventId,
              offerTitle,
              offerDescription: offer.description ?? previousOffer?.description ?? null,
              startDate: offer.startDate || null,
              endDate: offer.endDate || null,
              startTime: null,
              endTime: null,
              validAllDay: true,
              slotsLeft: offer.slotsLeft === "" ? null : Number(offer.slotsLeft),
              bookingRequired: offer.bookingRequired ?? previousOffer?.bookingRequired ?? false,
              status: String(offer.status || "ACTIVE").toUpperCase() === "ACTIVE" ? "ACTIVE" : "INACTIVE",
            };
            if (offer.offerId) await updateDiningOffer(vendorId, offer.offerId, payload);
            else await createDiningOffer(vendorId, payload);
          }
          for (const offer of previous) if (offer.offerId && !current.some((item) => item.offerId === offer.offerId)) await deleteDiningOffer(vendorId, offer.offerId);
          next = (await getDiningOffers(vendorId)).map((offer) => ({ offerId: offer.offerId, id: offer.id || `DIN_${vendorId}`, title: offer.offerTitle || "", description: offer.offerDescription || "", startDate: offer.startDate || "", endDate: offer.endDate || "", slotsLeft: offer.slotsLeft ?? "", bookingRequired: Boolean(offer.bookingRequired), status: offer.status === "INACTIVE" ? "PAUSED" : offer.status || "ACTIVE" }));
          setData(next);
        } else if (section.path === "menu") {
          const newImages = (next.menuImages || []).filter((image) => typeof image === "string" && image.startsWith("data:"));
          if (!newImages.length) throw new Error("Choose at least one new menu image to upload.");
          const files = await Promise.all(newImages.map(async (dataUrl, index) => {
            const blob = await (await fetch(dataUrl)).blob();
            const extension = blob.type.split("/")[1] || "png";
            return new File([blob], `dining-menu-${Date.now()}-${index}.${extension}`, { type: blob.type });
          }));
          let response;
          try {
            response = await uploadDiningMenuImages(vendorId, files);
          } catch (error) {
            if (error.response?.status !== 404) throw error;
            await ensureDiningRestaurantDetails(vendorId);
            response = await uploadDiningMenuImages(vendorId, files);
          }
          next = { menuImages: (response?.menuImages || []).map(toEventImageUrl) };
          setData(next);
        } else if (section.path === "photos") {
          const newImages = (next.photos || []).filter((image) => typeof image === "string" && image.startsWith("data:"));
          if (!newImages.length) throw new Error("Choose at least one new photo to upload.");
          const files = await Promise.all(newImages.map(async (dataUrl, index) => {
            const blob = await (await fetch(dataUrl)).blob();
            const extension = blob.type.split("/")[1] || "png";
            return new File([blob], `dining-photo-${Date.now()}-${index}.${extension}`, { type: blob.type });
          }));
          await uploadPlayPhotos(vendorId, files);
          const photos = filterCategoryPhotos(await getPlayPhotos(vendorId), cat);
          next = { photos: photos.map((photo) => toPhotoUrl(photo.imagePath)), photoIdsByUrl: Object.fromEntries(photos.map((photo) => [toPhotoUrl(photo.imagePath), photo.photoId])) };
          setData(next);
        }
      } else if (cat === "store") {
        if (!vendorId) throw new Error("Vendor ID is missing. Please sign in again.");
        if (section.path === "profile") {
          const missingField = section.fields.find(
            (field) => field.required && !String(next[field.k] ?? "").trim()
          );
          if (missingField) throw new Error(`${missingField.l} is required.`);
          const existing = data._storeRecord || {};
          const storeLogo = Array.isArray(next.logo) ? (next.logo[next.logo.length - 1] || "") : (next.logo || "");
          const parts = String(next.location || "").split(",").map((s) => s.trim()).filter(Boolean);
          const payload = {
            storeName: String(next.storeName || existing.storeName || "").trim(),
            businessType: next.shortDescription || existing.businessType || "",
            storeDescription: next.about || existing.storeDescription || "",
            storeCategory: next.category || existing.storeCategory || "",
            mainCategory: existing.mainCategory || next.category || "",
            subcategories: existing.subcategories || [],
            orderProcessingTime: existing.orderProcessingTime || "",
            returnPolicy: existing.returnPolicy || "",
            cancellationPolicy: existing.cancellationPolicy || "",
            giftWrapping: existing.giftWrapping || "",
            streetAddress: parts[0] || next.location || existing.streetAddress || "",
            addressType: existing.addressType || "Store",
            city: (parts.length >= 3 ? parts[parts.length - 3] : parts.length === 2 ? parts[1] : parts[0]) || existing.city || "Chennai",
            area: (parts.length >= 4 ? parts[parts.length - 4] : parts.length === 2 ? parts[0] : "") || existing.area || "",
            state: (parts.length >= 2 && !/^\d{6}$/.test(parts[parts.length - 1] || "") && parts.length >= 3 ? parts[parts.length - 2] : "") || existing.state || "",
            postalCode: (/^\d{6}$/.test(parts[parts.length - 1] || "") ? parts[parts.length - 1] : "") || existing.postalCode || "000000",
            latitude: (() => { try { const c = JSON.parse(localStorage.getItem("cityspace_vendor_coords") || "null"); return Number.isFinite(c?.latitude) ? c.latitude : (existing.latitude ?? null); } catch { return existing.latitude ?? null; } })(),
            longitude: (() => { try { const c = JSON.parse(localStorage.getItem("cityspace_vendor_coords") || "null"); return Number.isFinite(c?.longitude) ? c.longitude : (existing.longitude ?? null); } catch { return existing.longitude ?? null; } })(),
            workingDaysHours: existing.workingDaysHours || {},
            storeLogo,
          };
          if (data._storeRecord) {
            await updateStoreDetails(vendorId, payload);
            const refreshed = await getStoreByVendorId(vendorId).catch(() => null);
            if (refreshed) {
              next = {
                ...next,
                logo: refreshed.storeLogo ? [refreshed.storeLogo] : [],
                _storeRecord: refreshed,
              };
            } else {
              next = {
                ...next,
                logo: storeLogo ? [storeLogo] : [],
              };
            }
          } else {
            const vendorName = sessionStorage.getItem("cityspaceVendorName") || localStorage.getItem("cityspaceVendorName") || "Vendor Store";
            const nameParts = vendorName.trim().split(/\s+/);
            const email = sessionStorage.getItem("cityspaceVendorEmail") || localStorage.getItem("cityspaceVendorEmail") || "vendor@cityspace.in";
            await createStore({
              vendorId,
              firstName: nameParts[0] || "Vendor",
              lastName: nameParts.slice(1).join(" ") || "Owner",
              phoneNumber: "9999999999",
              email,
              storeName: payload.storeName,
              businessType: payload.businessType,
              storeDescription: payload.storeDescription,
              storeCategory: payload.storeCategory,
              mainCategory: payload.mainCategory,
              orderProcessingTime: payload.orderProcessingTime,
              returnPolicy: payload.returnPolicy,
              cancellationPolicy: payload.cancellationPolicy,
              giftWrapping: payload.giftWrapping,
              streetAddress: payload.streetAddress,
              addressType: payload.addressType,
              city: payload.city,
              area: payload.area,
              state: payload.state,
              postalCode: payload.postalCode,
              latitude: payload.latitude,
              longitude: payload.longitude,
              storeLogo: Array.isArray(next.logo) ? (next.logo[0] || "") : (next.logo || ""),
            });
            const createdStore = await getStoreByVendorId(vendorId).catch(() => null);
            if (createdStore) {
              next = {
                ...next,
                logo: createdStore.storeLogo ? [createdStore.storeLogo] : (next.logo || []),
                _storeRecord: createdStore,
              };
            }
          }
        } else if (section.path === "products") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const row of current) {
            const payload = {
              productId: row.productId || `PROD-${Date.now()}-${Math.random().toString(36).slice(2, 6).toUpperCase()}`,
              vendorId,
              productName: row.productName || "",
              brand: row.brand || "",
              sku: row.sku || "",
              price: Number.isFinite(Number(row.price)) && row.price !== "" && row.price != null ? Number(row.price) : 0,
              originalPrice: Number.isFinite(Number(row.originalPrice)) && row.originalPrice !== "" && row.originalPrice != null ? Number(row.originalPrice) : 0,
              stockQuantity: Number.isFinite(Number(row.quantity)) && row.quantity !== "" && row.quantity != null ? Math.trunc(Number(row.quantity)) : 0,
              reorderLevel: Number.isFinite(Number(row.reorderLevel)) && row.reorderLevel !== "" && row.reorderLevel != null ? Math.trunc(Number(row.reorderLevel)) : 0,
              stockStatus: row.stockStatus || "In stock",
              subcategory: row.subcategory || "",
              productLocation: row.location || "",
              description: row.description || "",
              tags: row.tags || "",
              productImage: Array.isArray(row.image) ? (row.image[0] || "") : (row.image || ""),
            };
            if (row.productId) await updateStoreProduct(row.productId, payload);
            else await createStoreProduct(payload);
          }
          for (const row of previous) {
            if (row.productId && !current.some((item) => item.productId === row.productId)) {
              await deleteStoreProduct(row.productId);
            }
          }
          const rows = await getStoreProducts(vendorId);
          next = (Array.isArray(rows) ? rows : []).map((p) => ({
            ...p,
            quantity: p.stockQuantity ?? 0,
            location: p.productLocation || "",
            image: p.productImage ? [p.productImage] : [],
          }));
        } else if (section.path === "categories") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const row of current) {
            const payload = {
              categoryId: row.categoryId || `CAT-${Date.now()}-${Math.random().toString(36).slice(2, 6).toUpperCase()}`,
              vendorId,
              categoryName: row.name || "",
              description: row.description || "",
              location: row.location || "",
              status: row.status || "ACTIVE",
              image: Array.isArray(row.image) ? (row.image[0] || "") : (row.image || ""),
            };
            if (row.categoryId) await updateStoreCategory(row.categoryId, payload);
            else await createStoreCategory(payload);
          }
          for (const row of previous) {
            if (row.categoryId && !current.some((item) => item.categoryId === row.categoryId)) {
              await deleteStoreCategory(row.categoryId);
            }
          }
          const rows = await getStoreCategories(vendorId);
          const catNames = [...new Set((Array.isArray(rows) ? rows : []).map((c) => String(c.categoryName || "").trim()).filter(Boolean))];
          setStoreCategoryOptions(catNames);
          next = (Array.isArray(rows) ? rows : []).map((c) => ({
            ...c,
            name: c.categoryName || "",
            description: c.description || "",
            location: c.location || "",
            image: c.image ? [c.image] : [],
          }));
        } else if (section.path === "policies") {
          const policyIds = data._policyIdsByType || {};
          const entries = [
            ["PROCESSING_TIME", "Processing time", next.processingTime],
            ["RETURN_POLICY", "Return policy", next.returnPolicy],
            ["CANCELLATION_POLICY", "Cancellation policy", next.cancellationPolicy],
            ["SHIPPING", "Shipping details", next.shipping],
          ];
          for (const [policyType, policyTitle, value] of entries) {
            const existingId = policyIds[policyType];
            if (existingId) {
              await updateStorePolicy(existingId, {
                policyId: existingId,
                vendorId,
                policyType,
                policyTitle,
                policyDescription: value || "",
                status: "ACTIVE",
              });
            } else if (value) {
              await createStorePolicy({
                policyId: `POL-${Date.now()}-${policyType.slice(0, 4)}-${Math.random().toString(36).slice(2, 5).toUpperCase()}`,
                vendorId,
                policyType,
                policyTitle,
                policyDescription: value,
                status: "ACTIVE",
              });
            }
          }
          const rows = await getStorePolicies(vendorId);
          const byType = Object.fromEntries((Array.isArray(rows) ? rows : []).map((p) => [String(p.policyType || "").toUpperCase(), p]));
          next = {
            ...next,
            _policyIdsByType: {
              PROCESSING_TIME: byType.PROCESSING_TIME?.policyId || "",
              RETURN_POLICY: byType.RETURN_POLICY?.policyId || "",
              CANCELLATION_POLICY: byType.CANCELLATION_POLICY?.policyId || "",
              SHIPPING: byType.SHIPPING?.policyId || "",
            },
          };
        } else if (section.path === "hours") {
          const storeDayNames = { Mon: "MONDAY", Tue: "TUESDAY", Wed: "WEDNESDAY", Thu: "THURSDAY", Fri: "FRIDAY", Sat: "SATURDAY", Sun: "SUNDAY" };
          const payload = (next.hours || []).map((row) => ({
            vendorId,
            dayOfWeek: storeDayNames[row.day] || row.day,
            openingTime: row.closed ? null : (formatTimeHHMM(row.open, "") || null),
            closingTime: row.closed ? null : (formatTimeHHMM(row.close, "") || null),
            closed: !!row.closed,
          }));
          await saveStoreHours(vendorId, payload);
        } else if (section.path === "offers") {
          const previous = Array.isArray(data) ? data : [];
          const current = Array.isArray(next) ? next : [];
          for (const offer of current) {
            const payload = {
              offerId: offer.offerId || `OFF-${Date.now()}-${Math.random().toString(36).slice(2, 6).toUpperCase()}`,
              vendorId,
              offerTitle: offer.title || "",
              offerDescription: offer.description || "",
              startDate: offer.startDate ? `${offer.startDate}T00:00:00` : null,
              endDate: offer.endDate ? `${offer.endDate}T23:59:59` : null,
              slotsLeft: offer.slotsLeft === "" || offer.slotsLeft == null ? 0 : Number(offer.slotsLeft),
              bookingRequired: Boolean(offer.bookingRequired),
              status: String(offer.status || "Active").toUpperCase(),
            };
            if (offer.offerId) await updateStoreOffer(offer.offerId, payload);
            else await createStoreOffer(payload);
          }
          for (const offer of previous) {
            if (offer.offerId && !current.some((item) => item.offerId === offer.offerId)) {
              await deleteStoreOffer(offer.offerId);
            }
          }
          const rows = await getStoreOffers(vendorId);
          next = (Array.isArray(rows) ? rows : []).map((offer) => ({
            ...offer,
            title: offer.offerTitle || "",
            description: offer.offerDescription || "",
            startDate: offer.startDate ? String(offer.startDate).slice(0, 10) : "",
            endDate: offer.endDate ? String(offer.endDate).slice(0, 10) : "",
            slotsLeft: offer.slotsLeft ?? "",
            bookingRequired: Boolean(offer.bookingRequired),
            status: offerStatusLabel(offer.status),
          }));
        } else if (section.path === "photos" || section.path === "catalogue") {
          const isCatalogue = section.path === "catalogue";
          if (!isCatalogue && selectedStoreProductId !== STORE_GALLERY_PHOTO_SCOPE) {
            const newImages = (next.photos || []).filter((image) => typeof image === "string" && image.startsWith("data:"));
            if (newImages.length !== 1) throw new Error("Choose one photo for the selected product.");
            const product = storeProductOptions.find((item) => String(item.productId) === selectedStoreProductId);
            if (!product) throw new Error("The selected product could not be found.");
            await updateStoreProduct(product.productId, { ...product, productImage: newImages[0] });
            const rows = await getStoreProducts(vendorId);
            const refreshedProducts = Array.isArray(rows) ? rows : [];
            setStoreProductOptions(refreshedProducts);
            const refreshedProduct = refreshedProducts.find((item) => String(item.productId) === selectedStoreProductId);
            next = { photos: refreshedProduct?.productImage ? [refreshedProduct.productImage] : [], photoIdsByUrl: {} };
          } else {
            const targetType = isCatalogue ? "CATALOGUE" : "GALLERY";
            const existingCount = Object.keys(data.photoIdsByUrl || {}).length;
            const files = await dataUrlsToFiles(next.photos, isCatalogue ? "store-catalogue" : "store-photo");
            if (!files.length) throw new Error("Choose at least one new photo to upload.");
            await uploadStorePhotos(vendorId, targetType, files, existingCount + 1, "ACTIVE");
            const rows = await getStorePhotos(vendorId);
            const list = (Array.isArray(rows) ? rows : []).filter((p) =>
              isCatalogue
                ? String(p.photoType || "").toUpperCase() === "CATALOGUE"
                : String(p.photoType || "GALLERY").toUpperCase() !== "CATALOGUE"
            );
            next = {
              photos: list.map((p) => p.photoUrl),
              photoIdsByUrl: Object.fromEntries(list.map((p) => [p.photoUrl, p.photoId])),
            };
          }
        }
        setData(next);
      }
      try {
        localStorage.setItem(key, JSON.stringify(next));
      } catch {}
      if (cat === "dining" && section.path === "profile") {
        window.dispatchEvent(new Event("dining-profile-updated"));
      }
      if ((cat === "dining" || cat === "store" || cat === "play") && section.path === "profile") {
        setSavedRestaurantProfile(next);
        setEditingProfile(false);
      }
      if (cat === "play" && ["amenities", "hours", "policies"].includes(section.path)) {
        const savedPayload = section.path === "hours" ? { ...next, _hasSavedHours: true } : next;
        try {
          localStorage.setItem(key, JSON.stringify(savedPayload));
        } catch {}
        setSavedPlaySection(savedPayload);
        setEditingPlaySection(false);
      }
      if (cat === "events" && section.path === "guidelines") {
        setSavedEventGuidelines(next);
        setSavedEventGuidelinesEventId(selectedEventId);
        setEditingGuidelines(false);
      }
      if (cat === "activities" && section.path === "inclusions") {
        setSavedActivityPolicies(next);
        setEditingActivityPolicies(false);
      }
      setSaved(true);
      setTimeout(() => setSaved(false), 1800);
      return true;
    } catch (error) {
      setData(prevSnapshot);
      const errData = error.response?.data;
      setApiError(
        errData?.message ||
          errData?.error ||
          (typeof errData === "string" ? errData : "") ||
          error.message ||
          "Unable to save changes."
      );
      return false;
    } finally {
      persistingRef.current = false;
      setSaving(false);
    }
  };
  const fields = section.fields;
  const form = (draft, setDraft) => fields.map((f) => {
    const isStoreProductPhoto = cat === "store" && section.path === "photos" && selectedStoreProductId !== STORE_GALLERY_PHOTO_SCOPE && f.k === "photos";
    const fieldConfig = isStoreProductPhoto
      ? { ...f, l: "Product photo", uploadTitle: "Upload product photo", uploadHint: "Choose one image for this product. PNG, JPG or WEBP, up to 2 MB.", previewLabel: "Product photo", singleImage: true }
      : f;
    let value = draft[f.k];
    if (section.path === "menu" && f.k === "menuImages") {
      value = (draft[f.k] || []).filter((src) => typeof src === "string" && src.startsWith("data:"));
    }
    if ((section.path === "photos" || (cat === "store" && section.path === "catalogue")) && f.k === "photos") {
      const pendingPhotos = (draft[f.k] || []).filter((src) => typeof src === "string" && src.startsWith("data:"));
      value = cat === "events" ? [...pendingPhotos, ...savedEventPhotoPreviews] : pendingPhotos;
    }
    const allowCustom = cat === "dining" && section.path === "cuisine" && ["cuisines", "foodPreference", "facilities"].includes(f.k);
    const pendingKey = `_pending_${f.k}`;
    if (cat === "play" && section.path === "slots" && f.k === "slotTiming") {
      return (
        <div className="vm-field vm-wide" key={f.k}>
          <label>{f.l}</label>
          <PlaySlotTimeRange
            value={value}
            onChange={(timing) => setDraft({ ...draft, slotTiming: timing })}
          />
        </div>
      );
    }
    return <Field
      key={f.k}
      f={fieldConfig}
      v={value}
      isStoreBookingToggle={cat === "store" && section.path === "offers" && f.k === "bookingRequired"}
      validateLocationSelection={cat === "dining" && section.path === "categories" && f.k === "location"}
      renderCompleteImage={cat === "store" && section.path === "categories" && f.k === "image"}
      set={(val) => setDraft({ ...draft, [f.k]: val })}
      dynamicOptions={
        cat === "store" && section.path === "products" && f.k === "subcategory"
          ? storeCategoryOptions
          : cat === "store" && section.path === "profile" && f.k === "category"
          ? [...new Set([...(f.o || []), ...storeCategoryOptions])]
          : cat === "dining" && section.path === "profile" && f.k === "category"
          ? diningCategoryOptions
          : cat === "events" && section.path === "events" && f.k === "category"
          ? eventCategoryOptions
          : cat === "events" && (section.path === "slots" || section.path === "tiers") && f.k === "event"
          ? [...new Set((eventOptions || []).map((ev) => String(ev.eventName || "").trim()).filter(Boolean))]
          : cat === "activities" && (((section.path === "slots" || section.path === "tiers") && f.k === "activity") || (section.path === "offers" && f.k === "title"))
          ? [...new Set((activityOptions || []).map((act) => String(act.title || "").trim()).filter(Boolean))]
          : undefined
      }
      emptyOptionsMessage={
        cat === "events" && section.path === "events" && f.k === "category"
          ? eventCategoryLoading
            ? "Loading event categories…"
            : !eventCategoryError
            ? "No event categories found. Add one under Categories."
            : undefined
          : undefined
      }
      onImageRemove={(((cat === "events" || cat === "activities") && section.path === "photos") || (cat === "store" && (section.path === "photos" || section.path === "catalogue"))) && f.k === "photos"
        ? (src) => {
            if (typeof src === "string" && src.startsWith("data:")) {
              setDraft({ ...draft, [f.k]: (draft[f.k] || []).filter((image) => image !== src) });
            } else {
              void removePhoto(src);
            }
          }
        : undefined}
      allowCustom={allowCustom}
      customValue={draft[pendingKey] || ""}
      onCustomTextChange={allowCustom ? (val) => setDraft({ ...draft, [pendingKey]: val }) : undefined}
      onCustomAdd={allowCustom ? (val) => setDraft({ ...draft, [f.k]: val, [pendingKey]: "" }) : undefined}
      onCustomRemove={allowCustom ? (val) => setDraft({ ...draft, [f.k]: val, [pendingKey]: "" }) : undefined}
    />;
  });
  const removeMenuImage = async (src) => {
    if (deletingMenuImage) return;
    setDeletingMenuImage(src);
    try {
      const prefix = `${DINING_API_ORIGIN}/uploads/`;
      const trimmedSrc = String(src || "").trim();
      const imagePath = /^https?:\/\//i.test(trimmedSrc) && !trimmedSrc.startsWith(prefix)
        ? trimmedSrc
        : trimmedSrc.startsWith(prefix)
          ? trimmedSrc.slice(prefix.length)
          : new URL(trimmedSrc, window.location.origin).pathname.replace(/^\/uploads\//, "");
      const response = await deleteDiningMenuImage(vendorId, imagePath);
      setData((current) => ({ ...current, menuImages: (response?.menuImages || []).map(toEventImageUrl) }));
      setApiError("");
    } catch (error) {
      setApiError(error.response?.data?.message || error.message || "Unable to delete menu image.");
    } finally {
      setDeletingMenuImage("");
    }
  };
  const removePhoto = async (src) => {
    try {
      const normalizedSrc = cat === "events" || cat === "store" ? src : toPhotoUrl(src);
      let photoId = data.photoIdsByUrl?.[src] || data.photoIdsByUrl?.[normalizedSrc] || data.photoIdsByUrl?.[src.replace("/uploads/play-venue/", "/uploads/")];
      if (!photoId && data.photoIdsByUrl) {
        const cleanSrc = src.replace(/^https?:\/\/[^/]+/, "").replace(/^\/?uploads\//, "");
        for (const [url, id] of Object.entries(data.photoIdsByUrl)) {
          const cleanUrl = url.replace(/^https?:\/\/[^/]+/, "").replace(/^\/?uploads\//, "");
          if (cleanSrc === cleanUrl || cleanSrc.endsWith(cleanUrl) || cleanUrl.endsWith(cleanSrc)) {
            photoId = id;
            break;
          }
        }
      }
      if (cat === "activities" && photoId) {
        await deleteActivityImage(photoId);
        const images = await getActivityImages(selectedActivityId);
        const rows = Array.isArray(images) ? images : [];
        setData({ ...data, photos: rows.map((image) => image.imageUrl), photoIdsByUrl: Object.fromEntries(rows.map((image) => [image.imageUrl, image.imageId])) });
      } else if (cat === "events" && photoId) {
        await deleteEventPhoto(vendorId, selectedEventId, photoId);
        const photos = await getEventPhotos(vendorId, selectedEventId);
        const rows = Array.isArray(photos) ? photos : [];
        const nextPhotos = rows.map((photo) => toEventImageUrl(photo.photoPath));
        const nextIds = Object.fromEntries(rows.map((photo) => [toEventImageUrl(photo.photoPath), photo.photoId]));
        setData({ ...data, photos: nextPhotos, photoIdsByUrl: nextIds });
        const storedIds = load(eventPhotoVisibleStorageKey, []);
        const visibleIds = (Array.isArray(storedIds) ? storedIds : []).filter((id) => String(id) !== String(photoId));
        localStorage.setItem(eventPhotoVisibleStorageKey, JSON.stringify(visibleIds));
        setSavedEventPhotoPreviews(rows.filter((photo) => visibleIds.includes(String(photo.photoId))).map((photo) => toEventImageUrl(photo.photoPath)));
      } else if (cat === "store" && section.path === "photos" && selectedStoreProductId !== STORE_GALLERY_PHOTO_SCOPE) {
        const product = storeProductOptions.find((item) => String(item.productId) === selectedStoreProductId);
        if (!product) throw new Error("The selected product could not be found.");
        await updateStoreProduct(product.productId, { ...product, productImage: "" });
        setStoreProductOptions((current) => current.map((item) => String(item.productId) === selectedStoreProductId
          ? { ...item, productImage: "" }
          : item));
        setData({ photos: [], photoIdsByUrl: {} });
      } else if (cat === "store" && photoId) {
        await deleteStorePhoto(photoId);
        const rows = await getStorePhotos(vendorId);
        const isCatalogue = section.path === "catalogue";
        const list = (Array.isArray(rows) ? rows : []).filter((p) =>
          isCatalogue
            ? String(p.photoType || "").toUpperCase() === "CATALOGUE"
            : String(p.photoType || "GALLERY").toUpperCase() !== "CATALOGUE"
        );
        setData({
          ...data,
          photos: list.map((p) => p.photoUrl),
          photoIdsByUrl: Object.fromEntries(list.map((p) => [p.photoUrl, p.photoId])),
        });
      } else if (photoId) {
        await deletePlayPhoto(photoId, vendorId);
        const photos = filterPlayPhotosForScope(await getPlayPhotos(vendorId), selectedPlayCourtId);
        setData({
          ...data,
          photos: photos.map((photo) => toPhotoUrl(photo.imagePath)),
          photoIdsByUrl: Object.fromEntries(photos.map((photo) => [toPhotoUrl(photo.imagePath), photo.photoId])),
        });
      } else {
        const photos = (data.photos || []).filter((item) => item !== src && toPhotoUrl(item) !== normalizedSrc && toEventImageUrl(item) !== toEventImageUrl(src));
        setData({ ...data, photos });
      }
      setApiError("");
    } catch (error) {
      setApiError(error.response?.data?.message || error.message || "Unable to delete photo.");
    }
  };

  return <section className="category-panel">
    <div className="category-panel-heading">
      <div><span className="category-section-kicker">MANAGE</span><h2>{section.title}</h2></div>
      {cat === "activities" && section.path !== "listing" && section.path !== "slots" && section.path !== "tiers" && section.path !== "offers" && activityOptions.length > 0 && (
        <label className="vm-event-picker">Activity
          <select value={selectedActivityId} onChange={(event) => { setSelectedActivityId(event.target.value); setEdit(null); }}>
            {activityOptions.map((activity) => <option key={activity.activityId} value={activity.activityId}>{activity.title}</option>)}
          </select>
        </label>
      )}
      {cat === "events" && section.path === "photos" && (
        <label className="vm-event-picker">Event
          <select value={eventOptions.some((event) => String(event.eventId) === String(selectedEventId)) ? String(selectedEventId) : ""} onChange={(event) => {
            const eventId = event.target.value;
            setSelectedEventId(eventId);
            localStorage.setItem("cityspace_selected_event_id", eventId);
            setEdit(null);
          }}>
            {eventOptions.length
              ? eventOptions.map((event) => <option key={event.eventId} value={event.eventId}>{event.eventName || event.eventId}</option>)
              : <option value="" disabled>No events available</option>}
          </select>
        </label>
      )}
      {cat === "play" && section.path === "photos" && (
        <label className="vm-event-picker">Court
          <select value={selectedPlayCourtId} onChange={(event) => { setSelectedPlayCourtId(event.target.value); setEdit(null); }}>
            <option value={PLAY_VENUE_PHOTO_SCOPE}>Venue gallery</option>
            {playCourtOptions.map((court) => <option key={court.courtId} value={String(court.courtId)}>{court.courtName || `Court ${court.courtId}`}</option>)}
          </select>
        </label>
      )}
      {cat === "store" && section.path === "photos" && (
        <label className="vm-event-picker">Product
          <select value={selectedStoreProductId} onChange={(event) => { setSelectedStoreProductId(event.target.value); setEdit(null); }}>
            <option value={STORE_GALLERY_PHOTO_SCOPE}>Store gallery</option>
            {storeProductOptions.map((product) => <option key={product.productId} value={String(product.productId)}>{product.productName || product.productId}</option>)}
          </select>
        </label>
      )}
      {isList && !edit && !showAllEvents && <button className="vm-btn" onClick={() => {
        const initialDraft = blank(fields);
        if (cat === "activities" && section.path === "slots") {
          initialDraft.activity = activityOptions.find((item) => item.activityId === selectedActivityId)?.title || activityOptions[0]?.title || "";
        }
        setEdit({ index: -1, draft: initialDraft });
      }}><Plus size={15} /> Add</button>}
    </div>

    {apiError && ((cat === "events" && (section.path === "events" || section.path === "guidelines" || section.path === "photos")) || (cat === "activities" && section.path === "listing") || !/status code 404/i.test(String(apiError))) && <p role="alert" className="category-description">{String(apiError)}</p>}
    {cat === "events" && section.path === "events" && eventCategoryError && <p role="alert" className="category-description">{eventCategoryError}</p>}
    {cat === "events" && section.path === "guidelines" && !eventOptionsLoading && eventOptions.length === 0 && !apiError && (
      <p role="status" className="category-description">No events found. Create an event under My Events before adding guidelines.</p>
    )}
    {loading && <p className="category-description">Loading settings…</p>}
    {!loading && !isList && (cat === "dining" || cat === "store" || cat === "play") && section.path === "profile" && !editingProfile && savedRestaurantProfile ? (
      <div className="category-table-wrap" style={{ marginTop: 16 }}>
        <table className="category-table">
          <thead>
            <tr><th>Field</th><th>Value</th></tr>
          </thead>
          <tbody>
            {section.fields
              .filter((f) => savedRestaurantProfile[f.k] !== "" && savedRestaurantProfile[f.k] !== null && savedRestaurantProfile[f.k] !== undefined)
              .map((f) => {
                const val = savedRestaurantProfile[f.k];
                if (f.t === "images" && Array.isArray(val)) {
                  const imgs = val.filter(Boolean).map((src) => (cat === "store" || cat === "events" ? src : toPhotoUrl(src)));
                  return (
                    <tr key={f.k}>
                      <td>{f.l}</td>
                      <td>
                        {imgs.length ? (
                          <div style={{ display: "flex", gap: 8, flexWrap: "wrap" }}>
                            {imgs.map((src, idx) => (
                              <img
                                key={`${f.k}-${idx}`}
                                src={src}
                                alt={`${f.l} ${idx + 1}`}
                                style={{ width: 64, height: 64, objectFit: "cover", borderRadius: 10, border: "1px solid rgba(15, 23, 42, 0.12)" }}
                              />
                            ))}
                          </div>
                        ) : "—"}
                      </td>
                    </tr>
                  );
                }
                return <tr key={f.k}><td>{f.l}</td><td><strong>{show(val)}</strong></td></tr>;
              })}
          </tbody>
        </table>
        <div className="vm-actions" style={{ padding: "14px 16px" }}>
          <button type="button" className="vm-btn vm-primary-btn" onClick={() => { setData({ ...blank(section.fields), ...savedRestaurantProfile }); setEditingProfile(true); }}>
            <Pencil size={14} /> Edit profile
          </button>
          {saved && <span className="vm-saved"><Check size={14} /> Changes saved</span>}
        </div>
      </div>
    ) : !loading && !isList && cat === "events" && section.path === "guidelines" && !editingGuidelines && savedEventGuidelines && savedEventGuidelinesEventId === selectedEventId ? (
      <div className="category-table-wrap" style={{ marginTop: 16 }}>
        <table className="category-table">
          <thead>
            <tr><th>Field</th><th>Value</th></tr>
          </thead>
          <tbody>
            {section.fields
              .filter((f) => String(savedEventGuidelines[f.k] || "").trim() !== "")
              .map((f) => (
                <tr key={f.k}>
                  <td style={{ verticalAlign: "top", whiteSpace: "nowrap" }}>{f.l}</td>
                  <td style={{ whiteSpace: "pre-line" }}><strong>{savedEventGuidelines[f.k]}</strong></td>
                </tr>
              ))}
          </tbody>
        </table>
        <div className="vm-actions" style={{ padding: "14px 16px" }}>
          <button type="button" className="vm-btn vm-primary-btn" onClick={() => { setData({ ...blank(section.fields), ...savedEventGuidelines }); setEditingGuidelines(true); }}>
            <Pencil size={14} /> Edit guidelines
          </button>
          {saved && <span className="vm-saved"><Check size={14} /> Changes saved</span>}
        </div>
      </div>
    ) : !loading && !isList && cat === "activities" && section.path === "inclusions" && !editingActivityPolicies && savedActivityPolicies ? (
      <div className="category-table-wrap" style={{ marginTop: 16 }}>
        <table className="category-table">
          <thead>
            <tr><th>Field</th><th>Value</th></tr>
          </thead>
          <tbody>
            {section.fields
              .filter((f) => {
                const val = savedActivityPolicies[f.k];
                return Array.isArray(val) ? val.length > 0 : String(val ?? "").trim() !== "";
              })
              .map((f) => (
                <tr key={f.k}>
                  <td style={{ verticalAlign: "top", whiteSpace: "nowrap" }}>{f.l}</td>
                  <td style={{ whiteSpace: "pre-line" }}><strong>{show(savedActivityPolicies[f.k])}</strong></td>
                </tr>
              ))}
          </tbody>
        </table>
        <div className="vm-actions" style={{ padding: "14px 16px" }}>
          <button
            type="button"
            className="vm-btn vm-primary-btn"
            onClick={() => {
              setData({ ...blank(section.fields), ...savedActivityPolicies });
              setEditingActivityPolicies(true);
            }}
          >
            <Pencil size={14} /> Edit policies
          </button>
          {saved && <span className="vm-saved"><Check size={14} /> Changes saved</span>}
        </div>
      </div>
    ) : !loading && !isList && cat === "play" && ["amenities", "hours", "policies"].includes(section.path) && !editingPlaySection && savedPlaySection ? (
      <div className="category-table-wrap" style={{ marginTop: 16 }}>
        {section.path === "hours" ? (
          <table className="category-table">
            <thead>
              <tr><th>Day</th><th>Hours</th></tr>
            </thead>
            <tbody>
              {[...(savedPlaySection.hours || [])]
                .sort((a, b) => DAYS.indexOf(a.day) - DAYS.indexOf(b.day))
                .map((row) => (
                  <tr key={row.day}>
                    <td>{row.day}</td>
                    <td><strong>{row.closed ? "Closed" : `${row.open} - ${row.close}`}</strong></td>
                  </tr>
                ))}
            </tbody>
          </table>
        ) : (
          <table className="category-table">
            <thead>
              <tr><th>Field</th><th>Value</th></tr>
            </thead>
            <tbody>
              {section.fields
                .filter((f) => {
                  const val = savedPlaySection[f.k];
                  return Array.isArray(val) ? val.length > 0 : String(val ?? "").trim() !== "";
                })
                .map((f) => {
                  const val = savedPlaySection[f.k];
                  return (
                    <tr key={f.k}>
                      <td style={{ verticalAlign: "top", whiteSpace: "nowrap" }}>{f.l}</td>
                      <td style={{ whiteSpace: "pre-line" }}><strong>{show(val)}</strong></td>
                    </tr>
                  );
                })}
            </tbody>
          </table>
        )}
        <div className="vm-actions" style={{ padding: "14px 16px" }}>
          <button
            type="button"
            className="vm-btn vm-primary-btn"
            onClick={() => {
              setData({ ...blank(section.fields), ...savedPlaySection });
              setEditingPlaySection(true);
            }}
          >
            <Pencil size={14} /> Edit {section.label.toLowerCase()}
          </button>
          {saved && <span className="vm-saved"><Check size={14} /> Changes saved</span>}
        </div>
      </div>
    ) : !loading && cat === "events" && section.path === "guidelines" && (eventOptionsLoading || !selectedEventIsAvailable) ? (
      eventOptions.length > 0 && !eventOptionsLoading
        ? <p role="status" className="category-description">Select an event to view or edit its guidelines.</p>
        : null
    ) : !loading && !isList && <>
      <div className="vm-grid">{form(data, setData)}</div>
      <div className="vm-actions">
        <button
          type="button"
          className="vm-btn vm-primary-btn"
          disabled={saving || (cat === "events" && section.path === "guidelines" && (eventOptionsLoading || !selectedEventIsAvailable))}
          onClick={() => persist(data)}
        >
          {saving ? cat === "dining" && section.path === "menu" ? "Uploading..." : "Saving..." : "Save changes"}
        </button>
        {saved && <span className="vm-saved"><Check size={14} /> Changes saved</span>}
      </div>
      {cat === "dining" && section.path === "menu" && (data.menuImages || []).some((src) => typeof src === "string" && !src.startsWith("data:")) && (
        <div className="vm-saved-section">
          <h4 className="vm-saved-title">Existing Menu Images</h4>
          {deletingMenuImage && <span className="vm-menu-operation-status" role="status">Deleting menu image...</span>}
          <div className="vm-thumbs vm-menu-saved-thumbs">
            {data.menuImages.filter((src) => typeof src === "string" && !src.startsWith("data:")).map((src, index) => (
              <div key={`${src}-${index}`} className="vm-thumb-card">
                <img src={src} alt={`Menu image ${index + 1}`} />
                <button
                  type="button"
                  className="vm-thumb-remove-btn"
                  aria-label={deletingMenuImage === src ? `Deleting menu image ${index + 1}` : `Delete menu image ${index + 1}`}
                  disabled={Boolean(deletingMenuImage)}
                  onClick={() => removeMenuImage(src)}
                >
                  {deletingMenuImage === src
                    ? <LoaderCircle size={14} className="vm-menu-delete-spinner" />
                    : <X size={14} />}
                </button>
              </div>
            ))}
          </div>
        </div>
      )}
      {cat !== "events" && (section.path === "photos" || section.path === "catalogue") && (data.photos || []).some((src) => typeof src === "string" && !src.startsWith("data:")) && (
        <div className="vm-saved-section">
          <h4 className="vm-saved-title">{section.path === "catalogue"
            ? "Existing Catalogue Photos"
            : cat === "store" && selectedStoreProductId !== STORE_GALLERY_PHOTO_SCOPE
              ? "Current Product Photo"
              : "Existing Gallery Photos"}</h4>
          <div className="vm-thumbs vm-menu-saved-thumbs">
            {data.photos.filter((src) => typeof src === "string" && !src.startsWith("data:")).map((src, index) => {
              const url = cat === "events" || cat === "store" ? src : toPhotoUrl(src);
              return (
                <div key={`${src}-${index}`} className="vm-thumb-card">
                  <img src={url} alt={`${section.path === "catalogue" ? "Catalogue image" : cat === "store" && selectedStoreProductId !== STORE_GALLERY_PHOTO_SCOPE ? "Product photo" : "Gallery photo"} ${index + 1}`} />
                  <button type="button" className="vm-thumb-remove-btn" aria-label={`Delete ${section.path === "catalogue" ? "catalogue image" : cat === "store" && selectedStoreProductId !== STORE_GALLERY_PHOTO_SCOPE ? "product photo" : "gallery photo"} ${index + 1}`} onClick={() => removePhoto(src)}>
                    <X size={14} />
                  </button>
                </div>
              );
            })}
          </div>
        </div>
      )}
    </>}

    {!loading && isList && edit && <div className="vm-editor">
      <div className="vm-grid">{form(edit.draft, (draft) => setEdit({ ...edit, draft }))}</div>
      <div className="vm-actions">
        <button type="button" className="vm-btn" disabled={saving} onClick={async () => { const next = edit.index < 0 ? [...data, edit.draft] : data.map((x, i) => (i === edit.index ? edit.draft : x)); const ok = await persist(next); if (ok) setEdit(null); }}>{saving ? (edit.index < 0 ? "Adding..." : "Updating...") : (edit.index < 0 ? "Add" : "Update")}</button>
        <button type="button" className="vm-btn vm-ghost" disabled={saving} onClick={() => setEdit(null)}>Cancel</button>
      </div>
    </div>}

    {!loading && isList && !edit && (data.length === 0
      ? null
      : <div className={`category-table-wrap${cat === "dining" && section.path === "tables" ? " vm-dining-seating-table" : ""}`}><table className="category-table">
        <thead><tr>{showAllEvents && !fields.some((field) => field.k === "event") && <th>Event</th>}{fields.map((f) => <th key={f.k} className={cat === "events" && section.path === "events" && f.k === "date" ? "vm-event-date-heading" : undefined}>{cat === "events" && section.path === "events" && f.k === "duration" ? "Duration" : f.l}</th>)}{!showAllEvents && <th>{section.path === "tiers" ? "Actions" : null}</th>}</tr></thead>
        <tbody>{(cat === "dining" && section.path === "tables"
          ? data.map((row, originalIndex) => ({ row, originalIndex })).sort((a, b) =>
              (Number(a.row.seats) || 0) - (Number(b.row.seats) || 0) ||
              String(a.row.zone || "").localeCompare(String(b.row.zone || "")) ||
              String(a.row.tableNumber || "").localeCompare(String(b.row.tableNumber || ""), undefined, { numeric: true })
            )
          : data.map((row, originalIndex) => ({ row, originalIndex }))
        ).map(({ row, originalIndex }, i) => <tr key={row.tableId || i}>
          {showAllEvents && !fields.some((field) => field.k === "event") && <td>{eventOptions.find((event) => event.eventId === row.eventId)?.eventName || row.eventId || "—"}</td>}
          {fields.map((f) => <td key={f.k} className={cat === "events" && section.path === "events" && f.k === "date" ? "vm-event-date-cell" : cat === "activities" && section.path === "listing" && f.k === "date" ? "vm-activity-date-cell" : undefined}>{f.t === "images"
            ? (Array.isArray(row[f.k]) ? row[f.k] : row[f.k] ? [row[f.k]] : []).map((image, imageIndex) => cat === "store" && section.path === "categories"
              ? <CategoryImage key={`${f.k}-${image}`} src={image} alt={`${row.name || f.l} ${imageIndex + 1}`} className="vm-category-table-image" />
              : <img key={`${f.k}-${imageIndex}`} src={image} alt={`${row.name || f.l} ${imageIndex + 1}`} style={{ width: 52, height: 52, objectFit: "cover", borderRadius: 8, display: "inline-block", marginRight: 6 }} />)
            : cat === "events" && section.path === "events" && f.k === "date"
              ? formatEventDateForDisplay(row[f.k]) || show(row[f.k])
              : cat === "play" && section.path === "courts" && f.commaSeparated
                ? formatIndianPrice(row[f.k]) || "—"
              : show(row[f.k])}</td>)}
          {!showAllEvents && <>
            <td className="vm-row-actions vm-action-cell">
              <button type="button" aria-label="Edit" disabled={saving} onClick={() => setEdit({ index: originalIndex, draft: row })}><Pencil size={15} /></button>
            </td>
            <td className="vm-row-actions vm-action-cell">
              <button type="button" aria-label="Delete" disabled={saving} onClick={() => persist(data.filter((_, j) => j !== originalIndex))}><Trash2 size={15} /></button>
            </td>
          </>}</tr>)}</tbody></table></div>)}

    {cat === "dining" && section.path === "tables" && (
      <div style={{ marginTop: 28, paddingTop: 24, borderTop: "1px solid rgba(15, 46, 36, 0.08)" }}>
        <div className="category-panel-heading">
          <div>
            <span className="category-section-kicker">BOOKING SCHEDULE</span>
            <h2>Time slots</h2>
          </div>
          {!diningSlotEdit && (
            <button
              type="button"
              className="vm-btn"
              onClick={() => setDiningSlotEdit({ index: -1, draft: { slotDate: "", startTime: "", endTime: "", status: "ACTIVE" } })}
            >
              <Plus size={15} /> Add
            </button>
          )}
        </div>

        {diningSlotEdit && (
          <div className="vm-editor">
            <div className="vm-grid">
              <div className="vm-field">
                <label>Date</label>
                <CalendarDatePicker
                  value={diningSlotEdit.draft.slotDate || ""}
                  min={getTodayLocalDate()}
                  max="9999-12-31"
                  ariaLabel="Choose time slot date"
                  customCalendar
                  onChange={(slotDate) => setDiningSlotEdit((current) => current && ({
                    ...current,
                    draft: { ...current.draft, slotDate },
                  }))}
                />
              </div>
              <div className="vm-field">
                <label>Start time</label>
                <input
                  type="time"
                  value={diningSlotEdit.draft.startTime || ""}
                  onFocus={() => { startTimeChangeCountRef.current = 0; }}
                  onChange={(e) => {
                    const input = e.currentTarget;
                    setDiningSlotEdit((current) => current && ({
                      ...current,
                      draft: { ...current.draft, startTime: input.value },
                    }));
                    startTimeChangeCountRef.current += 1;
                    if (startTimeChangeCountRef.current === 2) {
                      input.blur();
                    }
                  }}
                />
              </div>
              <div className="vm-field">
                <label>End time</label>
                <input
                  type="time"
                  value={diningSlotEdit.draft.endTime || ""}
                  onFocus={() => { endTimeChangeCountRef.current = 0; }}
                  onChange={(e) => {
                    const input = e.currentTarget;
                    setDiningSlotEdit((current) => current && ({
                      ...current,
                      draft: { ...current.draft, endTime: input.value },
                    }));
                    endTimeChangeCountRef.current += 1;
                    if (endTimeChangeCountRef.current === 2) {
                      input.blur();
                    }
                  }}
                />
              </div>
              <div className="vm-field">
                <label>Status</label>
                <select
                  value={diningSlotEdit.draft.status || "ACTIVE"}
                  onChange={(e) => setDiningSlotEdit({ ...diningSlotEdit, draft: { ...diningSlotEdit.draft, status: e.target.value } })}
                >
                  <option value="ACTIVE">ACTIVE</option>
                  <option value="INACTIVE">INACTIVE</option>
                </select>
              </div>
            </div>
            <div className="vm-actions">
              <button
                type="button"
                className="vm-btn"
                disabled={saving}
                onClick={async () => {
                  const nextSlots = diningSlotEdit.index < 0
                    ? [...diningSlots, diningSlotEdit.draft]
                    : diningSlots.map((x, idx) => (idx === diningSlotEdit.index ? diningSlotEdit.draft : x));
                  const ok = await persistDiningSlots(nextSlots);
                  if (ok) setDiningSlotEdit(null);
                }}
              >
                {saving ? (diningSlotEdit.index < 0 ? "Adding..." : "Updating...") : (diningSlotEdit.index < 0 ? "Add" : "Update")}
              </button>
              <button type="button" className="vm-btn vm-ghost" disabled={saving} onClick={() => setDiningSlotEdit(null)}>
                Cancel
              </button>
            </div>
          </div>
        )}

        {!diningSlotEdit && diningSlots.length > 0 && (
          <div className="category-table-wrap vm-dining-time-slots-table">
            <table className="category-table">
              <thead>
                <tr>
                  <th className="vm-dining-slot-date-column">Date</th>
                  <th className="vm-dining-slot-start-column">Start time</th>
                  <th className="vm-dining-slot-end-column">End time</th>
                  <th>Status</th>
                  <th />
                </tr>
              </thead>
              <tbody>
                {diningSlots
                  .filter((slot) => {
                    const today = new Date();
                    today.setHours(0, 0, 0, 0);
                    const slotDate = new Date(`${String(slot.slotDate || "").slice(0, 10)}T00:00:00`);
                    return !Number.isNaN(slotDate.getTime()) && slotDate >= today;
                  })
                  .slice()
                  .sort((a, b) =>
                    String(a.slotDate || "").localeCompare(String(b.slotDate || "")) ||
                    String(a.startTime || "").localeCompare(String(b.startTime || ""))
                  )
                  .map((slot, idx) => (
                  <tr key={slot.slotId || idx}>
                    <td className="vm-dining-slot-date-column">{slot.slotDate || "—"}</td>
                    <td className="vm-dining-slot-start-column">{slot.startTime || "—"}</td>
                    <td className="vm-dining-slot-end-column">{slot.endTime || "—"}</td>
                    <td>{slot.status || "ACTIVE"}</td>
                    <td className="vm-row-actions">
                      <button type="button" aria-label="Edit slot" disabled={saving} onClick={() => setDiningSlotEdit({ index: idx, draft: slot })}><Pencil size={15} /></button>
                      <button type="button" aria-label="Delete slot" disabled={saving} onClick={() => persistDiningSlots(diningSlots.filter((_, j) => j !== idx))}><Trash2 size={15} /></button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    )}
  </section>;
}
