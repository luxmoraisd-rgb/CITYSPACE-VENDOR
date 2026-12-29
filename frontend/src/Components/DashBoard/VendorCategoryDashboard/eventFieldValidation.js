const EVENT_TEXT_INVALID_CHARACTERS = /[^\p{L}\p{N}\s.,!?;:'"&()/\\+@#%_-]/gu;
const EVENT_PLACE_INVALID_CHARACTERS = /[^\p{L}\p{N}\s.,'’&()/#:-]/gu;
const EVENT_DECIMAL_INPUT_PATTERN = /^\d*(?:\.\d*)?$/;
const EVENT_DECIMAL_PATTERN = /^(?:\d+(?:\.\d+)?|\.\d+)$/;
const EVENT_DURATION_INPUT_PATTERN = /^\d{0,3}(?:\.\d{0,2})?(?:\s*h(?:o(?:u(?:r(?:s)?)?)?)?)?$/i;
const EVENT_AGE_LIMIT_INPUT_PATTERN = /^\d{0,2}$/;

export const sanitizeEventText = (value) => String(value).replace(EVENT_TEXT_INVALID_CHARACTERS, "");
export const sanitizeEventPlace = (value) => String(value).replace(EVENT_PLACE_INVALID_CHARACTERS, "");

export const acceptEventDecimalInput = (value, previousValue) =>
  EVENT_DECIMAL_INPUT_PATTERN.test(value) ? value : previousValue;

export const acceptEventDurationInput = (value, previousValue) =>
  EVENT_DURATION_INPUT_PATTERN.test(value) ? value : previousValue;

export const acceptEventAgeLimitInput = (value, previousValue) =>
  EVENT_AGE_LIMIT_INPUT_PATTERN.test(value) ? value : previousValue;

export const parseEventDurationMinutes = (value) => {
  const match = /^\s*(\d{1,3}(?:\.\d{1,2})?)\s*(?:h(?:ours?)?)?\s*$/i.exec(String(value ?? ""));
  if (!match) return null;

  const minutes = Math.round(Number(match[1]) * 60);
  return Number.isSafeInteger(minutes) && minutes > 0 ? minutes : null;
};

export const formatEventDurationHours = (minutes) => {
  const durationMinutes = Number(minutes);
  if (!Number.isSafeInteger(durationMinutes) || durationMinutes <= 0) return "";
  const hours = (durationMinutes / 60).toFixed(2).replace(/\.?0+$/, "");
  return `${hours} hours`;
};

export const acceptFourDigitISODateInput = (value, previousValue) =>
  !value || isValidISODate(value) ? value : previousValue;

export const isValidEventDecimal = (value) =>
  value !== "" && value != null && EVENT_DECIMAL_PATTERN.test(String(value));

export const isValidISODate = (value) => {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(value)) return false;
  const date = new Date(`${value}T00:00:00Z`);
  return !Number.isNaN(date.getTime()) && date.toISOString().slice(0, 10) === value;
};

export const formatEventDateForDisplay = (value) => {
  let year;
  let month;
  let day;

  if (Array.isArray(value) && value.length >= 3) {
    [year, month, day] = value.map(Number);
  } else {
    const date = String(value ?? "").trim();
    const isoMatch = /^(\d{4})-(\d{1,2})-(\d{1,2})(?:$|T)/.exec(date);
    const commaMatch = /^(\d{4}),\s*(\d{1,2}),\s*(\d{1,2})$/.exec(date);
    const usMatch = /^(\d{1,2})\/(\d{1,2})\/(\d{4})$/.exec(date);
    if (isoMatch || commaMatch) {
      [, year, month, day] = (isoMatch || commaMatch).map(Number);
    } else if (usMatch) {
      [, month, day, year] = usMatch.map(Number);
    } else {
      return "";
    }
  }

  const isoDate = `${String(year).padStart(4, "0")}-${String(month).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
  if (!isValidISODate(isoDate)) return "";
  return `${String(month).padStart(2, "0")}/${String(day).padStart(2, "0")}/${String(year).padStart(4, "0")}`;
};

export const isValidEventTime = (value) =>
  /^(?:[01]\d|2[0-3]):[0-5]\d(?::[0-5]\d)?$/.test(value);

export const validateEventRow = (row) => {
  if (row.price !== "" && row.price != null && !isValidEventDecimal(row.price)) {
    return "Enter a valid starting price using numbers and decimals only.";
  }
  if (row.date && !isValidISODate(row.date)) {
    return "Enter a valid event date.";
  }
  if (row.startTime && !isValidEventTime(row.startTime)) {
    return "Enter a valid event start time.";
  }
  return "";
};

export const validateEventForSave = (row) => {
  if (!String(row.eventName || "").trim()) return "Event name is required.";
  if (!String(row.category || "").trim()) return "Event category is required.";
  if (!isValidISODate(String(row.date || ""))) return "Enter a valid event date.";
  if (!isValidEventTime(String(row.startTime || ""))) return "Enter a valid event start time.";
  if (parseEventDurationMinutes(row.duration) === null) {
    return "Enter a valid event duration greater than 0 hours.";
  }
  if (!isValidEventDecimal(row.price)) {
    return "Enter a valid starting price using numbers and decimals only.";
  }
  return validateEventRow(row);
};
