import { useEffect, useRef, useState } from "react";
import { CalendarDays } from "lucide-react";
import { isValidISODate } from "./eventFieldValidation";

const TIME_SLOT_WEEKDAYS = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"];
const MONTHS = Array.from({ length: 12 }, (_, index) =>
  new Date(2000, index, 1).toLocaleString("en-US", { month: "short" }),
);

const formatISODate = (isoDate) => {
  if (!isValidISODate(String(isoDate || ""))) return "";
  const [year, month, day] = String(isoDate).split("-");
  return `${day}-${month}-${year}`;
};

const formatDateInput = (input) => {
  const digits = input.replace(/\D/g, "").slice(0, 8);
  if (digits.length <= 2) return digits;
  if (digits.length <= 4) return `${digits.slice(0, 2)}-${digits.slice(2)}`;
  return `${digits.slice(0, 2)}-${digits.slice(2, 4)}-${digits.slice(4)}`;
};

const parseDisplayDate = (displayDate) => {
  const match = /^(\d{2})-(\d{2})-(\d{4})$/.exec(displayDate);
  if (!match) return "";
  const [, dayText, monthText, yearText] = match;
  const day = Number(dayText);
  const month = Number(monthText);
  const year = Number(yearText);
  const date = new Date(year, month - 1, day);
  if (
    date.getFullYear() !== year ||
    date.getMonth() !== month - 1 ||
    date.getDate() !== day
  ) {
    return "";
  }
  return `${yearText}-${monthText}-${dayText}`;
};

export default function CalendarDatePicker({
  value = "",
  onChange,
  min,
  max,
  required,
  format,
  placeholder = "Select date",
  ariaLabel = "Select date",
  customCalendar = false,
}) {
  const pickerRef = useRef(null);
  const calendarRef = useRef(null);
  const [isOpen, setIsOpen] = useState(false);
  const [calendarView, setCalendarView] = useState("days");
  const [dateDraft, setDateDraft] = useState(() => formatISODate(value));
  const [visibleMonth, setVisibleMonth] = useState(() => {
    if (isValidISODate(String(value || ""))) {
      const [year, month] = String(value).split("-").map(Number);
      return new Date(year, month - 1, 1);
    }
    const today = new Date();
    return new Date(today.getFullYear(), today.getMonth(), 1);
  });

  useEffect(() => {
    if (!isOpen) return undefined;
    const closeCalendar = (event) => {
      if (
        !calendarRef.current?.contains(event.target) &&
        !pickerRef.current?.contains(event.target)
      ) {
        setIsOpen(false);
      }
    };
    document.addEventListener("mousedown", closeCalendar);
    return () => document.removeEventListener("mousedown", closeCalendar);
  }, [isOpen]);

  const openPicker = () => {
    if (customCalendar) {
      setIsOpen((current) => !current);
      return;
    }
    if (typeof pickerRef.current?.showPicker === "function") {
      pickerRef.current.showPicker();
    } else {
      pickerRef.current?.click();
    }
  };
  const calendarButton = (
    <button
      type="button"
      className="vm-calendar-date-button"
      aria-hidden="true"
      tabIndex={-1}
      onClick={openPicker}
    >
      <CalendarDays size={16} aria-hidden="true" />
    </button>
  );

  if (customCalendar) {
    const year = visibleMonth.getFullYear();
    const month = visibleMonth.getMonth();
    const minYear = min ? Number(min.slice(0, 4)) : 1;
    const maxYear = max ? Number(max.slice(0, 4)) : 9999;
    const yearPageStart = Math.floor(year / 10) * 10;
    const firstWeekday = new Date(year, month, 1).getDay();
    const daysInMonth = new Date(year, month + 1, 0).getDate();
    const days = [
    ...Array.from({ length: firstWeekday }, () => null),
    ...Array.from({ length: daysInMonth }, (_, index) => index + 1),
    ];
    const toISODate = (day) =>
    `${year}-${String(month + 1).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
    const isDisabled = (day) => {
    const isoDate = toISODate(day);
    return (min && isoDate < min) || (max && isoDate > max);
    };
    const isMonthDisabled = (monthIndex) => {
    const firstDate = `${year}-${String(monthIndex + 1).padStart(2, "0")}-01`;
    const lastDate = `${year}-${String(monthIndex + 1).padStart(2, "0")}-${String(new Date(year, monthIndex + 1, 0).getDate()).padStart(2, "0")}`;
    return (min && lastDate < min) || (max && firstDate > max);
    };
    const selectDate = (isoDate) => {
    onChange(isoDate);
    setDateDraft(formatISODate(isoDate));
    setIsOpen(false);
    setCalendarView("days");
    };

    return (
    <div className="vm-calendar-date-control vm-time-slot-calendar" ref={calendarRef}>
      <input
        ref={pickerRef}
        type="text"
        value={dateDraft}
        required={required}
        placeholder="DD-MM-YYYY"
        aria-label={ariaLabel}
        inputMode="numeric"
        pattern="\d{2}-\d{2}-\d{4}"
        maxLength={10}
        onChange={(event) => {
          const formatted = formatDateInput(event.target.value);
          setDateDraft(formatted);
          const isoDate = parseDisplayDate(formatted);
          if (
            isValidISODate(isoDate) &&
            (!min || isoDate >= min) &&
            (!max || isoDate <= max)
          ) {
            onChange(isoDate);
            const [selectedYear, selectedMonth] = isoDate.split("-").map(Number);
            setVisibleMonth(new Date(selectedYear, selectedMonth - 1, 1));
          } else {
            onChange("");
          }
        }}
        onBlur={() => {
          const isoDate = parseDisplayDate(dateDraft);
          if (
            !isValidISODate(isoDate) ||
            (min && isoDate < min) ||
            (max && isoDate > max)
          ) {
            setDateDraft("");
            onChange("");
          }
        }}
        onClick={() => setIsOpen(true)}
      />
      {calendarButton}
      {isOpen && (
        <div className="vm-time-slot-calendar-popup" role="dialog" aria-label="Choose date">
          <div className="vm-time-slot-calendar-header">
            <button
              type="button"
              aria-label={calendarView === "years" ? "Previous years" : "Previous month"}
              onClick={() => {
                if (calendarView === "years") {
                  setVisibleMonth(new Date(yearPageStart - 10, month, 1));
                } else if (calendarView === "months") {
                  setVisibleMonth(new Date(year - 1, month, 1));
                } else {
                  setVisibleMonth(new Date(year, month - 1, 1));
                }
              }}
              disabled={
                calendarView === "years"
                  ? yearPageStart <= minYear
                  : calendarView === "months"
                    ? year <= minYear
                    : Boolean(min && `${year}-${String(month + 1).padStart(2, "0")}` <= min.slice(0, 7))
              }
            >
              ‹
            </button>
            <div className="vm-time-slot-calendar-title">
              {calendarView === "years" ? (
                <strong>{yearPageStart}–{Math.min(yearPageStart + 9, maxYear)}</strong>
              ) : (
                <>
                  <button type="button" onClick={() => setCalendarView("months")}>
                    {calendarView === "months" ? "Choose month" : visibleMonth.toLocaleString("en-US", { month: "long" })}
                  </button>
                  <button type="button" onClick={() => setCalendarView("years")}>{year}</button>
                </>
              )}
            </div>
            <button
              type="button"
              aria-label={calendarView === "years" ? "Next years" : "Next month"}
              onClick={() => {
                if (calendarView === "years") {
                  setVisibleMonth(new Date(yearPageStart + 10, month, 1));
                } else if (calendarView === "months") {
                  setVisibleMonth(new Date(year + 1, month, 1));
                } else {
                  setVisibleMonth(new Date(year, month + 1, 1));
                }
              }}
              disabled={
                calendarView === "years"
                  ? yearPageStart + 10 > maxYear
                  : calendarView === "months"
                    ? year >= maxYear
                    : Boolean(max && `${year}-${String(month + 1).padStart(2, "0")}` >= max.slice(0, 7))
              }
            >
              ›
            </button>
          </div>
          {calendarView === "days" && (
            <>
              <div className="vm-time-slot-weekdays" aria-hidden="true">
                {TIME_SLOT_WEEKDAYS.map((weekday) => <span key={weekday}>{weekday}</span>)}
              </div>
              <div className="vm-time-slot-days">
                {days.map((day, index) =>
                  day === null ? <span key={`empty-${index}`} /> : (
                    <button
                      type="button"
                      key={day}
                      className={value === toISODate(day) ? "is-selected" : ""}
                      disabled={isDisabled(day)}
                      onClick={() => selectDate(toISODate(day))}
                    >
                      {day}
                    </button>
                  ),
                )}
              </div>
            </>
          )}
          {calendarView === "months" && (
            <div className="vm-time-slot-options-grid">
              {MONTHS.map((monthName, monthIndex) => (
                <button
                  type="button"
                  key={monthName}
                  className={month === monthIndex ? "is-selected" : ""}
                  disabled={isMonthDisabled(monthIndex)}
                  onClick={() => {
                    setVisibleMonth(new Date(year, monthIndex, 1));
                    setCalendarView("days");
                  }}
                >
                  {monthName}
                </button>
              ))}
            </div>
          )}
          {calendarView === "years" && (
            <div className="vm-time-slot-options-grid vm-time-slot-year-grid">
              {Array.from({ length: 12 }, (_, index) => yearPageStart - 1 + index).map((optionYear) => (
                <button
                  type="button"
                  key={optionYear}
                  className={year === optionYear ? "is-selected" : ""}
                  disabled={optionYear < minYear || optionYear > maxYear}
                  onClick={() => {
                    setVisibleMonth(new Date(optionYear, month, 1));
                    setCalendarView("months");
                  }}
                >
                  {optionYear}
                </button>
              ))}
            </div>
          )}
        </div>
      )}
    </div>
    );
  }

  if (format === "YYYY-MM-DD") {
    return (
      <div className="vm-calendar-date-control">
        <input
          type="text"
          value={value}
          required={required}
          placeholder={placeholder}
          aria-label={ariaLabel}
          inputMode="numeric"
          pattern="\\d{4}-\\d{2}-\\d{2}"
          maxLength={10}
          onChange={(event) => onChange(event.target.value)}
        />
        {calendarButton}
        <input
          ref={pickerRef}
          className="vm-calendar-date-native-picker"
          type="date"
          aria-hidden="true"
          tabIndex={-1}
          min={min}
          max={max}
          value={isValidISODate(String(value || "")) ? value : ""}
          onChange={(event) => onChange(event.target.value)}
        />
      </div>
    );
  }

  return (
    <div className="vm-calendar-date-control">
      <input
        ref={pickerRef}
        type="date"
        value={value}
        required={required}
        min={min}
        max={max}
        aria-label={ariaLabel}
        onChange={(event) => onChange(event.target.value)}
      />
      {calendarButton}
    </div>
  );
}
