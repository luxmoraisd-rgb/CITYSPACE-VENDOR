import React from "react";
import { useNavigate } from "react-router-dom";
import {
  Utensils,
  CalendarRange,
  Store,
  Activity,
  Tickets,
  ArrowRight,
  LogOut,
  CheckCircle2,
} from "lucide-react";
import cityspaceLogo from "../../../Assets/cityspace-logo.png";
import "./ModuleSelector.css";
import { getUserProfile, findProfileByEmail, findProfileByVendorId } from "../../onboarding/onboardingApi";

const MODULES = [
  {
    key: "dining",
    number: "01",
    label: "Dining",
    tagline: "Restaurants, Cafes & Cloud Kitchens",
    badge: "Food & Dining",
    stat: "Tables • Menu • Orders",
    icon: Utensils,
    tint: "saffron",
    accent: "#b66a12",
    gradient: "linear-gradient(135deg, #b66a12 0%, #844707 100%)",
    glow: "rgba(182, 106, 18, 0.45)",
    iconBg: "linear-gradient(135deg, #fff0d7 0%, #ffebcd 100%)",
    description:
      "Manage table seating layouts, categories, menu, opening hours, offers, and guest reservations.",
    features: [
      "Table Setups",
      "Menu & Categories",
      "Opening Hours",
      "Reservations",
    ],
  },
  {
    key: "events",
    number: "02",
    label: "Events",
    tagline: "Festivals, Concerts & Live Shows",
    badge: "Live Experiences",
    stat: "Tickets • Schedule • Passes",
    icon: CalendarRange,
    tint: "violet",
    accent: "#7252bd",
    gradient: "linear-gradient(135deg, #7252bd 0%, #513b8e 100%)",
    glow: "rgba(114, 82, 189, 0.45)",
    iconBg: "linear-gradient(135deg, #eee8ff 0%, #e8deff 100%)",
    description:
      "Manage ticket tiers, event operating dates, venue capacities, live attendee bookings, and pass sales.",
    features: [
      "Ticket Categories",
      "Event Dates & Times",
      "Venue Capacity",
      "Live Passes",
    ],
  },
  {
    key: "store",
    number: "03",
    label: "Store",
    tagline: "Retail Stores, Boutiques & Products",
    badge: "Retail & Shopping",
    stat: "Products • Shipping • Orders",
    icon: Store,
    tint: "green",
    accent: "#26804b",
    gradient: "linear-gradient(135deg, #26804b 0%, #185c33 100%)",
    glow: "rgba(38, 128, 75, 0.45)",
    iconBg: "linear-gradient(135deg, #e7f4e9 0%, #dcefe1 100%)",
    description:
      "Manage product catalogs, category subcategories, store hours, and customer deliveries.",
    features: [
      "Product Catalog",
      "Store Hours",
      "Offers & Gallery",
      "Order Tracking",
    ],
  },
  {
    key: "activities",
    number: "04",
    label: "Activities",
    tagline: "Outdoor Sports, Treks & Workshops",
    badge: "Fitness & Adventure",
    stat: "Sessions • Limits • Bookings",
    icon: Activity,
    tint: "rose",
    accent: "#b34465",
    gradient: "linear-gradient(135deg, #b34465 0%, #7b2e47 100%)",
    glow: "rgba(179, 68, 101, 0.45)",
    iconBg: "linear-gradient(135deg, #ffebf0 0%, #ffe0e8 100%)",
    description:
      "Manage session durations, participant thresholds, instructor details, weekly schedules, and session bookings.",
    features: [
      "Session Slots",
      "Participant Limits",
      "Weekly Schedule",
      "Guest Registrations",
    ],
  },
  {
    key: "play",
    number: "05",
    label: "Play",
    tagline: "Play Arenas, Trampolines & Arcades",
    badge: "Kids & Entertainment",
    stat: "Arenas • Safety • Slots",
    icon: Tickets,
    tint: "blue",
    accent: "#2879b8",
    gradient: "linear-gradient(135deg, #2879b8 0%, #1a527e 100%)",
    glow: "rgba(40, 121, 184, 0.45)",
    iconBg: "linear-gradient(135deg, #e7f2ff 0%, #dceeff 100%)",
    description:
      "Manage indoor/outdoor arenas, supervision rules, visitor facilities, capacity rules, and family reservations.",
    features: [
      "Safety Rules",
      "Guest Amenities",
      "Age Suitability",
      "Slot Reservations",
    ],
  },
];

export default function ModuleSelector({ onSelectModule }) {
  const navigate = useNavigate();

  const vendorEmail = (() => {
    try {
      return (
        sessionStorage.getItem("cityspaceVendorEmail") ||
        localStorage.getItem("cityspaceVendorEmail") ||
        ""
      );
    } catch {
      return "";
    }
  })();

  const vendorName = (() => {
    try {
      const stored =
        sessionStorage.getItem("cityspaceVendorName") ||
        localStorage.getItem("cityspaceVendorName") ||
        "";
      const memberId =
        sessionStorage.getItem("memberProfileId") ||
        localStorage.getItem("memberProfileId") ||
        sessionStorage.getItem("cityspaceVendorId") ||
        localStorage.getItem("cityspaceVendorId") ||
        "";

      let profile = null;
      if (memberId) profile = getUserProfile(memberId);
      if (!profile && vendorEmail) profile = findProfileByEmail(vendorEmail);
      if (!profile && stored) profile = findProfileByVendorId(stored, vendorEmail);

      const kycName = profile?.kycDetails?.aadhaar?.name || profile?.kycDetails?.pan?.name;
      if (kycName) return kycName;

      const profileName = [profile?.createProfile?.firstName, profile?.createProfile?.lastName]
        .filter(Boolean)
        .join(" ");
      if (profileName) return profileName;

      if (stored) return stored;

      const raw =
        sessionStorage.getItem("signupProfile") ||
        localStorage.getItem("signupProfile");
      if (raw) {
        const p = JSON.parse(raw);
        const name = [p.firstName, p.lastName].filter(Boolean).join(" ");
        if (name) return name;
      }
    } catch {}
    return "Vendor Partner";
  })();

  const handleCardClick = (moduleKey) => {
    try {
      localStorage.setItem("cityspaceVendorDashboardCategory", moduleKey);
      sessionStorage.setItem("cityspaceVendorDashboardCategory", moduleKey);
    } catch {}
    if (onSelectModule) {
      onSelectModule(moduleKey);
    } else {
      navigate(`/vendor/dashboard/${moduleKey}/overview`);
    }
  };

  const handleSignOut = () => {
    try {
      sessionStorage.removeItem("cityspaceVendorAuthenticated");
      localStorage.removeItem("cityspaceVendorAuthenticated");
      sessionStorage.removeItem("cityspaceVendorToken");
      localStorage.removeItem("cityspaceVendorToken");
    } catch {}
    navigate("/vendor/signin");
  };

  const avatarInitial = vendorName.trim().charAt(0).toUpperCase() || "V";

  return (
    <div className="beam-module-page">
      {/* Modern Floating Header */}
      <header className="beam-header">
        <div className="beam-brand">
          <img
            src={cityspaceLogo}
            alt="CitySpace"
            className="beam-brand-img"
          />
        </div>

        <div className="beam-user-area">
          <div className="beam-user-pill">
            <span className="beam-avatar">{avatarInitial}</span>
            <div className="beam-user-info">
              <span className="beam-user-name">{vendorName}</span>
              {vendorEmail && (
                <span className="beam-user-email">{vendorEmail}</span>
              )}
            </div>
          </div>

          <button
            type="button"
            className="beam-signout-btn"
            onClick={handleSignOut}
            title="Sign out"
          >
            <LogOut size={15} />
            <span>Sign Out</span>
          </button>
        </div>
      </header>

      {/* Modern Animated Cards Grid */}
      <main className="beam-grid-wrapper">
        <div className="beam-grid">
          {MODULES.map((mod, index) => {
            const Icon = mod.icon;
            return (
              <div
                key={mod.key}
                className={`beam-card beam-card--${mod.tint}`}
                style={{
                  "--accent": mod.accent,
                  "--gradient": mod.gradient,
                  "--glow": mod.glow,
                  "--index": index,
                }}
              >
                {/* Rotating Border Beam Highlight */}
                <div className="beam-glow-border" aria-hidden="true" />

                {/* Card Inner Content Container */}
                <div className="beam-card-inner">
                  {/* Top Bar with Icon */}
                  <div className="beam-card-header">
                    <div
                      className="beam-icon-box"
                      style={{
                        background: mod.iconBg,
                        color: mod.accent,
                      }}
                    >
                      <Icon size={26} strokeWidth={2.1} className="beam-icon" />
                      <div className="beam-icon-halo" style={{ background: mod.glow }} />
                    </div>
                  </div>

                  {/* Title & Description */}
                  <div className="beam-card-body">
                    <div className="beam-title-row">
                      <h2 className="beam-title">{mod.label}</h2>
                    </div>

                    <p className="beam-tagline">{mod.tagline}</p>
                    <p className="beam-desc">{mod.description}</p>
                  </div>

                  {/* 2x2 Capabilities Structured Grid */}
                  <div className="beam-features-grid">
                    {mod.features.map((feat) => (
                      <div key={feat} className="beam-feature-item">
                        <span className="beam-feature-check" style={{ color: mod.accent }}>
                          <CheckCircle2 size={13} strokeWidth={2.4} />
                        </span>
                        <span className="beam-feature-text">{feat}</span>
                      </div>
                    ))}
                  </div>

                  {/* Interactive Launch Button */}
                  <div className="beam-card-footer">
                    <button
                      type="button"
                      className="beam-launch-btn"
                      style={{
                        background: mod.gradient,
                      }}
                      onClick={(e) => {
                        e.stopPropagation();
                        handleCardClick(mod.key);
                      }}
                    >
                      <span className="beam-btn-text">Open {mod.label} Dashboard</span>
                      <span className="beam-btn-arrow-wrap">
                        <ArrowRight size={16} strokeWidth={2.3} className="beam-btn-arrow" />
                      </span>
                    </button>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      </main>
    </div>
  );
}
