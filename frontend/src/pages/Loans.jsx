import { useEffect, useState } from "react";
import { api, inr } from "../api";
import { useAuth } from "../auth";
import { Alert, Card, Empty, Page, PrimaryButton } from "../components/chrome";

export default function Loans({ onNavigate }) {
  const { isStaff } = useAuth();
  const [loans, setLoans] = useState([]);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [form, setForm] = useState({ loanType: "PERSONAL", amount: "", duration: "" });
  const [busy, setBusy] = useState(false);

  const load = async () => {
    try {
      // Staff see every loan so PENDING ones can be approved; customers see their own
      setLoans(isStaff ? await api.allLoans() : await api.myLoans());
    } catch (err) {
      setError(err.message);
    }
  };
  useEffect(() => { load(); }, []);

  const decide = async (id, action) => {
    setError("");
    setNotice("");
    try {
      await (action === "approve" ? api.approveLoan(id) : api.rejectLoan(id));
      setNotice(`Loan #${id} ${action === "approve" ? "approved" : "rejected"}.`);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const apply = async (e) => {
    e.preventDefault();
    setBusy(true);
    setError("");
    setNotice("");
    try {
      await api.applyLoan({ loanType: form.loanType, amount: Number(form.amount), duration: Number(form.duration) });
      setNotice("Loan application submitted.");
      setForm({ loanType: "PERSONAL", amount: "", duration: "" });
      load();
    } catch (err) {
      setError(err.message);
    } finally {
      setBusy(false);
    }
  };

  return (
    <Page title="Loans" subtitle="Apply & track — wired to /loans" onNavigate={onNavigate}>
      <Alert message={error} />
      {notice && <div className="mb-space-md"><Alert kind="success" message={notice} /></div>}

      {loans.length === 0 ? (
        <Card className="mb-space-md"><Empty icon="request_quote" text="No loans yet — apply below." /></Card>
      ) : (
        <div className="grid gap-space-md md:grid-cols-2 mb-space-xl">
          {loans.map((l) => (
            <Card key={l.loanId}>
              <div className="flex items-center gap-space-sm mb-space-sm">
                <div className="w-10 h-10 rounded-lg bg-primary-container/10 flex items-center justify-center">
                  <span className="material-symbols-outlined text-primary-container">request_quote</span>
                </div>
                <div>
                  <h2 className="font-title-sm text-title-sm">{l.loanType} Loan #{l.loanId}</h2>
                  <p className="font-body-sm text-body-sm text-secondary">{l.status}{l.approvedBy ? ` · by ${l.approvedBy}` : ""}</p>
                </div>
                <div className="ml-auto font-numeric-md text-numeric-md font-semibold">{inr(l.amount)}</div>
              </div>
              <div className="grid grid-cols-3 gap-space-sm p-space-md rounded-lg bg-surface-container-low font-body-sm text-body-sm">
                <div><div className="font-label-xs text-label-xs text-secondary uppercase">EMI</div><div className="font-numeric-sm text-numeric-sm font-semibold">{inr(l.emi)}</div></div>
                <div><div className="font-label-xs text-label-xs text-secondary uppercase">Interest</div><div>{l.interest}%</div></div>
                <div><div className="font-label-xs text-label-xs text-secondary uppercase">Tenure</div><div>{l.duration} mo</div></div>
              </div>
              {isStaff && l.status === "PENDING" && (
                <div className="flex gap-space-sm mt-space-md">
                  <button onClick={() => decide(l.loanId, "approve")}
                    className="flex-1 py-space-xs rounded bg-tertiary-fixed/30 text-on-tertiary-fixed-variant font-title-sm text-title-sm hover:opacity-90">
                    Approve
                  </button>
                  <button onClick={() => decide(l.loanId, "reject")}
                    className="flex-1 py-space-xs rounded bg-error-container text-on-error-container font-title-sm text-title-sm hover:opacity-90">
                    Reject
                  </button>
                </div>
              )}
            </Card>
          ))}
        </div>
      )}

      {!isStaff && (
      <div className="grid gap-space-md lg:grid-cols-2">
        <Card>
          <h2 className="font-headline-md text-headline-md mb-space-xs">Apply for Loan</h2>
          <p className="font-body-sm text-body-sm text-secondary mb-space-md">POST /loans/apply</p>
          <form onSubmit={apply} className="space-y-space-md">
            <label className="flex flex-col gap-space-xs">
              <span className="font-label-md text-label-md">Loan type</span>
              <select value={form.loanType} onChange={(e) => setForm({ ...form, loanType: e.target.value })}
                className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container">
                <option>PERSONAL</option>
                <option>HOME</option>
                <option>AUTO</option>
                <option>EDUCATION</option>
              </select>
            </label>
            <div className="grid grid-cols-2 gap-space-md">
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Amount (₹)</span>
                <input type="number" min="1" step="any" required value={form.amount} onChange={(e) => setForm({ ...form, amount: e.target.value })}
                  className="bg-surface-container-low rounded px-space-md py-space-sm font-numeric-md text-numeric-md focus:outline-none focus:ring-2 focus:ring-primary-container" />
              </label>
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Duration (months)</span>
                <input type="number" min="1" required value={form.duration} onChange={(e) => setForm({ ...form, duration: e.target.value })}
                  className="bg-surface-container-low rounded px-space-md py-space-sm font-numeric-md text-numeric-md focus:outline-none focus:ring-2 focus:ring-primary-container" />
              </label>
            </div>
            <PrimaryButton loading={busy}>Submit Application</PrimaryButton>
          </form>
        </Card>
      </div>
      )}
    </Page>
  );
}
