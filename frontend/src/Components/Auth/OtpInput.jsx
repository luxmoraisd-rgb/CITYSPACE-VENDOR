import { useEffect, useRef } from "react";

const CODE_LENGTH = 6;

export default function OtpInput({
  digits,
  setDigits,
  inputRefs,
  inputClassName = "",
  filledClassName = "",
  labelPrefix = "OTP digit",
  firstInputId,
  onInputChange,
  disabled = false,
}) {
  const pendingFocus = useRef(null);
  const enteredCount = digits.findIndex((digit) => !digit);
  const currentLength = enteredCount === -1 ? CODE_LENGTH : enteredCount;
  const nextEmptyIndex = enteredCount;
  const focusIndex = nextEmptyIndex === -1 ? CODE_LENGTH - 1 : nextEmptyIndex;

  useEffect(() => {
    if (pendingFocus.current === null) return;
    const index = pendingFocus.current;
    pendingFocus.current = null;
    inputRefs.current[index]?.focus();
  }, [digits, inputRefs]);

  const updateDigits = (nextDigits, nextFocus) => {
    pendingFocus.current = nextFocus;
    setDigits(nextDigits);
    onInputChange?.();
  };

  const focusAvailableInput = (index) => {
    if (index !== focusIndex) {
      inputRefs.current[focusIndex]?.focus();
    }
  };

  const handleChange = (index, event) => {
    const value = event.target.value;

    if (/^\d{6}$/.test(value)) {
      updateDigits(value.split(""), CODE_LENGTH - 1);
      return;
    }

    if (value === "") {
      if (currentLength > 0) {
        const nextDigits = [...digits];
        nextDigits[currentLength - 1] = "";
        updateDigits(nextDigits, currentLength - 1);
      }
      return;
    }

    if (!/^\d$/.test(value) || index !== focusIndex || currentLength >= CODE_LENGTH) {
      return;
    }

    const nextDigits = [...digits];
    nextDigits[currentLength] = value;
    updateDigits(nextDigits, Math.min(currentLength + 1, CODE_LENGTH - 1));
  };

  const handleKeyDown = (index, event) => {
    if (event.key === "Backspace") {
      event.preventDefault();
      if (currentLength > 0) {
        const nextDigits = [...digits];
        nextDigits[currentLength - 1] = "";
        updateDigits(nextDigits, currentLength - 1);
      } else {
        inputRefs.current[0]?.focus();
      }
      return;
    }

    if (
      event.key === "Delete" ||
      ["ArrowLeft", "ArrowRight", "ArrowUp", "ArrowDown", "Home", "End"].includes(event.key) ||
      ((event.ctrlKey || event.metaKey) && ["a", "x"].includes(event.key.toLowerCase())) ||
      (event.key.length === 1 && !/^\d$/.test(event.key) && !event.ctrlKey && !event.metaKey)
    ) {
      event.preventDefault();
    }
  };

  const handlePaste = (event) => {
    event.preventDefault();
    const pastedValue = event.clipboardData.getData("text").trim();
    if (!/^\d{1,6}$/.test(pastedValue)) return;

    const pastedDigits = pastedValue.split("");
    const nextDigits = Array(CODE_LENGTH).fill("");
    const combinedDigits =
      pastedDigits.length === CODE_LENGTH
        ? pastedDigits
        : [...digits.slice(0, currentLength), ...pastedDigits];
    combinedDigits.slice(0, CODE_LENGTH).forEach((digit, index) => {
      nextDigits[index] = digit;
    });
    const nextLength = combinedDigits.length >= CODE_LENGTH
      ? CODE_LENGTH
      : combinedDigits.length;
    updateDigits(nextDigits, Math.min(nextLength, CODE_LENGTH - 1));
  };

  return digits.map((digit, index) => (
    <input
      key={index}
      id={index === 0 ? firstInputId : undefined}
      ref={(element) => {
        inputRefs.current[index] = element;
      }}
      type="text"
      inputMode="numeric"
      pattern="[0-9]*"
      autoComplete={index === 0 ? "one-time-code" : "off"}
      maxLength={index === 0 ? CODE_LENGTH : 1}
      value={digit}
      disabled={disabled}
      onChange={(event) => handleChange(index, event)}
      onKeyDown={(event) => handleKeyDown(index, event)}
      onFocus={() => focusAvailableInput(index)}
      onClick={() => focusAvailableInput(index)}
      onPaste={handlePaste}
      onCut={(event) => event.preventDefault()}
      onSelect={(event) => {
        const input = event.currentTarget;
        if (input.selectionStart !== input.selectionEnd) {
          input.setSelectionRange(0, 0);
        }
      }}
      className={`${inputClassName}${digit && filledClassName ? ` ${filledClassName}` : ""}`.trim()}
      aria-label={`${labelPrefix} ${index + 1}`}
    />
  ));
}
