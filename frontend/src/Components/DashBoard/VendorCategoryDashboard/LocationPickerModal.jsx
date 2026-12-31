import { useEffect, useState } from "react";
import { MapPin, Navigation, Search, X } from "lucide-react";
import "./LocationPickerModal.css";

export const DINING_CATEGORY_LOCATIONS = [
  "Mumbai",
  "Delhi",
  "Bengaluru",
  "Hyderabad",
  "Ahmedabad",
  "Chennai",
  "Kolkata",
  "Pune",
  "Jaipur",
  "Surat",
  "Lucknow",
  "Kochi",
];

const POPULAR_CITIES = [
  { name: "Mumbai", state: "Maharashtra", landmark: "Gateway of India", image: "https://images.unsplash.com/photo-1570168007204-dfb528c6958f?auto=format&fit=crop&w=400&q=80" },
  { name: "Delhi", state: "Delhi NCR", landmark: "India Gate", image: "https://images.unsplash.com/photo-1587474260584-136574528ed5?auto=format&fit=crop&w=400&q=80" },
  { name: "Bengaluru", state: "Karnataka", landmark: "Vidhana Soudha", image: "https://images.unsplash.com/photo-1596176530529-78163a4f7af2?auto=format&fit=crop&w=400&q=80" },
  { name: "Hyderabad", state: "Telangana", landmark: "Charminar", image: "https://images.unsplash.com/photo-1605649487212-47bdab064df7?auto=format&fit=crop&w=400&q=80" },
  { name: "Ahmedabad", state: "Gujarat", landmark: "Atal Bridge", image: "https://images.unsplash.com/photo-1693629704084-0f4600ba9ffd?auto=format&fit=crop&w=400&q=80" },
  { name: "Chennai", state: "Tamil Nadu", landmark: "Marina & Central", image: "https://images.unsplash.com/photo-1582510003544-4d00b7f74220?auto=format&fit=crop&w=400&q=80" },
  { name: "Kolkata", state: "West Bengal", landmark: "Victoria Memorial", image: "https://images.unsplash.com/photo-1558431382-27e303142255?auto=format&fit=crop&w=400&q=80" },
  { name: "Pune", state: "Maharashtra", landmark: "Shaniwar Wada", image: "https://images.unsplash.com/photo-1625244724120-1fd1d34d00f6?auto=format&fit=crop&w=400&q=80" },
  { name: "Jaipur", state: "Rajasthan", landmark: "Hawa Mahal", image: "https://images.unsplash.com/photo-1599661046289-e31897846e41?auto=format&fit=crop&w=400&q=80" },
  { name: "Surat", state: "Gujarat", landmark: "Surat Castle", image: "https://images.unsplash.com/photo-1596401057633-54a8fe8ef647?auto=format&fit=crop&w=400&q=80" },
  { name: "Lucknow", state: "Uttar Pradesh", landmark: "Rumi Darwaza", image: "https://images.unsplash.com/photo-1618773928121-c32242e63f39?auto=format&fit=crop&w=400&q=80" },
  { name: "Kochi", state: "Kerala", landmark: "Chinese Fishing Nets", image: "https://images.unsplash.com/photo-1602216056096-3b40cc0c9944?auto=format&fit=crop&w=400&q=80" },
];

export default function LocationPickerModal({ open, onClose, onSelect }) {
  const [search, setSearch] = useState("");
  const [detecting, setDetecting] = useState(false);
  const [searchingPlaces, setSearchingPlaces] = useState(false);
  const [placeResults, setPlaceResults] = useState([]);
  const [geoError, setGeoError] = useState("");
  const [imgErrors, setImgErrors] = useState({});

  useEffect(() => {
    const query = search.trim();
    if (!open || query.length < 2) {
      setPlaceResults([]);
      setSearchingPlaces(false);
      return;
    }

    const controller = new AbortController();
    const timer = setTimeout(async () => {
      setSearchingPlaces(true);
      try {
        const res = await fetch(
          `https://nominatim.openstreetmap.org/search?format=jsonv2&addressdetails=1&countrycodes=in&limit=6&q=${encodeURIComponent(query)}`,
          { signal: controller.signal }
        );
        if (!res.ok) throw new Error("Search failed");
        const data = await res.json();
        const items = (Array.isArray(data) ? data : []).map((item) => {
          const addr = item.address || {};
          const primary =
            item.name ||
            addr.suburb ||
            addr.neighbourhood ||
            addr.road ||
            addr.city ||
            addr.town ||
            addr.village ||
            "";
          const city = (addr.city || addr.town || addr.village || addr.state_district || "")
            .replace(/\s*Metropolitan Area$/i, "")
            .replace(/\s*District$/i, "")
            .trim();
          const state = addr.state || "";
          const parts = [primary, city, state].filter(Boolean);
          const uniqueParts = [...new Set(parts.map((p) => p.toLowerCase()))].map(
            (lower) => parts.find((p) => p.toLowerCase() === lower)
          );
          const label = uniqueParts.join(", ") || item.display_name || query;
          return {
            id: item.place_id || `${item.lat}-${item.lon}`,
            label,
            sublabel: item.display_name || label,
            latitude: Number(item.lat),
            longitude: Number(item.lon),
          };
        });
        setPlaceResults(items);
      } catch (err) {
        if (err.name !== "AbortError") {
          setPlaceResults([]);
        }
      } finally {
        setSearchingPlaces(false);
      }
    }, 300);

    return () => {
      clearTimeout(timer);
      controller.abort();
    };
  }, [open, search]);

  if (!open) return null;

  const q = search.trim().toLowerCase();
  const filtered = q
    ? POPULAR_CITIES.filter(
        (c) =>
          c.name.toLowerCase().includes(q) ||
          c.state.toLowerCase().includes(q) ||
          c.landmark.toLowerCase().includes(q)
      )
    : POPULAR_CITIES;
  const exactLocation = DINING_CATEGORY_LOCATIONS.find(
    (city) => city.toLowerCase() === q
  );

  const choose = (value) => {
    if (!DINING_CATEGORY_LOCATIONS.includes(value)) {
      setGeoError("Please select a valid location from the list.");
      return;
    }
    onSelect?.(value);
    setGeoError("");
    onClose?.();
  };

  const handleUseCurrentLocation = () => {
    if (!window.isSecureContext) {
      setGeoError("Current location requires a secure connection (HTTPS).");
      return;
    }
    if (!navigator.geolocation) {
      setGeoError("Geolocation is not supported in this browser.");
      return;
    }

    setDetecting(true);
    setGeoError("");
    navigator.geolocation.getCurrentPosition(
      async (pos) => {
        try {
          const { latitude, longitude } = pos.coords;
          const res = await fetch(
            `https://nominatim.openstreetmap.org/reverse?format=jsonv2&lat=${latitude}&lon=${longitude}`
          );
          if (!res.ok) throw new Error("Unable to resolve current address.");
          const data = await res.json();
          const addr = data?.address || {};
          const rawCity = addr.city || addr.town || addr.village || addr.state_district || "";
          const city = rawCity.replace(/\s*Metropolitan Area$/i, "").replace(/\s*District$/i, "").trim();
          const area = addr.suburb || addr.neighbourhood || addr.road || "";
          const label = [area, city].filter(Boolean).join(", ") || data?.display_name || `${latitude.toFixed(4)}, ${longitude.toFixed(4)}`;
          try {
            localStorage.setItem("cityspace_vendor_coords", JSON.stringify({ latitude, longitude, label }));
          } catch {
            // ignore storage errors
          }
          choose(city);
        } catch (err) {
          setGeoError(err.message || "Could not detect your city. Please select a city below.");
        } finally {
          setDetecting(false);
        }
      },
      (err) => {
        setDetecting(false);
        if (err.code === 1) {
          setGeoError("Location access is blocked. Allow location access for this site in your browser settings, then try again.");
        } else if (err.code === 2) {
          setGeoError("Your location is unavailable. Check your device location settings and try again.");
        } else if (err.code === 3) {
          setGeoError("Location detection timed out. Please try again.");
        } else {
          setGeoError("Could not detect your location. Please try again or select a city below.");
        }
      },
      { enableHighAccuracy: false, timeout: 20000, maximumAge: 300000 }
    );
  };

  return (
    <div className="vm-loc-overlay" onClick={onClose}>
      <div className="vm-loc-modal" onClick={(e) => e.stopPropagation()}>
        <div className="vm-loc-head">
          <h3>Select Location</h3>
          <button type="button" className="vm-loc-close" onClick={onClose} aria-label="Close">
            <X size={18} />
          </button>
        </div>

        <div className="vm-loc-search">
          <Search size={16} />
          <input
            type="text"
            placeholder="Search city, area or locality"
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === "Enter") {
                e.preventDefault();
                if (exactLocation) {
                  choose(exactLocation);
                } else {
                  setGeoError("Please select a valid location from the list.");
                }
              }
            }}
          />
        </div>

        {exactLocation && (
          <button type="button" className="vm-loc-custom-btn" onClick={() => choose(exactLocation)}>
            <MapPin size={15} />
            Use this location: <strong>{exactLocation}</strong>
          </button>
        )}

        {q.length >= 2 && (searchingPlaces || placeResults.length > 0) && (
          <div className="vm-loc-results">
            <div className="vm-loc-results-head">
              {searchingPlaces ? "Searching locations..." : "Matching Locations"}
            </div>
            {placeResults.map((place) => (
              <button
                key={place.id}
                type="button"
                className="vm-loc-result-item"
                onClick={() => {
                  if (Number.isFinite(place.latitude) && Number.isFinite(place.longitude)) {
                    try {
                      localStorage.setItem(
                        "cityspace_vendor_coords",
                        JSON.stringify({
                          latitude: place.latitude,
                          longitude: place.longitude,
                          label: place.label,
                        })
                      );
                    } catch {
                      // ignore storage errors
                    }
                  }
                  choose(place.city);
                }}
              >
                <MapPin size={15} className="vm-loc-result-pin" />
                <div className="vm-loc-result-text">
                  <span className="vm-loc-result-title">{place.label}</span>
                  {place.sublabel !== place.label && (
                    <span className="vm-loc-result-sub">{place.sublabel}</span>
                  )}
                </div>
              </button>
            ))}
          </div>
        )}

        <button
          type="button"
          className="vm-loc-current-btn"
          onClick={handleUseCurrentLocation}
          disabled={detecting}
        >
          <span className="vm-loc-target">
            <Navigation size={15} />
          </span>
          <span>{detecting ? "Detecting current location..." : "Use Current Location"}</span>
        </button>

        {geoError && <p className="vm-loc-error">{geoError}</p>}

        {filtered.length > 0 && (
          <div className="vm-loc-popular">
            <h4>Popular Cities</h4>
            <div className="vm-loc-grid">
              {filtered.map((city) => (
                <button
                  key={city.name}
                  type="button"
                  className="vm-loc-city-card"
                  onClick={() => choose(city.name)}
                  title={`${city.name} (${city.state})`}
                >
                  <div className="vm-loc-city-icon">
                    {imgErrors[city.name] ? (
                      <span className="vm-loc-city-fallback">{city.name.slice(0, 1)}</span>
                    ) : (
                      <img
                        src={city.image}
                        alt={city.name}
                        loading="lazy"
                        onError={() => setImgErrors((prev) => ({ ...prev, [city.name]: true }))}
                      />
                    )}
                  </div>
                  <span className="vm-loc-city-name">{city.name}</span>
                  <span className="vm-loc-city-sub">{city.landmark}</span>
                </button>
              ))}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}
