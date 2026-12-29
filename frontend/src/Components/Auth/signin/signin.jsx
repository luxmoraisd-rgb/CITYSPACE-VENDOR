import { useState } from "react";
import SignInCard from "./signincard";
import PasswordRecovery from "./PasswordRecovery";
import OtpCard from "./OtpCard";
import sproutBackdrop from "../../../Assets/signin bg.png";
import {
  getPasswordRules,
  validateEmail,
  validateUsername,
  validateMobileNumber,
} from "../../../API/authValidation";
import { loginVendor, registerVendor } from "../../../API/authApi";
import "./signin.css";

const SignIn = ({
  initialMode = "signin",
  onContinue,
  onSignUp,
  onGoogleSuccess,
  onOtpSuccess,
}) => {
  const [mode, setMode] = useState(initialMode);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [username, setUsername] = useState("");
  const [usernameInputError, setUsernameInputError] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [countryCode, setCountryCode] = useState("+91");
  const [mobileNumber, setMobileNumber] = useState("");
  const [otpData, setOtpData] = useState(null);
  const [errors, setErrors] = useState({});
  const [requestError, setRequestError] = useState("");
  const [touched, setTouched] = useState({});
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isRecoveringPassword, setIsRecoveringPassword] = useState(false);

  const passwordRules = getPasswordRules(password);

  const handleModeChange = (newMode) => {
    setIsRecoveringPassword(false);
    setMode(newMode);
    setErrors({});
    setRequestError("");
    setTouched({});
    setUsernameInputError("");
  };

  const handleEmailChange = (value) => {
    setEmail(value);
    if (touched.email) {
      setErrors((prev) => ({ ...prev, email: validateEmail(value) }));
    }
  };

  const handleMobileNumberChange = (value) => {
    setMobileNumber(value);
    if (touched.mobileNumber) {
      setErrors((prev) => ({
        ...prev,
        mobileNumber: validateMobileNumber(value, countryCode),
      }));
    }
  };

  const handleCountryCodeChange = (code) => {
    setCountryCode(code);
    if (touched.mobileNumber && mobileNumber) {
      setErrors((prev) => ({
        ...prev,
        mobileNumber: validateMobileNumber(mobileNumber, code),
      }));
    }
  };

  const handlePasswordChange = (value) => {
    setPassword(value);
    if (touched.password) {
      setErrors((prev) => ({
        ...prev,
        password:
          mode === "signin"
            ? !value ? "Enter your password." : ""
            : getPasswordRules(value).some((rule) => !rule.valid)
              ? "Enter a valid password to continue."
              : "",
      }));
    }
    if (touched.confirmPassword && mode === "signup") {
      setErrors((prev) => ({
        ...prev,
        confirmPassword: confirmPassword && value !== confirmPassword ? "Passwords do not match." : "",
      }));
    }
  };

  const handleUsernameChange = (value) => {
    const sanitizedValue = value.replace(/[^a-zA-Z0-9_]/g, "");
    const rejectedCharacters = sanitizedValue !== value;
    setUsername(sanitizedValue);
    setUsernameInputError(rejectedCharacters ? validateUsername(value) : "");
    if (rejectedCharacters) {
      setTouched((prev) => ({ ...prev, username: true }));
    }
    if (touched.username) {
      setErrors((prev) => ({
        ...prev,
        username: rejectedCharacters
          ? validateUsername(value)
          : validateUsername(sanitizedValue),
      }));
    }
  };

  const handleConfirmPasswordChange = (value) => {
    setConfirmPassword(value);
    if (touched.confirmPassword) {
      setErrors((prev) => ({
        ...prev,
        confirmPassword: value !== password ? "Passwords do not match." : "",
      }));
    }
  };

  const handleBlur = (field) => {
    setTouched((prev) => ({ ...prev, [field]: true }));
    setErrors((prev) => {
      const next = { ...prev };
      if (field === "email") next.email = validateEmail(email);
      if (field === "password") {
        next.password =
          mode === "signin"
            ? !password ? "Enter your password." : ""
            : passwordRules.some((rule) => !rule.valid)
              ? "Enter a valid password to continue."
              : "";
      }
      if (field === "username") {
        next.username = usernameInputError || validateUsername(username);
      }
      if (field === "mobileNumber") {
        next.mobileNumber = validateMobileNumber(mobileNumber, countryCode);
      }
      if (field === "confirmPassword") {
        next.confirmPassword = confirmPassword !== password ? "Passwords do not match." : "";
      }
      return next;
    });
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setRequestError("");

    if (mode === "signin") {
      setTouched({ email: true, password: true });
      const emailError = validateEmail(email);
      const passwordError = !password ? "Enter your password." : "";

      setErrors({ email: emailError, password: passwordError });
      if (emailError || passwordError || isSubmitting) return;

      setIsSubmitting(true);
      try {
        if (onContinue) {
          const res = await onContinue({ email: email.trim(), password, accountType: "vendor" });
          if (res?.needOtp) {
            setOtpData(res);
            setMode("otp");
            setRequestError("");
            return;
          }
        } else {
          await loginVendor({ email: email.trim(), password });
        }
      } catch (error) {
        if (error.message && error.message.toLowerCase().includes("verify your email")) {
          const storedVid =
            sessionStorage.getItem("vendorVerificationId") ||
            localStorage.getItem("vendorVerificationId") ||
            "";
          setOtpData({ email: email.trim(), verificationId: storedVid });
          setMode("otp");
          setRequestError("");
          return;
        }
        setRequestError(
          error.message || "Unable to sign in. Please check your details and try again.",
        );
      } finally {
        setIsSubmitting(false);
      }
    } else {
      setTouched({
        username: true,
        email: true,
        mobileNumber: true,
        password: true,
        confirmPassword: true,
      });
      const usernameError = usernameInputError || validateUsername(username);
      const emailError = validateEmail(email);
      const mobileError = validateMobileNumber(mobileNumber, countryCode);
      const passwordError = passwordRules.some((rule) => !rule.valid)
        ? "Enter a valid password to continue."
        : "";
      const confirmError = !confirmPassword
        ? "Confirm your password."
        : confirmPassword !== password
          ? "Passwords do not match."
          : "";

      setErrors({
        username: usernameError,
        email: emailError,
        mobileNumber: mobileError,
        password: passwordError,
        confirmPassword: confirmError,
      });

      if (
        usernameError ||
        emailError ||
        mobileError ||
        passwordError ||
        confirmError ||
        isSubmitting
      ) {
        return;
      }

      setIsSubmitting(true);
      const cleanMobile = (mobileNumber || "").replace(/\D/g, "");
      try {
        if (onSignUp) {
          const res = await onSignUp({
            username: username.trim(),
            email: email.trim(),
            password,
            confirmPassword,
            mobileNumber: cleanMobile,
            countryCode,
          });
          if (res?.needOtp || res?.verificationId) {
            setOtpData(res);
            setMode("otp");
            setRequestError("");
            return;
          }
        } else if (onContinue) {
          await onContinue({
            email: email.trim(),
            password,
            username: username.trim(),
            confirmPassword,
            mobileNumber: cleanMobile,
            countryCode,
          });
        } else {
          const res = await registerVendor({
            username: username.trim(),
            email: email.trim(),
            password,
            confirmPassword,
            mobileNumber: cleanMobile,
            countryCode,
          });
          if (res?.verificationId) {
            setOtpData({
              email: email.trim(),
              username: username.trim(),
              verificationId: res.verificationId,
            });
            setMode("otp");
            setRequestError("");
            return;
          }
        }
      } catch (error) {
        setRequestError(
          error.message || "Unable to create your account. Please try again.",
        );
      } finally {
        setIsSubmitting(false);
      }
    }
  };

  return (
    <main className="signin-page sprout-theme">
      <div
        className="sprout-bg-layer"
        style={{ backgroundImage: `url(${sproutBackdrop})` }}
        aria-hidden="true"
      />
      <div className="sprout-scene-overlay"></div>

      <div className="sprout-main-container">
        {/* Left Side: Warm Cream Auth Card */}
        <section className="sprout-right-section">
          {mode === "otp" ? (
            <OtpCard
              email={otpData?.email || email}
              verificationId={otpData?.verificationId}
              emailSent={otpData?.emailSent}
              message={otpData?.message}
              loginOtp={otpData?.loginOtp}
              resendAvailableAt={otpData?.resendAvailableAt}
              onVerificationSuccess={(verificationResult) => {
                if (onOtpSuccess) {
                  onOtpSuccess({
                    ...(otpData || { email: email.trim(), username: username.trim() }),
                    ...verificationResult,
                  });
                }
              }}
              onBack={() => handleModeChange(otpData?.loginOtp ? "signin" : "signup")}
            />
          ) : isRecoveringPassword ? (
            <PasswordRecovery
              initialEmail={email}
              onBackToSignIn={(recoveryEmail) => {
                if (recoveryEmail) setEmail(recoveryEmail);
                setIsRecoveringPassword(false);
              }}
            />
          ) : (
            <SignInCard
              mode={mode}
              setMode={handleModeChange}
              email={email}
              password={password}
              username={username}
              confirmPassword={confirmPassword}
              countryCode={countryCode}
              mobileNumber={mobileNumber}
              setEmail={handleEmailChange}
              setPassword={handlePasswordChange}
              setUsername={handleUsernameChange}
              setConfirmPassword={handleConfirmPasswordChange}
              setCountryCode={handleCountryCodeChange}
              setMobileNumber={handleMobileNumberChange}
              errors={errors}
              touched={touched}
              requestError={requestError}
              isSubmitting={isSubmitting}
              onBlur={handleBlur}
              handleSubmit={handleSubmit}
              onForgotPassword={() => {
                setRequestError("");
                setIsRecoveringPassword(true);
              }}
              onGoogleSuccess={onGoogleSuccess}
              onGoogleError={(msg) => setRequestError(msg)}
            />
          )}
        </section>

        {/* Right Side: intentionally empty — background image scenery */}
        <section className="sprout-left-section" aria-hidden="true" />
      </div>
    </main>
  );
};

export default SignIn;

