import { useState, useRef, useEffect } from "react";
import { ChevronDown, Phone, Search } from "lucide-react";
import { COUNTRIES, getCountryByCodeOrDial } from "./countryData";

export default function PhoneInput({
  countryCode,
  setCountryCode,
  mobileNumber,
  setMobileNumber,
  error,
  touched,
  onBlur,
  disabled = false,
}) {
  const [isOpen, setIsOpen] = useState(false);
  const [search, setSearch] = useState("");
  const dropdownRef = useRef(null);
  const searchInputRef = useRef(null);

  // Selected country object based on current countryCode
  const selectedCountry = getCountryByCodeOrDial(countryCode);

  // Filter countries by search term
  const filteredCountries = COUNTRIES.filter(
    (c) =>
      c.name.toLowerCase().includes(search.toLowerCase()) ||
      c.dialCode.includes(search) ||
      c.code.toLowerCase().includes(search.toLowerCase()),
  );

  // Close dropdown on click outside
  useEffect(() => {
    const handleClickOutside = (event) => {
      if (dropdownRef.current && !dropdownRef.current.contains(event.target)) {
        setIsOpen(false);
        setSearch("");
      }
    };
    if (isOpen) {
      document.addEventListener("mousedown", handleClickOutside);
      setTimeout(() => searchInputRef.current?.focus(), 50);
    }
    return () => document.removeEventListener("mousedown", handleClickOutside);
  }, [isOpen]);

  const handleSelectCountry = (country) => {
    setCountryCode(country.dialCode);
    setIsOpen(false);
    setSearch("");
    // If current mobile number exceeds new country max digits, trim it
    if (mobileNumber && mobileNumber.length > country.maxDigits) {
      setMobileNumber(mobileNumber.slice(0, country.maxDigits));
    }
  };

  const handlePhoneChange = (event) => {
    const rawVal = event.target.value;
    const digitsOnly = rawVal.replace(/\D/g, "");
    if (digitsOnly.length <= selectedCountry.maxDigits) {
      setMobileNumber(digitsOnly);
    }
  };

  return (
    <div className="sprout-input-group sprout-phone-group" ref={dropdownRef}>
      <label htmlFor="mobileNumber" className="sprout-label">
        Phone number
      </label>

      <div className="sprout-phone-container">
        {/* Country Code Picker Button */}
        <button
          type="button"
          className={`sprout-country-btn ${isOpen ? "open" : ""}`}
          onClick={() => !disabled && setIsOpen((prev) => !prev)}
          disabled={disabled}
          aria-haspopup="listbox"
          aria-expanded={isOpen}
          aria-label={`Select country code, currently ${selectedCountry.name} ${selectedCountry.dialCode}`}
        >
          <span className="sprout-country-flag" aria-hidden="true">
            <img
              src={`https://flagcdn.com/w40/${selectedCountry.code.toLowerCase()}.png`}
              srcSet={`https://flagcdn.com/w80/${selectedCountry.code.toLowerCase()}.png 2x`}
              alt={selectedCountry.name}
              className="sprout-flag-img"
              width="20"
              height="14"
              loading="lazy"
            />
          </span>
          <span className="sprout-country-dial">{selectedCountry.dialCode}</span>
          <ChevronDown size={14} className={`sprout-country-arrow ${isOpen ? "rotate" : ""}`} />
        </button>

        {/* Dropdown Menu */}
        {isOpen && (
          <div className="sprout-country-dropdown" role="listbox">
            {/* Search Input */}
            <div className="sprout-country-search-box">
              <Search size={14} className="sprout-search-icon" />
              <input
                ref={searchInputRef}
                type="text"
                className="sprout-country-search-input"
                placeholder="Search country..."
                value={search}
                onChange={(e) => setSearch(e.target.value)}
                onClick={(e) => e.stopPropagation()}
              />
            </div>

            {/* Country List */}
            <ul className="sprout-country-list">
              {filteredCountries.length > 0 ? (
                filteredCountries.map((c) => (
                  <li
                    key={`${c.code}-${c.dialCode}`}
                    className={`sprout-country-item ${
                      c.dialCode === countryCode && c.code === selectedCountry.code ? "selected" : ""
                    }`}
                    onClick={() => handleSelectCountry(c)}
                    role="option"
                    aria-selected={c.dialCode === countryCode && c.code === selectedCountry.code}
                  >
                    <span className="sprout-item-flag">
                      <img
                        src={`https://flagcdn.com/w40/${c.code.toLowerCase()}.png`}
                        alt=""
                        className="sprout-flag-img"
                        width="20"
                        height="14"
                        loading="lazy"
                      />
                    </span>
                    <span className="sprout-item-name">{c.name}</span>
                    <span className="sprout-item-dial">{c.dialCode}</span>
                  </li>
                ))
              ) : (
                <li className="sprout-country-no-results">No countries found</li>
              )}
            </ul>
          </div>
        )}

        {/* Phone Number Input */}
        <div className="sprout-phone-input-wrap">
          <span className="sprout-phone-icon" aria-hidden="true">
            <Phone size={16} />
          </span>
          <input
            id="mobileNumber"
            type="tel"
            inputMode="numeric"
            value={mobileNumber}
            onChange={handlePhoneChange}
            onBlur={onBlur}
            placeholder={selectedCountry.placeholder || "Enter phone number"}
            autoComplete="tel"
            maxLength={selectedCountry.maxDigits}
            disabled={disabled}
            aria-invalid={Boolean(touched && error)}
            aria-describedby={touched && error ? "mobileNumber-error" : undefined}
          />
        </div>
      </div>

      {touched && error && (
        <span className="sprout-error-text" id="mobileNumber-error" role="alert">
          {error}
        </span>
      )}
    </div>
  );
}
