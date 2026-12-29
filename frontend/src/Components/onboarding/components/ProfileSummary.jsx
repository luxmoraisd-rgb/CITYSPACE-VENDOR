import { getUserProfile, saveUserProfile, markVendorOnboarded } from "../onboardingApi";
import { useEffect, useState } from "react";
import { createPortal } from "react-dom";
import { useLocation, useNavigate } from "react-router-dom";
import {
  DOCUMENT_ACCEPT,
  DOCUMENT_FORMATS_LABEL,
  PAN_PREFIX_REGEX,
  formatAadhaarNumber,
  getTodayDate,
  isValidDateOfBirth,
  normalizeAadhaarNumber,
  validateDocumentFile,
  validateGstNumber,
  validateIfscCode,
  validatePanNumber,
} from "../documentUpload.js";
import {
  getDocumentPreview,
  storeDocumentPreview,
} from "../documentPreviewStore.js";

const ProfileSummary = () => {
  const location = useLocation();
  const navigate = useNavigate();
  const storedMemberId = (() => {
    try {
      return sessionStorage.getItem("memberProfileId");
    } catch (error) {
      console.error("Unable to read stored member id:", error);
      return null;
    }
  })();
  const memberId = location.state?.memberId || storedMemberId || null;
  const [userProfile, setUserProfile] = useState(null);
  const [originalProfile, setOriginalProfile] = useState(null);
  const [editMode, setEditMode] = useState(false);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState("");
  const [validationErrors, setValidationErrors] = useState({});
  const [documentPreview, setDocumentPreview] = useState(null);

  useEffect(() => {
    if (!memberId) {
      return;
    }

    try {
      const data = getUserProfile(memberId);
      if (data) {
        const previewData = {
          ...data,
          kycDetails: {
            ...(data.kycDetails || {}),
            aadhaar: {
              ...(data.kycDetails?.aadhaar || {}),
              aadhaarFrontDataUrl:
                sessionStorage.getItem(
                  `cityspace_documentPreview_${memberId}_aadhaarFront`
                ) ||
                data.kycDetails?.aadhaar?.aadhaarFrontDataUrl ||
                "",
              aadhaarBackDataUrl:
                sessionStorage.getItem(
                  `cityspace_documentPreview_${memberId}_aadhaarBack`
                ) ||
                data.kycDetails?.aadhaar?.aadhaarBackDataUrl ||
                "",
            },
            pan: {
              ...(data.kycDetails?.pan || {}),
              panDocumentDataUrl:
                sessionStorage.getItem(
                  `cityspace_documentPreview_${memberId}_panDocument`
                ) ||
                data.kycDetails?.pan?.panDocumentDataUrl ||
                "",
            },
          },
        };
        setUserProfile(previewData);
        setOriginalProfile(previewData);
      }
    } catch (e) {
      console.log("Error loading profile:", e);
    }
  }, [memberId]);

  const handleChange = (section, field, value) => {
    setUserProfile((previousData) => ({
      ...previousData,
      [section]: {
        ...previousData[section],
        [field]: value
      }
    }));

    setMessage("");
    clearValidationError(`${section}.${field}`);
  };

  const handleKycChange = (section, field, value) => {
    const nextValue =
      section === "aadhaar" && field === "aadhaarNumber"
        ? formatAadhaarNumber(value)
        : section === "pan" && field === "panNumber"
          ? value.toUpperCase()
          : value;
    if (section === "pan" && field === "panNumber" && !PAN_PREFIX_REGEX.test(nextValue)) {
      return;
    }
    setUserProfile((previousData) => ({
      ...previousData,
      kycDetails: {
        ...previousData.kycDetails,
        [section]: {
          ...previousData.kycDetails[section],
          [field]: nextValue
        }
      }
    }));

    setMessage("");
    clearValidationError(`kycDetails.${section}.${field}`);
  };

  const clearValidationError = (field) => {
    setValidationErrors((previousErrors) => {
      if (!previousErrors[field]) {
        return previousErrors;
      }

      const nextErrors = { ...previousErrors };
      delete nextErrors[field];
      return nextErrors;
    });
  };

  const renderFieldError = (field) =>
    validationErrors[field] ? (
      <p className="input-error" role="alert">
        {validationErrors[field]}
      </p>
    ) : null;

  const handleDocumentChange = (event, section, field, nestedSection) => {
    const file = event.target.files?.[0];

    if (!file) {
      return;
    }

    const fileError = validateDocumentFile(file);
    if (fileError) {
      event.target.value = "";
      const errorKey = nestedSection
        ? `kycDetails.${nestedSection}.${field}`
        : `${section}.${field}`;
      setValidationErrors((previousErrors) => ({
        ...previousErrors,
        [errorKey]: fileError,
      }));
      return;
    }

    const reader = new FileReader();
    reader.onload = () => {
      const dataUrl = typeof reader.result === "string" ? reader.result : "";
      if (nestedSection === "aadhaar" && field === "backDocument") {
        try {
          sessionStorage.setItem(
            `cityspace_documentPreview_${memberId}_aadhaarBack`,
            dataUrl
          );
        } catch (error) {
          console.error("Unable to cache Aadhaar back preview:", error);
        }
      } else if (nestedSection === "aadhaar") {
        try {
          sessionStorage.setItem(
            `cityspace_documentPreview_${memberId}_aadhaarFront`,
            dataUrl
          );
        } catch (error) {
          console.error("Unable to cache Aadhaar front preview:", error);
        }
      } else if (nestedSection === "pan") {
        try {
          sessionStorage.setItem(
            `cityspace_documentPreview_${memberId}_panDocument`,
            dataUrl
          );
        } catch (error) {
          console.error("Unable to cache PAN preview:", error);
        }
      }

      if (memberId) {
        const previewType =
          nestedSection === "aadhaar"
            ? field === "backDocument"
              ? "aadhaarBack"
              : "aadhaarFront"
            : nestedSection === "pan"
              ? "panDocument"
              : null;
        if (previewType) {
          storeDocumentPreview(memberId, previewType, file).catch((error) => {
            console.error("Unable to store updated document preview:", error);
          });
        }
      }
      const dataUrlField =
        nestedSection === "aadhaar"
          ? field === "backDocument"
            ? "aadhaarBackDataUrl"
            : "aadhaarFrontDataUrl"
          : nestedSection === "pan"
            ? "panDocumentDataUrl"
            : "";

      if (nestedSection) {
        handleKycChange(nestedSection, field, file.name);
        if (dataUrlField) {
          setUserProfile((previousData) => ({
            ...previousData,
            kycDetails: {
              ...previousData.kycDetails,
              [nestedSection]: {
                ...previousData.kycDetails[nestedSection],
                [dataUrlField]: dataUrl,
              },
            },
          }));
        }
      } else {
        handleChange(section, field, file.name);
      }
    };
    reader.readAsDataURL(file);
  };

  const openDocumentPreview = async (documentName, dataUrl, documentType) => {
    if (!documentName) {
      return;
    }

    setDocumentPreview({ name: documentName, src: "", loading: true });

    if (documentType && memberId) {
      try {
        const file = await getDocumentPreview(memberId, documentType);
        if (file) {
          const objectUrl = URL.createObjectURL(file);
          setDocumentPreview({
            name: documentName,
            src: objectUrl,
            objectUrl: true,
            isPdf: file.type === "application/pdf",
            loading: false,
          });
          return;
        }
      } catch (error) {
        console.error("Unable to load document preview:", error);
      }
    }

    if (dataUrl) {
      setDocumentPreview({
        name: documentName,
        src: dataUrl,
        loading: false,
        isPdf: /^data:application\/pdf/i.test(dataUrl),
      });
      return;
    }

    if (/^https?:\/\//i.test(documentName)) {
      setDocumentPreview({
        name: documentName,
        src: documentName,
        loading: false,
        isPdf: /\.pdf(?:[?#]|$)/i.test(documentName),
      });
      return;
    }

    setDocumentPreview({
      name: documentName,
      src: "",
      loading: false,
      unavailable: true,
    });
  };

  const handleEdit = () => {
    setEditMode(true);
    setMessage("");
  };

  const handleCancelEdit = () => {
    setUserProfile(originalProfile);
    setEditMode(false);
    setMessage("");
  };

  const hasChanges =
    editMode &&
    originalProfile &&
    JSON.stringify(userProfile) !== JSON.stringify(originalProfile);

  const handleSubmit = async () => {
    setMessage("");
    setValidationErrors({});

    if (!memberId) {
      setMessage("Unable to update profile. Missing member id.");
      return;
    }

    const errors = {};
    const aadhaarNumber = normalizeAadhaarNumber(aadhaar.aadhaarNumber);
    const panNumber = pan.panNumber || "";
    const gstNumber = (gstDetails.gstNumber || "").toUpperCase();
    const accountNumber = bankDetails.accountNumber || "";
    const ifscCode = (bankDetails.ifscCode || "").toUpperCase();

    if (!/^\d{12}$/.test(aadhaarNumber)) {
      errors["kycDetails.aadhaar.aadhaarNumber"] =
        "Aadhaar number must contain exactly 12 digits.";
    } else if (/([0-9])\1{4,}/.test(aadhaarNumber)) {
      errors["kycDetails.aadhaar.aadhaarNumber"] =
        "Aadhaar number cannot contain 5 or more consecutive identical digits.";
    }
    if (!aadhaar.name?.trim()) {
      errors["kycDetails.aadhaar.name"] = "Enter the name as per Aadhaar.";
    }
    if (!isValidDateOfBirth(aadhaar.dateOfBirth || "")) {
      errors["kycDetails.aadhaar.dateOfBirth"] =
        "Select a valid Aadhaar date of birth from 1900 through today.";
    }
    if (!aadhaar.document?.trim()) {
      errors["kycDetails.aadhaar.document"] = "Upload the Aadhaar front page.";
    }
    if (!aadhaar.backDocument?.trim()) {
      errors["kycDetails.aadhaar.backDocument"] =
        "Upload the Aadhaar back page.";
    }

    const panNumberError = validatePanNumber(panNumber);
    if (panNumberError) {
      errors["kycDetails.pan.panNumber"] = panNumberError;
    }
    if (!pan.name?.trim() || pan.name.trim().length < 2) {
      errors["kycDetails.pan.name"] = "Enter a valid name as per PAN.";
    }
    if (!pan.document?.trim()) {
      errors["kycDetails.pan.document"] = "Upload the PAN document.";
    }

    const gstError = validateGstNumber(gstNumber);
    if (gstError) {
      errors["gstDetails.gstNumber"] = gstError;
    }
    if (!gstDetails.legalName?.trim()) {
      errors["gstDetails.legalName"] = "Enter the legal name.";
    }
    if (!gstDetails.businessType?.trim()) {
      errors["gstDetails.businessType"] = "Select a business type.";
    }
    if (
      gstDetails.businessType === "Other" &&
      !gstDetails.otherBusinessType?.trim()
    ) {
      errors["gstDetails.otherBusinessType"] = "Specify the business type.";
    }
    if (!gstDetails.registrationNumber?.trim()) {
      errors["gstDetails.registrationNumber"] = "Enter the registration number.";
    }
    if (!gstDetails.businessAddress?.trim()) {
      errors["gstDetails.businessAddress"] = "Enter the business address.";
    }
    if (!gstDetails.document?.trim()) {
      errors["gstDetails.document"] = "Upload the GST certificate.";
    }

    if (!bankDetails.bankName?.trim()) {
      errors["bankDetails.bankName"] = "Enter the bank name.";
    }
    if (!/^\d{9,18}$/.test(accountNumber)) {
      errors["bankDetails.accountNumber"] =
        "Bank account number must contain 9 to 18 digits.";
    } else if (/([0-9])\1{4,}/.test(accountNumber)) {
      errors["bankDetails.accountNumber"] =
        "Bank account number cannot contain 5 or more consecutive identical digits.";
    }
    if (!bankDetails.holderName?.trim()) {
      errors["bankDetails.holderName"] = "Enter the account holder name.";
    }
    const ifscError = validateIfscCode(ifscCode);
    if (ifscError) {
      errors["bankDetails.ifscCode"] = ifscError;
    }
    if (!bankDetails.branchAddress?.trim()) {
      errors["bankDetails.branchAddress"] = "Enter the branch address.";
    }
    if (!bankDetails.document?.trim()) {
      errors["bankDetails.document"] = "Upload the bank document.";
    }
    if (agreement.accepted !== true) {
      errors["agreement.accepted"] = "Accept the agreement.";
    }

    if (Object.keys(errors).length > 0) {
      setValidationErrors(errors);
      setEditMode(true);
      return;
    }

    setSaving(true);

    try {
      if (editMode) {
        const savedData = saveUserProfile(memberId, {
          ...userProfile,
          kycDetails: {
            ...userProfile.kycDetails,
            aadhaar: { ...aadhaar, aadhaarNumber },
          },
        });
        setUserProfile(savedData);
        setOriginalProfile(savedData);
        setEditMode(false);
        setMessage("Profile details updated successfully.");
        setValidationErrors({});
        return;
      }

      const savedData = saveUserProfile(memberId, {
        ...userProfile,
        kycDetails: {
          ...userProfile.kycDetails,
          aadhaar: { ...aadhaar, aadhaarNumber },
        },
        profileSubmitted: true,
      });
      const userEmail = (
        userProfile?.createProfile?.email ||
        sessionStorage.getItem("cityspaceVendorEmail") ||
        ""
      );
      markVendorOnboarded(userEmail);
      sessionStorage.setItem("cityspaceVendorAuthenticated", "true");
      localStorage.setItem("cityspaceVendorAuthenticated", "true");
      const createProfile = savedData.createProfile || {};
      navigate("/vendor/registration", {
        replace: true,
        state: {
          memberId,
          profile: {
            firstName: createProfile.firstName || "",
            lastName: createProfile.lastName || "",
            email: createProfile.email || userEmail,
            phone: createProfile.phone || "",
          },
        },
      });

      setUserProfile(savedData);
      setOriginalProfile(savedData);
      setEditMode(false);
      setMessage("Profile submitted successfully. Continuing to registration...");
      setValidationErrors({});

      console.log("Profile submitted successfully:", savedData);
    } catch (error) {
      console.log("Error submitting profile:", error);
      setMessage("Unable to update profile. Please try again.");
    } finally {
      setSaving(false);
    }
  };

  if (!userProfile) {
    return (
      <div className="form-card">
        <p>Loading profile...</p>
      </div>
    );
  }

  const kycDetails = userProfile.kycDetails || {};
  const aadhaar = kycDetails.aadhaar || {};
  const pan = kycDetails.pan || {};

  const gstDetails = userProfile.gstDetails || {};
  const bankDetails = userProfile.bankDetails || {};
  const agreement = userProfile.agreement || {};

  return (
    <div className="form-card profile-summary-card">
      {documentPreview &&
        createPortal(
          <div
            className="document-preview-overlay"
            role="dialog"
            aria-modal="true"
            aria-label={documentPreview.name}
            onClick={() => {
              if (documentPreview.objectUrl) {
                URL.revokeObjectURL(documentPreview.src);
              }
              setDocumentPreview(null);
            }}
          >
            <div
              className="document-preview-modal"
              onClick={(event) => event.stopPropagation()}
            >
              <div className="document-preview-header">
                <strong>{documentPreview.name}</strong>
                <button
                  type="button"
                  aria-label="Close document preview"
                  onClick={() => {
                    if (documentPreview.objectUrl) {
                      URL.revokeObjectURL(documentPreview.src);
                    }
                    setDocumentPreview(null);
                  }}
                >
                  ×
                </button>
              </div>
              {documentPreview.loading ? (
                <div className="document-preview-loading">Loading document...</div>
              ) : documentPreview.unavailable ? (
                <div className="document-preview-loading">
                  Uploaded document is not available in this browser session.
                </div>
              ) : documentPreview.isPdf ? (
                <iframe
                  title={documentPreview.name}
                  src={documentPreview.src}
                  className="document-preview-frame"
                />
              ) : (
                <img
                  src={documentPreview.src}
                  alt={documentPreview.name}
                  className="document-preview-image"
                  onError={() =>
                    setDocumentPreview((current) => ({
                      ...current,
                      loading: false,
                      unavailable: true,
                    }))
                  }
                />
              )}
            </div>
          </div>,
          document.body
        )}

      <div className="form-header">
        <h2>Profile Summary</h2>
        <p>
          Review your profile details before submitting.
        </p>
      </div>

      {/* ================= KYC ================= */}

      <div className="summary-section">

        <div className="summary-section-header">
          <h3>1. Aadhaar & PAN Details</h3>
        </div>

        <div className="kyc-summary-grid">

        <div className="summary-subsection">

          <h4>Aadhaar Details</h4>

          <div className="summary-grid">

            <div>
              <span>Aadhaar Number</span>

              {editMode ? (
                <input
                  type="text"
                  value={formatAadhaarNumber(aadhaar.aadhaarNumber)}
                  placeholder="XXXX XXXX XXXX"
                  maxLength="14"
                  inputMode="numeric"
                  onChange={(e) =>
                    handleKycChange(
                      "aadhaar",
                      "aadhaarNumber",
                      e.target.value
                    )
                  }
                />
              ) : (
                <strong>
                  {formatAadhaarNumber(aadhaar.aadhaarNumber) || "-"}
                </strong>
              )}
              {renderFieldError("kycDetails.aadhaar.aadhaarNumber")}
            </div>

            <div>
              <span>Name</span>

              {editMode ? (
                <input
                  type="text"
                  value={aadhaar.name || ""}
                  onChange={(e) =>
                    handleKycChange(
                      "aadhaar",
                      "name",
                      e.target.value
                    )
                  }
                />
              ) : (
                <strong>
                  {aadhaar.name || "-"}
                </strong>
              )}
              {renderFieldError("kycDetails.aadhaar.name")}
            </div>

            <div>
              <span>Date of Birth</span>

              {editMode ? (
                <input
                  type="date"
                  min="1900-01-01"
                  max={getTodayDate()}
                  value={aadhaar.dateOfBirth || ""}
                  onChange={(e) =>
                    handleKycChange(
                      "aadhaar",
                      "dateOfBirth",
                      e.target.value
                    )
                  }
                />
              ) : (
                <strong>
                  {aadhaar.dateOfBirth || "-"}
                </strong>
              )}
              {renderFieldError("kycDetails.aadhaar.dateOfBirth")}
            </div>

            <div>
              <span>Aadhaar Front Page</span>
              {editMode ? (
                <div className="file-picker-control">
                  <button
                    type="button"
                    className="file-picker-button"
                    onClick={() => document.getElementById("summary-aadhaar-front-input").click()}
                  >
                    Choose file
                  </button>
                  <input
                    id="summary-aadhaar-front-input"
                    type="file"
                    accept={DOCUMENT_ACCEPT}
                    onChange={(event) => handleDocumentChange(event, "kycDetails", "document", "aadhaar")}
                    hidden
                  />
                  <span className="file-picker-placeholder">
                    {aadhaar.document || "No file chosen"}
                  </span>
                </div>
              ) : (
                aadhaar.document ? (
                  <button
                    type="button"
                    className="document-name-button"
                    onClick={() =>
                      openDocumentPreview(
                        aadhaar.document,
                        aadhaar.aadhaarFrontDataUrl,
                        "aadhaarFront"
                      )
                    }
                  >
                    {aadhaar.document}
                  </button>
                ) : (
                  <strong>-</strong>
                )
              )}
              {editMode && (
                <p className="upload-hint">{DOCUMENT_FORMATS_LABEL}</p>
              )}
              {renderFieldError("kycDetails.aadhaar.document")}
            </div>

            <div>
              <span>Aadhaar Back Page</span>
              {editMode ? (
                <div className="file-picker-control">
                  <button
                    type="button"
                    className="file-picker-button"
                    onClick={() => document.getElementById("summary-aadhaar-back-input").click()}
                  >
                    Choose file
                  </button>
                  <input
                    id="summary-aadhaar-back-input"
                    type="file"
                    accept={DOCUMENT_ACCEPT}
                    onChange={(event) => handleDocumentChange(event, "kycDetails", "backDocument", "aadhaar")}
                    hidden
                  />
                  <span className="file-picker-placeholder">
                    {aadhaar.backDocument || "No file chosen"}
                  </span>
                </div>
              ) : (
                aadhaar.backDocument ? (
                  <button
                    type="button"
                    className="document-name-button"
                    onClick={() =>
                      openDocumentPreview(
                        aadhaar.backDocument,
                        aadhaar.aadhaarBackDataUrl,
                        "aadhaarBack"
                      )
                    }
                  >
                    {aadhaar.backDocument}
                  </button>
                ) : (
                  <strong>-</strong>
                )
              )}
              {editMode && (
                <p className="upload-hint">{DOCUMENT_FORMATS_LABEL}</p>
              )}
              {renderFieldError("kycDetails.aadhaar.backDocument")}
            </div>

          </div>
          </div>

        <div className="summary-subsection">

          <h4>PAN Details</h4>

          <div className="summary-grid">

            <div>
              <span>PAN Number</span>

              {editMode ? (
                <input
                  type="text"
                  value={pan.panNumber || ""}
                  onChange={(e) =>
                    handleKycChange(
                      "pan",
                      "panNumber",
                      e.target.value.toUpperCase()
                    )
                  }
                />
              ) : (
                <strong>
                  {pan.panNumber || "-"}
                </strong>
              )}
              {renderFieldError("kycDetails.pan.panNumber")}
            </div>

            <div>
              <span>Name</span>

              {editMode ? (
                <input
                  type="text"
                  value={pan.name || ""}
                  onChange={(e) =>
                    handleKycChange(
                      "pan",
                      "name",
                      e.target.value
                    )
                  }
                />
              ) : (
                <strong>
                  {pan.name || "-"}
                </strong>
              )}
              {renderFieldError("kycDetails.pan.name")}
            </div>

            <div>
              <span>PAN Document</span>
              {editMode ? (
                <div className="file-picker-control">
                  <button
                    type="button"
                    className="file-picker-button"
                    onClick={() => document.getElementById("summary-pan-input").click()}
                  >
                    Choose file
                  </button>
                  <input
                    id="summary-pan-input"
                    type="file"
                    accept={DOCUMENT_ACCEPT}
                    onChange={(event) => handleDocumentChange(event, "kycDetails", "document", "pan")}
                    hidden
                  />
                  <span className="file-picker-placeholder">
                    {pan.document || "No file chosen"}
                  </span>
                </div>
              ) : (
                pan.document ? (
                  <button
                    type="button"
                    className="document-name-button"
                    onClick={() =>
                      openDocumentPreview(
                        pan.document,
                        pan.panDocumentDataUrl,
                        "panDocument"
                      )
                    }
                  >
                    {pan.document}
                  </button>
                ) : (
                  <strong>-</strong>
                )
              )}
              {editMode && (
                <p className="upload-hint">{DOCUMENT_FORMATS_LABEL}</p>
              )}
              {renderFieldError("kycDetails.pan.document")}
            </div>

          </div>
        </div>

      </div>
      </div>

      {/* ================= GST ================= */}

      <div className="summary-section">

        <div className="summary-section-header">
          <h3>2. GST Details</h3>
        </div>

        <div className="summary-grid">

          <div>
            <span>GST Number</span>

            {editMode ? (
              <input
                type="text"
                value={gstDetails.gstNumber || ""}
                onChange={(e) =>
                  handleChange(
                    "gstDetails",
                    "gstNumber",
                    e.target.value.toUpperCase()
                  )
                }
              />
            ) : (
              <strong>
                {gstDetails.gstNumber || "-"}
              </strong>
            )}
            {renderFieldError("gstDetails.gstNumber")}
          </div>

          <div>
            <span>Legal Name</span>

            {editMode ? (
              <input
                type="text"
                value={gstDetails.legalName || ""}
                onChange={(e) =>
                  handleChange(
                    "gstDetails",
                    "legalName",
                    e.target.value
                  )
                }
              />
            ) : (
              <strong>
                {gstDetails.legalName || "-"}
              </strong>
            )}
            {renderFieldError("gstDetails.legalName")}
          </div>

          <div>
            <span>Business Type</span>

            {editMode ? (
              <select
                value={gstDetails.businessType || ""}
                onChange={(e) =>
                  handleChange(
                    "gstDetails",
                    "businessType",
                    e.target.value
                  )
                }
              >
                <option value="" disabled hidden>
                  Select business type
                </option>
                <option value="Proprietorship">
                  Proprietorship
                </option>
                <option value="Partnership">
                  Partnership
                </option>
                <option value="Private Limited">
                  Private Limited
                </option>
                <option value="LLP">
                  LLP (Limited Liability Partnership)
                </option>
                <option value="Other">
                  Other
                </option>
              </select>
            ) : (
              <strong>
                {gstDetails.businessType === "LLP"
                  ? "LLP (Limited Liability Partnership)"
                  : gstDetails.businessType || "-"}
              </strong>
            )}
            {renderFieldError("gstDetails.businessType")}
          </div>

          {gstDetails.businessType === "Other" && (
            <div>
              <span>Specify Business Type</span>
              {editMode ? (
                <input
                  type="text"
                  value={gstDetails.otherBusinessType || ""}
                  onChange={(e) =>
                    handleChange(
                      "gstDetails",
                      "otherBusinessType",
                      e.target.value
                    )
                  }
                />
              ) : (
                <strong>{gstDetails.otherBusinessType || "-"}</strong>
              )}
              {renderFieldError("gstDetails.otherBusinessType")}
            </div>
          )}

          <div>
            <span>Registration Number</span>

            {editMode ? (
              <input
                type="text"
                value={gstDetails.registrationNumber || ""}
                onChange={(e) =>
                  handleChange(
                    "gstDetails",
                    "registrationNumber",
                    e.target.value
                  )
                }
              />
            ) : (
              <strong>
                {gstDetails.registrationNumber || "-"}
              </strong>
            )}
            {renderFieldError("gstDetails.registrationNumber")}
          </div>

          <div className="full-width">
            <span>Business Address</span>

            {editMode ? (
              <textarea
                value={gstDetails.businessAddress || ""}
                onChange={(e) =>
                  handleChange(
                    "gstDetails",
                    "businessAddress",
                    e.target.value
                  )
                }
              />
            ) : (
              <strong>
                {gstDetails.businessAddress || "-"}
              </strong>
            )}
            {renderFieldError("gstDetails.businessAddress")}
          </div>

          <div>
            <span>GST Certificate</span>
            {editMode ? (
              <div className="file-picker-control">
                <button
                  type="button"
                  className="file-picker-button"
                  onClick={() => document.getElementById("summary-gst-input").click()}
                >
                  Choose file
                </button>
                <input
                  id="summary-gst-input"
                  type="file"
                  accept={DOCUMENT_ACCEPT}
                  onChange={(event) => handleDocumentChange(event, "gstDetails", "document")}
                  hidden
                />
                <span className="file-picker-placeholder">
                  {gstDetails.document || "No file chosen"}
                </span>
              </div>
            ) : (
              <strong>{gstDetails.document || "-"}</strong>
            )}
            {editMode && (
              <p className="upload-hint">{DOCUMENT_FORMATS_LABEL}</p>
            )}
            {renderFieldError("gstDetails.document")}
          </div>

        </div>
      </div>

      {/* ================= BANK ================= */}

      <div className="summary-section">

        <div className="summary-section-header">
          <h3>3. Bank Details</h3>
        </div>

        <div className="summary-grid">

          <div>
            <span>Bank Name</span>
            {editMode ? (
              <input
                type="text"
                value={bankDetails.bankName || ""}
                onChange={(e) =>
                  handleChange("bankDetails", "bankName", e.target.value)
                }
              />
            ) : (
              <strong>{bankDetails.bankName || "-"}</strong>
            )}
            {renderFieldError("bankDetails.bankName")}
          </div>

          <div>
            <span>Account Number</span>

            {editMode ? (
              <input
                type="text"
                value={bankDetails.accountNumber || ""}
                onChange={(e) =>
                  handleChange(
                    "bankDetails",
                    "accountNumber",
                    e.target.value
                  )
                }
              />
            ) : (
              <strong>
                {bankDetails.accountNumber || "-"}
              </strong>
            )}
            {renderFieldError("bankDetails.accountNumber")}
          </div>

          <div>
            <span>Account Holder Name</span>

            {editMode ? (
              <input
                type="text"
                value={bankDetails.holderName || ""}
                onChange={(e) =>
                  handleChange(
                    "bankDetails",
                    "holderName",
                    e.target.value
                  )
                }
              />
            ) : (
              <strong>
                {bankDetails.holderName || "-"}
              </strong>
            )}
            {renderFieldError("bankDetails.holderName")}
          </div>

          <div>
            <span>IFSC Code</span>

            {editMode ? (
              <input
                type="text"
                value={bankDetails.ifscCode || ""}
                maxLength={11}
                onInput={(e) => {
                  e.currentTarget.value = e.currentTarget.value
                    .replace(/[^a-zA-Z0-9]/g, "")
                    .slice(0, 11)
                    .toUpperCase();
                }}
                aria-invalid={Boolean(validationErrors["bankDetails.ifscCode"])}
                aria-describedby={
                  validationErrors["bankDetails.ifscCode"]
                    ? "summary-ifsc-error"
                    : undefined
                }
                onChange={(e) =>
                  handleChange(
                    "bankDetails",
                    "ifscCode",
                    e.target.value
                      .replace(/[^a-zA-Z0-9]/g, "")
                      .slice(0, 11)
                      .toUpperCase()
                  )
                }
              />
            ) : (
              <strong>
                {bankDetails.ifscCode || "-"}
              </strong>
            )}
            {validationErrors["bankDetails.ifscCode"] && (
              <p
                id="summary-ifsc-error"
                className="input-error"
                role="alert"
              >
              {validationErrors["bankDetails.ifscCode"]}
              </p>
            )}
          </div>

          <div>
            <span>Bank Document</span>
            {editMode ? (
              <div className="file-picker-control">
                <button
                  type="button"
                  className="file-picker-button"
                  onClick={() => document.getElementById("summary-bank-input").click()}
                >
                  Choose file
                </button>
                <input
                  id="summary-bank-input"
                  type="file"
                  accept={DOCUMENT_ACCEPT}
                  onChange={(event) => handleDocumentChange(event, "bankDetails", "document")}
                  hidden
                />
                <span className="file-picker-placeholder">
                  {bankDetails.document || "No file chosen"}
                </span>
              </div>
            ) : (
              <strong>{bankDetails.document || "-"}</strong>
            )}
            {editMode && (
              <p className="upload-hint">{DOCUMENT_FORMATS_LABEL}</p>
            )}
            {renderFieldError("bankDetails.document")}
          </div>

          <div className="full-width">
            <span>Branch Address</span>

            {editMode ? (
              <textarea
                value={bankDetails.branchAddress || ""}
                onChange={(e) =>
                  handleChange(
                    "bankDetails",
                    "branchAddress",
                    e.target.value
                  )
                }
              />
            ) : (
              <strong>
                {bankDetails.branchAddress || "-"}
              </strong>
            )}
            {renderFieldError("bankDetails.branchAddress")}
          </div>

        </div>
      </div>

      {/* ================= AGREEMENT ================= */}

      <div className="summary-section">

        <div className="summary-section-header">
          <h3>4. Agreement</h3>
        </div>

        <div className="summary-grid">

          <div>
            <span>Agreement Status</span>

            <strong className="accepted-status">
              {agreement.accepted
                ? "Accepted"
                : "Not Accepted"}
            </strong>
            {renderFieldError("agreement.accepted")}
          </div>

        </div>
      </div>

      {/* ================= BOTTOM BUTTONS ================= */}

      {/* ================= BOTTOM BUTTONS ================= */}

      <div className="summary-submit">

        {message && (
          <p className={`summary-message ${message.startsWith("Unable") || message.startsWith("File") || message.startsWith("Please") ? "error" : "success"}`}>
            {message}
          </p>
        )}

        {editMode ? (
          <>
            <button
              type="button"
              className="save-button summary-cancel-button"
              onClick={handleCancelEdit}
              disabled={saving}
            >
              Cancel
            </button>
            <button
              type="button"
              className="save-button"
              onClick={editMode ? handleSubmit : handleEdit}
              disabled={saving || (editMode && !hasChanges)}
            >
              {saving ? "Updating..." : hasChanges ? "Update Details" : "Edit Details"}
            </button>
          </>
        ) : (
          <>
            <button
              type="button"
              className="save-button summary-cancel-button"
              onClick={() =>
                navigate("/vendor/vendor-onboarding/agreement", {
                  state: { memberId },
                })
              }
            >
              Previous
            </button>
            <button
              type="button"
              className="save-button summary-edit-button"
              onClick={handleEdit}
            >
              Edit Details
            </button>
            <button
              type="button"
              className="save-button"
              onClick={handleSubmit}
              disabled={saving}
            >
              {saving ? "Submitting..." : "Submit Profile"}
            </button>
          </>
        )}

      </div>

    </div>
  );
};

export default ProfileSummary;