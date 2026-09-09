import { useEffect, useMemo, useState } from "react";
import { api, inr } from "../api";
import { useAuth } from "../auth";
import { Alert, Card, Page, PrimaryButton } from "../components/chrome";

const RAILS = [
  { id: "IMPS", desc: "Instant · 24×7", fee: 0 },
  { id: "NEFT", desc: "Batches · ~2 hrs", fee: 0 },
  { id: "RTGS", desc: "≥ ₹2L · real-time", fee: 0 },
];

export default function Transfer({ onNavigate }) {
  const { isStaff } = useAuth();
  const [accounts, setAccounts] = useState([]);
  const [beneficiaries, setBeneficiaries] = useState([]);
  const [from, setFrom] = useState("");
  const [to, setTo] = useState("");
  const [rail, setRail] = useState("IMPS");
  const [amount, setAmount] = useState("");
  const [remarks, setRemarks] = useState("");
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [receipt, setReceipt] = useState(null);

  useEffect(() => {
    (async () => {
      try {
        if (isStaff) {
          // Staff have no customer profile — load every account for any-to-any transfer
          const a = await api.allAccounts();
          setAccounts(a);
        } else {
          const [a, b] = await Promise.all([api.myAccounts(), api.myBeneficiaries()]);
          setAccounts(a);
          setBeneficiaries(b);
          if (a?.[0]) setFrom(a[0].accountNumber);
        }
      } catch (err) {
        setError(err.message);
      }
    })();
  }, [isStaff]);

  const source = useMemo(() => accounts.find((a) => a.accountNumber === from), [accounts, from]);
  const dest = useMemo(() => beneficiaries.find((b) => b.beneficiaryAccount === to), [beneficiaries, to]);
  const destAccount = useMemo(() => accounts.find((a) => a.accountNumber === to), [accounts, to]);
  const amt = Number(amount || 0);

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");
    setReceipt(null);
    try {
      const body = { fromAccount: from, toAccount: to, amount: amt, remarks: remarks || (isStaff ? "Admin transfer" : "Fund transfer") };
      const res = isStaff ? await api.adminTransfer(body) : await api.executeTransfer(body);
      setReceipt(res);
      setAmount("");
      setRemarks("");
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const accountLabel = (a) =>
    `${a.accountNumber} · ${a.customerName || ""} · ${a.accountType} · ${inr(a.balance)}`;

  return (
    <Page
      title={isStaff ? "Admin Transfer — Any to Any" : "Fund Transfer & Payments"}
      subtitle={isStaff ? "POST /admin/transfers — no ownership or beneficiary checks" : "POST /fund-transfers/execute — beneficiary must be registered"}
      onNavigate={onNavigate}
    >
      <Alert message={error} />
      {receipt && (
        <div className="mb-space-md">
          <Alert kind="success" message={`Transfer complete — Ref ${receipt.referenceNumber} · ${inr(receipt.amount)} ${receipt.fromAccount} → ${receipt.toAccount}`} />
        </div>
      )}

      <div className="grid grid-cols-12 gap-space-md">
        <Card className="col-span-12 xl:col-span-7">
          <div className="grid grid-cols-3 gap-space-xs bg-surface-container p-space-2xs rounded-lg mb-space-lg">
            {RAILS.map((r) => (
              <button key={r.id} type="button" onClick={() => setRail(r.id)}
                className={`py-space-sm rounded-md font-title-sm text-title-sm text-center transition-all ${rail === r.id ? "bg-surface-container-lowest shadow-sm text-primary font-semibold" : "text-secondary hover:text-on-surface"}`}>
                {r.id}
                <span className="block font-body-sm text-body-sm font-normal">{r.desc}</span>
              </button>
            ))}
          </div>

          <form onSubmit={submit} className="space-y-space-lg">
            {isStaff ? (
              <>
                <label className="flex flex-col gap-space-xs">
                  <span className="font-label-md text-label-md">From Account — type to search any account</span>
                  <input value={from} onChange={(e) => setFrom(e.target.value)} required list="admin-from-accounts"
                    placeholder="Search by number, name…"
                    className="w-full bg-surface-container-low rounded px-space-md py-space-md font-numeric-md text-numeric-md placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary-container" />
                  <datalist id="admin-from-accounts">
                    {accounts.map((a) => <option key={a.accountId} value={a.accountNumber}>{accountLabel(a)}</option>)}
                  </datalist>
                </label>
                <label className="flex flex-col gap-space-xs">
                  <span className="font-label-md text-label-md">To Account — type to search any account</span>
                  <input value={to} onChange={(e) => setTo(e.target.value)} required list="admin-to-accounts"
                    placeholder="Search by number, name…"
                    className="w-full bg-surface-container-low rounded px-space-md py-space-md font-numeric-md text-numeric-md placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary-container" />
                  <datalist id="admin-to-accounts">
                    {accounts.map((a) => <option key={a.accountId} value={a.accountNumber}>{accountLabel(a)}</option>)}
                  </datalist>
                </label>
              </>
            ) : (
              <>
                <label className="flex flex-col gap-space-xs">
                  <span className="font-label-md text-label-md">From Account</span>
                  <select value={from} onChange={(e) => setFrom(e.target.value)} required
                    className="w-full bg-surface-container-low rounded px-space-md py-space-md font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container">
                    {accounts.map((a) => (
                      <option key={a.accountId} value={a.accountNumber}>
                        {a.accountType} ····{String(a.accountNumber).slice(-4)} — {inr(a.balance)}
                      </option>
                    ))}
                  </select>
                </label>

                <div className="flex flex-col gap-space-xs">
                  <span className="font-label-md text-label-md">Beneficiary</span>
                  <select value={to} onChange={(e) => setTo(e.target.value)} required
                    className="w-full bg-surface-container-low rounded px-space-md py-space-md font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container">
                    <option value="">Select beneficiary…</option>
                    {beneficiaries.map((b) => (
                      <option key={b.beneficiaryId} value={b.beneficiaryAccount}>
                        {b.nickname || b.beneficiaryAccount} · {b.beneficiaryAccount} ({b.bankName})
                      </option>
                    ))}
                  </select>
                  <div className="flex flex-wrap gap-space-xs">
                    {beneficiaries.slice(0, 4).map((b) => (
                      <button key={b.beneficiaryId} type="button" onClick={() => setTo(b.beneficiaryAccount)}
                        className={`px-space-sm py-space-2xs rounded font-body-sm text-body-sm ${to === b.beneficiaryAccount ? "bg-primary-container text-on-primary" : "bg-surface-container hover:bg-surface-container-high"}`}>
                        {b.nickname || b.beneficiaryAccount}
                      </button>
                    ))}
                    <button type="button" onClick={() => onNavigate("Beneficiaries")}
                      className="px-space-sm py-space-2xs rounded bg-surface-container-high font-body-sm text-body-sm text-primary-container hover:underline">
                      + New payee
                    </button>
                  </div>
                </div>
              </>
            )}

            <div className="flex flex-col gap-space-xs">
              <span className="font-label-md text-label-md">Amount</span>
              <div className="flex items-center bg-surface-container-low rounded px-space-md">
                <span className="font-headline-lg text-headline-lg text-secondary mr-space-xs">₹</span>
                <input type="number" min="1" step="any" required value={amount}
                  onChange={(e) => setAmount(e.target.value)} placeholder="0.00"
                  className="w-full bg-transparent py-space-md font-headline-lg text-headline-lg focus:outline-none" />
                {amount && (
                  <button type="button" onClick={() => setAmount("")} className="text-secondary hover:text-on-surface" aria-label="Clear amount">
                    <span className="material-symbols-outlined">close</span>
                  </button>
                )}
              </div>
              <div className="flex flex-wrap gap-space-xs">
                {[1000, 5000, 10000, 50000].map((v) => (
                  <button key={v} type="button" onClick={() => setAmount(String(v))}
                    className="px-space-md py-space-xs rounded bg-surface-container font-numeric-sm text-numeric-sm hover:bg-surface-container-high">
                    +₹{v.toLocaleString("en-IN")}
                  </button>
                ))}
              </div>
            </div>

            <label className="flex flex-col gap-space-xs">
              <span className="font-label-md text-label-md">Remarks</span>
              <input value={remarks} onChange={(e) => setRemarks(e.target.value)} placeholder="e.g. Rent for September"
                className="w-full bg-surface-container-low rounded px-space-md py-space-md font-body-md text-body-md placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary-container" />
            </label>

            <PrimaryButton loading={loading}>Transfer {amt > 0 ? inr(amt) : ""} via {rail}</PrimaryButton>
          </form>
        </Card>

        <div className="col-span-12 xl:col-span-5 space-y-space-md">
          <Card>
            <h2 className="font-title-sm text-title-sm font-bold mb-space-md">Transfer Summary</h2>
            <dl className="space-y-space-sm font-body-md text-body-md">
              <div className="flex justify-between"><dt className="text-secondary">From</dt><dd className="font-numeric-sm text-numeric-sm">{from || "—"}</dd></div>
              <div className="flex justify-between"><dt className="text-secondary">To</dt><dd className="font-numeric-sm text-numeric-sm">{dest ? `${dest.nickname || dest.beneficiaryAccount} · ${to}` : destAccount ? `${destAccount.customerName || ""} · ${to}` : (to || "—")}</dd></div>
              <div className="flex justify-between"><dt className="text-secondary">Rail</dt><dd>{rail}</dd></div>
              <div className="flex justify-between"><dt className="text-secondary">Source balance</dt><dd className="font-numeric-sm text-numeric-sm">{source ? inr(source.balance) : "—"}</dd></div>
              <div className="flex justify-between border-t border-surface-container pt-space-sm font-semibold">
                <dt>Total debit</dt><dd className="font-numeric-md text-numeric-md">{inr(amt)}</dd>
              </div>
            </dl>
          </Card>
          <Card className="flex gap-space-sm items-start">
            <span className="material-symbols-outlined text-on-tertiary-container">verified_user</span>
            <p className="font-body-sm text-body-sm text-secondary">
              {isStaff
                ? "Staff transfer: moves money between any two CoreBank accounts. Balance and active-status checks still apply; every transfer is audit-logged."
                : `Transfers settle over ${rail} with full audit trail and instant debit/credit notifications for both parties.`}
            </p>
          </Card>
        </div>
      </div>
    </Page>
  );
}
