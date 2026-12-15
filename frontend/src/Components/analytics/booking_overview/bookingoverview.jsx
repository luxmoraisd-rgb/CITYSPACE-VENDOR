import { useCallback, useEffect, useMemo, useState } from "react";
import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { ArrowDownRight, ArrowUpRight, Download } from "lucide-react";
import AnalyticsTopbar from "../AnalyticsTopbar";
import chartColors from "../analyticsChartColors";
import AnalyticsDataState from "../AnalyticsDataState";
import downloadCSV from "../analyticsCsv";
import { getAnalyticsVendorId, getBookings } from "../../../API/analyticsApi";
import "./bookingoverview.css";

const STATUS_FIELDS = [
  { key: "confirmed", label: "Confirmed", color: "#4CAF50", improvesWhen: "increase" },
  { key: "pending", label: "Pending", color: "#FF9800", improvesWhen: "decrease" },
  { key: "cancelled", label: "Cancelled", color: "#F44336", improvesWhen: "decrease" },
];

const SUMMARY_FIELDS = [
  { key: "totalBookings", growthKey: "totalBookingsGrowth", label: "Total Bookings", improvesWhen: "increase" },
  { key: "confirmedBookings", growthKey: "confirmedBookingsGrowth", label: "Confirmed", improvesWhen: "increase" },
  { key: "pendingBookings", growthKey: "pendingBookingsGrowth", label: "Pending", improvesWhen: "decrease" },
  { key: "cancelledBookings", growthKey: "cancelledBookingsGrowth", label: "Cancelled", improvesWhen: "decrease" },
];

const EMPTY_BOOKINGS = [];
const formatNumber = (value) => Number(value).toLocaleString("en-IN");

const dateFromISO = (value) => new Date(`${value}T00:00:00Z`);

const getPeriodLabel = (key, period) => {
  if (period === "yearly") return key;
  if (period === "monthly") {
    return dateFromISO(`${key}-01`).toLocaleDateString("en-US", {
      month: "short",
      year: "numeric",
      timeZone: "UTC",
    });
  }

  const start = dateFromISO(key);
  const end = new Date(start);
  end.setUTCDate(end.getUTCDate() + 6);
  const startLabel = start.toLocaleDateString("en-US", {
    month: "short",
    day: "numeric",
    timeZone: "UTC",
  });
  const endLabel = end.toLocaleDateString("en-US", {
    month: start.getUTCMonth() === end.getUTCMonth() ? undefined : "short",
    day: "numeric",
    timeZone: "UTC",
  });
  return `${startLabel}-${endLabel}`;
};

function BookingTooltip({ active, payload, label }) {
  if (!active || !payload?.length) return null;
  const values = Object.fromEntries(payload.map((entry) => [entry.dataKey, entry.value]));
  const visibleStatuses = STATUS_FIELDS.filter(
    ({ key }) => key !== "pending" || Number(values[key]) > 0,
  );

  return (
    <div className="booking-tooltip">
      <strong>{label}</strong>
      {visibleStatuses.map(({ key, label: statusLabel, color }) => (
        <div key={key}>
          <span style={{ backgroundColor: color }} />
          {statusLabel}
          <b>{formatNumber(values[key] || 0)}</b>
        </div>
      ))}
    </div>
  );
}

export default function BookingOverview() {
  const [period, setPeriod] = useState("weekly");
  const [reload, setReload] = useState(0);
  const vendorId = getAnalyticsVendorId();
  const requestKey = `${vendorId}:${period}:${reload}`;
  const [requestResult, setRequestResult] = useState(null);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!vendorId) {
          throw new Error("Vendor ID is unavailable. Please sign in again.");
        }
        return getBookings(vendorId, period);
      })
      .then((data) => {
        if (active) setRequestResult({ key: requestKey, data, error: "" });
      })
      .catch((loadError) => {
        if (active) {
          setRequestResult({
            key: requestKey,
            data: null,
            error:
              loadError?.response?.data?.message ||
              loadError?.message ||
              "Unable to load analytics data.",
          });
        }
      });

    return () => {
      active = false;
    };
  }, [vendorId, period, requestKey]);

  const requestMatches = requestResult?.key === requestKey;
  const bookingAnalytics = requestMatches ? requestResult.data : null;
  const loading = !requestMatches;
  const error = requestMatches ? requestResult.error : "";
  const retry = useCallback(() => setReload((count) => count + 1), []);
  const bookings = Array.isArray(bookingAnalytics?.statistics)
    ? bookingAnalytics.statistics
    : EMPTY_BOOKINGS;
  const chartData = useMemo(
    () =>
      bookings
        .map((row) => ({
          period: getPeriodLabel(row.period, period),
          confirmed: Number(row.confirmedBookings) || 0,
          pending: Number(row.pendingBookings) || 0,
          cancelled: Number(row.cancelledBookings) || 0,
          totalBookings: Number(row.totalBookings) || 0,
        }))
        .slice(-6),
    [bookings, period],
  );
  const summaryCards = SUMMARY_FIELDS.map((field) => {
    const growth = bookingAnalytics?.[field.growthKey];
    return {
      ...field,
      value: Number(bookingAnalytics?.[field.key]) || 0,
      trend: Number.isFinite(growth)
        ? {
            growth,
            positive:
              growth === 0 ||
              (field.improvesWhen === "increase" ? growth > 0 : growth < 0),
          }
        : null,
      comparisonLabel:
        period === "yearly"
          ? "vs previous year"
          : period === "weekly"
            ? "vs previous 3 weeks"
            : "vs previous 3 months",
      noComparisonLabel: "No previous-period comparison",
    };
  });

  const downloadReport = () => {
    const rows = [
      ["Date/Period", "Confirmed", "Pending", "Cancelled", "Total Bookings"],
      ...chartData.map((row) => [
        row.period,
        row.confirmed,
        row.pending,
        row.cancelled,
        row.totalBookings,
      ]),
    ];
    downloadCSV(rows, `booking-overview-${period}-report.csv`);
  };

  return (
    <div className="booking-overview-page">
      <AnalyticsTopbar />
      <main className="booking-overview-content">
        <AnalyticsDataState
          loading={loading}
          error={error}
          retry={retry}
          hasData={bookings.length > 0}
          emptyMessage="No booking data is available."
        >
        <section className="booking-summary-cards" aria-label="Booking summary">
          {summaryCards.map((card) => {
            const TrendIcon = card.trend?.growth < 0 ? ArrowDownRight : ArrowUpRight;
            return (
              <article className="booking-summary-card" key={card.key}>
                <h2>{card.label}</h2>
                <strong>{formatNumber(card.value)}</strong>
                <p className={`booking-summary-trend${card.trend?.positive ? " is-positive" : " is-negative"}`}>
                  {card.trend ? (
                    <>
                      <TrendIcon size={16} aria-hidden="true" />
                      {card.trend.growth > 0 ? "+" : ""}
                      {card.trend.growth.toFixed(1)}%
                      <span>{card.comparisonLabel}</span>
                    </>
                  ) : (
                    <>{card.noComparisonLabel}</>
                  )}
                </p>
              </article>
            );
          })}
        </section>

        <section className="booking-chart-panel" aria-label="Booking overview chart">
          <header className="booking-chart-heading">
            <div>
              <h2>Booking Overview</h2>
              <p>Booking status by selected period</p>
            </div>
            <button
              type="button"
              className="booking-download-button"
              onClick={downloadReport}
            >
              <Download size={15} />
              Download Report
            </button>
          </header>

          <div className="booking-chart-toolbar">
            <fieldset className="booking-period-filter">
              <legend>Time period</legend>
              {["weekly", "monthly", "yearly"].map((option) => (
                <button
                  key={option}
                  type="button"
                  className={period === option ? "is-selected" : ""}
                  aria-pressed={period === option}
                  onClick={() => setPeriod(option)}
                >
                  {option[0].toUpperCase() + option.slice(1)}
                </button>
              ))}
            </fieldset>
          </div>

          <div className="booking-chart-legend" aria-label="Booking status legend">
            {STATUS_FIELDS.map((status) => (
              <span key={status.key}>
                <i style={{ backgroundColor: status.color }} />
                {status.label}
              </span>
            ))}
          </div>

          {chartData.length ? (
            <div className="booking-chart">
              <ResponsiveContainer width="100%" height="100%">
                <BarChart
                  data={chartData}
                  margin={{ top: 16, right: 12, bottom: 14, left: 0 }}
                  barCategoryGap="22%"
                  barGap={3}
                >
                  <CartesianGrid stroke={chartColors.grid} vertical={false} />
                  <XAxis
                    dataKey="period"
                    tick={{ fill: "#6e695e", fontSize: 11 }}
                    tickLine={false}
                    axisLine={{ stroke: "#e5dcc9" }}
                    minTickGap={18}
                    label={{ value: "Period", position: "insideBottom", offset: -8, fill: "#6e695e", fontSize: 11 }}
                  />
                  <YAxis
                    allowDecimals={false}
                    tick={{ fill: "#6e695e", fontSize: 11 }}
                    tickLine={false}
                    axisLine={false}
                    width={42}
                    label={{ value: "Bookings", angle: -90, position: "insideLeft", fill: "#6e695e", fontSize: 11 }}
                  />
                  <Tooltip content={<BookingTooltip />} cursor={{ fill: "#fffbeb" }} />
                  {STATUS_FIELDS.map((status) => (
                    <Bar
                      key={status.key}
                      dataKey={status.key}
                      name={status.label}
                      stackId="bookings"
                      fill={status.color}
                      maxBarSize={58}
                    />
                  ))}
                </BarChart>
              </ResponsiveContainer>
            </div>
          ) : (
            <div className="booking-empty-state" role="status">
              <strong>No booking data for this selection</strong>
              <p>Booking activity is not available for this period.</p>
            </div>
          )}
        </section>
        </AnalyticsDataState>
      </main>
    </div>
  );
}
