import { useEffect, useMemo, useState } from "react";
import { api, inr } from "../api";
import { useAuth } from "../auth";
import { Alert, Card, Empty, Page } from "../components/chrome";

function Metric({ icon, label, value, sub }) {
  return (
    <Card className="flex items-start gap-space-md">
      <div className="w-12 h-12 rounded-[13px] bg-primary-container/10 flex items-center justify-center shrink-0">
        <span className="material-symbols-outlined text-[22px] text-primary-container">{icon}</span>
      </div>
      <div>
        <div className="font-label-xs text-label-xs text-secondary uppercase tracking-widest">{label}</div>
        <div className="font-numeric-lg text-numeric-lg text-on-surface mt-0.5">{value}</div>
        {sub && <div className="font-body-sm text-body-sm text-secondary mt-1">{sub}</div>}
      </div>
    </Card>
  );
}

export default function Dashboard({ onNavigate }) {
  const { user } = useAuth();
  const [accounts, setAccounts] = useState([]);
  const [cards, setCards] = useState([]);
  const [loans, setLoans] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [txns, setTxns] = useState([]);
  const [error, setError] = useState("");
  const [quick, setQuick] = useState({ to: "", amount: "" });
  const [quickMsg, setQuickMsg] = useState(null);

  useEffect(() => {
    (async () => {
      try {
        const [a, c, l, n, b] = await Promise.all([
          api.myAccounts().catch(() => []),
          api.myCards().catch(() => []),
          api.myLoans().catch(() => []),
          api.myNotifications().catch(() => []),
          api.myBeneficiaries().catch(() => []),
        ]);
        setAccounts(a);
        setCards(c);
        setLoans(l);
        setNotifications(n);
        setBeneficiaries(b);
        if (a?.[0]?.accountNumber) {
          const page = await api.accountTransactions(a[0].accountNumber, 0, 4).catch(() => null);
          setTxns(page?.content ?? []);
        }
      } catch (err) {
        setError(err.message);
      }
    })();
  }, []);

  const totalBalance = useMemo(
    () => accounts.reduce((s, a) => s + Number(a.balance || 0), 0),
    [accounts]
  );
  const hour = new Date().getHours();
  const greeting = hour < 12 ? "Good Morning" : hour < 17 ? "Good Afternoon" : "Good Evening";
  const firstName = user?.name?.split(" ")[0] || user?.email?.split("@")[0] || "there";

  const quickTransfer = async (e) => {
    e.preventDefault();
    setQuickMsg(null);
    try {
      if (!accounts[0]) throw new Error("No source account found");
      const res = await api.executeTransfer({
        fromAccount: accounts[0].accountNumber,
        toAccount: quick.to,
        amount: Number(quick.amount),
        remarks: "Quick transfer from dashboard",
      });
      setQuickMsg({ ok: true, text: `Transferred ${inr(quick.amount)} — Ref ${res.referenceNumber}` });
      setQuick({ to: "", amount: "" });
    } catch (err) {
      setQuickMsg({ ok: false, text: err.message });
    }
  };

  return (
    <Page title={`${greeting}, ${firstName}`} subtitle={new Date().toLocaleDateString("en-IN", { weekday: "long", day: "numeric", month: "long" })} onNavigate={onNavigate}>
      <Alert message={error} />

      <div className="grid gap-space-md sm:grid-cols-2 xl:grid-cols-4 mb-space-xl">
        <Metric icon="account_balance" label="Total Balance" value={inr(totalBalance)} sub={`${accounts.length} account(s)`} />
        <Metric icon="credit_card" label="Active Cards" value={cards.filter((c) => c.status === "ACTIVE").length} sub={`${cards.length} total`} />
        <Metric icon="request_quote" label="Active Loans" value={loans.filter((l) => l.status === "APPROVED" || l.status === "ACTIVE").length} sub={`${loans.length} total`} />
        <Metric icon="notifications" label="Unread Alerts" value={notifications.filter((n) => n.status !== "READ").length} sub={`${notifications.length} total`} />
      </div>

      <div className="grid grid-cols-12 gap-space-md">
        <div className="col-span-12 xl:col-span-8 space-y-space-md">
          <Card>
            <div className="flex items-center justify-between mb-space-md">
              <h2 className="font-headline-md text-headline-md text-on-surface tracking-tight">Designated Accounts</h2>
              <button onClick={() => onNavigate("Accounts")} className="font-title-sm text-title-sm text-primary-container hover:underline flex items-center gap-1">
                View all <span className="material-symbols-outlined text-[16px]">arrow_forward</span>
              </button>
            </div>
            {accounts.length === 0 ? (
              <Empty icon="account_balance" text="No accounts yet — open one from the Accounts page." />
            ) : (
              <div className="space-y-space-md">
                {accounts.slice(0, 3).map((a) => (
                  <div key={a.accountId} className="p-space-md rounded-lg bg-surface-container-low flex flex-wrap items-center gap-space-md">
                    <div className="w-11 h-11 rounded-lg bg-primary-container text-on-primary flex items-center justify-center shrink-0">
                      <span className="material-symbols-outlined">savings</span>
                    </div>
                    <div className="min-w-0 flex-1">
                      <div className="font-title-sm text-title-sm text-on-surface">{a.accountType} ····{String(a.accountNumber).slice(-4)}</div>
                      <div className="font-numeric-sm text-numeric-sm text-secondary">{a.accountNumber} · {a.status}</div>
                    </div>
                    <div className="font-numeric-md text-numeric-md text-on-surface font-semibold">{inr(a.balance)}</div>
                  </div>
                ))}
              </div>
            )}
          </Card>

          <Card>
            <div className="flex items-center justify-between mb-space-sm">
              <h2 className="font-headline-md text-headline-md text-on-surface tracking-tight">Recent Transactions</h2>
              <button onClick={() => onNavigate("Transactions")} className="font-title-sm text-title-sm text-primary-container hover:underline">View all</button>
            </div>
            {txns.length === 0 ? (
              <Empty icon="receipt_long" text="No recent activity on your primary account." />
            ) : (
              <table className="w-full text-left">
                <tbody>
                  {txns.map((t) => (
                    <tr key={t.transactionId ?? t.referenceNumber} className="border-t border-surface-container first:border-0">
                      <td className="py-space-sm pr-space-sm">
                        <div className="font-body-md text-body-md text-on-surface font-medium">{t.transactionType} · {t.referenceNumber}</div>
                        <div className="font-body-sm text-body-sm text-secondary">{t.toAccount} · {t.status}</div>
                      </td>
                      <td className="py-space-sm text-right font-numeric-md text-numeric-md font-semibold">{inr(t.amount)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            )}
          </Card>
        </div>

        <div className="col-span-12 xl:col-span-4 space-y-space-md">
          <Card>
            <h2 className="font-headline-md text-headline-md text-on-surface tracking-tight mb-space-md">Quick Transfer</h2>
            {quickMsg && <div className="mb-space-sm"><Alert kind={quickMsg.ok ? "success" : "error"} message={quickMsg.text} /></div>}
            <form onSubmit={quickTransfer} className="space-y-space-md">
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Beneficiary account</span>
                <select value={quick.to} onChange={(e) => setQuick({ ...quick, to: e.target.value })} required
                  className="w-full bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container">
                  <option value="">Select beneficiary…</option>
                  {beneficiaries.map((b) => (
                    <option key={b.beneficiaryId} value={b.beneficiaryAccount}>{b.nickname || b.beneficiaryAccount} · {b.beneficiaryAccount}</option>
                  ))}
                </select>
              </label>
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Amount (₹)</span>
                <input type="number" min="1" step="any" required value={quick.amount}
                  onChange={(e) => setQuick({ ...quick, amount: e.target.value })} placeholder="5,000"
                  className="w-full bg-surface-container-low rounded px-space-md py-space-sm font-numeric-md text-numeric-md focus:outline-none focus:ring-2 focus:ring-primary-container" />
              </label>
              <button className="w-full py-space-sm bg-primary-container hover:bg-primary text-on-primary rounded-lg font-title-sm text-title-sm transition-colors">
                Send Instantly
              </button>
            </form>
          </Card>

          <Card>
            <h2 className="font-headline-md text-headline-md text-on-surface tracking-tight mb-space-md">Cards & Loans</h2>
            {cards[0] ? (
              <div className="rounded-lg bg-primary-container text-on-primary p-space-md mb-space-md relative overflow-hidden">
                <div className="absolute -right-8 -top-8 w-32 h-32 rounded-full bg-on-primary/10" />
                <div className="font-label-xs text-label-xs uppercase tracking-widest text-primary-fixed-dim">{cards[0].cardType} · {cards[0].status}</div>
                <div className="font-numeric-md text-numeric-md tracking-widest mt-space-xs">···· {String(cards[0].cardNumber || "").slice(-4)}</div>
                <div className="font-body-sm text-body-sm text-primary-fixed-dim mt-space-xs">Limit {inr(cards[0].dailyLimit)}</div>
              </div>
            ) : (
              <p className="font-body-sm text-body-sm text-secondary mb-space-md">No cards issued yet.</p>
            )}
            {loans[0] ? (
              <div className="p-space-md rounded-lg bg-surface-container-low">
                <div className="font-title-sm text-title-sm">{loans[0].loanType} Loan · {loans[0].status}</div>
                <div className="font-numeric-sm text-numeric-sm text-secondary mt-space-2xs">EMI {inr(loans[0].emi)} · {loans[0].duration} months</div>
              </div>
            ) : (
              <p className="font-body-sm text-body-sm text-secondary">No active loans.</p>
            )}
          </Card>
        </div>
      </div>
    </Page>
  );
}
