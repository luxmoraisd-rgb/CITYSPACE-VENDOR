import { Utensils, Layers, Clock3, Tag, Image as ImageIcon, BookOpen, Package, ShieldCheck, Users, MapPin, Tickets, FileText, Mic2, CalendarDays, Store, ClipboardList, Sparkles } from "lucide-react";

/* Field helpers: k = key, l = label, t = type */
const T = (k, l, x = {}) => ({ k, l, t: "text", ...x });
const N = (k, l, x = {}) => ({ k, l, t: "number", ...x });
const A = (k, l, x = {}) => ({ k, l, t: "textarea", ...x });
const S = (k, l, o, x = {}) => ({ k, l, t: "select", o, ...x });
const C = (k, l, o, x = {}) => ({ k, l, t: "checks", o, ...x });
const B = (k, l, x = {}) => ({ k, l, t: "toggle", ...x });
const D = (k, l, x = {}) => ({ k, l, t: "date", ...x });
const M = (k, l, x = {}) => ({ k, l, t: "time", ...x });
const I = (k, l, x = {}) => ({ k, l, t: "images", ...x });
const H = (k, l, x = {}) => ({ k, l, t: "hours", ...x });

const sec = (path, label, icon, kind, title, desc, fields) => ({ path, label, icon, kind, title, desc, fields });

const photos = sec("photos", "Photos", ImageIcon, "form", "Photos", "Gallery shown on your public page.", [I("photos", "Gallery photos")]);
const storePhotos = sec("photos", "Photos", ImageIcon, "form", "Photos", "Gallery shown on your public page.", [
  I("photos", "Gallery photos", {
    uploadTitle: "Upload gallery photos",
    uploadHint: "Shown in your public store gallery. PNG, JPG or WEBP, up to 2 MB each.",
    previewLabel: "Gallery photo",
  }),
]);
const offers = sec("offers", "Offers", Tag, "list", "Offers & deals", "Shown in the Offers tab for customers.", [
  T("title", "Offer title"), A("description", "Description"), D("startDate", "Start date"), D("endDate", "End date"),
  N("slotsLeft", "Slots left"), B("bookingRequired", "Booking required"), S("status", "Status", ["Active", "Paused", "Expired"]),
]);
const activityOffers = sec("offers", "Offers", Tag, "list", "Offers & deals", "Shown in the Offers tab for customers.", [
  S("title", "Offer title", []), A("description", "Description"), D("startDate", "Start date"), D("endDate", "End date"),
  N("slotsLeft", "Slots left"), B("bookingRequired", "Booking required"), S("status", "Status", ["Active", "Paused", "Expired"]),
]);
const diningOffers = sec("offers", "Offers", Tag, "list", "Offers & deals", "Shown in the Offers & Deals section for customers.", [
  T("title", "Offer title"), A("description", "Description"), D("startDate", "Start date"), D("endDate", "End date"),
  N("slotsLeft", "Slots left"), B("bookingRequired", "Booking required"), S("status", "Status", ["ACTIVE", "PAUSED", "EXPIRED"]),
]);
const hours = (label) => sec("hours", label, Clock3, "form", label, "Customers see these hours and the Open / Closed badge.", [H("hours", "Hours")]);
const geo = [T("phone", "Phone"), T("location", "Venue location", { wide: true })];

export const SECTIONS = {
  dining: [
    sec("profile", "Restaurant profile", Utensils, "form", "Restaurant profile", "Restaurant header, About and location.", [
      T("name", "Restaurant name"),
      S("category", "Category", []),
      T("shortDescription", "Short description"),
      T("keywords", "Keywords"),
      T("location", "Restaurant location", { wide: true }),
      A("description", "About the restaurant"),
      I("logo", "Restaurant logo"),
    ]),
    sec("categories", "Categories", Layers, "list", "Dining categories", "Categories shown on the Dining page.", [
      T("name", "Category name"), T("description", "Description"), T("location", "Location"), I("image", "Image"),
    ]),
    sec("menu", "Menu", ClipboardList, "form", "Menu", "Menu images shown in the menu carousel.", [I("menuImages", "Menu images")]),
    sec("tables", "Tables & seating", Layers, "list", "Tables & seating", "Zones, tables, and time slots customers pick while booking.", [
      T("tableNumber", "Table number"), N("seats", "Seats"), S("zone", "Seating zone", ["AC Dining", "Non-AC Dining", "Rooftop", "Outdoor", "Private room"]), S("status", "Status", ["Available", "Reserved", "Unavailable"]),
    ]),
    hours("Opening hours"), diningOffers,
  ],
  events: [
    sec("events", "My events", CalendarDays, "list", "My events", "Each event appears as its own page for customers.", [
      T("eventName", "Event name"), S("category", "Category", []),
      A("description", "About the event"), D("date", "Date", { max: "9999-12-31", fourDigitYear: true }), M("startTime", "Start time"),
      T("duration", "Duration (e.g. 2.5 hours)", { duration: true, maxLength: 12 }),
      T("ageLimit", "Age limit", { digitsOnly: true, maxLength: 2 }),
      T("organizer", "Organizer"), T("venue", "Venue name"), T("location", "Venue location"), T("address", "Address"), N("price", "Starting price (₹)"),
      S("status", "Status", ["Draft", "Live", "Sold out", "Cancelled"]), I("banner", "Banner image"),
    ]),
    sec("categories", "Categories", Layers, "list", "Event categories", "Categories shown on the Events page.", [
      T("name", "Category name"), T("description", "Description"), T("location", "Location"), I("image", "Image"),
    ]),
    sec("tiers", "Ticket categories", Tickets, "list", "Ticket categories", "Replaces the fixed General / VIP options.", [
      S("event", "Event name", []), S("tier", "Tier", ["General", "VIP", "Premium", "Group"]), N("price", "Price (₹)"), N("capacity", "Capacity"), T("perks", "Perks"),
    ]),
    sec("slots", "Schedule & slots", Clock3, "list", "Schedule & slots", "", [S("event", "Event name", []), D("date", "Date"), M("startTime", "Start"), M("endTime", "End"), N("capacity", "Capacity")]),
    sec("artists", "Artists", Mic2, "list", "Artists", "Shown on the artist detail page.", [T("name", "Artist name"), I("image", "Photo")]),
    sec("guidelines", "Guidelines & FAQs", FileText, "form", "Guidelines & FAQs", "Replaces the fixed text on the event page.", [A("highlights", "What to expect / inclusions"), A("faqs", "FAQs", { placeholder: "Enter FAQs..." })]),
    offers, photos,
  ],
  play: [
    sec("profile", "Venue profile", Tickets, "form", "Venue profile", "Hero, tags and About on the venue page.", [
      T("venueName", "Venue name"), S("sport", "Sport", ["Badminton", "Turf Football", "Box Cricket", "Cricket Nets", "Pickleball", "Padel", "Tennis", "Swimming", "Snooker", "Table Tennis", "Basketball"]),
      S("indoorOutdoor", "Indoor / outdoor", ["Indoor", "Outdoor", "Both"]),
      ...geo,
      A("description", "About the venue"),
    ]),
    sec("courts", "Courts & pricing", Layers, "list", "Courts & pricing", "Courts and the hourly price customers pay.", [T("court", "Court / net name"), N("pricePerHour", "Price per hour (₹)", { commaSeparated: true }), N("peakPrice", "Peak price (₹)", { commaSeparated: true }), N("weekendPrice", "Weekend price (₹)", { commaSeparated: true })]),
    sec("slots", "Slots & availability", CalendarDays, "list", "Slots & availability", "Slots customers can book.", [D("date", "Date"), T("slotTiming", "Slot"), N("price", "Price (₹)"), S("availability", "Availability", ["Available", "Booked", "Blocked"])]),
    sec("amenities", "Amenities & safety", ShieldCheck, "form", "Amenities & safety", "Amenities grid and safety information.", [
      C("amenities", "Amenities", ["UPI accepted", "Toilets", "Changing rooms", "Free parking", "Showers", "Lockers", "Seating area", "Food & beverages", "Equipment provided", "Birthday bookings"]),
      C("safety", "Safety", ["First aid", "Trained staff", "Safety instructions", "Protective gear"]), S("supervision", "Adult supervision", ["Yes", "No", "Conditional"], { placeholder: "Select Adult Supervision..." }), T("ageRange", "Age Suitability", { placeholder: "Enter suitable age groups..." }),
    ]),
    hours("Operating hours"),
    sec("policies", "Policies & FAQs", FileText, "form", "Policies & FAQs", "Cancellation, reschedule rules and FAQs.", [A("cancellation", "Cancellation policy"), A("reschedule", "Reschedule policy"), A("faqs", "FAQs", { placeholder: "Enter FAQs..." })]),
    photos,
  ],
  activities: [
    sec("listing", "Activity listing", ClipboardList, "list", "Activity listing", "Each activity gets its own page.", [
      T("title", "Activity name"),
      S("category", "Category", ["Adventure & Outdoor", "Water Activities", "Tours & Sightseeing", "Nature & Wildlife", "Workshops & Learning", "Cultural", "Food Experiences", "Wellness", "Indoor"]),
      A("description", "About the activity"),
      D("date", "Date", { format: "YYYY-MM-DD" }),
      M("startTime", "Start time"),
      T("duration", "Duration", { decimal: true }),
      T("ageLimit", "Age limit"),
      T("organizer", "Organizer"),
      T("venue", "Venue name"),
      T("location", "Venue location"),
      T("address", "Address"),
      N("price", "Starting price (₹)"),
      S("status", "Status", ["Draft", "Live", "Sold out", "Cancelled"]),
      I("image", "Banner image"),
    ]),
    sec("tiers", "Ticket categories", Tickets, "list", "Ticket categories", "Ticket tiers and pricing options for your activities.", [
      S("activity", "Activity name", []),
      S("tier", "Tier", ["General", "VIP", "Premium", "Group"]),
      N("price", "Price (₹)"),
      N("capacity", "Capacity"),
      T("perks", "Perks"),
    ]),
    sec("slots", "Schedule & slots", CalendarDays, "list", "Schedule & slots", "Date and time options customers choose from.", [S("activity", "Activity title", []), D("date", "Date"), M("time", "Start time"), M("endTime", "End time"), N("capacity", "Seats")]),
    sec("inclusions", "Inclusions & policies", FileText, "form", "Inclusions & policies", "Replaces the fixed text on the activity page.", [A("highlights", "What's included"), A("guidelines", "Guidelines"), N("cancelHours", "Free cancellation (hours before)"), N("refundPercent", "Refund %")]),
    hours("Working hours"), activityOffers, photos,
  ],
  store: [
    sec("profile", "Store profile", Store, "form", "Store profile", "Store header and About Store tab.", [
      T("storeName", "Store name", { required: true }),
      S("category", "Category", ["Fashion & Apparel", "Electronics", "Grocery & Supermarket", "Beauty & Personal Care", "Home & Furniture", "Jewellery", "Footwear", "Sports & Fitness", "Books & Stationery", "Toys", "Gifts"], { required: true }),
      T("shortDescription", "Short description", { maxLength: 500, required: true }),
      T("keywords", "Keywords", { required: true }),
      T("location", "Store location", { wide: true, required: true }),
      A("about", "About the store", { required: true }),
      I("logo", "Store logo"),
    ]),
    sec("categories", "Product categories", Layers, "list", "Product categories", "Categories used to group products.", [T("name", "Category name"), T("description", "Description"), T("location", "Location"), I("image", "Image")]),
    sec("products", "Products", Package, "list", "Products", "Cards under Available Products.", [
      T("productName", "Product name"), N("price", "Price (₹)"), N("originalPrice", "Original price (₹)"), N("quantity", "Stock quantity"),
      S("stockStatus", "Stock status", ["In stock", "Low stock", "Out of stock"]), S("subcategory", "Category", []), T("location", "Location"), A("description", "Description"), I("image", "Product image"),
    ]),
    hours("Store hours"), offers, photos,
    sec("catalogue", "Catalogue", BookOpen, "form", "Catalogue", "Catalogue photos shown in the Store Catalogue tab.", [I("photos", "Catalogue photos")]),
  ],
};
