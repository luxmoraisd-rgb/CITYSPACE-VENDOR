import { useState, useRef, useEffect } from "react";
import { verifyOtp, verifyLoginOtp, resendOtp } from "../../../API/authApi";
import cityspaceLogo from "../../../Assets/cityspace-logo.png";

const CODE_LENGTH = 6;
const RESEND_WAIT_SECONDS = 60;

const getInitialWait = (resendAvailableAt) => {
  if (!resendAvailableAt) return RESEND_WAIT_SECONDS;
  const remaining = Math.ceil(
    (new Date(resendAvailableAt).getTime() - Date.now()) / 1000,
  );
  return Number.isFinite(remaining)
    ? Math.max(0, remaining)
    : RESEND_WAIT_SECONDS;
};

export default function OtpCard({
  email,
  verificationId,
  emailSent,
  message,
  loginOtp = false,
  resendAvailableAt,
  onVerificationSuccess,
  onBack,
}) {
  const [digits, setDigits] = useState(Array(CODE_LENGTH).fill(""));
  const [secondsLeft, setSecondsLeft] = useState(
    () => getInitialWait(resendAvailableAt),
  );
  const [errorMsg, setErrorMsg] = useState(
    emailSent === false
      ? message || "We couldn't send the verification email. Please try again later."
      : "",
  );
  const [successMsg, setSuccessMsg] = useState(
    loginOtp && emailSent == null ? message || "" : "",
  );
  const [isVerifying, setIsVerifying] = useState(false);
  const [isResending, setIsResending] = useState(false);
  const inputRefs = useRef([]);

  useEffect(() => {
    inputRefs.current[0]?.focus();
  }, []);

  useEffect(() => {
    if (secondsLeft <= 0) return undefined;
    const timer = setTimeout(() => setSecondsLeft((s) => s - 1), 1000);
    return () => clearTimeout(timer);
  }, [secondsLeft]);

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
    setErrorMsg("");
    setSuccessMsg("");

    if (entered) {
      inputRefs.current[Math.min(index + entered.length, CODE_LENGTH - 1)]?.focus();
    }
  };

  const handleKeyDown = (index, event) => {
    if (event.key === "Backspace" && !digits[index] && index > 0) {
      inputRefs.current[index - 1]?.focus();
    }
  };

  const handlePaste = (event) => {
    event.preventDefault();
    updateDigits(0, event.clipboardData.getData("text"));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setErrorMsg("");
    setSuccessMsg("");

    const code = digits.join("");
    if (code.length !== CODE_LENGTH) {
      setErrorMsg("Please enter all 6 digits.");
      return;
    }

    const currentVid =
      verificationId ||
      sessionStorage.getItem("vendorVerificationId") ||
      localStorage.getItem("vendorVerificationId");

    setIsVerifying(true);
    try {
      const verify = loginOtp ? verifyLoginOtp : verifyOtp;
      const res = await verify({
        verificationId: currentVid,
        otp: code,
        email,
      });
      sessionStorage.setItem("cityspaceVendorAuthenticated", "true");
      localStorage.setItem("cityspaceVendorAuthenticated", "true");

      if (onVerificationSuccess) {
        onVerificationSuccess({
          verificationId: currentVid,
          email,
          ...(typeof res === "object" ? res : {}),
          loginOtp,
        });
      }
    } catch (err) {
      setErrorMsg(err.message || "Invalid or expired verification code.");
    } finally {
      setIsVerifying(false);
    }
  };

  const handleResend = async () => {
    setErrorMsg("");
    setSuccessMsg("");

    const currentVid =
      verificationId ||
      sessionStorage.getItem("vendorVerificationId") ||
      localStorage.getItem("vendorVerificationId");

    setIsResending(true);
    try {
      const response = await resendOtp({ verificationId: currentVid });
      setDigits(Array(CODE_LENGTH).fill(""));
      setSecondsLeft(RESEND_WAIT_SECONDS);
      if (response.emailSent === false) {
        setErrorMsg(
          response.message ||
            "The verification email could not be sent. Please try again later.",
        );
      } else {
        setSuccessMsg(
          response.message || "A new verification code has been sent to your email.",
        );
      }
      inputRefs.current[0]?.focus();
    } catch (err) {
      setErrorMsg(err.message || "Unable to resend OTP. Please try again.");
    } finally {
      setIsResending(false);
    }
  };

  return (
    <div className="sprout-card-stage">
      {/* Dynamic Rotating Border Beam (Dashboard Style) */}
      <div className="sprout-glow-border" aria-hidden="true" />

      <div className="sprout-card">
        <div className="sprout-card-header">
        <div className="cityspace-auth-logo-badge">
          <img src={cityspaceLogo} alt="CitySpace" className="cityspace-auth-logo-img" />
        </div>
        <h1 className="sprout-card-title">
          {loginOtp ? "Verify your sign-in" : "Verify your email"}
        </h1>
      </div>

      <p className="sprout-otp-subtitle">
        {loginOtp
          ? "Enter the 6-digit sign-in code sent to"
          : "We sent a 6-digit verification code to"}
        <br />
        <strong>{email}</strong>
      </p>

      <form onSubmit={handleSubmit} noValidate className="sprout-form">
        <div className="sprout-otp-grid">
          {digits.map((digit, idx) => (
            <input
              key={idx}
              ref={(el) => {
                inputRefs.current[idx] = el;
              }}
              type="text"
              inputMode="numeric"
              maxLength={idx === 0 ? CODE_LENGTH : 1}
              value={digit}
              onChange={(e) => updateDigits(idx, e.target.value)}
              onKeyDown={(e) => handleKeyDown(idx, e)}
              onPaste={handlePaste}
              className={`sprout-otp-box ${digit ? "filled" : ""}`}
              aria-label={`Digit ${idx + 1}`}
              disabled={isVerifying}
            />
          ))}
        </div>

        {errorMsg && (
          <p className="sprout-alert-error" role="alert" style={{ marginBottom: "10px" }}>
            {errorMsg}
          </p>
        )}

        {successMsg && (
          <p
            style={{
              color: "#9a6305",
              fontSize: "12px",
              fontWeight: 600,
              textAlign: "center",
              marginBottom: "10px",
            }}
          >
            {successMsg}
          </p>
        )}

        <div className="sprout-submit-row">
          <button
            type="submit"
            className="sprout-green-btn"
            disabled={isVerifying || digits.filter(Boolean).length !== CODE_LENGTH}
          >
            {isVerifying ? "Verifying code..." : "Verify & Continue"}
          </button>
        </div>

        <div className="sprout-otp-resend-row">
          {secondsLeft > 0 ? (
            <span>Resend code in 00:{String(secondsLeft).padStart(2, "0")}</span>
          ) : (
            <button
              type="button"
              className="sprout-otp-resend-btn"
              onClick={handleResend}
              disabled={isResending}
            >
              {isResending ? "Sending..." : "Resend code"}
            </button>
          )}
        </div>

        <div className="sprout-switch-box" style={{ marginTop: "14px" }}>
          <button
            type="button"
            className="sprout-switch-action"
            onClick={onBack}
          >
            ← Back to sign up
          </button>
        </div>
      </form>
      </div>
    </div>
  );
}
