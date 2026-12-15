import { NavLink } from "react-router-dom";
import cityspaceLogo from "../../Assets/cityspace-logo.png";
import "./AnalyticsTopbar.css";

export default function AnalyticsTopbar() {
  return (
    <header className="analytics-topbar">
      <div className="analytics-topbar-brand">
        <img src={cityspaceLogo} alt="CitySpace" className="analytics-topbar-logo" />
      </div>
      <nav className="analytics-topbar-tabs" aria-label="Analytics pages">
        <NavLink
          className={({ isActive }) =>
            `analytics-topbar-tab${isActive ? " is-active" : ""}`
          }
          to="/analytics/revenue"
          end
        >
          Revenue
        </NavLink>
        <NavLink
          className={({ isActive }) =>
            `analytics-topbar-tab${isActive ? " is-active" : ""}`
          }
          to="/analytics/booking-overview"
          end
        >
          Bookings
        </NavLink>
        <NavLink
          className={({ isActive }) =>
            `analytics-topbar-tab${isActive ? " is-active" : ""}`
          }
          to="/analytics/customer-growth"
          end
        >
          Customers
        </NavLink>
      </nav>
    </header>
  );
}
