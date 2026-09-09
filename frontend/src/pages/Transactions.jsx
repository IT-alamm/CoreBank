import { useEffect, useState } from "react";
import { api, inr } from "../api";
import { useAuth } from "../auth";
import { Alert, Card, Empty, Page } from "../components/chrome";

export default function Transactions({ onNavigate }) {
  const { isStaff } = useAuth();
  const [accounts, setAccounts] = useState([]);
  const [acct, setAcct] = useState("");
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    (isStaff ? api.allAccounts() : api.myAccounts()).then((a) => {
      setAccounts(a);
      if (!isStaff && a?.[0]) setAcct(a[0].accountNumber);
    }).catch((err) => setError(err.message));
  }, [isStaff]);

  useEffect(() => {
    if (!acct) return;
    setError("");
    api.accountTransactions(acct, page, 10)
      .then(setData)
      .catch((err) => setError(err.message));
  }, [acct, page]);

  return (
    <Page title="Transaction History" subtitle="GET /transactions/account/:accountNumber (paged)" onNavigate={onNavigate}>
      <Alert message={error} />
      <Card className="mb-space-md flex flex-wrap items-center gap-space-md">
        <label className="flex items-center gap-space-sm font-body-md text-body-md">
          Account
          {isStaff ? (
            <>
              <input value={acct} onChange={(e) => { setAcct(e.target.value); setPage(0); }} list="txn-accounts"
                placeholder="Search number or name…"
                className="bg-surface-container-low rounded px-space-md py-space-sm font-numeric-md text-numeric-md placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary-container" />
              <datalist id="txn-accounts">
                {accounts.map((a) => (
                  <option key={a.accountId} value={a.accountNumber}>
                    {a.accountNumber} · {a.customerName || ""} · {a.accountType}
                  </option>
                ))}
              </datalist>
            </>
          ) : (
            <select value={acct} onChange={(e) => { setAcct(e.target.value); setPage(0); }}
              className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md focus:outline-none focus:ring-2 focus:ring-primary-container">
              {accounts.map((a) => (
                <option key={a.accountId} value={a.accountNumber}>{a.accountType} ····{String(a.accountNumber).slice(-4)}</option>
              ))}
            </select>
          )}
        </label>
        <div className="ml-auto flex items-center gap-space-sm">
          <button disabled={page === 0} onClick={() => setPage((p) => p - 1)}
            className="px-space-md py-space-xs rounded bg-surface-container font-title-sm text-title-sm disabled:opacity-40">Prev</button>
          <span className="font-numeric-sm text-numeric-sm text-secondary">Page {page + 1}{data ? ` of ${data.totalPages}` : ""}</span>
          <button disabled={data && page >= data.totalPages - 1} onClick={() => setPage((p) => p + 1)}
            className="px-space-md py-space-xs rounded bg-surface-container font-title-sm text-title-sm disabled:opacity-40">Next</button>
        </div>
      </Card>
      <Card>
        {!data?.content?.length ? (
          <Empty icon="receipt_long" text="No transactions for this account yet." />
        ) : (
          <table className="w-full text-left">
            <thead>
              <tr className="font-label-xs text-label-xs text-secondary uppercase tracking-widest border-b border-surface-container">
                <th className="py-space-sm pr-space-sm">Reference</th>
                <th className="py-space-sm pr-space-sm">Type</th>
                <th className="py-space-sm pr-space-sm">Counterparty</th>
                <th className="py-space-sm pr-space-sm">Status</th>
                <th className="py-space-sm text-right">Amount</th>
              </tr>
            </thead>
            <tbody>
              {data.content.map((t) => (
                <tr key={t.transactionId ?? t.referenceNumber} className="border-t border-surface-container first:border-0">
                  <td className="py-space-sm pr-space-sm font-numeric-sm text-numeric-sm">{t.referenceNumber}</td>
                  <td className="py-space-sm pr-space-sm font-body-md text-body-md">{t.transactionType}</td>
                  <td className="py-space-sm pr-space-sm font-body-sm text-body-sm text-secondary">{t.toAccount}</td>
                  <td className="py-space-sm pr-space-sm">
                    <span className={`px-space-sm py-space-2xs rounded font-label-xs text-label-xs font-bold uppercase ${t.status === "SUCCESS" ? "bg-tertiary-fixed/25 text-on-tertiary-fixed-variant" : "bg-surface-container text-secondary"}`}>
                      {t.status}
                    </span>
                  </td>
                  <td className="py-space-sm text-right font-numeric-md text-numeric-md font-semibold">{inr(t.amount)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </Card>
    </Page>
  );
}
