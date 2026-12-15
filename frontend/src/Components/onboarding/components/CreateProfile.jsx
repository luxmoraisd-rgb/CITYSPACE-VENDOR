import { useEffect, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { createUserProfile, findProfileByVendorId, getUserProfile } from "../onboardingApi";

const readStoredSignupProfile = () => {
  try {
    const storedProfile = sessionStorage.getItem("signupProfile");
    return storedProfile ? JSON.parse(storedProfile) : null;
  } catch (error) {
    console.error("Unable to read stored signup profile:", error);
    return null;
  }
};

const CreateProfile = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const [signupProfile] = useState(
    () => location.state?.signupProfile || readStoredSignupProfile(),
  );

  useEffect(() => {
    let active = true;

    const continueOnboarding = () => {
      try {
        const memberId =
          location.state?.memberId || sessionStorage.getItem("memberProfileId");

        if (memberId && !signupProfile) {
          const profile = getUserProfile(memberId);
          if (profile && active) {
            navigate("/vendor/vendor-onboarding/kyc-details", {
              replace: true,
              state: { memberId },
            });
            return;
          }
        }

        const vendorId = signupProfile?.vendorId || sessionStorage.getItem("cityspaceVendorName") || "vendor";
        const email = signupProfile?.email || sessionStorage.getItem("cityspaceVendorEmail") || "vendor@example.com";

        let savedProfile = findProfileByVendorId(vendorId, email);
        if (!savedProfile) {
          savedProfile = createUserProfile({
            id: memberId || "mem_" + Date.now().toString(36),
            createProfile: {
              firstName: signupProfile?.firstName || vendorId,
              lastName: signupProfile?.lastName || "",
              email: email,
              emailVerified: false,
              vendorId: vendorId,
            },
          });
        }

        sessionStorage.setItem("memberProfileId", savedProfile.id);
        sessionStorage.setItem("signupProfile", JSON.stringify(signupProfile || { vendorId, email }));

        if (active) {
          navigate("/vendor/vendor-onboarding/kyc-details", {
            replace: true,
            state: { memberId: savedProfile.id },
          });
        }
      } catch (error) {
        console.error("Unable to start onboarding:", error);
        if (active) {
          navigate("/vendor/vendor-onboarding/kyc-details", { replace: true });
        }
      }
    };

    continueOnboarding();

    return () => {
      active = false;
    };
  }, [location.state, navigate, signupProfile]);

  return null;
};

export default CreateProfile;
