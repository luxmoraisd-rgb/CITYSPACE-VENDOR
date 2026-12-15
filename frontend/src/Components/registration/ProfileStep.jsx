import { useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { Calendar, Check, Compass, Gamepad2, Store, Utensils } from "lucide-react";
import bgVendor from "../../Assets/Onboarding bg.png";
import cityspaceLogo from "../../Assets/cityspace-logo.png";
import LoadingTransition from "./LoadingTransition";
import "./ProfileStep.css";

// ===== Utils / validation =====
// Input sanitizers + validation used only by Step 1 (Create your profile)

const sanitizers = {
  firstName: (v) => v.replace(/[^\p{L}\p{M} ]/gu, "").slice(0, 50),
  lastName: (v) => v.replace(/[^\p{L}\p{M} ]/gu, "").slice(0, 50),
  phone: (v) => {
    const digits = v.replace(/\D/g, "").slice(0, 15);
    return `${v.trimStart().startsWith("+") ? "+" : ""}${digits}`;
  },
  email: (v) => v.replace(/\s/g, "").slice(0, 254),
};

const sanitizeFieldInput = (name, value) =>
  sanitizers[name] ? sanitizers[name](value) : value;

const initialProfile = {
  firstName: "",
  lastName: "",
  phone: "",
  email: "",
};

const REGISTRATION_TYPES = [
  { id: "Dining", label: "Dining", description: "Restaurants & cafes", Icon: Utensils },
  { id: "Events", label: "Events", description: "Shows & experiences", Icon: Calendar },
  { id: "Stores", label: "Stores", description: "Retail & boutiques", Icon: Store },
  { id: "Activities", label: "Activities", description: "Workshops & tours", Icon: Compass },
  { id: "Play", label: "Play", description: "Gaming & sports", Icon: Gamepad2 },
];

function validateProfile(form, registrationType) {
  const errors = {};
  const firstName = form.firstName.trim();
  const lastName = form.lastName.trim();
  const phone = form.phone.trim();
  const phoneDigits = phone.replace(/\D/g, "");
  const email = form.email.trim();

  if (!firstName) errors.firstName = "Enter your first name.";
  else if (!/^[\p{L}\p{M} ]+$/u.test(firstName))
    errors.firstName = "Use letters and spaces only.";

  if (!lastName) errors.lastName = "Enter your last name.";
  else if (!/^[\p{L}\p{M} ]+$/u.test(lastName))
    errors.lastName = "Use letters and spaces only.";

  if (!phone) errors.phone = "Enter your phone number.";
  else if (
    !/^\+?[\d\s().-]+$/.test(phone) ||
    phoneDigits.length < 7 ||
    phoneDigits.length > 15
  )
    errors.phone = "Enter a valid phone number with 7 to 15 digits.";

  if (!email) errors.email = "Enter your email address.";
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]{2,}$/.test(email))
    errors.email = "Enter a valid email address.";

  if (!registrationType)
    errors.registrationType = "Choose what you would like to register.";

  return errors;
}

// ===== Registration type selector =====

function RegistrationTypeSelector({ value, onChange, error }) {
  return (
    <div className="dr-field dr-field-full dr-type-selector">
      <span>What would you like to register? <b>*</b></span>
      <div
        className="dr-category-grid"
        role="radiogroup"
        aria-label="What would you like to register?"
        aria-invalid={Boolean(error)}
        aria-describedby={error ? "dr-error-registration-type" : undefined}
      >
        {REGISTRATION_TYPES.map((item) => {
          const { id, label, description, Icon } = item;
          const isSelected = value === id;
          return (
            <button
              key={id}
              type="button"
              role="radio"
              aria-checked={isSelected}
              className={`dr-category-card${isSelected ? " is-selected" : ""}`}
              onClick={() => onChange(id)}
            >
              <span className="dr-category-icon" aria-hidden="true">
                <Icon size={18} strokeWidth={2} />
              </span>
              <span className="dr-category-text">
                <strong>{label}</strong>
                <small>{description}</small>
              </span>
              {isSelected && (
                <span className="dr-category-check" aria-hidden="true">
                  <Check size={14} strokeWidth={2.5} />
                </span>
              )}
            </button>
          );
        })}
      </div>
      {error && (
        <span className="dr-field-error" id="dr-error-registration-type" role="alert">
          {error}
        </span>
      )}
    </div>
  );
}


// ===== Profile fields =====

function FieldError({ id, children }) {
  return <span className="dr-field-error" id={id}>{children}</span>;
}

function ProfileFields({ form, registrationType, onRegistrationTypeChange, fieldErrors, onChange }) {
  return (
    <div className="dr-fields-grid dr-fields-single-column">
      <label className="dr-field">
        <span>First name <b>*</b></span>
        <input
          name="firstName"
          value={form.firstName}
          onChange={onChange}
          placeholder="Enter first name"
          autoComplete="given-name"
          maxLength={50}
          aria-invalid={Boolean(fieldErrors.firstName)}
          aria-describedby={fieldErrors.firstName ? "dr-error-first-name" : undefined}
          required
        />
        {fieldErrors.firstName && <FieldError id="dr-error-first-name">{fieldErrors.firstName}</FieldError>}
      </label>

      <label className="dr-field">
        <span>Last name <b>*</b></span>
        <input
          name="lastName"
          value={form.lastName}
          onChange={onChange}
          placeholder="Enter last name"
          autoComplete="family-name"
          maxLength={50}
          aria-invalid={Boolean(fieldErrors.lastName)}
          aria-describedby={fieldErrors.lastName ? "dr-error-last-name" : undefined}
          required
        />
        {fieldErrors.lastName && <FieldError id="dr-error-last-name">{fieldErrors.lastName}</FieldError>}
      </label>

      <label className="dr-field">
        <span>Phone number <b>*</b></span>
        <input
          name="phone"
          type="tel"
          value={form.phone}
          onChange={onChange}
          placeholder="Enter phone number"
          autoComplete="tel"
          inputMode="tel"
          maxLength={16}
          aria-invalid={Boolean(fieldErrors.phone)}
          aria-describedby={fieldErrors.phone ? "dr-error-phone" : undefined}
          required
        />
        {fieldErrors.phone && <FieldError id="dr-error-phone">{fieldErrors.phone}</FieldError>}
      </label>

      <label className="dr-field">
        <span>Email address <b>*</b></span>
        <input
          name="email"
          type="email"
          value={form.email}
          onChange={onChange}
          placeholder="Enter your email address"
          autoComplete="email"
          maxLength={254}
          aria-invalid={Boolean(fieldErrors.email)}
          aria-describedby={fieldErrors.email ? "dr-error-email" : undefined}
          required
        />
        {fieldErrors.email && <FieldError id="dr-error-email">{fieldErrors.email}</FieldError>}
      </label>

      <RegistrationTypeSelector
        value={registrationType}
        onChange={onRegistrationTypeChange}
        error={fieldErrors.registrationType}
      />
    </div>
  );
}


// Step 1 of 4 – "Create your profile"  (route: /registration)
function ProfileStep() {
  const location = useLocation();
  const navigate = useNavigate();

  const [form, setForm] = useState(() => ({
    ...initialProfile,
    ...(location.state?.profile ?? {}),
  }));
  const [registrationType, setRegistrationType] = useState(
    () => location.state?.registrationType || "",
  );
  const [fieldErrors, setFieldErrors] = useState({});
  const [transitionType, setTransitionType] = useState("");

  const updateField = (event) => {
    const { name } = event.target;
    const value = sanitizeFieldInput(name, event.target.value);
    setForm((current) => ({ ...current, [name]: value }));
    setFieldErrors((current) => ({ ...current, [name]: undefined }));
  };

  const selectRegistrationType = (type) => {
    setRegistrationType(type);
    setFieldErrors((current) => ({ ...current, registrationType: undefined }));
  };

  const handleContinue = (event) => {
    event?.preventDefault();

    const errors = validateProfile(form, registrationType);
    setFieldErrors(errors);

    const firstInvalid = Object.keys(errors)[0];
    if (firstInvalid) {
      document.querySelector(`[name="${firstInvalid}"]`)?.focus();
      return;
    }

    try {
      const profilePayload = JSON.stringify({ ...form, registrationType });
      sessionStorage.setItem("cityspaceVendorAuthenticated", "true");
      sessionStorage.setItem("cityspaceVendorProfile", profilePayload);
      localStorage.setItem("cityspaceVendorProfile", profilePayload);
      if (form.email?.trim()) {
        sessionStorage.setItem("cityspaceVendorEmail", form.email.trim());
        localStorage.setItem("cityspaceVendorEmail", form.email.trim());
      }
    } catch {
      // Ignore storage errors
    }

    setTransitionType(registrationType);
  };

  const handleTransitionDone = () => {
    const categoryRoutes = {
      Dining: "/vendor/dashboard/dining",
      Events: "/vendor/dashboard/events",
      Stores: "/vendor/dashboard/store",
      Activities: "/vendor/dashboard/activities",
      Play: "/vendor/dashboard/play",
    };

    navigate(categoryRoutes[registrationType] || "/vendor/dashboard", {
      state: { profile: form, registrationType },
    });
  };

  return (
    <>
      {transitionType && (
        <LoadingTransition type={transitionType} onDone={handleTransitionDone} />
      )}
      <main className="dining-registration-page">
      <div
        className="dr-bg-overlay"
        style={{ backgroundImage: `url(${bgVendor})` }}
        aria-hidden="true"
      />
      <div className="dr-container">
        <div className="dr-layout">
          <section className="dr-card" aria-labelledby="dr-form-title">
            <div className="dr-card-heading">
              <div className="dr-brand-badge">
                <img src={cityspaceLogo} alt="CitySpace" className="dr-brand-logo-img" />
              </div>
              <h2 id="dr-form-title">Create your profile</h2>
              <p>Add your contact details and choose your business category to get started.</p>
            </div>

            <form className="dr-form" onSubmit={handleContinue} noValidate>
              <ProfileFields
                form={form}
                registrationType={registrationType}
                onRegistrationTypeChange={selectRegistrationType}
                fieldErrors={fieldErrors}
                onChange={updateField}
              />

              <div className="dr-step-navigation">
                <button className="dr-submit" type="submit">
                  Save and Continue <span aria-hidden="true">→</span>
                </button>
              </div>
            </form>
          </section>
        </div>
      </div>
    </main>
    </>
  );
}

export default ProfileStep;
