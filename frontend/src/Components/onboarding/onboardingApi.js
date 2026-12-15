const PROFILE_KEY_PREFIX = "cityspace_userProfile_";
const PROFILES_INDEX_KEY = "cityspace_userProfiles_all";

function getAllProfiles() {
  try {
    const raw = localStorage.getItem(PROFILES_INDEX_KEY) || sessionStorage.getItem(PROFILES_INDEX_KEY);
    const parsed = raw ? JSON.parse(raw) : [];
    return Array.isArray(parsed) ? parsed.filter(Boolean) : [];
  } catch {
    return [];
  }
}

function saveAllProfiles(profiles) {
  try {
    const validProfiles = Array.isArray(profiles) ? profiles.filter(Boolean) : [];
    localStorage.setItem(PROFILES_INDEX_KEY, JSON.stringify(validProfiles));
    sessionStorage.setItem(PROFILES_INDEX_KEY, JSON.stringify(validProfiles));
  } catch (e) {
    console.error("Failed to save profiles index", e);
  }
}

export function getUserProfile(memberId) {
  try {
    if (!memberId) return null;
    const raw =
      sessionStorage.getItem(PROFILE_KEY_PREFIX + memberId) ||
      localStorage.getItem(PROFILE_KEY_PREFIX + memberId);
    if (raw) {
      return JSON.parse(raw);
    }
    const all = getAllProfiles();
    const found = all.find((p) => p && String(p.id) === String(memberId));
    if (found) return found;

    // Search direct keys if index missed it
    for (const storage of [sessionStorage, localStorage]) {
      try {
        const val = storage.getItem(PROFILE_KEY_PREFIX + memberId);
        if (val) return JSON.parse(val);
      } catch {}
    }
  } catch (e) {
    console.error("Failed to read user profile", e);
  }
  return null;
}

export function saveUserProfile(memberId, patchOrData) {
  try {
    if (!memberId) return patchOrData;
    const existing = getUserProfile(memberId) || { id: memberId };
    const updated = {
      ...existing,
      ...patchOrData,
      id: memberId,
    };
    try {
      localStorage.setItem(PROFILE_KEY_PREFIX + memberId, JSON.stringify(updated));
    } catch {}
    try {
      sessionStorage.setItem(PROFILE_KEY_PREFIX + memberId, JSON.stringify(updated));
    } catch {}

    const all = getAllProfiles();
    const idx = all.findIndex((p) => p && String(p.id) === String(memberId));
    if (idx >= 0) {
      all[idx] = updated;
    } else {
      all.push(updated);
    }
    saveAllProfiles(all);
    return updated;
  } catch (e) {
    console.error("Failed to save user profile", e);
    return patchOrData;
  }
}

export function createUserProfile(initialData = {}) {
  const memberId = initialData.id || "mem_" + Date.now().toString(36);
  const profile = {
    id: memberId,
    createProfile: initialData.createProfile || {
      firstName: "",
      lastName: "",
      email: "",
      emailVerified: false,
      vendorId: "",
    },
    kycDetails: initialData.kycDetails || {
      aadhaar: {
        aadhaarNumber: "",
        name: "",
        dateOfBirth: "",
        document: "",
        backDocument: "",
      },
      pan: {
        panNumber: "",
        name: "",
        document: "",
      },
    },
    gstDetails: initialData.gstDetails || {
      gstNumber: "",
      legalName: "",
      businessType: "",
      otherBusinessType: "",
      registrationNumber: "",
      businessAddress: "",
      document: "",
    },
    bankDetails: initialData.bankDetails || {
      bankName: "",
      accountNumber: "",
      holderName: "",
      ifscCode: "",
      branchAddress: "",
      document: "",
    },
    agreement: initialData.agreement || { accepted: false },
    profileSubmitted: false,
  };
  return saveUserProfile(memberId, profile);
}

export function findProfileByVendorId(vendorId, email) {
  const all = getAllProfiles();
  const normEmail = email ? String(email).trim().toLowerCase() : "";
  const normVendor = vendorId ? String(vendorId).trim().toLowerCase() : "";
  const matches = (p) => {
    if (!p) return false;
    const pEmail = p.createProfile?.email ? String(p.createProfile.email).trim().toLowerCase() : "";
    const pVendor = p.createProfile?.vendorId ? String(p.createProfile.vendorId).trim().toLowerCase() : "";
    const pId = p.id ? String(p.id).trim().toLowerCase() : "";
    if (normEmail && pEmail && pEmail === normEmail) return true;
    if (normVendor && pVendor && pVendor === normVendor) return true;
    if (normVendor && pId && pId === normVendor) return true;
    return false;
  };
  const found = all.find(matches);
  if (found) return found;

  for (const storage of [sessionStorage, localStorage]) {
    try {
      for (let i = 0; i < storage.length; i++) {
        const key = storage.key(i);
        if (key && key.startsWith(PROFILE_KEY_PREFIX)) {
          const val = storage.getItem(key);
          if (val) {
            const p = JSON.parse(val);
            if (matches(p)) return p;
          }
        }
      }
    } catch {}
  }
  return null;
}

export function findProfileByEmail(email) {
  if (!email) return null;
  const target = String(email).trim().toLowerCase();
  const all = getAllProfiles();
  const matches = (p) => {
    if (!p) return false;
    const pEmail = p.createProfile?.email ? String(p.createProfile.email).trim().toLowerCase() : "";
    return pEmail === target;
  };
  const found = all.find(matches);
  if (found) return found;

  for (const storage of [sessionStorage, localStorage]) {
    try {
      for (let i = 0; i < storage.length; i++) {
        const key = storage.key(i);
        if (key && key.startsWith(PROFILE_KEY_PREFIX)) {
          const val = storage.getItem(key);
          if (val) {
            const p = JSON.parse(val);
            if (matches(p)) return p;
          }
        }
      }
    } catch {}
  }
  return null;
}

export function isVendorOnboarded(email) {
  if (!email) return false;
  const normEmail = String(email).trim().toLowerCase();

  // 1. Direct local storage key per email
  if (localStorage.getItem(`cityspace_onboarded_${normEmail}`) === "true") {
    return true;
  }

  // 2. Profile submission flag in profile index
  const profile = findProfileByEmail(normEmail);
  if (profile && profile.profileSubmitted) {
    return true;
  }

  return false;
}

export function markVendorOnboarded(email) {
  if (email) {
    const normEmail = String(email).trim().toLowerCase();
    localStorage.setItem(`cityspace_onboarded_${normEmail}`, "true");
  }
  localStorage.setItem("cityspaceVendorOnboarded", "true");
  try {
    sessionStorage.setItem("cityspaceVendorOnboarded", "true");
  } catch {}
}

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || import.meta.env.VITE_API_URL || "http://localhost:8081";

export {
  submitVendorKyc,
  submitVendorGst,
  submitVendorBank,
  getVendorProfileSummary,
  getKycErrorMessage,
  kycClient,
} from "../../API/kycApi.js";

