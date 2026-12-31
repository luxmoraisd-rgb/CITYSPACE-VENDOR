import { getUserProfile, saveUserProfile, submitVendorKyc } from "../onboardingApi";
import { useEffect, useRef, useState } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { CalendarDays, ChevronLeft, ChevronRight } from "lucide-react";
import {
  DOCUMENT_ACCEPT,
  DOCUMENT_FORMATS_LABEL,
  PAN_PREFIX_REGEX,
  VALID_PAN_CATEGORIES,
  formatAadhaarNumber,
  getTodayDate,
  isValidDateOfBirth,
  normalizeAadhaarNumber,
  validateDocumentFile,
  validatePanName,
  validatePanNumber,
} from "../documentUpload.js";
import { storeDocumentPreview } from "../documentPreviewStore.js";

const KycDetails = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const aadhaarDatePickerRef = useRef(null);
  const storedMemberId = (() => {
    try {
      return sessionStorage.getItem("memberProfileId");
    } catch {
      return null;
    }
  })();
  const memberId = location.state?.memberId || storedMemberId || null;
  const storedVendorId = (() => {
    try {
      return (
        sessionStorage.getItem("cityspaceVendorId") ||
        localStorage.getItem("cityspaceVendorId")
      );
    } catch {
      return null;
    }
  })();
  const vendorId = location.state?.vendorId || storedVendorId || null;

  const [formData, setFormData] = useState({
    aadhaar: {
      aadhaarNumber: "",
      name: "",
      dateOfBirth: "",
      document: "",
      backDocument: ""
    },
    pan: {
      panNumber: "",
      name: "",
      document: ""
    }
  });

  // Store the actual selected files temporarily
  const [aadhaarFrontFile, setAadhaarFrontFile] = useState(null);
  const [aadhaarBackFile, setAadhaarBackFile] = useState(null);
  const [panFile, setPanFile] = useState(null);
  const [errors, setErrors] = useState({ aadhaar: {}, pan: {}, form: "" });
  const [statusMessage, setStatusMessage] = useState("");
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [isDatePickerOpen, setIsDatePickerOpen] = useState(false);
  const [datePickerView, setDatePickerView] = useState("days");
  const [dateDraft, setDateDraft] = useState("");
  const [visibleMonth, setVisibleMonth] = useState(() => {
    const today = new Date();
    return new Date(today.getFullYear(), today.getMonth(), 1);
  });

  const openAadhaarDatePicker = () => {
    const dateOfBirth = formData.aadhaar.dateOfBirth;
    const hasDateOfBirth = /^\d{4}-\d{2}-\d{2}$/.test(dateOfBirth);
    const [year, month] = hasDateOfBirth ? dateOfBirth.split("-").map(Number) : [];
    const initialDate = hasDateOfBirth ? new Date(year, month - 1, 1) : new Date();
    setVisibleMonth(new Date(initialDate.getFullYear(), initialDate.getMonth(), 1));
    setDatePickerView("days");
    setIsDatePickerOpen(true);
  };

  const handleDateDraftChange = (event) => {
    const digits = event.target.value.replace(/\D/g, "").slice(0, 8);
    const formatted = digits.length > 4 ? `${digits.slice(0, 2)}-${digits.slice(2, 4)}-${digits.slice(4)}` : digits.length > 2 ? `${digits.slice(0, 2)}-${digits.slice(2)}` : digits;
    setDateDraft(formatted);
    const match = /^(\d{2})-(\d{2})-(\d{4})$/.exec(formatted);
    const iso = match ? `${match[3]}-${match[2]}-${match[1]}` : "";
    const isValidDate = isValidDateOfBirth(iso);
    setFormData((previous) => ({ ...previous, aadhaar: { ...previous.aadhaar, dateOfBirth: isValidDate ? iso : "" } }));
    if (isValidDate) {
      const [year, month] = iso.split("-").map(Number);
      setVisibleMonth(new Date(year, month - 1, 1));
      setDatePickerView("days");
    }
    setErrors((previous) => ({ ...previous, aadhaar: { ...previous.aadhaar, dateOfBirth: "" }, form: "" }));
    setStatusMessage("");
  };

  useEffect(() => {
    if (!isDatePickerOpen) {
      return undefined;
    }

    const closeOnOutsideClick = (event) => {
      if (!aadhaarDatePickerRef.current?.contains(event.target)) {
        setIsDatePickerOpen(false);
      }
    };
    const closeOnEscape = (event) => {
      if (event.key === "Escape") {
        setIsDatePickerOpen(false);
      }
    };

    document.addEventListener("mousedown", closeOnOutsideClick);
    document.addEventListener("keydown", closeOnEscape);
    return () => {
      document.removeEventListener("mousedown", closeOnOutsideClick);
      document.removeEventListener("keydown", closeOnEscape);
    };
  }, [isDatePickerOpen]);

  useEffect(() => {
    if (!memberId) {
      return;
    }

    try {
      const data = getUserProfile(memberId);
      if (data && data.kycDetails) {
        let dob = data.kycDetails.aadhaar?.dateOfBirth || "";
        if (/^\d{2}-\d{2}-\d{4}$/.test(dob)) {
          const [d, m, y] = dob.split("-");
          dob = `${y}-${m}-${d}`;
        }

        setFormData({
          aadhaar: {
            aadhaarNumber: formatAadhaarNumber(data.kycDetails.aadhaar?.aadhaarNumber),
            name: data.kycDetails.aadhaar?.name || "",
            dateOfBirth: dob,
            document: data.kycDetails.aadhaar?.document || "",
            backDocument: data.kycDetails.aadhaar?.backDocument || ""
          },
          pan: {
            panNumber: data.kycDetails.pan?.panNumber || "",
            name: data.kycDetails.pan?.name || "",
            document: data.kycDetails.pan?.document || ""
          }
        });
        setDateDraft(dob && /^\d{4}-\d{2}-\d{2}$/.test(dob) ? `${dob.slice(8, 10)}-${dob.slice(5, 7)}-${dob.slice(0, 4)}` : dob);
      }
    } catch (e) {
      console.log("Failed to load KYC details", e);
    }
  }, [location.state, memberId]);

  // Aadhaar Input Change
  const handleAadhaarChange = (e) => {
    const { name, value } = e.target;
    const nextValue =
      name === "aadhaarNumber" ? formatAadhaarNumber(value) : value;

    // Aadhaar number - numbers only
    if (name === "aadhaarNumber") {
      if (/\D/.test(value.replace(/\s/g, ""))) return;
    }

    // Aadhaar name - letters and spaces only
    if (name === "name") {
      if (!/^[A-Za-z ]*$/.test(value)) {
        return;
      }
    }

    setFormData({
      ...formData,
      aadhaar: {
        ...formData.aadhaar,
        [name]: nextValue
      }
    });

    const errorField = name === "name" ? "name" : name;
    setErrors((previous) => ({
      ...previous,
      aadhaar: { ...previous.aadhaar, [errorField]: "" },
      form: ""
    }));
    setStatusMessage("");
  };

  const validatePanField = (field, rawValue) => {
    if (field === "panNumber") return validatePanNumber(rawValue);
    if (field === "name") return validatePanName(rawValue);
    return "";
  };

  // PAN Input Change
  const handlePanChange = (e) => {
    const { name, value } = e.target;

    // PAN name - letters and spaces only
    if (name === "name") {
      if (!/^[A-Za-z ]*$/.test(value)) {
        return;
      }
    }

    const upperValue = value.toUpperCase();

    // PAN number - first 5 letters, next 4 digits, last 1 letter
    if (name === "panNumber") {
      if (!PAN_PREFIX_REGEX.test(upperValue)) {
        return;
      }
    }

    setFormData({
      ...formData,
      pan: {
        ...formData.pan,
        [name]: upperValue
      }
    });

    const hasInvalidPanCategory =
      name === "panNumber" &&
      upperValue.length >= 4 &&
      !VALID_PAN_CATEGORIES.includes(upperValue[3]);

    const liveError =
      name === "panNumber" && (upperValue.length === 10 || hasInvalidPanCategory)
        ? validatePanField("panNumber", upperValue)
        : "";

    setErrors((previous) => ({
      ...previous,
      pan: { ...previous.pan, [name]: liveError },
      form: ""
    }));
    setStatusMessage("");
  };

  const handlePanBlur = (e) => {
    const { name, value } = e.target;
    const fieldError = validatePanField(name, value);
    setErrors((previous) => ({
      ...previous,
      pan: { ...previous.pan, [name]: fieldError },
    }));
  };

  // Aadhaar Document Selection
  const handleAadhaarDocumentChange = (e, side) => {
    const file = e.target.files[0];

    if (!file) {
      return;
    }

    const fileError = validateDocumentFile(file);
    if (fileError) {
      e.target.value = "";
      const field = side === "document" ? "document" : "backDocument";
      setErrors((previous) => ({
        ...previous,
        aadhaar: { ...previous.aadhaar, [field]: fileError },
      }));
      return;
    }

    // Store actual file temporarily
    if (side === "document") {
      setAadhaarFrontFile(file);
    } else {
      setAadhaarBackFile(file);
    }

    const previewType =
      side === "document" ? "aadhaarFront" : "aadhaarBack";
    storeDocumentPreview(memberId, previewType, file).catch((error) => {
      console.error("Unable to store Aadhaar document preview:", error);
    });

    const reader = new FileReader();
    reader.onload = () => {
      const dataUrl = typeof reader.result === "string" ? reader.result : "";
      try {
        sessionStorage.setItem(
          `cityspace_documentPreview_${memberId}_${side === "document" ? "aadhaarFront" : "aadhaarBack"}`,
          dataUrl
        );
      } catch (error) {
        console.error("Unable to cache Aadhaar document preview:", error);
      }
      setFormData((previous) => ({
        ...previous,
        aadhaar: {
          ...previous.aadhaar,
          [side]: file.name,
          [side === "document" ? "aadhaarFrontDataUrl" : "aadhaarBackDataUrl"]: dataUrl,
        },
      }));
    };
    reader.readAsDataURL(file);

    const field = side === "document" ? "document" : "backDocument";
    setErrors((previous) => ({
      ...previous,
      aadhaar: { ...previous.aadhaar, [field]: "" },
      form: ""
    }));
    setStatusMessage("");
  };

  // PAN Document Selection
  const handlePanDocumentChange = (e) => {
    const file = e.target.files[0];

    if (!file) {
      return;
    }

    const fileError = validateDocumentFile(file);
    if (fileError) {
      e.target.value = "";
      setErrors((previous) => ({
        ...previous,
        pan: { ...previous.pan, document: fileError },
      }));
      return;
    }

    // Store actual file temporarily
    setPanFile(file);
    storeDocumentPreview(memberId, "panDocument", file).catch((error) => {
      console.error("Unable to store PAN document preview:", error);
    });

    const reader = new FileReader();
    reader.onload = () => {
      const dataUrl = typeof reader.result === "string" ? reader.result : "";
      try {
        sessionStorage.setItem(
          `cityspace_documentPreview_${memberId}_panDocument`,
          dataUrl
        );
      } catch (error) {
        console.error("Unable to cache PAN document preview:", error);
      }
      setFormData((previous) => ({
        ...previous,
        pan: {
          ...previous.pan,
          document: file.name,
          panDocumentDataUrl: dataUrl,
        },
      }));
    };
    reader.readAsDataURL(file);

    setErrors((previous) => ({
      ...previous,
      pan: { ...previous.pan, document: "" },
      form: ""
    }));
    setStatusMessage("");
  };

  // Download Aadhaar Document
  const handleAadhaarDownload = (file) => {
    if (!file) {
      return;
    }

    const fileUrl = URL.createObjectURL(file);
    const link = document.createElement("a");
    link.href = fileUrl;
    link.download = file.name;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(fileUrl);
  };

  // Download PAN Document
  const handlePanDownload = () => {
    if (!panFile) {
      return;
    }

    const fileUrl = URL.createObjectURL(panFile);
    const link = document.createElement("a");
    link.href = fileUrl;
    link.download = panFile.name;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    URL.revokeObjectURL(fileUrl);
  };

  // Save KYC Details
  const handleSave = async () => {
    const aadhaarNumber = normalizeAadhaarNumber(formData.aadhaar.aadhaarNumber);
    const panNumber = (formData.pan.panNumber || "").trim().toUpperCase();
    const aadhaarName = (formData.aadhaar.name || "").trim();
    const panName = (formData.pan.name || "").trim();
    const newErrors = { aadhaar: {}, pan: {}, form: "" };

    if (!memberId) {
      newErrors.form = "Profile id is missing. Please go back and re-enter the profile.";
    } else if (!vendorId) {
      newErrors.form = "Vendor ID is missing. Please sign in again.";
    }

    // Aadhaar Number Validation
    if (!aadhaarNumber) {
      newErrors.aadhaar.aadhaarNumber = "Please enter Aadhaar number";
    } else if (aadhaarNumber.length !== 12) {
      newErrors.aadhaar.aadhaarNumber = "Aadhaar number must contain exactly 12 digits";
    } else if (/([0-9])\1{4,}/.test(aadhaarNumber)) {
      newErrors.aadhaar.aadhaarNumber = "Aadhaar number cannot contain 5 or more consecutive identical digits";
    }

    // Aadhaar Name Validation
    if (!aadhaarName) {
      newErrors.aadhaar.name = "Please enter name as per Aadhaar";
    }

    // Date of Birth Validation
    if (!formData.aadhaar.dateOfBirth) {
      newErrors.aadhaar.dateOfBirth = "Please select date of birth";
    } else if (!isValidDateOfBirth(formData.aadhaar.dateOfBirth)) {
      newErrors.aadhaar.dateOfBirth = "Enter a valid date of birth from 1900 through today";
    }

    // Aadhaar Front Document Validation
    if (!aadhaarFrontFile && !formData.aadhaar.document) {
      newErrors.aadhaar.document = "Please upload the front page of Aadhaar";
    } else if (!aadhaarFrontFile) {
      newErrors.aadhaar.document = "Please choose the Aadhaar front document file to upload";
    }

    // Aadhaar Back Document Validation
    if (!aadhaarBackFile && !formData.aadhaar.backDocument) {
      newErrors.aadhaar.backDocument = "Please upload the back page of Aadhaar";
    } else if (!aadhaarBackFile) {
      newErrors.aadhaar.backDocument = "Please choose the Aadhaar back document file to upload";
    }

    // PAN Number Validation (format: ABCDE1234F)
    const panNumberError = validatePanField("panNumber", panNumber);
    if (panNumberError) {
      newErrors.pan.panNumber = panNumberError;
    }

    // PAN Name Validation
    const panNameError = validatePanField("name", panName);
    if (panNameError) {
      newErrors.pan.name = panNameError;
    }

    // PAN Document Validation
    if (!panFile && !formData.pan.document) {
      newErrors.pan.document = "Please upload PAN document";
    } else if (!panFile) {
      newErrors.pan.document = "Please choose the PAN document file to upload";
    }

    setErrors(newErrors);
    setStatusMessage("");

    const hasFieldErrors =
      Object.values(newErrors.aadhaar).some(Boolean) ||
      Object.values(newErrors.pan).some(Boolean);

    if (hasFieldErrors || newErrors.form) {
      return;
    }

    setIsSubmitting(true);
    setStatusMessage("Submitting KYC details to server...");

    try {
      // 1. Submit to Backend API (VendorKycController: POST /api/vendors/kyc)
      const apiResponse = await submitVendorKyc({
        vendorId,
        aadhaarNumber,
        aadhaarName,
        dateOfBirth: formData.aadhaar.dateOfBirth,
        panNumber,
        panName,
        aadhaarFrontFile,
        aadhaarBackFile,
        panFile,
      });

      // 2. Persist in local storage so onboarding navigation and ProfileLayout reflect progress
      saveUserProfile(memberId, {
        kycDetails: {
          ...formData,
          aadhaar: {
            ...formData.aadhaar,
            aadhaarNumber,
            name: aadhaarName,
            status: "PENDING",
          },
          pan: {
            ...formData.pan,
            panNumber,
            name: panName,
            status: "PENDING",
          },
        },
      });

      setStatusMessage(apiResponse?.message || "KYC details submitted successfully! Continuing...");

      try {
        sessionStorage.setItem("memberProfileId", memberId);
      } catch (error) {
        console.log("Unable to persist member id:", error);
      }

      setTimeout(() => {
        navigate("/vendor/vendor-onboarding/gst-details", {
          state: { memberId },
        });
      }, 800);

    } catch (error) {
      console.error("KYC submission error:", error);
      setErrors((previous) => ({
        ...previous,
        form: error.message || "KYC submission failed. Please check the backend connection and try again.",
      }));
      setStatusMessage("");
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="form-card">

      {/* Header */}
      <div className="form-header">
        <h2>Aadhaar & PAN Details</h2>

        <p>
          Enter your Aadhaar and PAN details
        </p>
      </div>

      {errors.form && (
        <p className="input-error" role="alert">
          {errors.form}
        </p>
      )}

      {statusMessage && (
        <p className="kyc-status-message" role="status">
          {statusMessage}
        </p>
      )}

      {/* KYC Cards */}
      <div className="kyc-cards">

        {/* =========================
            AADHAAR CARD
        ========================= */}
        <div className="kyc-card">

          <h3>Aadhaar Details</h3>

          {/* Aadhaar Number */}
          <div className="form-group">
            <label>Aadhaar Number</label>

            <input
              type="text"
              name="aadhaarNumber"
              placeholder="XXXX XXXX XXXX"
              value={formData.aadhaar.aadhaarNumber}
              onChange={handleAadhaarChange}
              maxLength="14"
              inputMode="numeric"
            />
            {errors.aadhaar.aadhaarNumber && (
              <p className="input-error" role="alert">
                {errors.aadhaar.aadhaarNumber}
              </p>
            )}
          </div>

          {/* Aadhaar Name */}
          <div className="form-group">
            <label>Name as per Aadhaar</label>

            <input
              type="text"
              name="name"
              placeholder="Enter name"
              value={formData.aadhaar.name}
              onChange={handleAadhaarChange}
            />
            {errors.aadhaar.name && (
              <p className="input-error" role="alert">
                {errors.aadhaar.name}
              </p>
            )}
          </div>

          {/* Date of Birth */}
          <div className="form-group">
            <label htmlFor="aadhaar-date-of-birth">Date of Birth</label>

            <div className="date-picker-control" ref={aadhaarDatePickerRef}>
              <input
                id="aadhaar-date-of-birth"
                type="text"
                name="dateOfBirth"
                value={dateDraft}
                placeholder="DD-MM-YYYY"
                aria-haspopup="dialog"
                aria-expanded={isDatePickerOpen}
                aria-controls="aadhaar-date-of-birth-calendar"
                onChange={handleDateDraftChange}
                onClick={openAadhaarDatePicker}
                onKeyDown={(event) => {
                  if (event.key === "Enter") {
                    event.preventDefault();
                    const match = /^(\d{2})-(\d{2})-(\d{4})$/.exec(dateDraft);
                    if (match) {
                      const iso = `${match[3]}-${match[2]}-${match[1]}`;
                      if (isValidDateOfBirth(iso)) {
                        const [year, month] = iso.split("-").map(Number);
                        setVisibleMonth(new Date(year, month - 1, 1));
                        setDatePickerView("days");
                      }
                    }
                    setIsDatePickerOpen(false);
                  }
                }}
              />
              <button
                type="button"
                className="date-picker-button"
                aria-label="Open Aadhaar date of birth calendar"
                aria-haspopup="dialog"
                aria-expanded={isDatePickerOpen}
                aria-controls="aadhaar-date-of-birth-calendar"
                onClick={() => {
                  if (isDatePickerOpen) {
                    setIsDatePickerOpen(false);
                  } else {
                    openAadhaarDatePicker();
                  }
                }}
              >
                <CalendarDays size={18} aria-hidden="true" />
              </button>
              {isDatePickerOpen && (() => {
                const year = visibleMonth.getFullYear();
                const month = visibleMonth.getMonth();
                const daysInMonth = new Date(year, month + 1, 0).getDate();
                const firstWeekday = new Date(year, month, 1).getDay();
                const monthDays = [
                  ...Array.from({ length: firstWeekday }, () => null),
                  ...Array.from({ length: daysInMonth }, (_, index) => index + 1),
                ];
                const days = [
                  ...monthDays,
                  ...Array.from({ length: 42 - monthDays.length }, () => null),
                ];
                const today = getTodayDate();
                const monthValue = `${year}-${String(month + 1).padStart(2, "0")}`;
                const canGoBack = year > 1900 || month > 0;
                const canGoForward = monthValue < today.slice(0, 7);

                return (
                  <div
                    id="aadhaar-date-of-birth-calendar"
                    className="date-picker-calendar"
                    role="dialog"
                    aria-label="Select date of birth"
                  >
                    <div className="date-picker-calendar-header">
                      <button
                        type="button"
                        aria-label="Previous month"
                        disabled={!canGoBack}
                        onClick={() => setVisibleMonth(new Date(year, month - 1, 1))}
                      >
                        <ChevronLeft size={18} aria-hidden="true" />
                      </button>
                      <div className="date-picker-title">
                        <button type="button" onClick={() => setDatePickerView("months")}>{visibleMonth.toLocaleString("en", { month: "short" })}</button>
                        <button type="button" onClick={() => setDatePickerView("years")}>{year}</button>
                      </div>
                      <button
                        type="button"
                        aria-label="Next month"
                        disabled={!canGoForward}
                        onClick={() => setVisibleMonth(new Date(year, month + 1, 1))}
                      >
                        <ChevronRight size={18} aria-hidden="true" />
                      </button>
                    </div>
                    {datePickerView === "days" && <div className="date-picker-calendar-grid">
                      {["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"].map((weekday) => (
                        <span className="date-picker-weekday" key={weekday}>
                          {weekday}
                        </span>
                      ))}
                      {days.map((day, index) => {
                        if (day === null) {
                          return <span className="date-picker-empty-day" aria-hidden="true" key={`empty-${index}`} />;
                        }

                        const dateValue = `${monthValue}-${String(day).padStart(2, "0")}`;
                        const isFutureDate = dateValue > today;
                        const isSelectedDate = dateValue === formData.aadhaar.dateOfBirth;

                        return (
                          <button
                            type="button"
                            className={isSelectedDate ? "is-selected" : ""}
                            aria-pressed={isSelectedDate}
                            aria-label={`${visibleMonth.toLocaleString("en", { month: "long" })} ${day}, ${year}`}
                            disabled={isFutureDate}
                            key={dateValue}
                            onClick={() => {
                              setDateDraft(`${String(day).padStart(2, "0")}-${String(month + 1).padStart(2, "0")}-${year}`);
                              setFormData((previous) => ({
                                ...previous,
                                aadhaar: { ...previous.aadhaar, dateOfBirth: dateValue },
                              }));
                              setErrors((previous) => ({
                                ...previous,
                                aadhaar: { ...previous.aadhaar, dateOfBirth: "" },
                                form: "",
                              }));
                              setStatusMessage("");
                              setIsDatePickerOpen(false);
                            }}
                          >
                            {day}
                          </button>
                        );
                      })}
                    </div>}
                    {datePickerView === "months" && <div className="date-picker-options-grid">{Array.from({ length: 12 }, (_, index) => <button type="button" key={index} disabled={year > Number(today.slice(0, 4)) || (year === Number(today.slice(0, 4)) && index > Number(today.slice(5, 7)) - 1)} onClick={() => { setVisibleMonth(new Date(year, index, 1)); setDatePickerView("days"); }}>{new Date(year, index, 1).toLocaleString("en", { month: "short" })}</button>)}</div>}
                    {datePickerView === "years" && <div className="date-picker-options-grid year-grid">{Array.from({ length: Number(today.slice(0, 4)) - 1899 }, (_, index) => Number(today.slice(0, 4)) - index).map((optionYear) => <button type="button" key={optionYear} className={optionYear === year ? "is-selected" : ""} onClick={() => { setVisibleMonth(new Date(optionYear, month, 1)); setDatePickerView("months"); }}>{optionYear}</button>)}</div>}
                  </div>
                );
              })()}
            </div>
            {errors.aadhaar.dateOfBirth && (
              <p className="input-error" role="alert">
                {errors.aadhaar.dateOfBirth}
              </p>
            )}
          </div>

          {/* Aadhaar Front Page */}
          <div className="form-group">
            <label>Aadhaar Front Page</label>

            <div className="file-picker-control">
              <button
                type="button"
                className="file-picker-button"
                onClick={() => document.getElementById("aadhaar-front-input").click()}
              >
                Choose file
              </button>
              <input
                id="aadhaar-front-input"
                type="file"
                accept={DOCUMENT_ACCEPT}
                onChange={(e) => handleAadhaarDocumentChange(e, "document")}
                hidden
              />
              {formData.aadhaar.document ? (
                <button
                  type="button"
                  className="file-name-button"
                  onClick={() => handleAadhaarDownload(aadhaarFrontFile)}
                  disabled={!aadhaarFrontFile}
                >
                  {formData.aadhaar.document}
                </button>
              ) : (
                <span className="file-picker-placeholder">No file chosen</span>
              )}
            </div>
            <p className="upload-hint">{DOCUMENT_FORMATS_LABEL}</p>
            {errors.aadhaar.document && (
              <p className="input-error" role="alert">
                {errors.aadhaar.document}
              </p>
            )}
          </div>

          {/* Aadhaar Back Page */}
          <div className="form-group">
            <label>Aadhaar Back Page</label>

            <div className="file-picker-control">
              <button
                type="button"
                className="file-picker-button"
                onClick={() => document.getElementById("aadhaar-back-input").click()}
              >
                Choose file
              </button>
              <input
                id="aadhaar-back-input"
                type="file"
                accept={DOCUMENT_ACCEPT}
                onChange={(e) => handleAadhaarDocumentChange(e, "backDocument")}
                hidden
              />
              {formData.aadhaar.backDocument ? (
                <button
                  type="button"
                  className="file-name-button"
                  onClick={() => handleAadhaarDownload(aadhaarBackFile)}
                  disabled={!aadhaarBackFile}
                >
                  {formData.aadhaar.backDocument}
                </button>
              ) : (
                <span className="file-picker-placeholder">No file chosen</span>
              )}
            </div>
            <p className="upload-hint">{DOCUMENT_FORMATS_LABEL}</p>
            {errors.aadhaar.backDocument && (
              <p className="input-error" role="alert">
                {errors.aadhaar.backDocument}
              </p>
            )}
          </div>

        </div>

        {/* =========================
            PAN CARD
        ========================= */}
        <div className="kyc-card">

          <h3>PAN Details</h3>

          {/* PAN Number */}
          <div className="form-group">
            <label>PAN Number</label>

            <input
              type="text"
              name="panNumber"
              placeholder="Enter PAN number"
              value={formData.pan.panNumber}
              onChange={handlePanChange}
              onBlur={handlePanBlur}
              maxLength="10"
            />
            {errors.pan.panNumber && (
              <p className="input-error" role="alert">
                {errors.pan.panNumber}
              </p>
            )}
          </div>

          {/* PAN Name */}
          <div className="form-group">
            <label>Name as per PAN</label>

            <input
              type="text"
              name="name"
              placeholder="Enter name"
              value={formData.pan.name}
              onChange={handlePanChange}
              onBlur={handlePanBlur}
            />
            {errors.pan.name && (
              <p className="input-error" role="alert">
                {errors.pan.name}
              </p>
            )}
          </div>

          {/* PAN Document */}
          <div className="form-group">
            <label>PAN Document</label>

            <div className="file-picker-control">
              <button
                type="button"
                className="file-picker-button"
                onClick={() => document.getElementById("pan-document-input").click()}
              >
                Choose file
              </button>
              <input
                id="pan-document-input"
                type="file"
                accept={DOCUMENT_ACCEPT}
                onChange={handlePanDocumentChange}
                hidden
              />
              {formData.pan.document ? (
                <button
                  type="button"
                  className="file-name-button"
                  onClick={handlePanDownload}
                  disabled={!panFile}
                >
                  {formData.pan.document}
                </button>
              ) : (
                <span className="file-picker-placeholder">No file chosen</span>
              )}
            </div>
            <p className="upload-hint">{DOCUMENT_FORMATS_LABEL}</p>
            {errors.pan.document && (
              <p className="input-error" role="alert">
                {errors.pan.document}
              </p>
            )}
          </div>

        </div>

      </div>

      {/* Save Button */}
      <div className="form-footer">

        <button
          type="button"
          className="save-button"
          onClick={handleSave}
          disabled={isSubmitting}
        >
          {isSubmitting ? "Submitting KYC..." : "Save KYC Details"}
        </button>

      </div>

    </div>
  );
};

export default KycDetails;
