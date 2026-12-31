export const MAX_DOCUMENT_SIZE = 2 * 1024 * 1024;
export const DOCUMENT_ACCEPT = ".pdf,.jpg,.jpeg,.png";
export const DOCUMENT_FORMATS_LABEL = "Accepted formats: PDF, JPG, JPEG, PNG. Maximum size: 2 MB.";

export const normalizeAadhaarNumber = (value) =>
  String(value || "").replace(/\D/g, "").slice(0, 12);

export const formatAadhaarNumber = (value) =>
  normalizeAadhaarNumber(value).replace(/(\d{4})(?=\d)/g, "$1 ");

export const validateDocumentFile = (file) => {
  const extension = file.name.split(".").pop()?.toLowerCase();
  const acceptedExtensions = ["pdf", "jpg", "jpeg", "png"];

  if (!extension || !acceptedExtensions.includes(extension)) {
    return "File format must be PDF, JPG, JPEG, or PNG.";
  }

  if (file.size > MAX_DOCUMENT_SIZE) {
    return "File size must not exceed 2 MB.";
  }

  return "";
};

export const getTodayDate = () => {
  const today = new Date();
  const year = today.getFullYear();
  const month = String(today.getMonth() + 1).padStart(2, "0");
  const day = String(today.getDate()).padStart(2, "0");

  return `${year}-${month}-${day}`;
};

export const isValidDateOfBirth = (value) => {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) {
    return false;
  }

  const [year, month, day] = value.split("-").map(Number);
  const date = new Date(year, month - 1, day);

  return (
    year >= 1900 &&
    date.getFullYear() === year &&
    date.getMonth() === month - 1 &&
    date.getDate() === day &&
    value <= getTodayDate()
  );
};

export const VALID_PAN_CATEGORIES = "PCHFABTLJG";
export const PAN_PREFIX_REGEX = /^([A-Z]{0,5}|[A-Z]{5}[0-9]{0,4}|[A-Z]{5}[0-9]{4}[A-Z])$/;
export const PAN_REGEX = /^[A-Z]{3}[PCHFABTLJG][A-Z][0-9]{4}[A-Z]$/;

/**
 * Validates a PAN number against Indian PAN format and backend category rules.
 */
export const validatePanNumber = (rawValue) => {
  const value = (rawValue || "").trim().toUpperCase();
  if (!value) return "Please enter PAN number";
  if (value.length >= 4 && !VALID_PAN_CATEGORIES.includes(value[3])) {
    return "4th character must be a valid PAN category (P, C, H, F, A, B, T, L, J, or G). Example: ABCPE1234F";
  }
  if (value.length !== 10) return "PAN number must contain exactly 10 characters";
  if (!PAN_REGEX.test(value)) return "Invalid PAN format. Example: ABCPE1234F";
  return "";
};

/**
 * Validates the name printed on a PAN card.
 */
export const validatePanName = (rawValue) => {
  const value = (rawValue || "").trim();
  if (!value) return "Please enter name as per PAN";
  if (value.length < 2) return "Name as per PAN must be at least 2 characters";
  if (!/^[A-Za-z ]+$/.test(value)) {
    return "Name as per PAN must contain letters and spaces only";
  }
  return "";
};

export const GST_REGEX = /^[0-9]{2}[A-Z]{5}[0-9]{4}[A-Z][1-9A-Z]Z[0-9A-Z]$/;

/**
 * Validates a 15-character Indian GSTIN against backend format rules.
 */
export const validateGstNumber = (rawValue) => {
  const value = (rawValue || "").trim().toUpperCase();
  if (!value) return "Please enter GST number";
  if (value.length !== 15) return "GST number must be exactly 15 characters";
  if (!GST_REGEX.test(value)) {
    return "Invalid GST number format";
  }
  return "";
};

export const IFSC_REGEX = /^[A-Z]{4}0[A-Z0-9]{6}$/;

/**
 * Validates an 11-character Indian IFSC code against backend format rules.
 */
export const validateIfscCode = (rawValue) => {
  const value = (rawValue || "").trim().toUpperCase();
  if (!value) return "Please enter IFSC code";
  if (value.length !== 11) return "IFSC code must be exactly 11 characters";
  if (!IFSC_REGEX.test(value)) {
    return "Invalid IFSC code format. Example: SBIN0001234";
  }
  return "";
};
