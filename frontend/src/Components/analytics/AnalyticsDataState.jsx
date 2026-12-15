import "./AnalyticsDataState.css";

export default function AnalyticsDataState({
  loading,
  error,
  retry,
  hasData,
  emptyMessage,
  children,
}) {
  if (loading) {
    return <div className="analytics-data-state" role="status">Loading analytics data…</div>;
  }

  if (error) {
    return (
      <div className="analytics-data-state is-error" role="alert">
        <strong>Couldn’t load analytics data</strong>
        <span>{error}</span>
        <button type="button" onClick={retry}>Try again</button>
      </div>
    );
  }

  if (!hasData) {
    return <div className="analytics-data-state" role="status">{emptyMessage}</div>;
  }

  return children;
}
