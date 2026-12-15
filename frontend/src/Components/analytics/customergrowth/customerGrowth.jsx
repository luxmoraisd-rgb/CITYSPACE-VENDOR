import { useCallback, useEffect, useState } from "react";
import {
  Bar,
  BarChart,
  CartesianGrid,
  LabelList,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import {
  ArrowDownRight,
  ArrowUpRight,
  CircleUserRound,
  UserPlus,
  UsersRound,
  Heart,
} from "lucide-react";
import AnalyticsTopbar from "../AnalyticsTopbar";
import chartColors from "../analyticsChartColors";
import AnalyticsDataState from "../AnalyticsDataState";
import { getAnalyticsVendorId, getCustomerGrowth } from "../../../API/analyticsApi";
import "./customerGrowth.css";

const KPI_ICONS = {
  totalCustomers: UsersRound,
  newCustomers: UserPlus,
  oldCustomers: CircleUserRound,
  retentionRate: Heart,
};

const FILTERS = [
  { key: "monthly", label: "Monthly" },
  { key: "weekly", label: "Weekly" },
];

const CUSTOMER_COLORS = {
  new: "#ffc857",
  old: "#14161d",
};

const formatNumber = (value) => Number(value).toLocaleString("en-IN");
const EMPTY_KPI_METRIC = { value: null, growthPercentage: null };

const getChartData = (growthStats, period) => {
  if (!Array.isArray(growthStats)) return [];

  if (period === "weekly") {
    return growthStats.map((row) => ({
      period: row.week,
      newCustomers: Number(row.totalCustomers) || 0,
    }));
  }

  const years = growthStats
    .filter((row) => Number.isInteger(row.year))
    .slice()
    .sort((left, right) => left.year - right.year);
  const oldYearData = years[years.length - 2];
  const newYearData = years[years.length - 1];
  const oldMonths = oldYearData?.monthlyCustomers || [];

  return (newYearData?.monthlyCustomers || []).map((month, index) => ({
    month: month.month,
    period: month.month,
    oldCustomers: Number(oldMonths[index]?.totalCustomers) || 0,
    newCustomers: Number(month.totalCustomers) || 0,
    oldYear: oldYearData?.year,
    newYear: newYearData?.year,
  }));
};

function CustomerPeriodTick({ x, y, payload, selectedPeriod }) {
  const value = String(payload.value);
  const lines = selectedPeriod === "weekly" ? value.split(" - ") : [value];

  return (
    <g transform={`translate(${x},${y})`}>
      <text
        textAnchor="middle"
        fill="#9a6305"
        fontSize={11}
        fontWeight={700}
      >
        {lines.map((line, index) => (
          <tspan key={`${line}-${index}`} x="0" dy={index === 0 ? 0 : 13}>
            {line}
          </tspan>
        ))}
      </text>
    </g>
  );
}

function CustomerTooltip({ active, payload, label, selectedPeriod }) {
  if (!active || !payload?.length) return null;

  const entry = payload[0];
  const isOldCustomer = entry.dataKey === "oldCustomers";
  const year = entry.payload[isOldCustomer ? "oldYear" : "newYear"];
  const category =
    selectedPeriod === "weekly"
      ? "Current Customers"
      : `${year} Customers`;
  const month = selectedPeriod === "weekly" ? label : entry.payload.month || label;

  return (
    <div className="customer-growth-tooltip">
      <strong>{month}</strong>
      <p>
        <span
          className="customer-growth-tooltip-dot"
          style={{ backgroundColor: isOldCustomer ? CUSTOMER_COLORS.old : CUSTOMER_COLORS.new }}
        />
        {category} <b>{formatNumber(entry.value)}</b>
      </p>
    </div>
  );
}

export default function CustomerGrowth() {
  const [selectedPeriod, setSelectedPeriod] = useState("monthly");
  const [reload, setReload] = useState(0);
  const vendorId = getAnalyticsVendorId();
  const requestKey = `${vendorId}:${selectedPeriod}:${reload}`;
  const [requestResult, setRequestResult] = useState(null);

  useEffect(() => {
    let active = true;
    Promise.resolve()
      .then(() => {
        if (!vendorId) {
          throw new Error("Vendor ID is unavailable. Please sign in again.");
        }
        return getCustomerGrowth(vendorId, selectedPeriod);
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
  }, [vendorId, selectedPeriod, requestKey]);

  const requestMatches = requestResult?.key === requestKey;
  const customerGrowth = requestMatches ? requestResult.data : null;
  const loading = !requestMatches;
  const error = requestMatches ? requestResult.error : "";
  const retry = useCallback(() => setReload((count) => count + 1), []);
  const growthStats = Array.isArray(customerGrowth?.growthStats)
    ? customerGrowth.growthStats
    : [];
  const years = growthStats
    .filter((row) => Number.isInteger(row.year))
    .map((row) => row.year)
    .sort((left, right) => left - right);
  const oldYear = years[years.length - 2];
  const newYear = years[years.length - 1];
  const chartData = getChartData(growthStats, selectedPeriod);
  const hasChartData = chartData.length > 0;
  const kpiMetrics = {
    totalCustomers: {
      value: customerGrowth?.totalCustomers ?? null,
      growthPercentage: customerGrowth?.totalCustomersGrowth ?? null,
    },
    newCustomers: {
      value: customerGrowth?.newCustomers ?? null,
      growthPercentage: customerGrowth?.newCustomersGrowth ?? null,
    },
    oldCustomers: {
      value: customerGrowth?.repeatCustomers ?? null,
      growthPercentage: customerGrowth?.repeatCustomersGrowth ?? null,
    },
    retentionRate: {
      value: customerGrowth?.retentionRate ?? null,
      growthPercentage: customerGrowth?.retentionGrowth ?? null,
    },
  };
  const comparisonLabel =
    selectedPeriod === "weekly"
      ? "vs previous 3 weeks"
      : "vs previous 3 months";
  const chartSeries =
    selectedPeriod === "weekly"
      ? [
          {
            key: "newCustomers",
            label: "Current Customers",
            color: CUSTOMER_COLORS.new,
          },
        ]
      : [
          {
            key: "oldCustomers",
            label: `${oldYear} Customers`,
            color: CUSTOMER_COLORS.old,
          },
          {
            key: "newCustomers",
            label: `${newYear} Customers`,
            color: CUSTOMER_COLORS.new,
          },
        ];

  return (
    <div className="customer-growth-page">
      <AnalyticsTopbar />
      <main className="customer-growth-content">
        <AnalyticsDataState
          loading={loading}
          error={error}
          retry={retry}
          hasData={Boolean(customerGrowth && chartData.length)}
          emptyMessage="No customer growth data is available."
        >
          <>
            <section className="customer-growth-kpis" aria-label="Customer growth summary">
              {[
                { key: "totalCustomers", label: "Total Customers" },
                { key: "newCustomers", label: "New Customers" },
                { key: "oldCustomers", label: "Old Customers" },
                { key: "retentionRate", label: "Retention Rate", unit: "%" },
              ].map((kpi) => {
                const Icon = KPI_ICONS[kpi.key] || UsersRound;
                const metric = kpiMetrics[kpi.key] || EMPTY_KPI_METRIC;
                const value = metric.value;
                const displayedValue = typeof value === "number" && Number.isFinite(value)
                  ? `${formatNumber(kpi.key === "retentionRate" ? value.toFixed(2) : value)}${kpi.unit || ""}`
                  : "ΓÇö";
                const growth = metric.growthPercentage;
                const TrendIcon = growth !== null && growth < 0 ? ArrowDownRight : ArrowUpRight;

                return (
                  <article className="customer-growth-kpi" key={kpi.key}>
                    <div className="customer-growth-kpi-heading">
                      <span className="customer-growth-kpi-icon"><Icon size={19} aria-hidden="true" /></span>
                      <h2>{kpi.label}</h2>
                    </div>
                    <strong className="customer-growth-kpi-value">{displayedValue}</strong>
                    <p
                      className={`customer-growth-kpi-trend${growth !== null && growth < 0 ? " is-negative" : ""}`}
                    >
                      <TrendIcon size={17} aria-hidden="true" />
                      {growth !== null
                        ? `${growth > 0 ? "+" : ""}${growth.toFixed(1)}%`
                        : "ΓÇö"}
                      <span>{comparisonLabel}</span>
                    </p>
                  </article>
                );
              })}
            </section>

            <section className="customer-growth-chart-panel" aria-label="Customer growth chart">
              <header className="customer-growth-chart-header">
                <div>
                  <h1>Customer Growth</h1>
                  <p>
                    {selectedPeriod === "weekly"
                      ? "Current customers over the latest 6 weeks"
                      : `${oldYear} Customers compared with ${newYear} Customers`}
                  </p>
                </div>
                <div className="customer-growth-filters" role="group" aria-label="Chart time period">
                  {FILTERS.map(({ key, label }) => (
                    <button
                      key={key}
                      type="button"
                      className={selectedPeriod === key ? "is-selected" : ""}
                      aria-pressed={selectedPeriod === key}
                      onClick={() => setSelectedPeriod(key)}
                    >
                      {label}
                    </button>
                  ))}
                </div>
              </header>

              {hasChartData ? (
                <>
                  <div className="customer-growth-legend" aria-label="Chart legend">
                    {chartSeries.map(({ key, label: seriesLabel, color }) => (
                      <span key={key}><i style={{ backgroundColor: color }} />{seriesLabel}</span>
                    ))}
                  </div>
                  <div className="customer-growth-chart">
                    <ResponsiveContainer width="100%" height="100%">
                      <BarChart
                        data={chartData}
                        margin={{ top: 24, right: 12, bottom: 38, left: 4 }}
                        barCategoryGap="18%"
                        barGap={5}
                      >
                        <CartesianGrid stroke={chartColors.grid} vertical={false} />
                        <XAxis
                          dataKey="period"
                          tick={<CustomerPeriodTick selectedPeriod={selectedPeriod} />}
                          tickLine={false}
                          axisLine={{ stroke: "#e5dcc9" }}
                          interval={0}
                          height={44}
                        />
                        <YAxis
                          allowDecimals={false}
                          tick={{ fill: "#6e695e", fontSize: 12 }}
                          tickLine={false}
                          axisLine={false}
                          width={44}
                          label={{ value: "Customers", angle: -90, position: "insideLeft", fill: "#6e695e", fontSize: 12 }}
                        />
                        <Tooltip shared={false} content={<CustomerTooltip selectedPeriod={selectedPeriod} />} cursor={{ fill: "#fffbeb" }} />
                        {chartSeries.map(({ key, label: seriesLabel, color }) => (
                          <Bar
                            key={key}
                            dataKey={key}
                            name={seriesLabel}
                            fill={color}
                            radius={[8, 8, 0, 0]}
                            maxBarSize={54}
                          >
                            <LabelList
                              dataKey={key}
                              position="top"
                              formatter={formatNumber}
                              fill={color}
                              fontSize={12}
                              fontWeight={700}
                            />
                          </Bar>
                        ))}
                      </BarChart>
                    </ResponsiveContainer>
                  </div>
                </>
              ) : (
                <div className="customer-growth-empty" role="status">
                  No {selectedPeriod} customer data is available.
                </div>
              )}
            </section>
          </>
        </AnalyticsDataState>
      </main>
    </div>
  );
}
