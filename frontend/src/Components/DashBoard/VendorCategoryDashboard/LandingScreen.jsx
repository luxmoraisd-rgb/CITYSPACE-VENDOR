import { useEffect, useRef, useState } from "react";
import { useNavigate } from "react-router-dom";
import {
  Utensils,
  CalendarRange,
  Store,
  Activity,
  Tickets,
  LogOut,
} from "lucide-react";
import cityspaceLogo from "../../../Assets/cityspace-logo.png";
import "./LandingScreen.css";
import { getUserProfile, findProfileByEmail, findProfileByVendorId } from "../../onboarding/onboardingApi";

const MODULES = [
  {
    key: "dining",
    label: "Dining",
    tagline: "Restaurants & Cafes",
    icon: Utensils,
    accent: "#b66a12",
    glow: "rgba(182, 106, 18, 0.55)",
    gradient: "linear-gradient(135deg, #b66a12 0%, #844707 100%)",
    iconBg: "linear-gradient(135deg, #fff0d7 0%, #ffebcd 100%)",
    tint: "saffron",
  },
  {
    key: "events",
    label: "Events",
    tagline: "Concerts & Live Shows",
    icon: CalendarRange,
    accent: "#7252bd",
    glow: "rgba(114, 82, 189, 0.55)",
    gradient: "linear-gradient(135deg, #7252bd 0%, #513b8e 100%)",
    iconBg: "linear-gradient(135deg, #eee8ff 0%, #e8deff 100%)",
    tint: "violet",
  },
  {
    key: "store",
    label: "Store",
    tagline: "Retail & Boutiques",
    icon: Store,
    accent: "#26804b",
    glow: "rgba(38, 128, 75, 0.55)",
    gradient: "linear-gradient(135deg, #26804b 0%, #185c33 100%)",
    iconBg: "linear-gradient(135deg, #e7f4e9 0%, #dcefe1 100%)",
    tint: "green",
  },
  {
    key: "activities",
    label: "Activities",
    tagline: "Sports & Workshops",
    icon: Activity,
    accent: "#b34465",
    glow: "rgba(179, 68, 101, 0.55)",
    gradient: "linear-gradient(135deg, #b34465 0%, #7b2e47 100%)",
    iconBg: "linear-gradient(135deg, #ffebf0 0%, #ffe0e8 100%)",
    tint: "rose",
  },
  {
    key: "play",
    label: "Play",
    tagline: "Arenas & Arcades",
    icon: Tickets,
    accent: "#2879b8",
    glow: "rgba(40, 121, 184, 0.55)",
    gradient: "linear-gradient(135deg, #2879b8 0%, #1a527e 100%)",
    iconBg: "linear-gradient(135deg, #e7f2ff 0%, #dceeff 100%)",
    tint: "blue",
  },
];

export default function LandingScreen() {
  const navigate = useNavigate();
  const [phase, setPhase] = useState("idle"); // idle → zoom → done
  const [selectedModule, setSelectedModule] = useState(null);
  const [hoveredKey, setHoveredKey] = useState(null);
  const [mounted, setMounted] = useState(false);
  const [zoomOffset, setZoomOffset] = useState({ x: 0, y: -140 });
  const logoRef = useRef(null);

  // Entrance animation
  useEffect(() => {
    const t = setTimeout(() => setMounted(true), 60);
    return () => clearTimeout(t);
  }, []);

  const vendorName = (() => {
    try {
      const stored =
        sessionStorage.getItem("cityspaceVendorName") ||
        localStorage.getItem("cityspaceVendorName") ||
        "";
      const vendorEmail =
        sessionStorage.getItem("cityspaceVendorEmail") ||
        localStorage.getItem("cityspaceVendorEmail") || "";
      const memberId =
        sessionStorage.getItem("memberProfileId") ||
        localStorage.getItem("memberProfileId") ||
        sessionStorage.getItem("cityspaceVendorId") ||
        localStorage.getItem("cityspaceVendorId") || "";

      let profile = null;
      if (memberId) profile = getUserProfile(memberId);
      if (!profile && vendorEmail) profile = findProfileByEmail(vendorEmail);
      if (!profile && stored) profile = findProfileByVendorId(stored, vendorEmail);

      const kycName = profile?.kycDetails?.aadhaar?.name || profile?.kycDetails?.pan?.name;
      if (kycName) return kycName;
      const profileName = [profile?.createProfile?.firstName, profile?.createProfile?.lastName]
        .filter(Boolean).join(" ");
      if (profileName) return profileName;
      if (stored) return stored;

      const raw = sessionStorage.getItem("signupProfile") || localStorage.getItem("signupProfile");
      if (raw) {
        const p = JSON.parse(raw);
        const name = [p.firstName, p.lastName].filter(Boolean).join(" ");
        if (name) return name;
      }
    } catch {}
    return "Vendor Partner";
  })();

  const avatarInitial = vendorName.trim().charAt(0).toUpperCase() || "V";

  const handleSignOut = () => {
    try {
      sessionStorage.removeItem("cityspaceVendorAuthenticated");
      localStorage.removeItem("cityspaceVendorAuthenticated");
      sessionStorage.removeItem("cityspaceVendorToken");
      localStorage.removeItem("cityspaceVendorToken");
    } catch {}
    navigate("/vendor/signin");
  };

  const handleModuleSelect = (mod) => {
    if (phase !== "idle") return;
    if (logoRef.current) {
      const rect = logoRef.current.getBoundingClientRect();
      setZoomOffset({
        x: Math.round(rect.left + rect.width / 2 - window.innerWidth / 2),
        y: Math.round(rect.top + rect.height / 2 - window.innerHeight / 2),
      });
    }
    setSelectedModule(mod);
    setPhase("zoom");

    // After zoom-out animation (1s), navigate to dashboard
    setTimeout(() => {
      try {
        localStorage.setItem("cityspaceVendorDashboardCategory", mod.key);
        sessionStorage.setItem("cityspaceVendorDashboardCategory", mod.key);
      } catch {}
      navigate(`/vendor/dashboard/${mod.key}/overview`);
    }, 1050);
  };

  const hovered = hoveredKey ? MODULES.find((m) => m.key === hoveredKey) : null;

  return (
    <div className={`ls-page${mounted ? " ls-page--mounted" : ""}`}>
      {/* Main content */}
      <main className="ls-main">
        {/* Logo hero area */}
        <div
          ref={logoRef}
          className={`ls-logo-wrap${phase === "zoom" ? " ls-logo-wrap--zoom" : ""}`}
          style={{
            "--zoom-from-x": `${zoomOffset.x}px`,
            "--zoom-from-y": `${zoomOffset.y}px`,
          }}
          aria-label="Cityspace"
        >
          <img
            src={cityspaceLogo}
            alt="Cityspace"
            className="ls-logo-img"
            draggable={false}
          />
        </div>

        {/* Module selector pills */}
        <nav
          className={`ls-modules${mounted ? " ls-modules--in" : ""}${phase === "zoom" ? " ls-modules--exit" : ""}`}
          aria-label="Dashboard modules"
        >
          {MODULES.map((mod, idx) => {
            const Icon = mod.icon;
            const isHovered = hoveredKey === mod.key;
            return (
              <button
                key={mod.key}
                type="button"
                className={`ls-mod-btn ls-mod-btn--${mod.tint}${isHovered ? " ls-mod-btn--hover" : ""}`}
                style={{
                  "--mod-accent": mod.accent,
                  "--mod-glow": mod.glow,
                  "--mod-gradient": mod.gradient,
                  "--mod-icon-bg": mod.iconBg,
                  "--delay": `${idx * 0.07}s`,
                }}
                onClick={() => handleModuleSelect(mod)}
                onMouseEnter={() => setHoveredKey(mod.key)}
                onMouseLeave={() => setHoveredKey(null)}
                onFocus={() => setHoveredKey(mod.key)}
                onBlur={() => setHoveredKey(null)}
                aria-label={`Open ${mod.label} dashboard`}
              >
                <span
                  className="ls-mod-icon-wrap"
                  style={{ background: mod.iconBg, color: mod.accent }}
                >
                  <Icon size={22} strokeWidth={2.1} />
                  <span className="ls-mod-icon-halo" aria-hidden="true" />
                </span>
                <span className="ls-mod-info">
                  <span className="ls-mod-label">{mod.label}</span>
                  <span className="ls-mod-tagline">{mod.tagline}</span>
                </span>
                <span className="ls-mod-arrow" aria-hidden="true">›</span>
              </button>
            );
          })}
        </nav>
      </main>
    </div>
  );
}
