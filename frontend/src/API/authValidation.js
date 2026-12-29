import { getCountryByCodeOrDial } from "../Components/Auth/signin/countryData";

export const getPasswordRules = (password = "") => [
  {
    label: "8 to 16 characters",
    valid: password.length >= 8 && password.length <= 16,
  },
  {
    label: "At least one uppercase letter",
    valid: /[A-Z]/.test(password),
  },
  {
    label: "At least one lowercase letter",
    valid: /[a-z]/.test(password),
  },
  {
    label: "At least one number",
    valid: /\d/.test(password),
  },
  {
    label: "At least one special character",
    valid: /[@$!%*?&#^~_\-+=()[\]{}|\\:;"'<>,.?/]/.test(password),
  },
  {
    label: "No whitespace",
    valid: password.length > 0 && !/\s/.test(password),
  },
];

export const getPasswordStrength = (password = "") => {
  const rules = getPasswordRules(password);
  const passedCount = rules.filter((r) => r.valid).length;
  if (passedCount <= 2) return "Weak";
  if (passedCount <= 4) return "Medium";
  return "Strong";
};

export const validateEmail = (email = "") => {
  const trimmed = email.trim();
  if (!trimmed) return "Enter your email address.";
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(trimmed)) return "Enter a valid email address.";
  return "";
};

export const validateUsername = (username = "") => {
  const trimmed = username.trim();
  if (!trimmed) return "Choose a username.";
  if (username.length > 30) return "Username cannot exceed 30 characters.";
  if (!/^[a-zA-Z0-9_]+$/.test(username)) {
    return "Username can contain only letters, numbers, and underscore.";
  }
  if (username.length < 3) return "Username must be at least 3 characters.";
  return "";
};

export const validateCountryCode = (countryCode = "") => {
  const trimmed = (countryCode || "").trim();
  if (!trimmed) return "Select a country code.";
  if (!/^\+[0-9]{1,4}$/.test(trimmed)) return "Invalid country code format.";
  return "";
};

export const validateMobileNumber = (mobileNumber = "", countryCode = "+91") => {
  const digits = (mobileNumber || "").replace(/\D/g, "");
  if (!digits) return "Enter your phone number.";

  const country = getCountryByCodeOrDial(countryCode);

  if (country.minDigits === country.maxDigits) {
    if (digits.length !== country.minDigits) {
      return `${country.name} phone number must be exactly ${country.minDigits} digits.`;
    }
  } else {
    if (digits.length < country.minDigits || digits.length > country.maxDigits) {
      return `${country.name} phone number must be between ${country.minDigits} and ${country.maxDigits} digits.`;
    }
  }

  if (country.pattern && !country.pattern.test(digits)) {
    return country.formatError || `Please enter a valid ${country.name} phone number.`;
  }

  return "";
};
