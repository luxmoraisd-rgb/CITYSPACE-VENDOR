
import { useCallback, useEffect, useMemo, useState } from "react";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  LabelList,
  Tooltip,
  ResponsiveContainer,
} from "recharts";
import {
  ArrowUpRight,
  CalendarDays,
  ChevronDown,
  Download,
} from "lucide-react";
import AnalyticsTopbar from "../AnalyticsTopbar";
import chartColors from "../analyticsChartColors";
import AnalyticsDataState from "../AnalyticsDataState";
import downloadCSV from "../analyticsCsv";
import { getAnalyticsVendorId, getRevenue } from "../../../API/analyticsApi";
import "./revenue.css";

const formatCurrency = (value) =>
  `Γé╣${Number(value).toLocaleString("en-IN", { maximumFractionDigits: 0 })}`;
const EMPTY_LIST = [];
const compareByMonth = (left, right) =>
  new Date(left.month).getTime() - new Date(right.month).getTime();

const buildDurationData = (series, key, monthRange) => {
  const sorted = series.slice().sort(
    monthRange === 72
      ? (left, right) => left.year - right.year
      : compareByMonth,
  );
  if (monthRange !== 72) {
    return sorted.slice(-monthRange).map((item) => ({
      ...item,
      period: item.month,
      chartValue: Number(item[key]) || 0,
    }));
  }

  return sorted.map((item) => ({
    ...item,
    period: String(item.year),
    chartValue: Number(item[key]) || 0,
  }));
};

const generatePoints = (data, key) => {
  if (!data || data.length === 0) return "";

  const values = data.map((item) => Number(item[key]));
  const max = Math.max(...values);
  const min = Math.min(...values);

  return data
    .map((item, index) => {
      const x =
        data.length === 1
          ? 42
          : 2 + (index / (data.length - 1)) * 80;

      const y =
        max === min
          ? 25
          : 43 - ((Number(item[key]) - min) / (max - min)) * 41;

      return `${x},${y}`;
    })
    .join(" ");
};

export default function Revenue() {
  const [monthRange, setMonthRange] = useState(6);
  const revenuePeriod = monthRange === 72 ? "maximum" : `${monthRange}months`;
  const [reload, setReload] = useState(0);
  const vendorId = getAnalyticsVendorId();
  const requestKey = `${vendorId}:${revenuePeriod}:${reload}`;
  const [requestResult, setRequestResult] = useState(null);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!vendorId) {
          throw new Error("Vendor ID is unavailable. Please sign in again.");
        }
        return getRevenue(vendorId, revenuePeriod);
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
  }, [vendorId, revenuePeriod, requestKey]);

  const requestMatches = requestResult?.key === requestKey;
  const revenueData = requestMatches ? requestResult.data : null;
  const loading = !requestMatches;
  const error = requestMatches ? requestResult.error : "";
  const retry = useCallback(() => setReload((count) => count + 1), []);
  const chartRevenue = Array.isArray(
    monthRange === 72 ? revenueData?.yearlyRevenue : revenueData?.monthlyRevenue,
  )
    ? monthRange === 72
      ? revenueData.yearlyRevenue
      : revenueData.monthlyRevenue
    : EMPTY_LIST;

  const selectedSeries = useMemo(
    () => ({
      label: "Revenue",
      data: chartRevenue,
      key: "revenue",
      color: chartColors.bright,
      format: formatCurrency,
    }),
    [chartRevenue],
  );
  const chartData = useMemo(
    () => buildDurationData(selectedSeries.data, selectedSeries.key, monthRange),
    [monthRange, selectedSeries],
  );
  const visibleRevenue = useMemo(
    () => buildDurationData(chartRevenue, "revenue", monthRange),
    [monthRange, chartRevenue],
  );
  const totalRevenue = visibleRevenue.reduce(
    (total, item) => total + item.chartValue,
    0,
  );
  const totalBookings = Number(revenueData?.totalBookings) || 0;
  const totalCustomers = Number(revenueData?.totalCustomers) || 0;
  const durationLabel = {
    6: "Last 6 Months",
    12: "Last 1 Year",
    72: "Maximum (Last 6 Years)",
  }[monthRange];
  const chartGranularity = monthRange === 72 ? "year" : "month";

  const formatGrowth = (growth) =>
    Number.isFinite(growth) ? `${growth > 0 ? "+" : ""}${growth.toFixed(1)}%` : "ΓÇö";

  const exportReport = () => {
    const rows = [
      [chartGranularity === "year" ? "Year" : "Month", `${selectedSeries.label} - ${durationLabel}`],
      ...chartData.map((item) => [item.period, item.chartValue]),
    ];
    const durationSlug = monthRange === 72 ? "last-6-years" : `${monthRange}-months`;
    downloadCSV(rows, `revenue-report-${durationSlug}.csv`);
  };

  const maximumValue = Math.max(0, ...chartData.map((item) => item.chartValue));
  const axisStep = maximumValue
    ? Math.ceil(maximumValue / 5 / 10 ** Math.floor(Math.log10(maximumValue))) *
      10 ** Math.floor(Math.log10(maximumValue))
    : 1;
  const axisMaximum = axisStep * 5;
  const axisTicks = Array.from({ length: 6 }, (_, index) => axisStep * index);
  const monthTicks = chartData
    .filter(
      (_, index) =>
        chartData.length <= 12 ||
        index % Math.ceil(chartData.length / 12) === 0 ||
        index === chartData.length - 1,
    )
    .map((item) => item.period);
  const formatAxisValue = (value) =>
    `Γé╣${value === 0 ? "0" : (value / 100000).toFixed(value % 100000 ? 1 : 0)}${value ? "L" : ""}`;

  return (
    <div className="revenue-page">
      <AnalyticsTopbar />
      <main className="revenue-main">
        <AnalyticsDataState
          loading={loading}
          error={error}
          retry={retry}
          hasData={chartRevenue.length > 0}
          emptyMessage="No revenue data is available."
        >
        <section className="revenue-cards" aria-label="Revenue summary">
          <article className="revenue-card revenue-card--metric">
            <h3>Total Revenue</h3>
            <strong>Γé╣{(totalRevenue / 100000).toFixed(1)}L</strong>
            <div className="revenue-card-footer">
              <span>
                <ArrowUpRight size={18} /> {formatGrowth(revenueData?.revenueGrowth)}
              </span>
              <svg viewBox="0 0 84 50" aria-hidden="true">
                <polyline points={generatePoints(visibleRevenue, "chartValue")} />
              </svg>
            </div>
          </article>

          <article className="revenue-card revenue-card--metric">
            <h3>Total Bookings</h3>
            <strong>{totalBookings.toLocaleString("en-IN")}</strong>
            <div className="revenue-card-footer">
              <span><ArrowUpRight size={18} /> {formatGrowth(revenueData?.bookingGrowth)}</span>
            </div>
          </article>

          <article className="revenue-card revenue-card--metric">
            <h3>Customers</h3>
            <strong>{totalCustomers.toLocaleString("en-IN")}</strong>
            <div className="revenue-card-footer">
              <span><ArrowUpRight size={18} /> {formatGrowth(revenueData?.customerGrowth)}</span>
            </div>
          </article>

          <article className="revenue-card revenue-card--service">
            <h3>Popular Services</h3>
            <strong>{revenueData?.popularService || "N/A"}</strong>
          </article>

        </section>

        <section className="revenue-panel">
          <header className="revenue-panel-header">
            <div>
              <h2>{selectedSeries.label}</h2>
              <p>{selectedSeries.label} performance by {chartGranularity}</p>
            </div>
            <div className="revenue-panel-actions">
              <label className="revenue-range">
                <CalendarDays size={14} />
                <select value={monthRange} onChange={(event) => setMonthRange(Number(event.target.value))} aria-label="Chart month range">
                  <option value={6}>Last 6 Months</option>
                  <option value={12}>Last 1 Year</option>
                  <option value={72}>Maximum</option>
                </select>
                <ChevronDown size={14} />
              </label>
              <button type="button" className="revenue-export" onClick={exportReport}><Download size={14} /> Export</button>
            </div>
          </header>

          <div className="revenue-chart" role="img" aria-label={`${chartGranularity === "year" ? "Yearly" : "Monthly"} ${selectedSeries.label.toLowerCase()} bar chart`}>
            <ResponsiveContainer width="100%" height="100%">
              <BarChart data={chartData} margin={{ top: 35, right: 10, left: 12, bottom: 5 }}>
                <CartesianGrid stroke={chartColors.grid} vertical={false} />
                <XAxis dataKey="period" ticks={monthTicks} interval={0} tick={{ fill: "#9a6305", fontWeight: 700 }} axisLine={{ stroke: "#e5dcc9" }} tickLine={false} />
                <YAxis domain={[0, axisMaximum]} ticks={axisTicks} tickFormatter={formatAxisValue} tick={{ fill: "#14161d", fontSize: 14 }} axisLine={false} tickLine={false} label={{ value: selectedSeries.label, angle: -90, position: "insideLeft", fill: "#6e695e", fontSize: 11 }} />
                <Tooltip formatter={(value) => [selectedSeries.format(value), selectedSeries.label]} />
                <Bar dataKey="chartValue" name={selectedSeries.label} fill={selectedSeries.color} radius={[8, 8, 0, 0]} maxBarSize={118}>
                  <LabelList
                    dataKey="chartValue"
                    position="top"
                    formatter={(value) => selectedSeries.format(value)}
                    fill={chartColors.label}
                    fontSize={10}
                    fontWeight={800}
                  />
                </Bar>
              </BarChart>
            </ResponsiveContainer>
          </div>
        </section>
        </AnalyticsDataState>
      </main>
    </div>
  );
}
