import { useCallback, useEffect, useRef, useState } from "react";
import Swal from "sweetalert2";
import { loginWithGoogle } from "../../../API/authApi";

const SocialButtons = ({ onGoogleSuccess, onGoogleError, disabled = false }) => {
  const [loading, setLoading] = useState(false);
  const hiddenBtnRef = useRef(null);
  const onGoogleSuccessRef = useRef(onGoogleSuccess);
  const onGoogleErrorRef = useRef(onGoogleError);
  const initializedClientIdRef = useRef("");

  useEffect(() => {
    onGoogleSuccessRef.current = onGoogleSuccess;
    onGoogleErrorRef.current = onGoogleError;
  }, [onGoogleSuccess, onGoogleError]);

  const getClientId = () => {
    return (
      import.meta.env.VITE_GOOGLE_CLIENT_ID ||
      localStorage.getItem("cityspace_google_client_id") ||
      "436813139322-7305f7pj7frdbtl3f6tl96bn2aeu97ak.apps.googleusercontent.com"
    ).trim();
  };

  const handleCredentialResponse = useCallback(async (response) => {
    if (!response || !response.credential) {
      const msg = "No credential received from Google.";
      if (onGoogleErrorRef.current) onGoogleErrorRef.current(msg);
      return;
    }

    setLoading(true);
    try {
      const data = await loginWithGoogle(response.credential);
      if (onGoogleSuccessRef.current) {
        await onGoogleSuccessRef.current(data);
      }
    } catch (err) {
      const msg =
        err.message ||
        "Failed to authenticate with Google. Please ensure your backend is running.";
      if (onGoogleErrorRef.current) {
        onGoogleErrorRef.current(msg);
      } else {
        Swal.fire({
          icon: "error",
          title: "Google Sign-In Error",
          text: msg,
          confirmButtonColor: "#b4770b",
        });
      }
    } finally {
      setLoading(false);
    }
  }, []);

  const initGoogleClient = useCallback(
    (clientId, force = false) => {
      if (!window.google?.accounts?.id || !clientId) return false;
      if (!force && initializedClientIdRef.current === clientId) return true;

      try {
        window.google.accounts.id.initialize({
          client_id: clientId,
          callback: handleCredentialResponse,
          auto_select: false,
          cancel_on_tap_outside: true,
        });
        initializedClientIdRef.current = clientId;

        if (hiddenBtnRef.current) {
          hiddenBtnRef.current.innerHTML = "";
          window.google.accounts.id.renderButton(hiddenBtnRef.current, {
            theme: "outline",
            size: "large",
            type: "standard",
            width: 320,
          });
        }
        return true;
      } catch (e) {
        console.warn("Failed to initialize Google Identity Services:", e);
        return false;
      }
    },
    [handleCredentialResponse],
  );

  useEffect(() => {
    const clientId = getClientId();
    if (!clientId) return;

    if (window.google?.accounts?.id) {
      initGoogleClient(clientId);
      return;
    }

    const interval = setInterval(() => {
      if (window.google?.accounts?.id) {
        initGoogleClient(clientId);
        clearInterval(interval);
      }
    }, 200);

    const timeout = setTimeout(() => clearInterval(interval), 6000);
    return () => {
      clearInterval(interval);
      clearTimeout(timeout);
    };
  }, [initGoogleClient]);

  const promptForClientIdOrToken = async () => {
    const { value: formValues } = await Swal.fire({
      title: "Google Sign-In Configuration",
      html: `
        <div style="text-align: left; font-size: 13px; color: #4b5563; line-height: 1.5;">
          <p style="margin-bottom: 8px;">
            The backend Google endpoint is available at <code>/api/vendor/auth/google-login</code>.
          </p>
          <label style="display: block; font-weight: 600; margin-bottom: 4px; color: #111827;">
            Google Client ID:
          </label>
          <input
            id="swal-google-client-id"
            class="swal2-input"
            style="width: 100%; box-sizing: border-box; margin: 0 0 12px 0; font-size: 13px;"
            placeholder="e.g. 123456789-xyz.apps.googleusercontent.com"
            value="${getClientId()}"
          />
          <div style="margin: 8px 0; font-weight: 600; text-align: center; color: #9ca3af;">— OR TEST DIRECTLY —</div>
          <label style="display: block; font-weight: 600; margin-bottom: 4px; color: #111827;">
            Paste Google ID Token:
          </label>
          <textarea
            id="swal-google-id-token"
            class="swal2-textarea"
            style="width: 100%; box-sizing: border-box; margin: 0; font-size: 12px; height: 70px;"
            placeholder="Paste raw Google ID Token JWT (from Google OAuth Playground or Postman)..."
          ></textarea>
        </div>
      `,
      showCancelButton: true,
      confirmButtonText: "Connect & Continue",
      cancelButtonText: "Cancel",
      confirmButtonColor: "#b4770b",
      focusConfirm: false,
      preConfirm: () => {
        const clientId = document.getElementById("swal-google-client-id")?.value?.trim();
        const idToken = document.getElementById("swal-google-id-token")?.value?.trim();
        if (!clientId && !idToken) {
          Swal.showValidationMessage("Please enter either a Google Client ID or an ID Token.");
          return false;
        }
        return { clientId, idToken };
      },
    });

    if (!formValues) return;

    if (formValues.idToken) {
      // Test direct token login with backend
      await handleCredentialResponse({ credential: formValues.idToken });
      return;
    }

    if (formValues.clientId) {
      localStorage.setItem("cityspace_google_client_id", formValues.clientId);
      const initialized = initGoogleClient(formValues.clientId);
      if (initialized && window.google?.accounts?.id) {
        window.google.accounts.id.prompt((notification) => {
          if (notification.isNotDisplayed() || notification.isSkippedMoment()) {
            // Trigger rendered button click if available
            const renderedBtn = hiddenBtnRef.current?.querySelector("div[role=button]");
            if (renderedBtn) {
              renderedBtn.click();
            }
          }
        });
      }
    }
  };

  const handleGoogleClick = () => {
    if (loading || disabled) return;

    const clientId = getClientId();
    if (!clientId) {
      promptForClientIdOrToken();
      return;
    }

    if (!window.google?.accounts?.id) {
      Swal.fire({
        icon: "warning",
        title: "Google Services Loading",
        text: "Google Identity Services script is still loading. Please check your internet connection or try again in a moment.",
        confirmButtonColor: "#b4770b",
      });
      return;
    }

    initGoogleClient(clientId);

    // Try One-Tap prompt first
    window.google.accounts.id.prompt((notification) => {
      if (notification.isNotDisplayed() || notification.isSkippedMoment()) {
        // Fallback: Click the rendered GIS button if prompt is skipped or blocked
        const renderedBtn = hiddenBtnRef.current?.querySelector("div[role=button]");
        if (renderedBtn) {
          renderedBtn.click();
        } else {
          // If neither works, allow re-checking or updating client ID / testing token
          promptForClientIdOrToken();
        }
      }
    });
  };

  return (
    <div className="sprout-social-wrap">
      {/* Hidden container where GIS renders the official iframe button as fallback */}
      <div
        ref={hiddenBtnRef}
        style={{ display: "none" }}
        aria-hidden="true"
      />

      <button
        type="button"
        className="sprout-google-btn"
        onClick={handleGoogleClick}
        disabled={loading || disabled}
        aria-label="Continue with Google"
      >
        <svg className="google-icon-svg" viewBox="0 0 48 48" aria-hidden="true">
          <path fill="#4285F4" d="M43.6 24.5c0-1.4-.1-2.8-.4-4.1H24v7.8h11a9.4 9.4 0 0 1-4.1 6.2v5.1h6.6c3.9-3.6 6.1-8.8 6.1-15Z" />
          <path fill="#34A853" d="M24 44c5.5 0 10.1-1.8 13.5-4.9l-6.6-5.1c-1.8 1.2-4.1 2-6.9 2-5.3 0-9.8-3.6-11.4-8.4H5.8v5.3A20 20 0 0 0 24 44Z" />
          <path fill="#FBBC05" d="M12.6 27.6a12 12 0 0 1 0-7.2v-5.3H5.8a20 20 0 0 0 0 17.8l6.8-5.3Z" />
          <path fill="#EA4335" d="M24 12c3 0 5.7 1 7.8 3.1l5.8-5.8A19.4 19.4 0 0 0 24 4 20 20 0 0 0 5.8 15.1l6.8 5.3C14.2 15.6 18.7 12 24 12Z" />
        </svg>
        <span>{loading ? "Connecting to Google..." : "Continue with Google"}</span>
      </button>
    </div>
  );
};

export default SocialButtons;
