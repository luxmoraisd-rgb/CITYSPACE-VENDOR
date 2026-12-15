import { useState, useRef, useEffect } from "react";
import { Mail, Lock, Eye, EyeOff, CheckCircle2 } from "lucide-react";
import {
  validateEmail,
  getPasswordRules,
  getPasswordStrength,
} from "../../../API/authValidation";
import { forgotPassword, resetPassword } from "../../../API/authApi";
import cityspaceLogo from "../../../Assets/cityspace-logo.png";

const CODE_LENGTH = 6;
const RESEND_WAIT_SECONDS = 30;

export default function PasswordRecovery({ initialEmail, onBackToSignIn }) {
  // Step: "email" -> "otp" -> "password" -> "success"
  const [step, setStep] = useState("email");

  const [email, setEmail] = useState(initialEmail || "");
  const [digits, setDigits] = useState(Array(CODE_LENGTH).fill(""));
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");

  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);
  const [passwordFocused, setPasswordFocused] = useState(false);

  const [errors, setErrors] = useState({});
  const [touched, setTouched] = useState({});
  const [requestError, setRequestError] = useState("");
  const [successMessage, setSuccessMessage] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);

  // Resend OTP countdown
  const [secondsLeft, setSecondsLeft] = useState(RESEND_WAIT_SECONDS);
  const [isResending, setIsResending] = useState(false);

  const inputRefs = useRef([]);

  const passwordRules = getPasswordRules(newPassword);
  const passwordStrength = getPasswordStrength(newPassword);
  const allRulesValid = passwordRules.every((r) => r.valid);

  // Countdown timer for OTP resend
  useEffect(() => {
    if (step !== "otp" || secondsLeft <= 0) return undefined;
    const timer = setTimeout(() => setSecondsLeft((s) => s - 1), 1000);
    return () => clearTimeout(timer);
  }, [step, secondsLeft]);

  // Focus first digit box when moving to OTP step
  useEffect(() => {
    if (step === "otp") {
      inputRefs.current[0]?.focus();
    }
  }, [step]);

  // Handle OTP digit changes (strictly numeric, 6-digit boxes)
  const updateDigits = (index, value) => {
    const entered = value.replace(/\D/g, "").slice(0, CODE_LENGTH - index);
    if (!entered && value) return;

    setDigits((current) =>
      current.map((digit, pos) => {
        const offset = pos - index;
        if (offset >= 0 && offset < entered.length) {
          return entered[offset];
        }
        return pos === index && !value ? "" : digit;
      }),
    );
    setErrors((prev) => ({ ...prev, otp: "" }));
    setRequestError("");

    if (entered) {
      inputRefs.current[Math.min(index + entered.length, CODE_LENGTH - 1)]?.focus();
    }
  };

  const handleOtpKeyDown = (index, event) => {
    if (event.key === "Backspace" && !digits[index] && index > 0) {
      inputRefs.current[index - 1]?.focus();
    }
  };

  const handleOtpPaste = (event) => {
    event.preventDefault();
    updateDigits(0, event.clipboardData.getData("text"));
  };

  // STEP 1: Request OTP for email
  const handleRequestOtp = async (e) => {
    if (e) e.preventDefault();
    setRequestError("");
    setSuccessMessage("");

    const emailErr = validateEmail(email);
    if (emailErr) {
      setErrors({ email: emailErr });
      return;
    }

    setIsSubmitting(true);
    try {
      const res = await forgotPassword(email.trim());
      setStep("otp");
      setSecondsLeft(RESEND_WAIT_SECONDS);
      setSuccessMessage(
        res?.message || `A 6-digit verification code has been sent to ${email.trim()}.`,
      );
    } catch (err) {
      setRequestError(
        err.message || "Unable to send password reset OTP. Please check your email and try again.",
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  // Resend OTP
  const handleResendOtp = async () => {
    if (secondsLeft > 0 || isResending) return;
    setRequestError("");
    setSuccessMessage("");
    setIsResending(true);

    try {
      const res = await forgotPassword(email.trim());
      setSecondsLeft(RESEND_WAIT_SECONDS);
      setSuccessMessage(
        res?.message || `A fresh 6-digit OTP has been sent to ${email.trim()}.`,
      );
      setDigits(Array(CODE_LENGTH).fill(""));
      inputRefs.current[0]?.focus();
    } catch (err) {
      setRequestError(err.message || "Failed to resend OTP. Please try again.");
    } finally {
      setIsResending(false);
    }
  };

  // STEP 2: Verify 6-digit OTP before going to password page
  const handleVerifyOtp = (e) => {
    if (e) e.preventDefault();
    setRequestError("");
    setSuccessMessage("");

    const code = digits.join("");
    if (!code) {
      setErrors({ otp: "Please enter the 6-digit OTP." });
      return;
    }

    if (code.length !== CODE_LENGTH || !/^\d{6}$/.test(code)) {
      setErrors({ otp: "OTP must be exactly 6 digits." });
      return;
    }

    // OTP has 6 digits, proceed to next page to set new password
    setStep("password");
  };

  // STEP 3: Set New Password & Confirm Password
  const handleResetPassword = async (e) => {
    if (e) e.preventDefault();
    setRequestError("");
    setSuccessMessage("");

    const code = digits.join("");
    const fieldErrors = {};

    if (!newPassword) {
      fieldErrors.newPassword = "Enter your new password.";
    } else if (!allRulesValid) {
      fieldErrors.newPassword = "Password does not meet all security requirements.";
    }

    if (!confirmPassword) {
      fieldErrors.confirmPassword = "Confirm your new password.";
    } else if (confirmPassword !== newPassword) {
      fieldErrors.confirmPassword = "Passwords do not match.";
    }

    setErrors(fieldErrors);
    setTouched({ newPassword: true, confirmPassword: true });

    if (Object.keys(fieldErrors).length > 0) {
      return;
    }

    setIsSubmitting(true);
    try {
      const res = await resetPassword({
        resetToken: code,
        otp: code,
        email: email.trim(),
        newPassword,
        confirmPassword,
      });

      setStep("success");
      setSuccessMessage(
        res?.message || "Password reset successfully! Redirecting to log in...",
      );

      // Auto redirect to signin
      setTimeout(() => {
        onBackToSignIn(email.trim());
      }, 2000);
    } catch (err) {
      setRequestError(
        err.message || "Failed to reset password. Please verify the OTP and try again.",
      );
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="sprout-card-stage">
      {/* Dynamic Rotating Border Beam (Dashboard Style) */}
      <div className="sprout-glow-border" aria-hidden="true" />

      <div className="sprout-card recovery-card">
        <div className="sprout-card-header">
        <div className="cityspace-auth-logo-badge">
          <img src={cityspaceLogo} alt="CitySpace" className="cityspace-auth-logo-img" />
        </div>
        <h1 className="sprout-card-title">
          {step === "email" && "Reset your password"}
          {step === "otp" && "Enter verification code"}
          {step === "password" && "Set new password"}
          {step === "success" && "Password reset complete"}
        </h1>

        {step === "otp" && (
          <p className="sprout-otp-subtitle" style={{ marginTop: "6px" }}>
            Enter the 6-digit code sent to <strong>{email}</strong>
          </p>
        )}

        {step === "password" && (
          <p className="sprout-otp-subtitle" style={{ marginTop: "6px" }}>
            Create a strong new password for <strong>{email}</strong>
          </p>
        )}
      </div>

      {successMessage && step !== "otp" && (
        <div className="sprout-alert-success" role="status">
          {successMessage}
        </div>
      )}

      {requestError && (
        <div className="sprout-alert-error" role="alert">
          {requestError}
        </div>
      )}

      {/* ==================== PAGE 1: ENTER EMAIL ==================== */}
      {step === "email" && (
        <form onSubmit={handleRequestOtp} noValidate>
          <div className="sprout-input-group">
            <label htmlFor="recovery-email" className="sprout-label">
              Email address
            </label>
            <div className="sprout-input-wrap">
              <span className="sprout-leading-icon" aria-hidden="true">
                <Mail size={18} />
              </span>
              <input
                id="recovery-email"
                type="email"
                value={email}
                onChange={(event) => {
                  setEmail(event.target.value);
                  setErrors((prev) => ({ ...prev, email: "" }));
                  setRequestError("");
                }}
                autoComplete="email"
                maxLength={254}
                placeholder="Enter your email"
                aria-invalid={Boolean(errors.email)}
              />
            </div>
            {errors.email && (
              <span className="sprout-error-text" role="alert">
                {errors.email}
              </span>
            )}
          </div>

          <p className="sprout-recovery-notice" role="status">
            We will send a 6-digit verification code to your email to reset your password.
          </p>

          <div className="sprout-submit-row">
            <button
              className="sprout-green-btn"
              type="submit"
              disabled={isSubmitting}
            >
              {isSubmitting ? "Sending OTP..." : "Send code"}
            </button>
          </div>

          <div className="sprout-switch-box" style={{ marginTop: "16px" }}>
            <button
              className="sprout-switch-action"
              type="button"
              onClick={() => onBackToSignIn(email)}
            >
              ← Back to log in
            </button>
          </div>
        </form>
      )}

      {/* ==================== PAGE 2: ENTER OTP (6 DIGITS ONLY) ==================== */}
      {step === "otp" && (
        <form onSubmit={handleVerifyOtp} noValidate>
          <div className="sprout-input-group">
            <div
              style={{
                display: "flex",
                justifyContent: "flex-end",
                alignItems: "center",
                marginBottom: "8px",
              }}
            >
              <div className="sprout-otp-resend-row" style={{ margin: 0 }}>
                {secondsLeft > 0 ? (
                  <span style={{ fontSize: "11px", color: "var(--sprout-text-muted)" }}>
                    Resend in {secondsLeft}s
                  </span>
                ) : (
                  <button
                    type="button"
                    className="sprout-otp-resend-btn"
                    onClick={handleResendOtp}
                    disabled={isResending}
                  >
                    {isResending ? "Sending..." : "Resend OTP"}
                  </button>
                )}
              </div>
            </div>

            <div className="sprout-otp-grid">
              {digits.map((digit, index) => (
                <input
                  key={index}
                  ref={(el) => (inputRefs.current[index] = el)}
                  className={`sprout-otp-box ${digit ? "filled" : ""}`}
                  type="text"
                  inputMode="numeric"
                  autoComplete="one-time-code"
                  maxLength={1}
                  value={digit}
                  onChange={(e) => updateDigits(index, e.target.value)}
                  onKeyDown={(e) => handleOtpKeyDown(index, e)}
                  onPaste={handleOtpPaste}
                  aria-label={`OTP Digit ${index + 1}`}
                />
              ))}
            </div>

            {errors.otp && (
              <span className="sprout-error-text" role="alert" style={{ textAlign: "center", display: "block" }}>
                {errors.otp}
              </span>
            )}
          </div>

          <div className="sprout-submit-row" style={{ marginTop: "16px" }}>
            <button className="sprout-green-btn" type="submit">
              Verify OTP & Continue →
            </button>
          </div>

          <div className="sprout-switch-box" style={{ marginTop: "16px" }}>
            <button
              className="sprout-switch-action"
              type="button"
              onClick={() => {
                setStep("email");
                setRequestError("");
                setSuccessMessage("");
              }}
            >
              ← Back to email
            </button>
          </div>
        </form>
      )}

      {/* ==================== PAGE 3: SET NEW PASSWORD ==================== */}
      {step === "password" && (
        <form onSubmit={handleResetPassword} noValidate>
          {/* New Password field with Signup Validation */}
          <div className="sprout-input-group">
            <div
              style={{
                display: "flex",
                justifyContent: "space-between",
                alignItems: "center",
              }}
            >
              <label htmlFor="recovery-newPassword" className="sprout-label">
                New Password
              </label>
              {newPassword && (
                <span
                  style={{
                    fontSize: "11px",
                    fontWeight: 600,
                    color:
                      passwordStrength === "Strong"
                        ? "var(--sprout-green)"
                        : passwordStrength === "Medium"
                        ? "#d97706"
                        : "var(--sprout-error)",
                  }}
                >
                  {passwordStrength}
                </span>
              )}
            </div>

            <div className="sprout-input-wrap">
              <span className="sprout-leading-icon" aria-hidden="true">
                <Lock size={18} />
              </span>
              <input
                id="recovery-newPassword"
                type={showNewPassword ? "text" : "password"}
                value={newPassword}
                onChange={(event) => {
                  setNewPassword(event.target.value);
                  if (touched.newPassword) {
                    setErrors((prev) => ({ ...prev, newPassword: "" }));
                  }
                }}
                onFocus={() => setPasswordFocused(true)}
                onBlur={() => {
                  setPasswordFocused(false);
                  setTouched((prev) => ({ ...prev, newPassword: true }));
                }}
                placeholder="Enter new password"
                autoComplete="new-password"
                maxLength={16}
                aria-invalid={Boolean(errors.newPassword)}
              />
              <button
                className="sprout-eye-btn"
                type="button"
                onClick={() => setShowNewPassword((visible) => !visible)}
                aria-label={showNewPassword ? "Hide password" : "Show password"}
                aria-pressed={showNewPassword}
              >
                {showNewPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </div>

            {errors.newPassword && (
              <span className="sprout-error-text" role="alert">
                {errors.newPassword}
              </span>
            )}

            {/* Password security requirements matching signup page */}
            {(passwordFocused || newPassword.length > 0) && (
              <ul
                className="sprout-password-rules"
                aria-label="Password requirements"
              >
                {passwordRules.map((rule) => (
                  <li className={rule.valid ? "is-valid" : ""} key={rule.label}>
                    <span aria-hidden="true">{rule.valid ? "✓" : "○"}</span>
                    {rule.label}
                  </li>
                ))}
              </ul>
            )}
          </div>

          {/* Confirm Password field */}
          <div className="sprout-input-group">
            <label htmlFor="recovery-confirmPassword" className="sprout-label">
              Confirm New Password
            </label>
            <div className="sprout-input-wrap">
              <span className="sprout-leading-icon" aria-hidden="true">
                <Lock size={18} />
              </span>
              <input
                id="recovery-confirmPassword"
                type={showConfirmPassword ? "text" : "password"}
                value={confirmPassword}
                onChange={(event) => {
                  setConfirmPassword(event.target.value);
                  if (touched.confirmPassword) {
                    setErrors((prev) => ({
                      ...prev,
                      confirmPassword:
                        event.target.value !== newPassword ? "Passwords do not match." : "",
                    }));
                  }
                }}
                onBlur={() => {
                  setTouched((prev) => ({ ...prev, confirmPassword: true }));
                  if (confirmPassword !== newPassword) {
                    setErrors((prev) => ({
                      ...prev,
                      confirmPassword: "Passwords do not match.",
                    }));
                  }
                }}
                placeholder="Confirm new password"
                autoComplete="new-password"
                maxLength={16}
                aria-invalid={Boolean(errors.confirmPassword)}
              />
              <button
                className="sprout-eye-btn"
                type="button"
                onClick={() => setShowConfirmPassword((visible) => !visible)}
                aria-label={showConfirmPassword ? "Hide confirm password" : "Show confirm password"}
                aria-pressed={showConfirmPassword}
              >
                {showConfirmPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </div>

            {errors.confirmPassword && (
              <span className="sprout-error-text" role="alert">
                {errors.confirmPassword}
              </span>
            )}
          </div>

          <div className="sprout-submit-row" style={{ marginTop: "12px" }}>
            <button
              className="sprout-green-btn"
              type="submit"
              disabled={isSubmitting}
            >
              {isSubmitting ? "Updating password..." : "Set new password"}
            </button>
          </div>

          <div className="sprout-switch-box" style={{ marginTop: "16px" }}>
            <button
              className="sprout-switch-action"
              type="button"
              onClick={() => {
                setStep("otp");
                setRequestError("");
                setSuccessMessage("");
              }}
            >
              ← Back to OTP
            </button>
          </div>
        </form>
      )}

      {/* ==================== PAGE 4: SUCCESS ==================== */}
      {step === "success" && (
        <div style={{ textAlign: "center", padding: "16px 0" }}>
          <CheckCircle2
            size={48}
            color="var(--sprout-green)"
            style={{ margin: "0 auto 12px" }}
          />
          <p style={{ fontSize: "14px", color: "var(--sprout-text-label)", marginBottom: "20px" }}>
            Your password has been reset successfully! You can now log in with your new password.
          </p>
          <button
            className="sprout-green-btn"
            type="button"
            onClick={() => onBackToSignIn(email)}
          >
            Log in now
          </button>
        </div>
      )}
      </div>
    </div>
  );
}
