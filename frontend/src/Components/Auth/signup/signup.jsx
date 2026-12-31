import { useEffect, useRef, useState } from "react";
import { Eye, EyeOff } from "lucide-react";
import { Link, useNavigate } from "react-router-dom";
import { getPasswordRules, getPasswordStrength, validateEmail, validateUsername } from "../../../API/authValidation";
import sproutBackdrop from "../../../Assets/signin bg.png";
import cityspaceLogo from "../../../Assets/cityspace-logo.png";
import "./signup.css";

const initialForm = {
  username: "",
  email: "",
  password: "",
  confirmPassword: "",
};

export default function SignUp() {
  const [form, setForm] = useState(initialForm);
  const [touched, setTouched] = useState({});
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [recentCharacters, setRecentCharacters] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [submitError, setSubmitError] = useState("");
  const [usernameInputError, setUsernameInputError] = useState("");
  const revealTimers = useRef({ password: null, confirmPassword: null });
  const navigate = useNavigate();

  useEffect(
    () => () => {
      Object.values(revealTimers.current).forEach(clearTimeout);
    },
    [],
  );

  const passwordRules = getPasswordRules(form.password);
  const passwordStrength = getPasswordStrength(form.password);
  const passwordError = passwordRules.some((rule) => !rule.valid)
    ? "Choose a password that meets all the requirements."
    : "";
  const confirmPasswordError = !form.confirmPassword
    ? "Confirm your password."
    : form.confirmPassword !== form.password
      ? "Passwords do not match."
      : "";

  const fieldErrors = {
    username: usernameInputError || validateUsername(form.username),
    email: validateEmail(form.email),
    password: passwordError,
    confirmPassword: confirmPasswordError,
  };

  const updateField = (field, value) => {
    setForm((current) => ({ ...current, [field]: value }));
  };

  const handleUsernameChange = (value) => {
    const sanitizedValue = value.replace(/[^a-zA-Z0-9_]/g, "");
    const rejectedCharacters = sanitizedValue !== value;
    updateField("username", sanitizedValue);
    setUsernameInputError(rejectedCharacters ? validateUsername(value) : "");
    if (rejectedCharacters) {
      setTouched((current) => ({ ...current, username: true }));
    }
  };

  const handlePasswordInput = (event, field) => {
    const input = event.currentTarget;
    const value = input.value;
    const caretPosition = input.selectionStart ?? value.length;
    updateField(field, value);

    clearTimeout(revealTimers.current[field]);
    const inputType = event.nativeEvent.inputType;
    if (!inputType?.startsWith("insert") || !value || caretPosition < 1) {
      setRecentCharacters((current) => ({ ...current, [field]: null }));
      return;
    }

    const characterIndex = caretPosition - 1;
    const styles = window.getComputedStyle(input);
    const context = document.createElement("canvas").getContext("2d");
    if (!context) {
      setRecentCharacters((current) => ({ ...current, [field]: null }));
      return;
    }

    context.font = styles.font;
    const left =
      Number.parseFloat(styles.paddingLeft) +
      context.measureText("•".repeat(characterIndex)).width -
      input.scrollLeft;

    setRecentCharacters((current) => ({
      ...current,
      [field]: { character: value[characterIndex], left },
    }));
    revealTimers.current[field] = setTimeout(() => {
      setRecentCharacters((current) => ({ ...current, [field]: null }));
    }, 500);
  };

  const clearPasswordReveal = (field) => {
    clearTimeout(revealTimers.current[field]);
    setRecentCharacters((current) => ({ ...current, [field]: null }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setSubmitError("");
    setTouched({
      username: true,
      email: true,
      password: true,
      confirmPassword: true,
    });

    if (Object.values(fieldErrors).some(Boolean)) {
      return;
    }

    setIsSubmitting(true);
    const username = form.username.trim();
    const email = form.email.trim();
    try {
      sessionStorage.setItem("cityspaceVendorAuthenticated", "true");
      sessionStorage.setItem("cityspaceVendorName", username);
      sessionStorage.setItem("cityspaceVendorEmail", email);
      navigate("/vendor/dashboard/overview", {
        replace: true,
        state: { username, email },
      });
    } catch (error) {
      setSubmitError(
        error.message ||
          "Unable to create your account. Please try again.",
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  const pointerGlow = (event) => {
    if (event.pointerType !== "mouse") return;
    const bounds = event.currentTarget.getBoundingClientRect();
    event.currentTarget.style.setProperty("--pointer-x", `${event.clientX - bounds.left}px`);
    event.currentTarget.style.setProperty("--pointer-y", `${event.clientY - bounds.top}px`);
  };

  const renderError = (field) =>
    touched[field] && fieldErrors[field] ? (
      <span className="signup-error" id={`${field}-error`} role="alert">
        {fieldErrors[field]}
      </span>
    ) : null;

  return (
    <main
      className="signup-page"
      onPointerMove={pointerGlow}
    >
      <div
        className="signup-bg-layer"
        style={{ backgroundImage: `url(${sproutBackdrop})` }}
        aria-hidden="true"
      />
      <div className="signup-scene" aria-hidden="true">
        <span className="signup-orbit signup-orbit--one" />
        <span className="signup-orbit signup-orbit--two" />
        <span className="signup-particle signup-particle--one" />
        <span className="signup-particle signup-particle--two" />
        <span className="signup-particle signup-particle--three" />
        <span className="signup-package signup-package--one">✦</span>
        <span className="signup-package signup-package--two">✧</span>
        <span className="signup-floating-box signup-floating-box--one" />
        <span className="signup-floating-box signup-floating-box--two" />
        <span className="signup-extra-object signup-extra-object--one" />
        <span className="signup-extra-object signup-extra-object--two" />
        <span className="signup-extra-object signup-extra-object--three" />
        <span className="signup-extra-object signup-extra-object--four" />
        <span className="signup-extra-object signup-extra-object--five" />
        <svg className="signup-delivery-van" viewBox="0 0 96 64">
          <path d="M8 16h48v32H8zM56 27h17l15 15v6H56z" />
          <path d="M66 28v14h20M23 55a7 7 0 1 0 0-14 7 7 0 0 0 0 14ZM70 55a7 7 0 1 0 0-14 7 7 0 0 0 0 14Z" />
          <path d="M18 25h27M18 33h18" />
        </svg>
        <svg className="signup-route" viewBox="0 0 1200 800">
          <path d="M-20 550C180 550 170 260 400 260s210 300 410 300 230-350 430-350" />
        </svg>
      </div>

      <section className="signup-layout">
        <header className="signup-heading">
          <div className="auth-brand-badge">
            <img src={cityspaceLogo} alt="CitySpace" className="auth-brand-logo-img" />
          </div>
          <p className="signup-eyebrow">VENDOR PORTAL</p>
          <h1>Build your business with us.</h1>
          <p>Create your account to start managing your store in one place.</p>
        </header>

        <section className="signup-card" aria-labelledby="signup-title">
          <div className="signup-card-heading">
            <h2 id="signup-title">Create your account</h2>
            <p>Enter your details below to get started.</p>
          </div>

          <form onSubmit={handleSubmit} noValidate>
            <div className="signup-field">
              <label htmlFor="signup-username">Username</label>
              <input
                id="signup-username"
                name="username"
                type="text"
                value={form.username}
                onChange={(event) => handleUsernameChange(event.target.value)}
                onBlur={() => setTouched((current) => ({ ...current, username: true }))}
                placeholder="e.g. brightmarket"
                autoComplete="username"
                maxLength={30}
                aria-invalid={Boolean(touched.username && fieldErrors.username)}
                aria-describedby={touched.username && fieldErrors.username ? "username-error" : "username-hint"}
              />
              <span className="signup-hint" id="username-hint">
                3–30 characters; use only letters, numbers, and underscores
              </span>
              {renderError("username")}
            </div>

            <div className="signup-field">
              <label htmlFor="signup-email">Email address</label>
              <input
                id="signup-email"
                name="email"
                type="email"
                value={form.email}
                onChange={(event) => updateField("email", event.target.value)}
                onBlur={() => setTouched((current) => ({ ...current, email: true }))}
                placeholder="you@yourbusiness.com"
                autoComplete="email"
                maxLength={254}
                aria-invalid={Boolean(touched.email && fieldErrors.email)}
                aria-describedby={touched.email && fieldErrors.email ? "email-error" : undefined}
              />
              {renderError("email")}
            </div>

            <div className="signup-field">
              <label htmlFor="signup-password">Password</label>
              <div className="signup-password-wrap">
                <input
                  id="signup-password"
                  name="password"
                  type={showPassword ? "text" : "password"}
                  value={form.password}
                  onChange={(event) => handlePasswordInput(event, "password")}
                  onBlur={() => setTouched((current) => ({ ...current, password: true }))}
                  placeholder="Create a password"
                  autoComplete="new-password"
                  maxLength={16}
                  aria-invalid={Boolean(touched.password && fieldErrors.password)}
                  aria-describedby="signup-password-rules"
                />
                {!showPassword && recentCharacters.password && (
                  <span
                    className="signup-recent-character"
                    aria-hidden="true"
                    style={{ left: `${recentCharacters.password.left}px` }}
                  >
                    {recentCharacters.password.character}
                  </span>
                )}
                <button
                  className="signup-visibility"
                  type="button"
                  onClick={() => {
                    clearPasswordReveal("password");
                    setShowPassword((visible) => !visible);
                  }}
                  aria-label={showPassword ? "Hide password" : "Show password"}
                  aria-pressed={showPassword}
                >
                  {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
              <div className={`signup-strength signup-strength--${passwordStrength.level.toLowerCase() || "empty"}`}>
                <div
                  className="signup-strength-track"
                  role="progressbar"
                  aria-label="Password strength"
                  aria-valuemin={0}
                  aria-valuemax={100}
                  aria-valuenow={passwordStrength.percentage}
                  aria-valuetext={passwordStrength.level || "No password entered"}
                >
                  <span style={{ width: `${passwordStrength.percentage}%` }} />
                </div>
                <span className="signup-strength-label">
                  Password strength: {passwordStrength.level || "—"}
                </span>
              </div>
              <ul className="signup-rules" id="signup-password-rules">
                {passwordRules.map((rule) => (
                  <li className={rule.valid ? "is-valid" : ""} key={rule.label}>
                    <span aria-hidden="true">{rule.valid ? "✓" : "○"}</span>
                    {rule.label}
                  </li>
                ))}
              </ul>
              {renderError("password")}
            </div>

            <div className="signup-field">
              <label htmlFor="signup-confirm-password">Confirm password</label>
              <div className="signup-password-wrap">
                <input
                  id="signup-confirm-password"
                  name="confirmPassword"
                  type={showConfirmPassword ? "text" : "password"}
                  value={form.confirmPassword}
                  onChange={(event) => handlePasswordInput(event, "confirmPassword")}
                  onBlur={() => setTouched((current) => ({ ...current, confirmPassword: true }))}
                  placeholder="Enter your password again"
                  autoComplete="new-password"
                  maxLength={16}
                  aria-invalid={Boolean(touched.confirmPassword && fieldErrors.confirmPassword)}
                  aria-describedby={touched.confirmPassword && fieldErrors.confirmPassword ? "confirmPassword-error" : undefined}
                />
                {!showConfirmPassword && recentCharacters.confirmPassword && (
                  <span
                    className="signup-recent-character"
                    aria-hidden="true"
                    style={{ left: `${recentCharacters.confirmPassword.left}px` }}
                  >
                    {recentCharacters.confirmPassword.character}
                  </span>
                )}
                <button
                  className="signup-visibility"
                  type="button"
                  onClick={() => {
                    clearPasswordReveal("confirmPassword");
                    setShowConfirmPassword((visible) => !visible);
                  }}
                  aria-label={showConfirmPassword ? "Hide confirmation password" : "Show confirmation password"}
                  aria-pressed={showConfirmPassword}
                >
                  {showConfirmPassword ? <EyeOff size={18} /> : <Eye size={18} />}
                </button>
              </div>
              {renderError("confirmPassword")}
            </div>

            {submitError && <p className="signup-submit-error" role="alert">{submitError}</p>}
            <button type="submit" className="signup-submit" disabled={isSubmitting}>
              <span>{isSubmitting ? "Creating account..." : "Create account"}</span>
              <span aria-hidden="true">→</span>
            </button>
          </form>

          <p className="signup-login">
            Already have an account? <Link to="/vendor/signin">Sign in</Link>
          </p>
        </section>
      </section>
    </main>
  );
}
