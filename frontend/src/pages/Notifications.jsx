import { useEffect, useState } from "react";
import { api, inr } from "../api";
import { useAuth } from "../auth";
import { Alert, Card, Empty, Page } from "../components/chrome";

function CustomerFeed({ onNavigate }) {
  const [list, setList] = useState([]);
  const [error, setError] = useState("");

  const load = async () => {
    try {
      setList(await api.myNotifications());
    } catch (err) {
      setError(err.message);
    }
  };
  useEffect(() => { load(); }, []);

  const markRead = async (id) => {
    try {
      await api.markNotificationRead(id);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const unread = list.filter((n) => n.status !== "READ").length;

  return (
    <Page title="Notifications" subtitle={`${unread} unread · wired to /notifications`} onNavigate={onNavigate}>
      <Alert message={error} />
      <Card>
        {list.length === 0 ? (
          <Empty icon="notifications" text="No notifications yet." />
        ) : (
          <div className="divide-y divide-surface-container">
            {list.map((n) => {
              const read = n.status === "READ";
              return (
                <div key={n.notificationId} className={`py-space-md flex items-start gap-space-md ${read ? "opacity-70" : ""}`}>
                  <div className={`w-10 h-10 rounded-lg flex items-center justify-center shrink-0 ${read ? "bg-surface-container text-secondary" : "bg-primary-container/10 text-primary-container"}`}>
                    <span className="material-symbols-outlined">{read ? "mark_email_read" : "mark_email_unread"}</span>
                  </div>
                  <div className="min-w-0 flex-1">
                    <div className="font-title-sm text-title-sm">{n.title}</div>
                    <div className="font-body-sm text-body-sm text-secondary">{n.message}</div>
                    <div className="font-body-sm text-body-sm text-outline mt-space-2xs">{n.createdAt ? new Date(n.createdAt).toLocaleString("en-IN") : ""}</div>
                  </div>
                  {!read && (
                    <button onClick={() => markRead(n.notificationId)}
                      className="px-space-md py-space-xs rounded bg-surface-container hover:bg-surface-container-high font-title-sm text-title-sm shrink-0">
                      Mark read
                    </button>
                  )}
                </div>
              );
            })}
          </div>
        )}
      </Card>
    </Page>
  );
}

function StaffApprovals({ onNavigate }) {
  const [loans, setLoans] = useState([]);
  const [cards, setCards] = useState([]);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");

  const load = async () => {
    try {
      const [l, c] = await Promise.all([api.allLoans(), api.allCards()]);
      setLoans(l.filter((x) => x.status === "PENDING"));
      setCards(c.filter((x) => x.status === "PENDING"));
    } catch (err) {
      setError(err.message);
    }
  };
  useEffect(() => { load(); }, []);

  const decide = async (kind, id, action) => {
    setError("");
    setNotice("");
    try {
      if (kind === "loan") await (action === "approve" ? api.approveLoan(id) : api.rejectLoan(id));
      else await (action === "approve" ? api.approveCard(id) : api.rejectCard(id));
      setNotice(`${kind === "loan" ? "Loan" : "Card"} #${id} ${action === "approve" ? "approved" : "rejected"}.`);
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  const total = loans.length + cards.length;

  return (
    <Page title="Approvals Inbox" subtitle={`${total} item(s) waiting for your decision`} onNavigate={onNavigate}>
      <Alert message={error} />
      {notice && <div className="mb-space-md"><Alert kind="success" message={notice} /></div>}
      {total === 0 ? (
        <Card><Empty icon="mark_email_read" text="All clear — nothing waiting for approval." /></Card>
      ) : (
        <div className="space-y-space-md">
          {loans.map((l) => (
            <Card key={`loan-${l.loanId}`} className="flex flex-wrap items-center gap-space-md">
              <div className="w-11 h-11 rounded-lg bg-primary-container/10 flex items-center justify-center shrink-0">
                <span className="material-symbols-outlined text-primary-container">request_quote</span>
              </div>
              <div className="min-w-0 flex-1">
                <div className="font-title-sm text-title-sm">{l.loanType} Loan #{l.loanId} · {l.customerName || ""}</div>
                <div className="font-body-sm text-body-sm text-secondary">{inr(l.amount)} · EMI {inr(l.emi)} · {l.duration} mo</div>
              </div>
              <div className="flex gap-space-sm">
                <button onClick={() => decide("loan", l.loanId, "approve")} className="px-space-md py-space-xs rounded bg-tertiary-fixed/30 text-on-tertiary-fixed-variant font-title-sm text-title-sm">Approve</button>
                <button onClick={() => decide("loan", l.loanId, "reject")} className="px-space-md py-space-xs rounded bg-error-container text-on-error-container font-title-sm text-title-sm">Reject</button>
              </div>
            </Card>
          ))}
          {cards.map((c) => (
            <Card key={`card-${c.cardId}`} className="flex flex-wrap items-center gap-space-md">
              <div className="w-11 h-11 rounded-lg bg-primary-container/10 flex items-center justify-center shrink-0">
                <span className="material-symbols-outlined text-primary-container">credit_card</span>
              </div>
              <div className="min-w-0 flex-1">
                <div className="font-title-sm text-title-sm">{c.cardType} Card #{c.cardId}</div>
                <div className="font-body-sm text-body-sm text-secondary">Account {c.accountNumber} · Limit {inr(c.dailyLimit)}</div>
              </div>
              <div className="flex gap-space-sm">
                <button onClick={() => decide("card", c.cardId, "approve")} className="px-space-md py-space-xs rounded bg-tertiary-fixed/30 text-on-tertiary-fixed-variant font-title-sm text-title-sm">Approve</button>
                <button onClick={() => decide("card", c.cardId, "reject")} className="px-space-md py-space-xs rounded bg-error-container text-on-error-container font-title-sm text-title-sm">Reject</button>
              </div>
            </Card>
          ))}
        </div>
      )}
    </Page>
  );
}

export default function Notifications({ onNavigate }) {
  const { isStaff } = useAuth();
  return isStaff ? <StaffApprovals onNavigate={onNavigate} /> : <CustomerFeed onNavigate={onNavigate} />;
}
