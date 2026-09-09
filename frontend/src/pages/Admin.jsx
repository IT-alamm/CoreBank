import { useEffect, useState } from "react";
import { api, inr } from "../api";
import { Alert, Card, Empty, Page } from "../components/chrome";

const TABS = [
  { id: "/admin/dashboard", label: "Stats", icon: "dashboard" },
  { id: "/admin/users", label: "Users", icon: "group" },
  { id: "/admin/accounts", label: "Accounts", icon: "account_balance" },
  { id: "/admin/transactions", label: "Transactions", icon: "receipt_long" },
  { id: "/admin/loans", label: "Loans", icon: "request_quote" },
  { id: "/admin/cards", label: "Cards", icon: "credit_card" },
  { id: "/admin/audit-logs", label: "Audit Logs", icon: "history" },
];

export default function Admin({ onNavigate }) {
  const [tab, setTab] = useState(TABS[0].id);
  const [data, setData] = useState(null);
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    setLoading(true);
    setError("");
    api.admin(tab).then(setData).catch((err) => setError(err.message)).finally(() => setLoading(false));
  }, [tab]);

  const renderStats = () => {
    if (!data || typeof data !== "object" || Array.isArray(data)) return null;
    return (
      <div className="grid gap-space-md sm:grid-cols-2 lg:grid-cols-3">
        {Object.entries(data).map(([k, v]) => (
          <Card key={k}>
            <div className="font-label-xs text-label-xs text-secondary uppercase tracking-widest">{k.replace(/([A-Z])/g, " $1")}</div>
            <div className="font-numeric-lg text-numeric-lg mt-1">{typeof v === "number" ? v.toLocaleString("en-IN") : String(v ?? "—")}</div>
          </Card>
        ))}
      </div>
    );
  };

  const renderList = () => {
    if (!Array.isArray(data)) return null;
    if (data.length === 0) return <Card><Empty icon="inbox" text="No records." /></Card>;
    const cols = Object.keys(data[0]).slice(0, 6);
    return (
      <Card className="overflow-x-auto">
        <table className="w-full text-left min-w-[640px]">
          <thead>
            <tr className="font-label-xs text-label-xs text-secondary uppercase tracking-widest border-b border-surface-container">
              {cols.map((c) => <th key={c} className="py-space-sm pr-space-md">{c}</th>)}
            </tr>
          </thead>
          <tbody>
            {data.slice(0, 50).map((row, i) => (
              <tr key={i} className="border-t border-surface-container first:border-0">
                {cols.map((c) => (
                  <td key={c} className="py-space-sm pr-space-md font-body-sm text-body-sm max-w-[220px] truncate">
                    {typeof row[c] === "number" && /amount|balance|emi|limit/i.test(c) ? inr(row[c]) : String(row[c] ?? "—")}
                  </td>
                ))}
              </tr>
            ))}
          </tbody>
        </table>
        {data.length > 50 && <p className="font-body-sm text-body-sm text-secondary mt-space-sm">Showing 50 of {data.length}</p>}
      </Card>
    );
  };

  return (
    <Page title="Administration" subtitle="Staff only · GET /admin/*" onNavigate={onNavigate}>
      <div className="flex flex-wrap gap-space-sm mb-space-md">
        {TABS.map((t) => (
          <button key={t.id} onClick={() => setTab(t.id)}
            className={`px-space-md py-space-xs rounded font-title-sm text-title-sm flex items-center gap-1 transition-colors ${tab === t.id ? "bg-primary-container text-on-primary" : "bg-surface-container-lowest text-secondary hover:text-on-surface shadow-sm"}`}>
            <span className="material-symbols-outlined text-[16px]">{t.icon}</span>
            {t.label}
          </button>
        ))}
      </div>
      <Alert message={error} />
      {loading ? (
        <Card><Empty icon="progress_activity" text="Loading…" /></Card>
      ) : (
        <>{renderStats()}{renderList()}</>
      )}
    </Page>
  );
}
