import { useEffect, useState } from "react";
import { api, inr } from "../api";
import { useAuth } from "../auth";
import { Alert, Card, Empty, Page, PrimaryButton } from "../components/chrome";

export default function Cards({ onNavigate }) {
  const { isStaff } = useAuth();
  const [cards, setCards] = useState([]);
  const [accounts, setAccounts] = useState([]);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [form, setForm] = useState({ accountNumber: "", cardType: "DEBIT", dailyLimit: "" });
  const [saving, setSaving] = useState(false);

  const load = async () => {
    try {
      const [c, a] = await Promise.all([
        isStaff ? api.allCards() : api.myCards(),
        api.myAccounts(),
      ]);
      setCards(c);
      setAccounts(a);
      if (a?.[0] && !form.accountNumber) setForm((f) => ({ ...f, accountNumber: a[0].accountNumber }));
    } catch (err) {
      setError(err.message);
    }
  };
  useEffect(() => { load(); }, []);

  const act = async (fn, msg) => {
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

  const apply = async (e) => {
    e.preventDefault();
    setSaving(true);
    await act(
      () => api.applyCard({ accountNumber: form.accountNumber, cardType: form.cardType, dailyLimit: Number(form.dailyLimit) }),
      "Card application submitted."
    );
    setSaving(false);
  };

  return (
    <Page title="Cards" subtitle="Issue, block, limit & PIN — wired to /cards" onNavigate={onNavigate}>
      <Alert message={error} />
      {notice && <div className="mb-space-md"><Alert kind="success" message={notice} /></div>}

      {cards.length === 0 ? (
        <Card><Empty icon="credit_card" text="No cards yet — apply below." /></Card>
      ) : (
        <div className="grid gap-space-md md:grid-cols-2 mb-space-xl">
          {cards.map((c) => (
            <Card key={c.cardId}>
              <div className="rounded-lg bg-primary-container text-on-primary p-space-md mb-space-md relative overflow-hidden">
                <div className="absolute -right-8 -top-8 w-32 h-32 rounded-full bg-on-primary/10" />
                <div className="flex items-center justify-between">
                  <span className="font-label-xs text-label-xs uppercase tracking-widest text-primary-fixed-dim">{c.cardType}</span>
                  <span className="material-symbols-outlined">contactless</span>
                </div>
                <div className="font-numeric-lg text-numeric-lg tracking-widest mt-space-sm">{c.cardNumber || "···· ···· ···· " + c.cardId}</div>
                <div className="flex justify-between mt-space-sm font-body-sm text-body-sm text-primary-fixed-dim">
                  <span>Exp {c.expiry || "—"}</span>
                  <span className="font-bold text-on-primary">{c.status}</span>
                </div>
              </div>
              <div className="font-body-sm text-body-sm text-secondary mb-space-md">
                Linked {c.accountNumber} · Daily limit {inr(c.dailyLimit)}
              </div>
              <div className="flex flex-wrap gap-space-sm">
                {c.status === "ACTIVE" ? (
                  <button onClick={() => act(() => api.blockCard(c.cardId), "Card blocked.")} className="px-space-md py-space-xs rounded bg-error-container text-on-error-container font-title-sm text-title-sm">Block</button>
                ) : c.status === "BLOCKED" ? (
                  <button onClick={() => act(() => api.unblockCard(c.cardId), "Card unblocked.")} className="px-space-md py-space-xs rounded bg-tertiary-fixed/30 text-on-tertiary-fixed-variant font-title-sm text-title-sm">Unblock</button>
                ) : null}
                {isStaff && c.status === "PENDING" && (
                  <>
                    <button onClick={() => act(() => api.approveCard(c.cardId), "Card approved.")} className="px-space-md py-space-xs rounded bg-tertiary-fixed/30 text-on-tertiary-fixed-variant font-title-sm text-title-sm">Approve</button>
                    <button onClick={() => act(() => api.rejectCard(c.cardId), "Card rejected.")} className="px-space-md py-space-xs rounded bg-error-container text-on-error-container font-title-sm text-title-sm">Reject</button>
                  </>
                )}
                <button onClick={() => {
                  const v = prompt("New daily limit (₹)", c.dailyLimit);
                  if (v) act(() => api.setCardLimit(c.cardId, Number(v)), "Daily limit updated.");
                }} className="px-space-md py-space-xs rounded bg-surface-container hover:bg-surface-container-high font-title-sm text-title-sm">Set limit</button>
                <button onClick={() => {
                  const v = prompt("New 4-digit PIN");
                  if (v) act(() => api.changePin(c.cardId, v), "PIN updated.");
                }} className="px-space-md py-space-xs rounded bg-surface-container hover:bg-surface-container-high font-title-sm text-title-sm">Change PIN</button>
              </div>
            </Card>
          ))}
        </div>
      )}

      <Card>
        <h2 className="font-headline-md text-headline-md mb-space-xs">Apply for a Card</h2>
        <p className="font-body-sm text-body-sm text-secondary mb-space-md">POST /cards/apply</p>
        <form onSubmit={apply} className="grid sm:grid-cols-4 gap-space-md items-end">
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Account</span>
            <select value={form.accountNumber} onChange={(e) => setForm({ ...form, accountNumber: e.target.value })} required
              className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container">
              {accounts.map((a) => <option key={a.accountId} value={a.accountNumber}>{a.accountNumber}</option>)}
            </select>
          </label>
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Card type</span>
            <select value={form.cardType} onChange={(e) => setForm({ ...form, cardType: e.target.value })}
              className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container">
              <option>DEBIT</option>
              <option>CREDIT</option>
            </select>
          </label>
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Daily limit (₹)</span>
            <input type="number" min="1" step="any" required value={form.dailyLimit}
              onChange={(e) => setForm({ ...form, dailyLimit: e.target.value })} placeholder="50000"
              className="bg-surface-container-low rounded px-space-md py-space-sm font-numeric-md text-numeric-md focus:outline-none focus:ring-2 focus:ring-primary-container" />
          </label>
          <PrimaryButton loading={saving}>Apply</PrimaryButton>
        </form>
      </Card>
    </Page>
  );
}
