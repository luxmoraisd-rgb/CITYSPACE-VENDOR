import { useEffect, useMemo, useRef, useState } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router-dom";
import {
  Activity, CalendarCheck, CalendarDays, CalendarRange, CheckCircle2, ClipboardList,
  CookingPot,
  Clock3, LayoutDashboard, LayoutGrid, Layers, LogOut, MapPin, Package, Receipt, Settings, ShieldCheck,
  Sparkles, Store, Tag, Ticket, Tickets, Truck, UserRound, Users, Utensils,
} from "lucide-react";
import cityspaceLogo from "../../../Assets/cityspace-logo.png";
import diningBg from "../../../Assets/burger.jpg";
import eventsBg from "../../../Assets/events.jpg";
import storeBg from "../../../Assets/store.png";
import playBg from "../../../Assets/play.png";
import activitiesBg from "../../../Assets/activities.jpg";

const MODULE_BG_IMAGES = {
  dining: diningBg,
  events: eventsBg,
  store: storeBg,
  play: playBg,
  activities: activitiesBg,
};
import "./VendorCategoryDashboard.css";
import ManageSection from "./ManageSection";
import ModuleSelector from "./ModuleSelector";
import { SECTIONS } from "./dashboardSections";
import {
  getUserProfile,
  findProfileByEmail,
  findProfileByVendorId,
  getVendorProfileSummary,
} from "../../onboarding/onboardingApi";
import { clearAuthSession } from "../../../API/authApi";
import { getPlayBookings, getPlayOverview } from "../../../API/playApi";
import { getDiningBookings, getDiningDetails, getDiningOverview, getDiningProfile } from "../../../API/diningApi";
import { getEventBookings, getEventOverview, getEventSettings } from "../../../API/eventApi";
import { getActivitiesByVendor, getActivityBookings, getActivityBookingsByVendor, getActivityOverview } from "../../../API/activityApi";
import { getStoreByVendorId, getStoreOrders, getStoreOverview } from "../../../API/storeApi";

const DEFAULT_DINING_CUISINES = ["South Indian", "North Indian", "Chettinad", "Chinese", "Italian", "Seafood", "Desserts"];
const DEFAULT_DINING_FOOD_PREFERENCES = ["Veg", "Non-veg", "Veg & Non-veg"];
const DEFAULT_DINING_FACILITIES = ["Air conditioning", "Parking", "Wi-Fi", "Live music", "Kids area", "Valet", "Home delivery", "Takeaway"];

  /* =====================================================================
    Empty defaults when no backend registration/overview data exists yet.
    ===================================================================== */
  const categories = {
    dining: {
      label: "Dining", noun: "restaurant", icon: Utensils, tint: "saffron", bookingsLabel: "Orders & reservations",
      summary: "Your dining business, service setup and guest-readiness at a glance.",
      stats: [
        ["Orders & reservations", (r, b) => b.length, CalendarCheck],
        ["Table setups", (r) => r.tableConfigurations?.length ?? 0, Layers],
        ["Cuisines", (r) => r.cuisineTypes?.length ?? 0, CookingPot],
        ["Services", (r) => r.services?.length ?? 0, Sparkles],
      ],
      management: [
        { path: "tables", title: "Tables & seating", description: "Seating configuration saved with your registration.", fields: ["tableConfigurations"], icon: Layers },
        { path: "cuisine", title: "Cuisine & services", description: "Your cuisine and guest-service offering.", fields: ["cuisineTypes", "services", "foodPreference"], icon: Utensils },
        { path: "hours", title: "Opening hours", description: "The hours customers use to plan a visit.", fields: ["openingHours"], icon: Clock3 },
      ],
    },
    events: {
      label: "Events", noun: "event business", icon: CalendarRange, tint: "violet", bookingsLabel: "Bookings & tickets",
      summary: "Your event capacity, schedule and ticket categories in one place.",
      stats: [
        ["Bookings", (r, b) => b.length, Tickets],
        ["Event categories", (r) => r.eventCategories?.length ?? 0, Tag],
        ["Total capacity", (r) => r.totalEventCapacity ?? 0, Users],
        ["Operating hours", (r) => [r.eventStartTime, r.eventEndTime].filter(Boolean).join(" – ") || 0, Clock3],
      ],
      management: [
        { path: "categories", title: "Event categories", description: "Ticket categories, pricing and capacity.", fields: ["eventCategories"], icon: Tag },
        { path: "schedule", title: "Schedule", description: "Event dates and operating times.", fields: ["startDate", "endDate", "eventStartTime", "eventEndTime"], icon: CalendarDays },
        { path: "venue", title: "Venue details", description: "Event location and area.", fields: ["eventLocation", "area", "city", "state"], icon: MapPin },
      ],
    },
    store: {
      label: "Store", noun: "store", icon: Store, tint: "green", bookingsLabel: "Orders",
      summary: "Your storefront profile, catalog categories and fulfillment setup.",
      stats: [
        ["Orders", (r, b) => b.length, Store],
        ["Product categories", (r) => r.subcategories?.length ?? 0, Package],
        
        ["Days open", (r) => r.workingHours?.length ?? 0, Clock3],
      ],
      management: [
        { path: "catalog", title: "Product categories", description: "Categories selected for your catalog.", fields: ["mainCategory", "storeCategory", "subcategories"], icon: Package },
        
        { path: "hours", title: "Store hours", description: "Hours saved for your storefront.", fields: ["workingHours"], icon: Clock3 },
      ],
    },
    play: {
      label: "Play", noun: "play venue", icon: Tickets, tint: "blue", bookingsLabel: "Bookings & slots",
      summary: "Your venue capacity, safety information and guest facilities.",
      stats: [
        ["Bookings", (r, b) => b.length, Tickets],
        ["Capacity", (r) => r.capacity ?? 0, Users],
        ["Suitable ages", (r) => r.suitableAgeRange || 0, Sparkles],
        ["Venue type", (r) => r.indoorOutdoorType || 0, MapPin],
      ],
      management: [
        { path: "safety", title: "Safety & supervision", description: "Safety provisions saved for your venue.", fields: ["firstAidAvailable", "trainedStaffAvailable", "adultSupervisionRequired"], icon: ShieldCheck },
        { path: "facilities", title: "Guest facilities", description: "Facilities guests can expect.", fields: ["parkingAvailable", "restroomsAvailable", "foodBeveragesAvailable", "lockerFacility"], icon: Users },
        { path: "hours", title: "Operating hours", description: "Hours saved for your venue.", fields: ["workingDaysHours"], icon: Clock3 },
      ],
    },
    activities: {
      label: "Activities", noun: "activity provider", icon: Activity, tint: "rose", bookingsLabel: "Bookings & sessions",
      summary: "Your activity, session details and participant information.",
      stats: [
        ["Bookings", (r, b) => b.length, Ticket],
        ["Duration", (r) => (r.duration ? `${r.duration} min` : 0), Clock3],
        ["Max participants", (r) => r.maximumParticipants ?? 0, Users],
        ["Activity type", (r) => r.activityCategory || 0, Activity],
      ],
      management: [
        { path: "session", title: "Session setup", description: "Session duration and participant limits.", fields: ["duration", "minimumParticipants", "maximumParticipants"], icon: Clock3 },
        { path: "schedule", title: "Schedule", description: "Working days and hours for your activity.", fields: ["workingDaysHours"], icon: CalendarDays },
        { path: "listing", title: "Activity listing", description: "Category, provider type and description.", fields: ["activityCategory", "providerType", "description", "activityDescription"], icon: ClipboardList },
      ],
    },
  };

  /* Empty weekly overview config per category (populated from backend data) */
  const OVERVIEW = {
    dining: {
      trendTitle: "Bookings this week", trend: [],
    },
    events: {
      trendTitle: "Tickets sold this week", trend: [],
    },
    store: {
      trendTitle: "Orders this week", trend: [],
    },
    play: {
      trendTitle: "Visitors this week", trend: [],
    },
    activities: {
      trendTitle: "Participants this week", trend: [],
    },
  };

  /* Sidebar is built per category: Overview, Orders/Bookings, its own management pages, Profile, Settings */
  const buildNav = (cat) => [
    { path: "overview", label: "Overview", icon: LayoutDashboard },
    ...(cat.key === "store" ? [] : [{ path: "activity", label: cat.bookingsLabel, icon: Receipt }]),
    ...SECTIONS[cat.key].map((m) => ({ path: m.path, label: m.label, icon: m.icon })),
    
  ];

  /* ---------------- helpers ---------------- */
  const text = (value, fallback = "—") => {
    if (value === null || value === undefined || value === "") return fallback;
    if (typeof value === "boolean") return value ? "Yes" : "No";
    return String(value);
  };
  const humanize = (key) => key.replace(/([A-Z])/g, " $1").replace(/^./, (c) => c.toUpperCase());
  const parseDateInput = (value) => {
    if (!value) return null;
    if (value instanceof Date) return Number.isNaN(value.getTime()) ? null : value;
    const str = String(value).trim();
    const dateOnly = /^(\d{4})-(\d{2})-(\d{2})$/.exec(str);
    if (dateOnly) {
      return new Date(Number(dateOnly[1]), Number(dateOnly[2]) - 1, Number(dateOnly[3]));
    }
    const normalized = str.includes(" ") && !str.includes("T") ? str.replace(" ", "T") : str;
    const d = new Date(normalized);
    return Number.isNaN(d.getTime()) ? null : d;
  };
  const formatDate = (value) => {
    if (!value) return "—";
    const d = parseDateInput(value);
    return !d ? String(value) : d.toLocaleDateString("en-IN", { day: "numeric", month: "short", year: "numeric" });
  };
  const formatDateTime = (value) => {
    if (!value) return "";
    const d = parseDateInput(value);
    if (!d) return "";
    return d.toLocaleString("en-IN", {
      day: "numeric",
      month: "short",
      year: "numeric",
      hour: "numeric",
      minute: "2-digit",
      hour12: true,
    });
  };
  const localDateValue = () => {
    const now = new Date();
    return `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`;
  };
  const locationText = (location) => {
    if (typeof location === "string") return location;
    if (!location) return "Location not provided";
    return [location.streetAddress || location.address, location.area, location.city, location.state, location.postalCode || location.pinCode]
      .filter(Boolean).join(", ") || "Location not provided";
  };
  const getBusinessName = (cat, r) =>
    r.businessName || r.eventName || r.storeName || r.venueName || r.activityName || r.vendorName ||
    [r.firstName, r.lastName].filter(Boolean).join(" ") || `${cat.label} business`;
  const getOwnerName = (r) =>
    r.vendorName || r.contactName || r.contact?.contactName || [r.firstName, r.lastName].filter(Boolean).join(" ") || "Vendor";

  function registrationDetails(type, r) {
    const c = r.contact || {};
    const rows = {
      dining: [["Business type", r.businessType], ["Cuisine", r.cuisineTypes?.join(", ")], ["Food preference", r.foodPreference], ["Services", r.services?.join(", ")], ["Contact", c.phone || r.vendorContact], ["Address", locationText(r.location)]],
      events: [["Event location", r.eventLocation], ["City", [r.area, r.city, r.state].filter(Boolean).join(", ")], ["Capacity", r.totalEventCapacity], ["Operating hours", [r.eventStartTime, r.eventEndTime].filter(Boolean).join(" – ")], ["Contact", r.phoneNumber], ["Email", r.email]],
      store: [["Business type", r.businessType], ["Category", [r.mainCategory, r.storeCategory].filter(Boolean).join(" / ")], ["Subcategories", r.subcategories?.join(", ")], ["Contact", r.phoneNumber || c.phoneNumber], ["Email", r.email || c.email], ["Address", locationText(r.location)]],
      play: [["Category", r.category], ["Venue type", r.indoorOutdoorType], ["Capacity", r.capacity], ["Suitable ages", r.suitableAgeRange], ["Contact", r.phone], ["Address", r.address]],
      activities: [["Activity category", r.activityCategory], ["Provider type", r.providerType], ["Duration", r.duration ? `${r.duration} minutes` : ""], ["Participants", `${text(r.minimumParticipants)} – ${text(r.maximumParticipants)}`], ["Contact", r.phone], ["Location", r.locationDetails]],
    };
    return (rows[type] || []).map(([label, value]) => ({ label, value: text(value) }));
  }

  const normalizeBooking = (b) => {
    const customerMeta = [b.customerPhone || b.attendeePhone, b.customerEmail || b.attendeeEmail]
      .filter((v) => v != null && String(v).trim() !== "")
      .join(" · ");

    const subDetails = [
      b.restaurantName && b.restaurantLocation
        ? `${b.restaurantName} • ${b.restaurantLocation}`
        : (b.restaurantName || b.restaurantLocation),
      b.venue && b.location && b.venue !== b.location
        ? `${b.venue} • ${b.location}`
        : (b.location || b.venue),
      b.specialRequests && !String(b.bookingDetails || "").includes(b.specialRequests)
        ? `Note: ${b.specialRequests}`
        : null,
    ].filter(Boolean).join(" · ");

    const bookedAtRaw = b.bookedAt || (b.bookingDetails ? (b.createdAt || b.updatedAt) : null);
    const bookedAtFormatted = formatDateTime(bookedAtRaw);

    return {
      id: b.bookingId || b.orderId || b.id || b._id || "—",
      customer: b.customerName || b.attendeeName || b.userName || b.customer?.name || "Customer",
      customerMeta,
      details: b.bookingDetails || b.itemSummary || b.details || b.eventName || b.slot || b.activityName || b.packageName || b.type || (b.itemCount != null ? `${b.itemCount} item${b.itemCount === 1 ? "" : "s"}` : null) || (b.numberOfGuests ? `${b.numberOfGuests} guests` : "—"),
      subDetails,
      date: formatDate(b.date || b.orderDate || b.bookingDate || b.slotDate || b.eventDate || b.createdAt),
      bookedAtLabel: bookedAtFormatted ? `Booked ${bookedAtFormatted}` : "",
      amount: b.totalAmount ?? b.amount ?? b.price,
      status: b.status || b.bookingStatus || "Pending",
    };
  };
  const statusClass = (s) => (/confirm|complete|deliver|paid|success|active/i.test(s) ? "is-ok" : /cancel|reject|fail|refund/i.test(s) ? "is-bad" : "is-wait");

  /* ---------------- small UI pieces ---------------- */
  function Value({ v }) {
    if (Array.isArray(v)) {
      if (!v.length) return <span>—</span>;
      if (typeof v[0] !== "object") return <div className="category-chip-row">{v.map((x) => <span className="category-chip" key={String(x)}>{String(x)}</span>)}</div>;
      const cols = Object.keys(v[0]).filter((k) => typeof v[0][k] !== "object").slice(0, 6);
      return <div className="category-table-wrap"><table className="category-table">
        <thead><tr>{cols.map((c) => <th key={c}>{humanize(c)}</th>)}</tr></thead>
        <tbody>{v.map((row, i) => <tr key={i}>{cols.map((c) => <td key={c}>{text(row[c])}</td>)}</tr>)}</tbody>
      </table></div>;
    }
    if (v && typeof v === "object") {
      return <dl className="category-kv">{Object.entries(v).map(([k, val]) =>
        <div key={k}><dt>{humanize(k)}</dt><dd>{val && typeof val === "object" ? Object.values(val).join(" – ") : text(val)}</dd></div>)}</dl>;
    }
    return <strong>{text(v, "Not provided")}</strong>;
  }

  function BookingsTable({ category, bookings, limit }) {
    const rows = (limit ? bookings.slice(0, limit) : bookings).map(normalizeBooking);
    const noun = category.label === "Store" ? "order" : "booking";
    if (!rows.length) {
      return <section className="category-panel category-empty-state">
        <span className="category-empty-icon"><CalendarDays size={24} /></span>
        <h2>No {noun}s yet</h2>
        <p>New {noun}s from customers will appear here as soon as they come in.</p>
      </section>;
    }
    return <div className="category-table-wrap"><table className="category-table">
      <thead><tr><th>ID</th><th>Customer</th><th>Details</th><th>Date</th><th>Amount</th><th>Status</th></tr></thead>
      <tbody>{rows.map((b) => <tr key={b.id}>
        <td>{b.id}</td>
        <td>
          <div className="category-booking-primary">{b.customer}</div>
          {b.customerMeta && <div className="category-booking-meta">{b.customerMeta}</div>}
        </td>
        <td>
          <div className="category-booking-primary">{b.details}</div>
          {b.subDetails && <div className="category-booking-meta">{b.subDetails}</div>}
        </td>
        <td>
          <div className="category-booking-primary">{b.date}</div>
          {b.bookedAtLabel && <div className="category-booking-meta">{b.bookedAtLabel}</div>}
        </td>
        <td>{b.amount != null ? `₹${Number(b.amount).toLocaleString("en-IN")}` : "—"}</td>
        <td><span className={`category-status ${statusClass(b.status)}`}>{b.status}</span></td>
      </tr>)}</tbody>
    </table></div>;
  }

  /* ---------------- count-up helper ---------------- */
  function CountUpValue({ value, duration = 650 }) {
    const raw = text(value);
    const isNumeric = typeof value === "number" || (/^\d+$/.test(raw) && raw.length <= 7);
    const target = isNumeric ? Number(raw) : null;
    const [display, setDisplay] = useState(() => (isNumeric ? 0 : raw));

    useEffect(() => {
      if (!isNumeric || target === null || Number.isNaN(target)) {
        setDisplay(raw);
        return;
      }
      const prefersReduced =
        typeof window !== "undefined" &&
        window.matchMedia?.("(prefers-reduced-motion: reduce)").matches;
      if (prefersReduced || target === 0) {
        setDisplay(target);
        return;
      }
      let rafId = 0;
      const start = performance.now();
      const step = (now) => {
        const progress = Math.min((now - start) / duration, 1);
        const eased = 1 - Math.pow(1 - progress, 3);
        setDisplay(Math.round(target * eased));
        if (progress < 1) {
          rafId = requestAnimationFrame(step);
        }
      };
      rafId = requestAnimationFrame(step);
      return () => cancelAnimationFrame(rafId);
    }, [raw, target, isNumeric, duration]);

    return <>{isNumeric ? display : raw}</>;
  }

  /* ---------------- pages ---------------- */
  function Overview({ category, registration, bookings, overview }) {
    const defaultOverview = OVERVIEW[category.key] || { trendTitle: "This week", trend: [] };
    const ov = overview || defaultOverview;
    const days = ov.days?.length ? ov.days : ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
    const trend = ov.trend?.length ? ov.trend : days.map(() => 0);
    const maxTrend = Math.max(...trend, 1);
    return <>
      <section className="category-dashboard-stats">
        {category.stats.map(([label, fn, Icon], idx) => <article
          className="category-stat-card"
          key={label}
          style={{ "--stat-card-delay": `${idx * 110}ms` }}
        >
          <span className="category-stat-label">{label}</span>
          <span className="category-stat-icon"><Icon size={18} /></span>
          <strong><CountUpValue value={fn(registration, bookings)} /></strong>
        </article>)}
      </section>

      <section className="category-overview-split">
        <div className="category-panel">
          <div className="category-panel-heading"><div><span className="category-section-kicker">THIS WEEK</span><h2>{ov.trendTitle}</h2></div></div>
          <div className="category-trend" role="img" aria-label={ov.trendTitle}>
            {trend.map((v, i) => {
              const barHeight = `${(v / maxTrend) * 100}%`;
              return <div className="category-trend-column" key={days[i] || i} style={{ "--bar-delay": `${i * 75}ms` }}>
                <div className="category-trend-bar-area" style={{ "--bar-height": barHeight }}>
                  <span><CountUpValue value={v} duration={750} /></span><i />
                </div>
                <small>{days[i]}</small>
              </div>;
            })}
          </div>
        </div>
      </section>

    </>;
  }

  function ManagementPage({ item, registration }) {
    return <section className="category-panel">
      <div className="category-panel-heading">
        <div><span className="category-section-kicker">MANAGEMENT</span><h2>{item.title}</h2><p className="category-description">{item.description}</p></div>
        <span className="category-management-tag">From registration</span>
      </div>
      <div className="category-management-list">
        {item.fields.map((f) => <article key={f}>
          <div><h3>{humanize(f)}</h3><Value v={registration[f]} /></div>
        </article>)}
      </div>
    </section>;
  }

  function ProfilePage({ category, registration, businessName, kycData }) {
    const details = useMemo(() => registrationDetails(category.key, registration), [category.key, registration]);
    const logo = registration.businessLogo || registration.storeLogo || registration.venueImages?.[0] ||
      registration.activityImages?.[0] || registration.eventPhotos?.[0] || registration.images?.[0]?.imageUrl;
    const initial = (registration.vendorName || "V").trim().slice(0, 1).toUpperCase();

    return <section className="category-panel category-profile-page">
      <div className="category-profile-hero">
        {logo ? <img src={logo} alt={`${businessName} profile`} /> : <span className="category-dashboard-brand-avatar" style={{ width: 52, height: 52, fontSize: 22, display: "inline-grid", placeItems: "center" }}>{initial}</span>}
        <div><small>{category.label.toUpperCase()} VENDOR</small><h2>{businessName}</h2><p>{registration.vendorName}</p></div>
      </div>
      <div className="category-table-wrap">
        <table className="category-table">
          <thead>
            <tr><th>Field</th><th>Details</th></tr>
          </thead>
          <tbody>
            {details.map((d) => (
              <tr key={d.label}><td>{d.label}</td><td><strong>{d.value}</strong></td></tr>
            ))}
            {kycData?.legalName && <tr><td>Legal Business Name</td><td><strong>{kycData.legalName}</strong></td></tr>}
            {kycData?.gstNumber && <tr><td>GST Number</td><td><strong>{kycData.gstNumber}</strong></td></tr>}
            {kycData?.panNumber && <tr><td>PAN Number</td><td><strong>{kycData.panNumber}</strong></td></tr>}
            {kycData?.aadhaarNumber && <tr><td>Aadhaar (Verified)</td><td><strong>•••• •••• {String(kycData.aadhaarNumber).slice(-4)}</strong></td></tr>}
            {kycData?.bankName && <tr><td>Bank Account</td><td><strong>{kycData.bankName}{kycData.accountNumber ? ` (•••• ${String(kycData.accountNumber).slice(-4)})` : ""}</strong></td></tr>}
          </tbody>
        </table>
      </div>
    </section>;
  }

  function SettingsPage({ category, registration, kycData }) {
    const availableValue = (...values) => {
      const value = values.find((item) => item != null && String(item).trim() && !/^not provided$/i.test(String(item).trim()));
      return value || "";
    };
    const contactEmail = availableValue(registration.email, registration.vendorEmail);
    const contactPhone = availableValue(registration.phone, registration.phoneNumber, registration.vendorContact);
    const contactName = availableValue([registration.firstName, registration.lastName].filter(Boolean).join(" "), registration.vendorName !== "Vendor" ? registration.vendorName : ""); const contactCategory = availableValue(registration.registrationType); const contactDetails = [["Name", contactName], ["Email address", contactEmail], ["Phone number", contactPhone], ["Category", contactCategory]].filter(([, value]) => value);



    const hasKycDetails = kycData && (kycData.gstNumber || kycData.panNumber || kycData.aadhaarNumber || kycData.bankName || kycData.legalName);
    return <section className="category-panel category-settings-page">
      <div className="category-panel-heading">
        <div>
          <span className="category-section-kicker">ACCOUNT & BUSINESS</span>
          <h2>{category.label} settings</h2>
          <p className="category-settings-intro">Review your business contact, location and verification details.</p>
        </div>
      </div>
      <div className="category-settings-grid">
        {contactDetails.length > 0 && <article className="category-setting-card">
          <span className="category-setting-icon"><UserRound size={18} /></span>
          <div className="category-setting-content">
            <h3>Contact information</h3>
            <dl className="category-setting-values">
              {contactDetails.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}
            </dl>
          </div>
        </article>}
        <article className="category-setting-card">
          <span className="category-setting-icon"><MapPin size={18} /></span>
          <div className="category-setting-content">
            <h3>Business location</h3>
            <p className="category-setting-location">{locationText(registration.location || registration.address || registration.locationDetails)}</p>
          </div>
        </article>
        {hasKycDetails ? (
          <article className="category-setting-card category-setting-card--verification">
            <div className="category-verification-heading">
              <span className="category-setting-icon"><CheckCircle2 size={18} /></span>
              <div className="category-setting-content">
                <h3>KYC & Business verification</h3>
                <p>Your submitted business and identity details.</p>
              </div>
              <span className="category-verification-badge">Details on file</span>
            </div>
            <div className="category-verification-content">
              <div className="category-kyc-groups">
                {kycData.groups?.map((group) => {
                  const values = group.fields.filter(([, value]) => value !== "" && value != null);
                  return values.length ? <div className="category-kyc-group" key={group.title}>
                    <h4>{group.title}</h4>
                    <dl>{values.map(([label, value]) => <div key={label}><dt>{label}</dt><dd>{value}</dd></div>)}</dl>
                  </div> : null;
                })}
              </div>
            </div>
          </article>
        ) : null}
      </div>
    </section>;
  }

  /* ---------------- main ---------------- */
  export default function VendorCategoryDashboard() {
    const location = useLocation();
    const navigate = useNavigate();
    const [headerDate, setHeaderDate] = useState(localDateValue);
    const [profileMenuOpen, setProfileMenuOpen] = useState(false);
    const handleLogout = () => {
      try {
        clearAuthSession();
      } catch {}
      navigate("/vendor/signin");
    };
    const [backendKyc, setBackendKyc] = useState(null);
    const [playOverview, setPlayOverview] = useState(null);
    const [playBookings, setPlayBookings] = useState([]);
    const [playLoadError, setPlayLoadError] = useState("");
    const [diningOverview, setDiningOverview] = useState(null);
    const [diningBookings, setDiningBookings] = useState([]);
    const [diningLoadError, setDiningLoadError] = useState("");
    const [diningProfile, setDiningProfile] = useState(null);
    const [eventOverview, setEventOverview] = useState(null);
    const [eventBookings, setEventBookings] = useState([]);
    const [eventLoadError, setEventLoadError] = useState("");
    const [eventSettings, setEventSettings] = useState(null);
    const [activityOverview, setActivityOverview] = useState(null);
    const [activityBookings, setActivityBookings] = useState([]);
    const [activityLoadError, setActivityLoadError] = useState("");
    const [storeOverview, setStoreOverview] = useState(null);
    const [storeOrders, setStoreOrders] = useState([]);
    const [storeProfile, setStoreProfile] = useState(null);
    const [storeLoadError, setStoreLoadError] = useState("");

    const currentVendorId = (() => {
      try {
        return sessionStorage.getItem("cityspaceVendorId") ||
          localStorage.getItem("cityspaceVendorId") ||
          sessionStorage.getItem("memberProfileId") ||
          localStorage.getItem("memberProfileId") || "";
      } catch { return ""; }
    })();

    useEffect(() => {
      if (!currentVendorId) {
        setBackendKyc(null);
        return undefined;
      }
      let isMounted = true;
      getVendorProfileSummary(currentVendorId)
        .then((data) => {
          if (isMounted && data && typeof data === "object") {
            setBackendKyc(data);
          }
        })
        .catch(() => {});
      return () => {
        isMounted = false;
      };
    }, [currentVendorId]);

    useEffect(() => {
      const updateDate = () => setHeaderDate(localDateValue());
      const intervalId = window.setInterval(updateDate, 60_000);
      return () => window.clearInterval(intervalId);
    }, []);

    const userAuth = useMemo(() => {
      try {
        const name =
          sessionStorage.getItem("cityspaceVendorName") ||
          localStorage.getItem("cityspaceVendorName") ||
          "";
        const email =
          sessionStorage.getItem("cityspaceVendorEmail") ||
          localStorage.getItem("cityspaceVendorEmail") ||
          "";
        const memberId =
          sessionStorage.getItem("memberProfileId") ||
          localStorage.getItem("memberProfileId") ||
          sessionStorage.getItem("cityspaceVendorId") ||
          localStorage.getItem("cityspaceVendorId") ||
          "";
        const signupRaw =
          sessionStorage.getItem("signupProfile") ||
          localStorage.getItem("signupProfile");
        const signupProfile = signupRaw ? JSON.parse(signupRaw) : null;

        let profile = null;
        if (memberId) profile = getUserProfile(memberId);
        if (!profile && email) profile = findProfileByEmail(email);
        if (!profile && name) profile = findProfileByVendorId(name, email);

        return { name, email, memberId, signupProfile, profile };
      } catch {
        return { name: "", email: "", memberId: "", signupProfile: null, profile: null };
      }
    }, [location.pathname]);

    const rawParts = location.pathname.split("/").filter(Boolean);
    const dashboardIdx = rawParts.indexOf("dashboard");
    const parts = dashboardIdx >= 0 ? rawParts.slice(dashboardIdx + 1) : rawParts.slice(1);
    const isChoosing = parts.length === 0 || parts[0] === "modules" || parts[0] === "choose-category";
    const routeCategory = categories[parts[0]] ? parts[0] : "";
    const categoryKey = routeCategory;
    const page = parts[1] || "overview";
    useEffect(() => {
      if (categoryKey !== "dining" || !currentVendorId) {
        setDiningProfile(null);
        return undefined;
      }
      let active = true;
      const refreshDiningProfile = () => {
        Promise.all([
          getDiningProfile(currentVendorId).catch(() => null),
          getDiningDetails(currentVendorId).catch(() => null),
        ]).then(([profile, restaurantDetails]) => {
          if (active) setDiningProfile(profile || restaurantDetails
            ? { ...(profile || {}), _restaurantDetails: restaurantDetails }
            : null);
        });
      };
      refreshDiningProfile();
      window.addEventListener("dining-profile-updated", refreshDiningProfile);
      return () => {
        active = false;
        window.removeEventListener("dining-profile-updated", refreshDiningProfile);
      };
    }, [categoryKey, currentVendorId, page]);

    useEffect(() => {
      if (!["play", "dining", "events", "activities", "store"].includes(categoryKey)) return undefined;
      if (!currentVendorId) {
        const message = "Vendor ID is missing. Please sign in again to load dashboard data.";
        if (categoryKey === "play") {
          setPlayLoadError(message);
          setPlayBookings([]);
          setPlayOverview(null);
        } else if (categoryKey === "dining") {
          setDiningLoadError(message);
          setDiningBookings([]);
          setDiningOverview(null);
        } else if (categoryKey === "events") {
          setEventLoadError(message);
          setEventBookings([]);
          setEventOverview(null);
        } else if (categoryKey === "store") {
          setStoreLoadError(message);
          setStoreOrders([]);
          setStoreOverview(null);
          setStoreProfile(null);
        } else {
          setActivityLoadError(message);
          setActivityBookings([]);
          setActivityOverview(null);
        }
        return undefined;
      }

      let active = true;
      const onError = (error) => error.response?.data?.message || error.response?.data || error.message || "Unable to load dashboard data.";
      if (categoryKey === "play") {
        setPlayLoadError("");
        Promise.all([
          getPlayOverview(currentVendorId, headerDate).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error))),
          getPlayBookings(currentVendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))),
        ])
          .then(([overview, bookings]) => {
            if (!active) return;
            setPlayOverview(overview || null);
            setPlayBookings(Array.isArray(bookings) ? bookings : []);
          }).catch((error) => { if (active) setPlayLoadError(String(onError(error))); });
      } else if (categoryKey === "dining") {
        setDiningLoadError("");
        Promise.all([
          getDiningOverview(currentVendorId, headerDate).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error))),
          getDiningBookings(currentVendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))),
        ])
          .then(([overview, bookings]) => {
            if (!active) return;
            setDiningOverview(overview || null);
            setDiningBookings(Array.isArray(bookings) ? bookings : []);
          }).catch((error) => { if (active) setDiningLoadError(String(onError(error))); });
      } else if (categoryKey === "events") {
        setEventLoadError("");
        Promise.all([
          getEventOverview(currentVendorId).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error))),
          getEventBookings(currentVendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))),
          getEventSettings(currentVendorId).catch(() => null),
        ])
          .then(([overview, bookings, settings]) => {
            if (!active) return;
            setEventOverview(overview || null);
            setEventBookings(Array.isArray(bookings) ? bookings : []);
            setEventSettings(settings || null);
          }).catch((error) => { if (active) setEventLoadError(String(onError(error))); });
      } else if (categoryKey === "store") {
        setStoreLoadError("");
        Promise.all([
          getStoreOverview(currentVendorId).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error))),
          getStoreOrders(currentVendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))),
          getStoreByVendorId(currentVendorId).catch(() => null),
        ]).then(([overview, orders, profile]) => {
          if (!active) return;
          setStoreOverview(overview || null);
          setStoreOrders(Array.isArray(orders) ? orders : []);
          setStoreProfile(profile || null);
        }).catch((error) => { if (active) setStoreLoadError(String(onError(error))); });
      } else {
        setActivityLoadError("");
        Promise.all([
          getActivitiesByVendor(currentVendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))),
          getActivityBookingsByVendor(currentVendorId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))),
        ]).then(([activities, vendorBookings]) => {
          const backendIds = (Array.isArray(activities) ? activities : []).map((item) => item?.activityId).filter(Boolean);
          const ids = [...new Set(backendIds)];
          return Promise.all([
            Promise.resolve(Array.isArray(vendorBookings) ? vendorBookings : []),
            Promise.all(ids.map((activityId) => Promise.all([
              getActivityOverview(activityId).catch((error) => (error.response?.status === 404 ? null : Promise.reject(error))),
              getActivityBookings(activityId).catch((error) => (error.response?.status === 404 ? [] : Promise.reject(error))),
            ]))),
          ]);
        }).then(([vendorBookings, results]) => {
          if (!active) return;
          const overviews = results.map(([overview]) => overview).filter(Boolean);
          const weeklyParticipants = Object.fromEntries(
            overviews.flatMap((item) => Object.entries(item.weeklyParticipants || {}))
              .reduce((totals, [day, count]) => totals.set(day, (totals.get(day) || 0) + Number(count || 0)), new Map()),
          );
          const mergedById = new Map();
          [
            ...vendorBookings,
            ...results.flatMap(([, bookings]) => Array.isArray(bookings) ? bookings : []),
          ].forEach((booking, index) => {
            const key = booking?.bookingId || `idx-${index}`;
            if (!mergedById.has(key)) mergedById.set(key, booking);
          });
          const mergedBookings = [...mergedById.values()];
          setActivityOverview(overviews.length ? {
            totalBookings: Math.max(overviews.reduce((sum, item) => sum + Number(item.totalBookings || 0), 0), mergedBookings.length),
            activityDuration: overviews[0].activityDuration,
            maxParticipants: overviews.reduce((sum, item) => sum + Number(item.maxParticipants || 0), 0),
            activityType: [...new Set(overviews.map((item) => item.activityType).filter(Boolean))].join(", "),
            weeklyParticipants,
          } : null);
          setActivityBookings(mergedBookings);
        }).catch((error) => { if (active) setActivityLoadError(String(onError(error))); });
      }
      return () => { active = false; };
    }, [categoryKey, currentVendorId, headerDate]);

    // Show the 5 Module Cards selection view before dashboard
    if (isChoosing || !routeCategory) {
      return <Navigate to="/vendor/dashboard/dining" replace />;
    }
    if (categoryKey === "store" && page === "activity") {
      const prefix = dashboardIdx >= 0 ? `/${rawParts.slice(0, dashboardIdx + 1).join("/")}` : "/vendor/dashboard";
      return <Navigate to={`${prefix}/store/overview`} replace />;
    }

    const savedRegData = (() => {
      try {
        const raw =
          localStorage.getItem(`cityspace_registered_data_${categoryKey}`) ||
          sessionStorage.getItem(`cityspace_registered_data_${categoryKey}`);
        if (!raw) return null;
        const parsed = JSON.parse(raw);
        if (parsed?.vendorId && currentVendorId && parsed.vendorId !== currentVendorId) {
          return null;
        }
        return parsed;
      } catch {
        return null;
      }
    })();

    const kycAadhaarName =
      backendKyc?.kycDetails?.aadhaarName ||
      userAuth.profile?.kycDetails?.aadhaar?.name ||
      "";
    const kycPanName =
      backendKyc?.kycDetails?.panName ||
      userAuth.profile?.kycDetails?.pan?.name ||
      "";
    const kycBankHolderName =
      backendKyc?.bankDetails?.accountHolderName ||
      userAuth.profile?.bankDetails?.holderName ||
      "";
    const kycGstLegalName =
      backendKyc?.gstDetails?.legalName ||
      userAuth.profile?.gstDetails?.legalName ||
      "";
    const kycGstAddress =
      backendKyc?.gstDetails?.businessAddress ||
      userAuth.profile?.gstDetails?.businessAddress ||
      "";
    const kycGstNumber =
      backendKyc?.gstDetails?.gstNumber ||
      userAuth.profile?.gstDetails?.gstNumber ||
      "";
    const kycBusinessType =
      backendKyc?.gstDetails?.businessType ||
      userAuth.profile?.gstDetails?.businessType ||
      "";
    const kycBankName =
      backendKyc?.bankDetails?.bankName ||
      userAuth.profile?.bankDetails?.bankName ||
      "";
    const kycAccountNumber =
      backendKyc?.bankDetails?.accountNumber ||
      userAuth.profile?.bankDetails?.accountNumber ||
      "";
    const kycPanNumber =
      backendKyc?.kycDetails?.panNumber ||
      userAuth.profile?.kycDetails?.pan?.panNumber ||
      "";
    const kycAadhaarNumber =
      backendKyc?.kycDetails?.aadhaarNumber ||
      userAuth.profile?.kycDetails?.aadhaar?.aadhaarNumber ||
      "";

    const regProfile = (() => { try { return JSON.parse(sessionStorage.getItem("cityspaceVendorProfile") || localStorage.getItem("cityspaceVendorProfile") || "null"); } catch { return null; } })();
    const userFullName = (() => {
      if (regProfile) { const full = [regProfile.firstName, regProfile.lastName].filter(Boolean).join(" "); if (full) return full; }
      const p = userAuth.profile?.createProfile;
      if (p) {
        const full = [p.firstName, p.lastName].filter(Boolean).join(" ");
        if (full) return full;
      }
      const s = userAuth.signupProfile;
      if (s) {
        const full = [s.firstName, s.lastName].filter(Boolean).join(" ");
        if (full) return full;
      }
      return "";
    })();

    // 1. Owner Name: KYC name (Aadhaar/PAN/Bank) -> Signup/Profile full name -> Auth username (e.g. "sugisivam" or "sugi") -> fallback
    const resolvedOwnerName =
      (regProfile && [regProfile.firstName, regProfile.lastName].filter(Boolean).join(" ")) ||
      kycAadhaarName ||
      kycPanName ||
      kycBankHolderName ||
      userFullName ||
      userAuth.name ||
      "Vendor";

    // 2. Email: Signed in email -> profile email -> signup email
    const resolvedEmail =
      regProfile?.email ||
      userAuth.email ||
      userAuth.profile?.createProfile?.email ||
      userAuth.signupProfile?.email ||
      "";

    // 3. Phone: profile phone -> signup phone -> saved registered contact
    const resolvedPhone =
      regProfile?.phone ||
      userAuth.profile?.createProfile?.phone ||
      userAuth.profile?.createProfile?.phoneNumber ||
      userAuth.signupProfile?.phone ||
      savedRegData?.vendorContact ||
      savedRegData?.phone ||
      savedRegData?.phoneNumber ||
      "";

    // 4. Business Name: GST Legal Name from KYC -> saved registration business name -> dynamic name based on owner
    const resolvedBusinessName =
      kycGstLegalName ||
      savedRegData?.businessName ||
      savedRegData?.eventName ||
      savedRegData?.storeName ||
      savedRegData?.venueName ||
      savedRegData?.activityName ||
      (resolvedOwnerName && resolvedOwnerName !== "Vendor"
        ? `${resolvedOwnerName}'s ${categories[categoryKey]?.label || "Business"}`
        : `${categories[categoryKey]?.label || "Vendor"} Business`);

    // 5. Business Location: GST Business Address from KYC -> saved registration location -> Bank branch address
    const resolvedLocation =
      kycGstAddress ||
      savedRegData?.location ||
      savedRegData?.address ||
      savedRegData?.eventLocation ||
      savedRegData?.locationDetails ||
      backendKyc?.bankDetails?.branchAddress ||
      userAuth.profile?.bankDetails?.branchAddress ||
      "";

    const kycData = {
      legalName: kycGstLegalName,
      gstNumber: kycGstNumber,
      panNumber: kycPanNumber,
      aadhaarNumber: kycAadhaarNumber,
      bankName: kycBankName,
      accountNumber: kycAccountNumber,
      businessType: kycBusinessType,
      businessAddress: kycGstAddress,
      ownerName: resolvedOwnerName,
      groups: [
        {
          title: "GST & Business",
          fields: [
            ["Legal Business Name", kycGstLegalName],
            ["GST Number", kycGstNumber],
            ["Business Type", kycBusinessType],
            ["Business Address", kycGstAddress],
          ],
        },
        {
          title: "Identity",
          fields: [
            ["PAN Number", kycPanNumber],
            ["Aadhaar Number", kycAadhaarNumber ? `•••• •••• ${String(kycAadhaarNumber).slice(-4)}` : ""],
          ],
        },
        {
          title: "Bank",
          fields: [
            ["Bank Name", kycBankName],
            ["Account Holder", kycBankHolderName],
            ["Account Number", kycAccountNumber ? `•••• ${String(kycAccountNumber).slice(-4)}` : ""],
          ],
        },
      ],
    };

    const registration = {
      ...(savedRegData || {}),
      // Overwrite vendor identity & KYC details with actual authenticated user data
      ...(regProfile?.firstName ? { firstName: regProfile.firstName } : {}), ...(regProfile?.lastName ? { lastName: regProfile.lastName } : {}), ...(regProfile?.registrationType ? { registrationType: regProfile.registrationType } : {}),
      vendorName: resolvedOwnerName,
      businessName: resolvedBusinessName,
      ...(resolvedEmail ? { email: resolvedEmail, vendorEmail: resolvedEmail } : {}),
      ...(resolvedPhone ? { vendorContact: resolvedPhone, phone: resolvedPhone, phoneNumber: resolvedPhone } : { vendorContact: "Not provided", phone: "Not provided" }),
      ...(resolvedLocation ? { location: resolvedLocation, address: resolvedLocation } : { location: "Location not provided" }),
      ...(categoryKey === "events" && eventSettings ? {
        eventName: eventSettings.businessName || "",
        eventLocation: eventSettings.businessLocation || "",
        phoneNumber: eventSettings.vendorContact || "",
        email: eventSettings.vendorEmail || "",
        eventStartTime: eventSettings.operatingHours || "",
      } : {}),
      ...(kycBusinessType ? { businessType: kycBusinessType } : {}),
      ...(categoryKey === "store" && storeProfile?.storeLogo ? { storeLogo: storeProfile.storeLogo } : {}),
    };
    const parseDiningJson = (value, fallback) => {
      if (value == null || value === "") return fallback;
      let parsed = value;
      if (typeof value === "string") {
        try { parsed = JSON.parse(value); } catch { return fallback; }
      }
      return Array.isArray(parsed) && parsed.length === 0 ? fallback : parsed;
    };
    const profileRegistration = categoryKey === "dining" && diningProfile
      ? {
          ...registration,
          businessLogo: diningProfile.restaurantLogo || registration.businessLogo,
          businessType: diningProfile.restaurantType || registration.businessType,
          cuisineTypes: diningProfile._restaurantDetails
            ? parseDiningJson(diningProfile._restaurantDetails.cuisine, []).filter((item) => !DEFAULT_DINING_CUISINES.includes(item))
            : parseDiningJson(diningProfile.cuisineTypes, registration.cuisineTypes || []).filter((item) => !DEFAULT_DINING_CUISINES.includes(item)),
          foodPreference: (() => {
            const preference = diningProfile.foodPreference ?? registration.foodPreference;
            return DEFAULT_DINING_FOOD_PREFERENCES.includes(preference) ? "" : preference;
          })(),
          services: diningProfile._restaurantDetails
            ? parseDiningJson(diningProfile._restaurantDetails.facilities, []).filter((item) => !DEFAULT_DINING_FACILITIES.includes(item))
            : parseDiningJson(diningProfile.diningServices, registration.services || []).filter((item) => !DEFAULT_DINING_FACILITIES.includes(item)),
          vendorContact: (() => {
            try {
              const saved = JSON.parse(localStorage.getItem(`cityspace_vendor_dining_profile`) || "{}");
              return saved.phone || registration.vendorContact;
            } catch { return registration.vendorContact; }
          })(),
          phone: (() => {
            try {
              const saved = JSON.parse(localStorage.getItem(`cityspace_vendor_dining_profile`) || "{}");
              return saved.phone || registration.phone;
            } catch { return registration.phone; }
          })(),
          location: diningProfile.restaurantAddress || registration.location,
        }
      : registration;

    const bookings = categoryKey === "play"
      ? playBookings
      : categoryKey === "dining"
        ? diningBookings
      : categoryKey === "events"
        ? eventBookings
      : categoryKey === "activities"
        ? activityBookings
      : categoryKey === "store"
        ? storeOrders
      : [];
    const dashboardRegistration = categoryKey === "events" && eventSettings
      ? { ...registration, eventName: eventSettings.businessName || registration.eventName, eventLocation: eventSettings.businessLocation || registration.eventLocation, phoneNumber: eventSettings.vendorContact || registration.phoneNumber, email: eventSettings.vendorEmail || registration.email, eventStartTime: eventSettings.operatingHours || registration.eventStartTime }
      : categoryKey === "play" && playOverview
      ? { ...registration, capacity: playOverview.capacity, suitableAgeRange: playOverview.suitableAges, indoorOutdoorType: playOverview.venueType }
      : categoryKey === "store" && storeProfile
      ? {
          ...registration,
          storeName: storeProfile.storeName || registration.storeName,
          businessType: storeProfile.businessType || registration.businessType,
          storeCategory: storeProfile.storeCategory || registration.storeCategory,
          mainCategory: storeProfile.mainCategory || registration.mainCategory,
          processingTime: storeProfile.orderProcessingTime || registration.processingTime,
          returnPolicy: storeProfile.returnPolicy || registration.returnPolicy,
          cancellationPolicy: storeProfile.cancellationPolicy || registration.cancellationPolicy,
          phoneNumber: storeProfile.phoneNumber || registration.phoneNumber,
          email: storeProfile.email || registration.email,
          storeLogo: storeProfile.storeLogo || registration.storeLogo,
          location: [storeProfile.streetAddress, storeProfile.area, storeProfile.city, storeProfile.state, storeProfile.postalCode].filter(Boolean).join(", ") || registration.location,
        }
      : registration;
    const dashboardCategory = categoryKey === "events" && eventOverview
      ? { ...categories.events, stats: categories.events.stats.map(([label, fn, Icon]) => {
          const values = { "Bookings": eventOverview.totalBookings, "Event categories": eventOverview.eventCategories, "Total capacity": eventOverview.totalCapacity, "Operating hours": eventOverview.operatingHours };
          return [label, () => values[label] ?? fn(registration, bookings), Icon];
        }) }
      : categoryKey === "play" && playOverview
      ? { ...categories.play, stats: categories.play.stats.map(([label, fn, Icon]) => {
          if (label === "Bookings") return [label, () => Math.max(Number(playOverview.bookings ?? 0), bookings.length), Icon];
          return [label, fn, Icon];
        }) }
      : categoryKey === "dining" && diningOverview
        ? { ...categories.dining, stats: categories.dining.stats.map(([label, fn, Icon]) => {
            const summary = diningOverview.summary || {};
            const valueByLabel = {
              "Orders & reservations": summary.totalBookings,
              "Table setups": summary.totalTables,
              Cuisines: summary.totalCuisines,
              Services: summary.totalFacilities,
            };
            return [label, () => valueByLabel[label] ?? fn(registration, bookings), Icon];
          }) }
      : categoryKey === "activities" && activityOverview
        ? { ...categories.activities, stats: categories.activities.stats.map(([label, fn, Icon]) => {
            const values = { "Bookings": activityOverview.totalBookings, "Duration": activityOverview.activityDuration ? `${activityOverview.activityDuration} min` : undefined, "Max participants": activityOverview.maxParticipants, "Activity type": activityOverview.activityType };
            return [label, () => values[label] ?? fn(registration, bookings), Icon];
          }) }
      : categoryKey === "store" && storeOverview
        ? { ...categories.store, stats: categories.store.stats.map(([label, fn, Icon]) => {
            const values = {
              "Orders": storeOrders.length,
              "Product categories": storeOverview.totalCategories ?? 0,
              "Processing time": storeOverview.orderProcessingTime || "—",
              "Days open": storeOverview.daysOpen ?? 0,
            };
            return [label, () => values[label] ?? fn(registration, bookings), Icon];
          }) }
      : categories[categoryKey];
    const dashboardOverview = categoryKey === "play" && playOverview?.visitorsThisWeek?.length
      ? { trendTitle: "Visitors this week", trend: playOverview.visitorsThisWeek.map((item) => item.visitors ?? 0), days: playOverview.visitorsThisWeek.map((item) => item.day) }
      : categoryKey === "dining" && diningOverview?.bookingStatistics?.weeklyBookings?.length
        ? { trendTitle: "Bookings this week", trend: diningOverview.bookingStatistics.weeklyBookings.map((item) => item.count ?? 0), days: diningOverview.bookingStatistics.weeklyBookings.map((item) => item.day) }
        : categoryKey === "events" && eventOverview?.weeklyTicketSales?.length
          ? { trendTitle: "Tickets sold this week", trend: eventOverview.weeklyTicketSales.map((item) => item.ticketsSold ?? 0), days: eventOverview.weeklyTicketSales.map((item) => item.day) }
          : categoryKey === "activities" && activityOverview?.weeklyParticipants
            ? { trendTitle: "Participants this week", trend: Object.values(activityOverview.weeklyParticipants), days: Object.keys(activityOverview.weeklyParticipants) }
          : categoryKey === "store"
            ? (() => {
                const days = ["Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun"];
                const counts = Object.fromEntries(days.map((d) => [d, 0]));
                storeOrders.forEach((order) => {
                  const rawDate = order.orderDate || order.createdAt;
                  if (!rawDate) return;
                  const parsed = new Date(rawDate);
                  if (Number.isNaN(parsed.getTime())) return;
                  const dayLabel = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"][parsed.getDay()];
                  if (dayLabel in counts) counts[dayLabel] += 1;
                });
                return { trendTitle: "Orders this week", trend: days.map((d) => counts[d]), days };
              })()
          : null;
    const category = { ...(dashboardCategory || categories[categoryKey]), key: categoryKey };
    const nav = buildNav(category);
    const businessName = resolvedBusinessName || getBusinessName(category, registration);
    const ownerName = resolvedOwnerName || getOwnerName(registration);
    const mgmtItem = SECTIONS[categoryKey].find((m) => m.path === page);
    const title = page === "overview" ? `${category.label} overview`
      : page === "activity" ? category.bookingsLabel
      : page === "profile" ? "Business profile"
      : page === "settings" ? "Profile settings"
      : mgmtItem?.label || `${category.label} overview`;

    return <div
      key={categoryKey}
      className={`category-dashboard-shell category-dashboard-shell--${category.tint} category-dashboard-shell--animated`}
    >
      {/* Subtle per-module background image overlay (10-20% opacity + soft blur) */}
      <div
        className={`category-dashboard-bg-overlay category-dashboard-bg-overlay--${category.tint}`}
        style={{
          backgroundImage: MODULE_BG_IMAGES[categoryKey]
            ? `url(${MODULE_BG_IMAGES[categoryKey]})`
            : undefined,
        }}
        aria-hidden="true"
      />

      <aside className="category-dashboard-sidebar">
        {/* Corner logo — click to return to overview */}
        <Link
          to={`/vendor/dashboard/${categoryKey}/overview`}
          className="category-corner-logo"
          title="Overview"
          aria-label="Go to dashboard overview"
        >
          <img src={cityspaceLogo} alt="Cityspace" className="category-corner-logo-img" />
        </Link>

        <nav aria-label={`${category.label} dashboard`}>
          {nav.map((item, idx) => {
            const Icon = item.icon;
            const active = page === item.path;
            return <Link
              key={item.path}
              to={`/vendor/dashboard/${categoryKey}/${item.path}`}
              className={active ? "is-active" : ""}
              aria-current={active ? "page" : undefined}
              style={{ "--nav-delay": `${180 + idx * 55}ms` }}
            >
              <Icon size={17} /><span>{item.label}</span>
            </Link>;
          })}
        </nav>
      </aside>

      <div className="category-dashboard-content">
        <main className="category-dashboard-main">
          <header className="category-dashboard-heading">
            <div key={`${categoryKey}-${page}-title`} className="category-title-anim">
              <h1>{title}</h1>
            </div>
            <div className="category-dashboard-heading-actions">
              <label className="category-dashboard-date" aria-label="Select date">
                <CalendarDays size={16} aria-hidden="true" />
                <input type="date" value={headerDate} onChange={(event) => setHeaderDate(event.target.value)} />
              </label>
              <div
                className={`category-profile-menu${profileMenuOpen ? " is-open" : ""}`}
                onMouseEnter={() => setProfileMenuOpen(true)}
                onMouseLeave={() => setProfileMenuOpen(false)}
              >
                <button
                  type="button"
                  className={`category-profile-trigger${page === "settings" ? " is-active" : ""}`}
                  aria-label="Profile menu"
                  aria-haspopup="true"
                  aria-expanded={profileMenuOpen}
                  onClick={() => setProfileMenuOpen((open) => !open)}
                >
                  <UserRound size={18} />
                </button>
                <div className="category-profile-dropdown" role="menu">
                  <button
                    type="button"
                    role="menuitem"
                    className="category-profile-dropdown-item"
                    onClick={(e) => {
                      e.currentTarget.blur();
                      setProfileMenuOpen(false);
                      navigate(`/vendor/dashboard/${categoryKey}/settings`);
                    }}
                  >
                    <UserRound size={15} />
                    <span>Profile</span>
                  </button>
                  <button
                    type="button"
                    role="menuitem"
                    className="category-profile-dropdown-item is-danger"
                    onClick={(e) => {
                      e.currentTarget.blur();
                      setProfileMenuOpen(false);
                      handleLogout();
                    }}
                  >
                    <LogOut size={15} />
                    <span>Logout</span>
                  </button>
                </div>
              </div>
            </div>
          </header>

          <div key={`${categoryKey}-${page}-body`} className="category-page-stage">
            <div className="category-anim-item" style={{ "--anim-delay": "60ms" }}>
              {(page === "overview" || page === "activity") && playLoadError && categoryKey === "play" && <p role="alert" className="category-description">{playLoadError}</p>}
              {(page === "overview" || page === "activity") && diningLoadError && categoryKey === "dining" && <p role="alert" className="category-description">{diningLoadError}</p>}
              {(page === "overview" || page === "activity") && eventLoadError && categoryKey === "events" && <p role="alert" className="category-description">{eventLoadError}</p>}
              {(page === "overview" || page === "activity") && activityLoadError && categoryKey === "activities" && <p role="alert" className="category-description">{activityLoadError}</p>}
              {(page === "overview" || page === "activity") && storeLoadError && categoryKey === "store" && <p role="alert" className="category-description">{storeLoadError}</p>}
            </div>

            <div className="category-anim-item" style={{ "--anim-delay": "100ms" }}>
              {page === "overview" && <Overview category={category} registration={dashboardRegistration} bookings={bookings} overview={categoryKey === "play" ? (dashboardOverview || { trendTitle: "Visitors this week", trend: [], days: [] }) : categoryKey === "dining" ? (dashboardOverview || { trendTitle: "Bookings this week", trend: [], days: [] }) : categoryKey === "activities" ? (dashboardOverview || { trendTitle: "Participants this week", trend: [], days: [] }) : categoryKey === "store" ? (dashboardOverview || { trendTitle: "Orders this week", trend: [], days: [] }) : undefined} />}
            </div>
            <div className="category-anim-item" style={{ "--anim-delay": "120ms" }}>
              {page === "activity" && <BookingsTable category={category} bookings={bookings} />}
            </div>
            <div className="category-anim-item" style={{ "--anim-delay": "100ms" }}>
              {mgmtItem && <ManageSection key={`${categoryKey}-${page}`} cat={categoryKey} section={mgmtItem} vendorId={currentVendorId} />}
            </div>
            <div className="category-anim-item" style={{ "--anim-delay": "100ms" }}>
              {page === "profile" && !mgmtItem && <ProfilePage category={category} registration={profileRegistration} businessName={categoryKey === "dining" ? (diningProfile?.restaurantName || businessName) : businessName} kycData={kycData} />}
            </div>
            <div className="category-anim-item" style={{ "--anim-delay": "100ms" }}>
              {page === "settings" && <SettingsPage category={category} registration={registration} kycData={kycData} />}
            </div>
          </div>
        </main>
      </div>
    </div>;
  }