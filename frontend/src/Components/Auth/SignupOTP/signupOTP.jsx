import { useEffect, useRef, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { verifyOtp, resendOtp } from "../../../API/authApi";
import cityspaceLogo from "../../../Assets/cityspace-logo.png";
import "./signupOTP.css";

const CODE_LENGTH = 6;
const RESEND_WAIT_SECONDS = 60;

export default function SignupOTP() {
  const { state } = useLocation();
  const navigate = useNavigate();
  const email =
    state?.email ||
    sessionStorage.getItem("cityspaceVendorEmail") ||
    localStorage.getItem("cityspaceVendorEmail") ||
    "";
  const [digits, setDigits] = useState(Array(CODE_LENGTH).fill(""));
  const [secondsLeft, setSecondsLeft] = useState(RESEND_WAIT_SECONDS);
  const [message, setMessage] = useState(
    state?.emailSent === false
      ? state.message || "We couldn't send the verification email. Please try again later."
      : "",
  );
  const [isError, setIsError] = useState(state?.emailSent === false);
  const [isVerifying, setIsVerifying] = useState(false);
  const [isResending, setIsResending] = useState(false);
  const inputRefs = useRef([]);
  const enteredCount = digits.filter(Boolean).length;

  useEffect(() => {
    if (!email) {
      navigate("/vendor/signup", { replace: true });
      return;
    }
    inputRefs.current[0]?.focus();
  }, [email, navigate]);

  useEffect(() => {
    if (secondsLeft <= 0) return undefined;
    const timer = setTimeout(() => setSecondsLeft((seconds) => seconds - 1), 1000);
    return () => clearTimeout(timer);
  }, [secondsLeft]);

  if (!email) return null;

  const updateDigits = (index, value) => {
    const enteredDigits = value.replace(/\D/g, "").slice(0, CODE_LENGTH - index);
    if (!enteredDigits && value) return;

    setDigits((current) =>
      current.map((digit, position) => {
        const offset = position - index;
        if (offset >= 0 && offset < enteredDigits.length) {
          return enteredDigits[offset];
        }
        return position === index && !value ? "" : digit;
      }),
    );
    setMessage("");
    setIsError(false);

    if (enteredDigits) {
      inputRefs.current[Math.min(index + enteredDigits.length, CODE_LENGTH - 1)]?.focus();
    }
  };

  const handlePaste = (event) => {
    event.preventDefault();
    updateDigits(0, event.clipboardData.getData("text"));
  };

  const handleVerify = async (event) => {
    event.preventDefault();
    if (enteredCount !== CODE_LENGTH) {
      setMessage("Enter all 6 digits to continue.");
      setIsError(true);
      return;
    }

    const verificationId =
      state?.verificationId ||
      sessionStorage.getItem("vendorVerificationId") ||
      localStorage.getItem("vendorVerificationId");

    setIsVerifying(true);
    setMessage("");
    try {
      const otpCode = digits.join("");
      await verifyOtp({ verificationId, otp: otpCode });

      sessionStorage.setItem("cityspaceVendorAuthenticated", "true");
      localStorage.setItem("cityspaceVendorAuthenticated", "true");

      const memberId =
        state?.memberId ||
        sessionStorage.getItem("memberProfileId") ||
        "vendor";
      const signupProfile = state?.signupProfile || {};

      navigate("/vendor/vendor-onboarding/kyc-details", {
        replace: true,
        state: { memberId, signupProfile },
      });
    } catch (error) {
      setMessage(
        error.message ||
          "Unable to verify the code. Please try again.",
      );
      setIsError(true);
    } finally {
      setIsVerifying(false);
    }
  };

  const handleResend = async () => {
    const verificationId =
      state?.verificationId ||
      sessionStorage.getItem("vendorVerificationId") ||
      localStorage.getItem("vendorVerificationId");

    setIsResending(true);
    setMessage("");
    try {
      const response = await resendOtp({ verificationId });
      setDigits(Array(CODE_LENGTH).fill(""));
      setSecondsLeft(RESEND_WAIT_SECONDS);
      setMessage(
        response.emailSent === false
          ? response.message || "The verification email could not be sent. Please try again later."
          : response.message || "A new verification code has been sent to your email.",
      );
      setIsError(response.emailSent === false);
      inputRefs.current[0]?.focus();
    } catch (error) {
      setMessage(
        error.message ||
          "Unable to resend the code. Please try again.",
      );
      setIsError(true);
    } finally {
      setIsResending(false);
    }
  };

  return (
    <main className="signup-otp-page">
      <div className="signup-otp-scene" aria-hidden="true">
        <span className="signup-otp-orb signup-otp-orb--one" />
        <span className="signup-otp-orb signup-otp-orb--two" />
        <span className="signup-otp-spark signup-otp-spark--one" />
        <span className="signup-otp-spark signup-otp-spark--two" />
        <svg className="signup-otp-route" viewBox="0 0 1200 800">
          <path d="M-20 560C190 560 160 270 390 270s200 300 420 300 210-350 430-350" />
        </svg>
      </div>

      <section className="signup-otp-card">
        <div className="signup-otp-brand-badge">
          <img src={cityspaceLogo} alt="CitySpace" className="signup-otp-brand-img" />
        </div>
        <div className="signup-otp-icon" aria-hidden="true">
          <svg viewBox="0 0 48 48">
            <path d="M8 13h32v23H8zM8 14l16 13 16-13" />
            <path d="m31 32 4 4 8-9" />
          </svg>
        </div>
        <p className="signup-otp-eyebrow">ACCOUNT VERIFICATION</p>
        <h1>Verify your email</h1>
        <p className="signup-otp-description">
          Enter the verification code sent to <strong>{email}</strong>.
        </p>

        <form onSubmit={handleVerify}>
          <label className="signup-otp-label" htmlFor="signup-otp-0">
            Verification code
          </label>
          <div className="signup-otp-inputs">
            {digits.map((digit, index) => (
              <input
                key={index}
                id={index === 0 ? "signup-otp-0" : undefined}
                ref={(element) => {
                  inputRefs.current[index] = element;
                }}
                type="text"
                inputMode="numeric"
                autoComplete={index === 0 ? "one-time-code" : "off"}
                maxLength={index === 0 ? CODE_LENGTH : 1}
                value={digit}
                onChange={(event) => updateDigits(index, event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === "Backspace" && !digits[index] && index > 0) {
                    inputRefs.current[index - 1]?.focus();
                  }
                }}
                onPaste={handlePaste}
                aria-label={`Verification digit ${index + 1}`}
              />
            ))}
          </div>

          <div
            className="signup-otp-progress"
            role="progressbar"
            aria-label="Verification code progress"
            aria-valuemin={0}
            aria-valuemax={CODE_LENGTH}
            aria-valuenow={enteredCount}
          >
            {digits.map((digit, index) => (
              <span className={digit ? "is-filled" : ""} key={index} />
            ))}
            <span className="signup-otp-progress-label">
              {enteredCount} of {CODE_LENGTH} digits
            </span>
          </div>

          {message && (
            <p
              className={`signup-otp-message${isError ? " is-error" : ""}`}
              role={isError ? "alert" : "status"}
            >
              {message}
            </p>
          )}

          <button className="signup-otp-submit" type="submit" disabled={isVerifying}>
            {isVerifying ? "Verifying..." : "Verify & Continue"}
            <span aria-hidden="true">→</span>
          </button>
        </form>

        <div className="signup-otp-resend">
          {secondsLeft > 0 ? (
            <span>Resend code in 00:{String(secondsLeft).padStart(2, "0")}</span>
          ) : (
            <button type="button" onClick={handleResend} disabled={isResending}>
              {isResending ? "Sending..." : "Resend code"}
            </button>
          )}
        </div>

        <button
          className="signup-otp-back"
          type="button"
          onClick={() => navigate("/vendor/signup")}
        >
          Back to registration
        </button>
      </section>
    </main>
  );
}
