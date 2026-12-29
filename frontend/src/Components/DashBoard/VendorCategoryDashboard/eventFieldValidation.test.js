import assert from "node:assert/strict";
import { describe, it } from "node:test";
import {
  acceptEventAgeLimitInput,
  acceptEventDecimalInput,
  acceptEventDurationInput,
  acceptFourDigitISODateInput,
  formatEventDurationHours,
  formatEventDateForDisplay,
  isValidEventDecimal,
  isValidEventTime,
  isValidISODate,
  parseEventDurationMinutes,
  sanitizeEventPlace,
  sanitizeEventText,
  validateEventForSave,
  validateEventRow,
} from "./eventFieldValidation.js";

describe("My Events field validation", () => {
  it("allows normal text, digits, spaces, and useful punctuation", () => {
    for (const value of ["Summer 2026!", "2.5 hours", "18+", "A&B's show"]) {
      assert.equal(sanitizeEventText(value), value);
    }
    assert.equal(sanitizeEventText("Event 🎉"), "Event ");
  });

  it("allows place names and address punctuation while removing unsupported characters", () => {
    assert.equal(sanitizeEventPlace("Hall #2, 1st Floor"), "Hall #2, 1st Floor");
    assert.equal(sanitizeEventPlace("Venue 🏟️"), "Venue ");
  });

  it("accepts decimal prices and rejects exponent notation, letters, and malformed decimals", () => {
    for (const value of ["0", "125", "125.50", ".75"]) {
      assert.equal(isValidEventDecimal(value), true);
    }
    for (const value of ["", "1.", "1e3", "1E3", "12abc", "1.2.3", "-5"]) {
      assert.equal(isValidEventDecimal(value), false);
    }
    assert.equal(acceptEventDecimalInput("12.5", "12"), "12.5");
    assert.equal(acceptEventDecimalInput("12e3", "12"), "12");
  });

  it("limits event duration values while allowing decimal hours and an hours suffix", () => {
    assert.equal(acceptEventDurationInput("2.5 hours", ""), "2.5 hours");
    assert.equal(acceptEventDurationInput("999.99", ""), "999.99");
    assert.equal(acceptEventDurationInput("1000", "999"), "999");
    assert.equal(acceptEventDurationInput("2.5 days", "2.5"), "2.5");
    assert.equal(parseEventDurationMinutes("2.5 hours"), 150);
    assert.equal(parseEventDurationMinutes("2"), 120);
    assert.equal(parseEventDurationMinutes("0 hours"), null);
    assert.equal(parseEventDurationMinutes("2.5 days"), null);
    assert.equal(formatEventDurationHours(150), "2.5 hours");
  });

  it("limits event age limits to two digits", () => {
    assert.equal(acceptEventAgeLimitInput("12", ""), "12");
    assert.equal(acceptEventAgeLimitInput("20", ""), "20");
    assert.equal(acceptEventAgeLimitInput("123", "12"), "12");
    assert.equal(acceptEventAgeLimitInput("12a", "12"), "12");
  });

  it("keeps event dates within the four-digit ISO year range", () => {
    assert.equal(acceptFourDigitISODateInput("2025-06-03", ""), "2025-06-03");
    assert.equal(acceptFourDigitISODateInput("234567-06-03", "2025-06-03"), "2025-06-03");
    assert.equal(acceptFourDigitISODateInput("", "2025-06-03"), "");
  });

  it("accepts only real ISO dates and valid 24-hour times", () => {
    assert.equal(isValidISODate("2024-02-29"), true);
    assert.equal(isValidISODate("2025-02-29"), false);
    assert.equal(isValidISODate("2025-13-01"), false);
    assert.equal(isValidEventTime("09:30"), true);
    assert.equal(isValidEventTime("23:59"), true);
    assert.equal(isValidEventTime("24:00"), false);
    assert.equal(isValidEventTime("9:30"), false);
  });

  it("formats event dates consistently for the My Events listing", () => {
    assert.equal(formatEventDateForDisplay("2025-06-03"), "06/03/2025");
    assert.equal(formatEventDateForDisplay("2025-06-03T00:00:00"), "06/03/2025");
    assert.equal(formatEventDateForDisplay([2025, 6, 3]), "06/03/2025");
    assert.equal(formatEventDateForDisplay("6/3/2025"), "06/03/2025");
    assert.equal(formatEventDateForDisplay("2025-02-29"), "");
  });

  it("blocks invalid prices, dates, and times before saving an event", () => {
    const valid = { price: "15.25", date: "2025-06-30", startTime: "19:45" };
    assert.equal(validateEventRow(valid), "");
    assert.match(validateEventRow({ ...valid, price: "1e3" }), /starting price/i);
    assert.match(validateEventRow({ ...valid, date: "2025-02-29" }), /date/i);
    assert.match(validateEventRow({ ...valid, startTime: "25:00" }), /time/i);
  });

  it("requires the event fields accepted by the save API", () => {
    const valid = {
      eventName: "Summer show",
      category: "Music",
      date: "2025-06-30",
      startTime: "19:45",
      duration: "2.5 hours",
      price: "15.25",
    };
    assert.equal(validateEventForSave(valid), "");
    assert.match(validateEventForSave({ ...valid, eventName: "" }), /event name/i);
    assert.match(validateEventForSave({ ...valid, duration: "" }), /duration/i);
    assert.match(validateEventForSave({ ...valid, price: "" }), /starting price/i);
  });
});
