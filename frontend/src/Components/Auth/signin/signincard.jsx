import { useState } from "react";
import { Eye, EyeOff, Lock, Mail, User } from "lucide-react";
import SocialButtons from "./socialbuttons";
import PhoneInput from "./PhoneInput";
import { getPasswordRules } from "../../../API/authValidation";
import cityspaceLogo from "../../../Assets/cityspace-logo.png";

const SignInCard = ({
  mode,
  setMode,
  email,
  password,
  username,
  confirmPassword,
  countryCode,
  mobileNumber,
  setEmail,
  setPassword,
  setUsername,
  setConfirmPassword,
  setCountryCode,
  setMobileNumber,
  errors,
  touched,
  requestError,
  isSubmitting,
  onBlur,
  handleSubmit,
  onForgotPassword,
  onGoogleSuccess,
  onGoogleError,
}) => {
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [passwordFocused, setPasswordFocused] = useState(false);

  const isSignUp = mode === "signup";
  const passwordMismatch =
    isSignUp && Boolean(confirmPassword) && confirmPassword !== password;
  const passwordRules = getPasswordRules(password);
  const confirmPasswordError =
    touched.confirmPassword &&
    errors.confirmPassword &&
    errors.confirmPassword !== "Passwords do not match."
      ? errors.confirmPassword
      : "";

  const passwordDescribedBy = [
    touched.password && errors.password ? "password-error" : "",
    passwordMismatch ? "password-mismatch-error" : "",
    isSignUp ? "password-rules" : "",
  ].filter(Boolean).join(" ");

  return (
    <div className={`sprout-card-stage${isSignUp ? " sprout-signup-stage" : ""}`}>
      {/* Dynamic Rotating Border Beam (Dashboard Style) */}
      <div className="sprout-glow-border" aria-hidden="true" />

      <div className={`sprout-card${isSignUp ? " sprout-signup-card" : ""}`}>
        <div className="sprout-card-header">
        <div className="cityspace-auth-logo-badge">
          <img src={cityspaceLogo} alt="CitySpace" className="cityspace-auth-logo-img" />
        </div>
        <h1 className="sprout-card-title">
          {isSignUp ? "Create your account" : "Log in to your account"}
        </h1>
      </div>

      <form onSubmit={handleSubmit} noValidate className="sprout-form">
        {/* Username field (only in signup mode) */}
        {isSignUp && (
          <div className="sprout-input-group">
            <label htmlFor="username" className="sprout-label">
              Username
            </label>
            <div className="sprout-input-wrap">
              <span className="sprout-leading-icon" aria-hidden="true">
                <User size={18} />
              </span>
              <input
                id="username"
                type="text"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                onBlur={() => onBlur("username")}
                placeholder="Choose a username"
                autoComplete="username"
                maxLength={30}
                aria-invalid={Boolean(touched.username && errors.username)}
                aria-describedby={touched.username && errors.username ? "username-error" : undefined}
              />
            </div>
            {touched.username && errors.username && (
              <span className="sprout-error-text" id="username-error" role="alert">
                {errors.username}
              </span>
            )}
          </div>
        )}

        {/* Email address field */}
        <div className="sprout-input-group">
          <label htmlFor="email" className="sprout-label">
            Email address
          </label>
          <div className="sprout-input-wrap">
            <span className="sprout-leading-icon" aria-hidden="true">
              <Mail size={18} />
            </span>
            <input
              id="email"
              type="email"
              value={email}
              onChange={(event) => setEmail(event.target.value)}
              onBlur={() => onBlur("email")}
              placeholder="Enter your email"
              autoComplete="email username"
              maxLength={254}
              aria-invalid={Boolean(touched.email && errors.email)}
              aria-describedby={touched.email && errors.email ? "email-error" : undefined}
            />
          </div>
          {touched.email && errors.email && (
            <span className="sprout-error-text" id="email-error" role="alert">
              {errors.email}
            </span>
          )}
        </div>

        {/* Phone number field with country code & flag (only in signup mode) */}
        {isSignUp && (
          <PhoneInput
            countryCode={countryCode}
            setCountryCode={setCountryCode}
            mobileNumber={mobileNumber}
            setMobileNumber={setMobileNumber}
            error={errors.mobileNumber}
            touched={touched.mobileNumber}
            onBlur={() => onBlur("mobileNumber")}
            disabled={isSubmitting}
          />
        )}

        {/* Password field */}
        <div className="sprout-input-group">
          <label htmlFor="password" className="sprout-label">
            Password
          </label>
          <div className="sprout-input-wrap">
            <span className="sprout-leading-icon" aria-hidden="true">
              <Lock size={18} />
            </span>
            <input
              id="password"
              type={showPassword ? "text" : "password"}
              value={password}
              onChange={(event) => setPassword(event.target.value)}
              onBlur={() => { onBlur("password"); setPasswordFocused(false); }}
              onFocus={() => setPasswordFocused(true)}
              placeholder="Enter your password"
              autoComplete={isSignUp ? "new-password" : "current-password"}
              maxLength={16}
              aria-invalid={Boolean((touched.password && errors.password) || passwordMismatch)}
              aria-describedby={passwordDescribedBy || undefined}
            />
            <button
              className="sprout-eye-btn"
              type="button"
              onClick={() => setShowPassword((visible) => !visible)}
              aria-label={showPassword ? "Hide password" : "Show password"}
              aria-pressed={showPassword}
            >
              {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
            </button>
          </div>

          {!isSignUp && (
            <div className="sprout-forgot-row">
              <button
                className="sprout-forgot-btn"
                type="button"
                onClick={onForgotPassword}
              >
                Forgot your password?
              </button>
            </div>
          )}

          {touched.password && errors.password && (
            <span className="sprout-error-text" id="password-error" role="alert">
              {errors.password}
            </span>
          )}
          {passwordMismatch && (
            <span className="sprout-error-text" id="password-mismatch-error" role="alert">
              Passwords do not match.
            </span>
          )}
          {isSignUp && passwordFocused && (
            <ul className="sprout-password-rules" id="password-rules" aria-label="Password requirements">
              {passwordRules.map((rule) => (
                <li className={rule.valid ? "is-valid" : ""} key={rule.label}>
                  <span aria-hidden="true">{rule.valid ? "✓" : "○"}</span>
                  {rule.label}
                </li>
              ))}
            </ul>
          )}
        </div>

        {/* Confirm password field (only in signup mode) */}
        {isSignUp && (
          <div className="sprout-input-group">
            <label htmlFor="confirmPassword" className="sprout-label">
              Confirm Password
            </label>
            <div className="sprout-input-wrap">
              <span className="sprout-leading-icon" aria-hidden="true">
                <Lock size={18} />
              </span>
              <input
                id="confirmPassword"
                type={showConfirmPassword ? "text" : "password"}
                value={confirmPassword}
                onChange={(event) => setConfirmPassword(event.target.value)}
                onBlur={() => onBlur("confirmPassword")}
                placeholder="Confirm your password"
                autoComplete="new-password"
                maxLength={16}
                aria-invalid={Boolean(confirmPasswordError)}
                aria-describedby={confirmPasswordError ? "confirmPassword-error" : undefined}
              />
              <button
                className="sprout-eye-btn"
                type="button"
                onClick={() => setShowConfirmPassword((visible) => !visible)}
                aria-label={showConfirmPassword ? "Hide confirmation password" : "Show confirmation password"}
                aria-pressed={showConfirmPassword}
              >
                {showConfirmPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </div>

            {confirmPasswordError && (
              <span className="sprout-error-text" id="confirmPassword-error" role="alert">
                {confirmPasswordError}
              </span>
            )}
          </div>
        )}

        {requestError && (
          <p className="sprout-alert-error" role="alert">
            {requestError}
          </p>
        )}

        {/* Primary Sprout Green Button (matches image) */}
        <div className="sprout-submit-row">
          <button
            type="submit"
            className="sprout-green-btn"
            disabled={isSubmitting}
          >
            {isSubmitting
              ? (isSignUp ? "Creating account..." : "Logging in...")
              : (isSignUp ? "Create account" : "Log in")}
          </button>
        </div>

        {/* Divider: "or" */}
        <div className="sprout-divider">
          <span>or</span>
        </div>

        {/* Continue with Google button */}
        <SocialButtons
          onGoogleSuccess={onGoogleSuccess}
          onGoogleError={onGoogleError}
          disabled={isSubmitting}
        />

        {/* Switch Link: Don't have an account? Sign up */}
        <div className="sprout-switch-box">
          <span>{isSignUp ? "Already have an account?" : "Don't have an account?"}</span>
          <button
            type="button"
            className="sprout-switch-action"
            onClick={() => setMode(isSignUp ? "signin" : "signup")}
          >
            {isSignUp ? "Log in" : "Sign up"}
          </button>
        </div>
      </form>
      </div>
    </div>
  );
};

export default SignInCard;
