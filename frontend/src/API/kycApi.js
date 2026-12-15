import axiosClient from "./axiosClient";

export const kycClient = axiosClient;

const getAuthDiagnostic = () => {
  const token =
    sessionStorage.getItem("cityspaceAccessToken") ||
    localStorage.getItem("cityspaceAccessToken") ||
    sessionStorage.getItem("token") ||
    localStorage.getItem("token");

  if (!token) {
    return "No auth token found in this browser session. Please sign in again at /signin and retry.";
  }

  try {
    const parts = token.split(".");
    if (parts.length === 3) {
      const base64 = parts[1].replace(/-/g, "+").replace(/_/g, "/");
      const payload = JSON.parse(atob(base64));
      if (payload?.exp && Date.now() >= payload.exp * 1000) {
        return "Your session token has expired. Please sign in again at /signin and retry.";
      }
    }
  } catch {
    // Ignore decode issues and fall back to generic guidance
  }

  return "A token was sent, so please restart the Spring Boot backend server (to load the updated JwtFilter) or sign in again at /signin.";
};

export const getKycErrorMessage = (error, fallback = "Operation failed. Please try again.") => {
  const status = error.response?.status;
  if (error.response?.data) {
    const data = error.response.data;
    if (typeof data === "string" && data.trim()) {
      if ((status === 401 || status === 403) && /^forbidden$/i.test(data.trim())) {
        return `Access denied (${status}). ${getAuthDiagnostic()}`;
      }
      return data;
    }
    if (data.message && String(data.message).trim()) {
      const msg = String(data.message).trim();
      if ((status === 401 || status === 403) && /^forbidden$/i.test(msg)) {
        return `Access denied (${status}). ${getAuthDiagnostic()}`;
      }
      return msg;
    }
    if (data.error) {
      if ((status === 401 || status === 403) && /^forbidden$/i.test(String(data.error).trim())) {
        return `Access denied (${status}). ${getAuthDiagnostic()}`;
      }
      return data.error;
    }
    if (Array.isArray(data.errors) && data.errors.length > 0) {
      return data.errors.map((e) => e.defaultMessage || e.message).join(", ");
    }
    if (typeof data === "object") {
      const messages = Object.values(data).filter(
        (v) => typeof v === "string" && v.length > 0,
      );
      if (messages.length > 0) return messages.join(". ");
    }
  }
  if (status === 401 || status === 403) {
    return `Access denied (${status}). ${getAuthDiagnostic()}`;
  }
  if (error.message) return error.message;
  return fallback;
};


export const formatDobForBackend = (dateString) => {
  if (!dateString) return "";
  const trimmed = String(dateString).trim();
  if (/^\d{4}-\d{2}-\d{2}$/.test(trimmed)) {
    const [year, month, day] = trimmed.split("-");
    return `${day}-${month}-${year}`;
  }
  return trimmed;
};


export async function submitVendorKyc({
  vendorId,
  aadhaarNumber,
  aadhaarName,
  dateOfBirth,
  panNumber,
  panName,
  aadhaarFrontFile,
  aadhaarBackFile,
  panFile,
}) {
  const formData = new FormData();
  formData.append("vendorId", (vendorId || "").trim());
  formData.append("aadhaarNumber", (aadhaarNumber || "").toString().replace(/\s+/g, "").trim());
  formData.append("aadhaarName", (aadhaarName || "").trim());
  formData.append("dateOfBirth", formatDobForBackend(dateOfBirth));
  formData.append("panNumber", (panNumber || "").trim().toUpperCase());
  formData.append("panName", (panName || "").trim());

  if (aadhaarFrontFile) {
    formData.append("aadhaarFront", aadhaarFrontFile);
  }
  if (aadhaarBackFile) {
    formData.append("aadhaarBack", aadhaarBackFile);
  }
  if (panFile) {
    formData.append("panDocument", panFile);
  }

  try {
    const response = await kycClient.post("/api/vendors/kyc", formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    });
    return response.data;
  } catch (error) {
    const cleanMessage = getKycErrorMessage(error, "KYC submission failed.");
    const customError = new Error(cleanMessage, { cause: error });
    customError.response = error.response;
    throw customError;
  }
}


const getStoredVendorId = () =>
  sessionStorage.getItem("cityspaceVendorId") ||
  localStorage.getItem("cityspaceVendorId") ||
  sessionStorage.getItem("memberProfileId") ||
  localStorage.getItem("memberProfileId") ||
  "";

export async function submitVendorGst({
  vendorId = getStoredVendorId(),
  gstNumber,
  legalName,
  businessType,
  registrationNumber,
  businessAddress,
  gstCertificateFile,
}) {
  const formData = new FormData();
  formData.append("vendorId", vendorId);
  formData.append("gstNumber", (gstNumber || "").trim().toUpperCase());
  formData.append("legalName", (legalName || "").trim());
  formData.append("businessType", (businessType || "").trim());
  formData.append("registrationNumber", (registrationNumber || "").trim());
  formData.append("businessAddress", (businessAddress || "").trim());

  if (gstCertificateFile) {
    formData.append("gstCertificate", gstCertificateFile);
  }

  try {
    const response = await kycClient.post("/api/vendors/gst", formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    });
    return response.data;
  } catch (error) {
    const cleanMessage = getKycErrorMessage(error, "GST details submission failed.");
    const customError = new Error(cleanMessage, { cause: error });
    customError.response = error.response;
    throw customError;
  }
}


export async function submitVendorBank({
  vendorId = getStoredVendorId(),
  accountNumber,
  accountHolderName,
  bankName,
  ifscCode,
  branchAddress,
  bankDocumentFile,
}) {
  const formData = new FormData();
  formData.append("vendorId", vendorId);
  formData.append("accountNumber", (accountNumber || "").toString().trim());
  formData.append("accountHolderName", (accountHolderName || "").trim());
  formData.append("bankName", (bankName || "").trim());
  formData.append("ifscCode", (ifscCode || "").trim().toUpperCase());
  formData.append("branchAddress", (branchAddress || "").trim());

  if (bankDocumentFile) {
    formData.append("bankDocument", bankDocumentFile);
  }

  try {
    const response = await kycClient.post("/api/vendors/bank", formData, {
      headers: {
        "Content-Type": "multipart/form-data",
      },
    });
    return response.data;
  } catch (error) {
    const cleanMessage = getKycErrorMessage(error, "Bank details submission failed.");
    const customError = new Error(cleanMessage, { cause: error });
    customError.response = error.response;
    throw customError;
  }
}


export async function getVendorProfileSummary(vendorId = getStoredVendorId()) {
  try {
    if (!vendorId) throw new Error("Vendor ID is required to fetch profile summary.");
    const response = await kycClient.get("/api/vendors/profile/summary", { params: { vendorId } });
    return response.data;
  } catch (error) {
    const cleanMessage = getKycErrorMessage(error, "Failed to fetch profile summary.");
    const customError = new Error(cleanMessage, { cause: error });
    customError.response = error.response;
    throw customError;
  }
}
