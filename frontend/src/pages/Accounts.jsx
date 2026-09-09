import { useEffect, useMemo, useState } from "react";
import { api, inr } from "../api";
import { useAuth } from "../auth";
import { Alert, Card, Empty, Page, PrimaryButton } from "../components/chrome";

export default function Accounts({ onNavigate }) {
  const { isStaff } = useAuth();
  const [accounts, setAccounts] = useState([]);
  const [filter, setFilter] = useState("ALL");
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [open, setOpen] = useState({ accountType: "SAVINGS", initialDeposit: "", currency: "INR" });
  const [saving, setSaving] = useState(false);

  const load = async () => {
    try {
      setAccounts(isStaff ? await api.allAccounts() : await api.myAccounts());
    } catch (err) {
      setError(err.message);
    }
  };
  useEffect(() => { load(); }, []);

  const staffAct = async (fn, msg) => {
    setError("");
    setNotice("");
    try {
      await fn();
      setNotice(msg);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const visible = useMemo(
    () => (filter === "ALL" ? accounts : accounts.filter((a) => a.accountType === filter)),
    [accounts, filter]
  );
  const total = useMemo(() => accounts.reduce((s, a) => s + Number(a.balance || 0), 0), [accounts]);

  const openAccount = async (e) => {
    e.preventDefault();
    setSaving(true);
    setNotice("");
    setError("");
    try {
      await api.openAccount({
        accountType: open.accountType,
        initialDeposit: Number(open.initialDeposit),
        currency: open.currency || "INR",
      });
      setNotice("Account opened successfully.");
      setOpen({ accountType: "SAVINGS", initialDeposit: "", currency: "INR" });
      load();
    } catch (err) {
      setError(err.message);
    } finally {
      setSaving(false);
    }
  };

  return (
    <Page title="My Accounts & Liquid Reserves" subtitle="Real balances served by GET /accounts/my" onNavigate={onNavigate}>
      <Alert message={error} />
      {notice && <div className="mb-space-md"><Alert kind="success" message={notice} /></div>}

      <div className="grid gap-space-md sm:grid-cols-3 mb-space-xl">
        {[
          { icon: "account_balance", label: "Total Across Ledgers", value: inr(total) },
          { icon: "savings", label: "Registered Accounts", value: accounts.length },
          { icon: "verified", label: "Active Accounts", value: accounts.filter((a) => a.status === "ACTIVE").length },
        ].map((m) => (
          <Card key={m.label} className="flex items-center gap-space-md">
            <div className="w-11 h-11 rounded-lg bg-primary-container/10 flex items-center justify-center shrink-0">
              <span className="material-symbols-outlined text-[22px] text-primary-container">{m.icon}</span>
            </div>
            <div>
              <div className="font-label-xs text-label-xs text-secondary uppercase tracking-widest">{m.label}</div>
              <div className="font-numeric-lg text-numeric-lg">{m.value}</div>
            </div>
          </Card>
        ))}
      </div>

      <div className="flex flex-wrap items-center gap-space-sm mb-space-md">
        {["ALL", "SAVINGS", "CURRENT"].map((f) => (
          <button
            key={f}
            onClick={() => setFilter(f)}
            className={`px-space-md py-space-xs rounded font-title-sm text-title-sm transition-colors ${
              filter === f ? "bg-primary-container text-on-primary" : "bg-surface-container-lowest text-secondary hover:text-on-surface shadow-sm"
            }`}
          >
            {f === "ALL" ? "All" : f.charAt(0) + f.slice(1).toLowerCase()}
          </button>
        ))}
        <button onClick={() => onNavigate("Transactions")} className="ml-auto px-space-md py-space-xs rounded bg-surface-container-lowest font-title-sm text-title-sm text-secondary hover:text-on-surface shadow-sm flex items-center gap-1">
          <span className="material-symbols-outlined text-[16px]">receipt_long</span> Statements
        </button>
      </div>

      {visible.length === 0 ? (
        <Card><Empty icon="account_balance" text="No accounts in this view yet." /></Card>
      ) : (
        <div className="grid gap-space-md lg:grid-cols-2">
          {visible.map((a) => (
            <Card key={a.accountId}>
              <div className="flex items-center gap-space-sm mb-space-md">
                <div className="w-11 h-11 rounded-lg bg-primary-container text-on-primary flex items-center justify-center shrink-0">
                  <span className="material-symbols-outlined">savings</span>
                </div>
                <div className="min-w-0">
                  <h2 className="font-headline-md text-headline-md truncate">{a.accountType} Account</h2>
                  <p className="font-numeric-sm text-numeric-sm text-secondary">{a.accountNumber}</p>
                </div>
                <span className={`ml-auto px-space-sm py-space-2xs rounded font-label-xs text-label-xs font-bold uppercase ${a.status === "ACTIVE" ? "bg-tertiary-fixed/25 text-on-tertiary-fixed-variant" : "bg-surface-container text-secondary"}`}>
                  {a.status}
                </span>
              </div>
              <div className="grid grid-cols-3 gap-space-sm p-space-md rounded-lg bg-surface-container-low mb-space-md">
                <div>
                  <div className="font-label-xs text-label-xs text-secondary uppercase">Balance</div>
                  <div className="font-numeric-md text-numeric-md font-semibold">{inr(a.balance)}</div>
                </div>
                <div>
                  <div className="font-label-xs text-label-xs text-secondary uppercase">Currency</div>
                  <div className="font-numeric-md text-numeric-md">{a.currency}</div>
                </div>
                <div>
                  <div className="font-label-xs text-label-xs text-secondary uppercase">Customer</div>
                  <div className="font-body-sm text-body-sm truncate">{a.customerName ?? "—"}</div>
                </div>
              </div>
              <div className="flex flex-wrap gap-space-sm">
                <button onClick={() => onNavigate("Transfers")} className="py-space-xs px-space-sm rounded bg-primary-container text-on-primary font-title-sm text-title-sm">Transfer</button>
                <button onClick={() => onNavigate("Transactions")} className="py-space-xs px-space-sm rounded bg-surface-container hover:bg-surface-container-high font-title-sm text-title-sm">History</button>
                {isStaff && a.status !== "CLOSED" && (
                  <>
                    <select value={a.status} onChange={(e) => staffAct(() => api.updateAccountStatus(a.accountId, e.target.value), `Account ${a.accountNumber} → ${e.target.value}`)}
                      className="py-space-xs px-space-sm rounded bg-surface-container font-title-sm text-title-sm focus:outline-none focus:ring-2 focus:ring-primary-container">
                      <option>ACTIVE</option>
                      <option>FROZEN</option>
                      <option>CLOSED</option>
                    </select>
                    <button onClick={() => { if (confirm(`Close account ${a.accountNumber}?`)) staffAct(() => api.closeAccount(a.accountId), `Account ${a.accountNumber} closed.`); }}
                      className="py-space-xs px-space-sm rounded bg-error-container text-on-error-container font-title-sm text-title-sm">Close</button>
                  </>
                )}
              </div>
            </Card>
          ))}
        </div>
      )}

      <Card className="mt-space-xl">
        <h2 className="font-headline-md text-headline-md mb-space-xs">Open a New Account</h2>
        <p className="font-body-sm text-body-sm text-secondary mb-space-md">POST /accounts/open</p>
        <form onSubmit={openAccount} className="grid sm:grid-cols-4 gap-space-md items-end">
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Account type</span>
            <select value={open.accountType} onChange={(e) => setOpen({ ...open, accountType: e.target.value })}
              className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container">
              <option>SAVINGS</option>
              <option>CURRENT</option>
            </select>
          </label>
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Initial deposit (₹)</span>
            <input type="number" min="0" step="any" required value={open.initialDeposit}
              onChange={(e) => setOpen({ ...open, initialDeposit: e.target.value })} placeholder="10000"
              className="bg-surface-container-low rounded px-space-md py-space-sm font-numeric-md text-numeric-md focus:outline-none focus:ring-2 focus:ring-primary-container" />
          </label>
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Currency</span>
            <input value={open.currency} onChange={(e) => setOpen({ ...open, currency: e.target.value })}
              className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container" />
          </label>
          <PrimaryButton loading={saving}>Open Account</PrimaryButton>
        </form>
      </Card>
    </Page>
  );
}
