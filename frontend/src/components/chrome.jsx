import { useEffect, useState } from "react";
import { useAuth } from "../auth";
import { api, getApiBase } from "../api";

export function Logo({ light = false, compact = false }) {
  return (
    <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 60" fill="none" className={compact ? "h-9 w-auto" : "h-11 w-auto"}>
      <rect width="44" height="44" x="8" y="8" rx="10" fill="#0A2540" />
      <path d="M22 18L30 18C35.5228 18 40 22.4772 40 28C40 33.5228 35.5228 38 30 38L22 38V18Z" stroke="#38BDF8" strokeWidth="4" strokeLinecap="round" strokeLinejoin="round" />
      <path d="M22 28H34" stroke="#10B981" strokeWidth="4" strokeLinecap="round" />
      <circle cx="30" cy="28" r="3" fill="#FFFFFF" />
      <text x="62" y="38" fontFamily="Inter, system-ui, sans-serif" fontSize="24" fontWeight="800" fill={light ? "#FFFFFF" : "#0A2540"} letterSpacing="-0.5">
        Core<tspan fill="#38BDF8">Bank</tspan>
      </text>
      <text x="63" y="49" fontFamily="Inter, system-ui, sans-serif" fontSize="9" fontWeight="600" fill={light ? "#B0C8EB" : "#64748B"} letterSpacing="1.5">ENTERPRISE</text>
    </svg>
  );
}

export const NAV = [
  { name: "Dashboard", icon: "dashboard" },
  { name: "Accounts", icon: "account_balance" },
  { name: "Transfers", icon: "sync_alt" },
  { name: "Transactions", icon: "receipt_long" },
  { name: "Cards", icon: "credit_card", customerOnly: true },
  { name: "Loans", icon: "account_balance_wallet" },
  { name: "Beneficiaries", icon: "group", customerOnly: true },
  { name: "Notifications", icon: "notifications" },
  { name: "Admin", icon: "admin_panel_settings", staff: true },
];

export function Sidebar({ active, onNavigate }) {
  const { user, isStaff, logout } = useAuth();
  const [apiBase, setApiBase] = useState(getApiBase());
  const initials = user?.name
    ? user.name.split(" ").map((w) => w[0]).slice(0, 2).join("").toUpperCase()
    : user?.email?.[0]?.toUpperCase() ?? "U";

  return (
    <aside className="fixed left-0 top-0 h-full w-72 bg-surface-container-lowest z-50 hidden md:flex flex-col justify-between shadow-[0_1px_8px_rgba(0,0,0,0.04)]">
      <div className="flex flex-col">
        <div className="h-16 px-space-xl flex items-center gap-space-sm bg-primary-container text-on-primary">
          <Logo light compact />
        </div>
        <div className="px-space-md py-space-md flex items-center gap-space-sm border-b border-surface-container">
          <div className="w-10 h-10 rounded-full bg-primary-container text-on-primary flex items-center justify-center font-title-sm text-title-sm font-bold shrink-0">
            {initials}
          </div>
          <div className="min-w-0">
            <div className="font-title-sm text-title-sm text-on-surface truncate">{user?.name || user?.email}</div>
            <div className="font-label-xs text-label-xs text-secondary uppercase tracking-widest">{user?.role}</div>
          </div>
        </div>
        <nav className="p-space-md space-y-1 overflow-y-auto">
          <p className="font-label-xs text-label-xs text-outline uppercase tracking-widest px-space-sm mb-space-xs">Navigation</p>
          {NAV.filter((n) => (!n.staff || isStaff) && (!n.customerOnly || !isStaff)).map((n) => {
            const isActive = active === n.name;
            return (
              <button
                key={n.name}
                onClick={() => onNavigate(n.name)}
                className={`w-full flex items-center gap-space-sm px-space-md py-space-sm rounded-lg font-body-md text-body-md transition-colors ${
                  isActive
                    ? "bg-primary-container text-on-primary font-semibold"
                    : "text-secondary hover:bg-surface-container hover:text-on-surface"
                }`}
              >
                <span className="material-symbols-outlined text-[20px]">{n.icon}</span>
                {n.name}
              </button>
            );
          })}
        </nav>
      </div>
      <div className="p-space-md border-t border-surface-container space-y-space-sm">
        <label className="block">
          <span className="font-label-xs text-label-xs text-outline uppercase tracking-widest">API Base URL</span>
          <input
            value={apiBase}
            onChange={(e) => {
              setApiBase(e.target.value);
              localStorage.setItem("corebank.apiUrl", e.target.value);
            }}
            className="mt-1 block w-full rounded bg-surface-container-low px-space-sm py-space-xs font-numeric-sm text-numeric-sm text-secondary outline-none focus:ring-2 focus:ring-primary-container"
          />
        </label>
        <button
          onClick={logout}
          className="w-full py-space-sm rounded-lg bg-error-container text-on-error-container font-title-sm text-title-sm hover:opacity-90 flex items-center justify-center gap-space-xs"
        >
          <span className="material-symbols-outlined text-[18px]">logout</span>
          Sign out
        </button>
      </div>
    </aside>
  );
}

export function Topbar({ title, subtitle, onNavigate }) {
  const { user, isStaff, logout } = useAuth();
  const [open, setOpen] = useState(false);
  const [unread, setUnread] = useState(0);

  // Unread badge: customers see unread notifications, staff see pending approvals
  useEffect(() => {
    let alive = true;
    const load = async () => {
      try {
        if (isStaff) {
          const [l, c] = await Promise.all([api.allLoans(), api.allCards()]);
          if (alive) setUnread(l.filter((x) => x.status === "PENDING").length + c.filter((x) => x.status === "PENDING").length);
        } else {
          const list = await api.myNotifications();
          if (alive) setUnread(list.filter((n) => n.status !== "READ").length);
        }
      } catch { /* offline / no profile — badge stays empty */ }
    };
    load();
    const t = setInterval(load, 30000);
    return () => { alive = false; clearInterval(t); };
  }, [isStaff]);
  return (
    <>
      <header className="md:ml-72 bg-surface-container-lowest border-b border-surface-container sticky top-0 z-40">
        <div className="flex items-center gap-space-sm px-space-lg md:px-space-2xl h-16">
          <button className="md:hidden p-2 -ml-2 text-secondary" onClick={() => setOpen(true)} aria-label="Open navigation">
            <span className="material-symbols-outlined">menu</span>
          </button>
          <div className="min-w-0">
            <h1 className="font-headline-md text-headline-md text-on-surface tracking-tight truncate">{title}</h1>
            {subtitle && <p className="font-body-sm text-body-sm text-secondary truncate">{subtitle}</p>}
          </div>
          <div className="ml-auto flex items-center gap-space-sm">
            <button
              onClick={() => onNavigate("Notifications")}
              className="relative p-space-sm rounded-lg text-secondary hover:bg-surface-container hover:text-on-surface"
              aria-label="Notifications"
            >
              <span className="material-symbols-outlined">notifications</span>
              {unread > 0 && (
                <span className="absolute -top-0.5 -right-0.5 min-w-5 h-5 px-1 rounded-full bg-error text-on-error font-label-xs text-label-xs font-bold flex items-center justify-center">
                  {unread > 9 ? "9+" : unread}
                </span>
              )}
            </button>
            <button onClick={logout} className="md:hidden p-space-sm rounded-lg text-secondary hover:bg-surface-container" aria-label="Sign out">
              <span className="material-symbols-outlined">logout</span>
            </button>
            <div className="hidden sm:flex w-9 h-9 rounded-full bg-primary-container text-on-primary items-center justify-center font-title-sm text-title-sm font-bold">
              {(user?.name?.[0] || user?.email?.[0] || "U").toUpperCase()}
            </div>
          </div>
        </div>
      </header>
      {open && (
        <div className="fixed inset-0 z-50 md:hidden">
          <div className="absolute inset-0 bg-black/40" onClick={() => setOpen(false)} />
          <div className="absolute left-0 top-0 h-full w-72 bg-surface-container-lowest shadow-xl overflow-y-auto">
            <div className="h-16 px-space-xl flex items-center justify-between bg-primary-container text-on-primary">
              <Logo light compact />
              <button onClick={() => setOpen(false)} aria-label="Close navigation" className="p-1">
                <span className="material-symbols-outlined">close</span>
              </button>
            </div>
            <nav className="p-space-md space-y-1">
              {NAV.filter((n) => (!n.staff || isStaff) && (!n.customerOnly || !isStaff)).map((n) => (
                <button
                  key={n.name}
                  onClick={() => { onNavigate(n.name); setOpen(false); }}
                  className="w-full flex items-center gap-space-sm px-space-md py-space-sm rounded-lg font-body-md text-body-md text-secondary hover:bg-surface-container"
                >
                  <span className="material-symbols-outlined text-[20px]">{n.icon}</span>
                  {n.name}
                </button>
              ))}
            </nav>
          </div>
        </div>
      )}
    </>
  );
}

export function Page({ title, subtitle, onNavigate, children }) {
  return (
    <div className="md:ml-72 min-h-screen bg-surface">
      <Topbar title={title} subtitle={subtitle} onNavigate={onNavigate} />
      <main className="p-space-lg md:p-space-2xl max-w-[1440px] mx-auto">{children}</main>
    </div>
  );
}

export function Card({ className = "", children }) {
  return (
    <div className={`bg-surface-container-lowest rounded-xl shadow-sm p-space-lg ${className}`}>{children}</div>
  );
}

export function Alert({ kind = "error", message }) {
  if (!message) return null;
  const ok = kind === "success";
  return (
    <div className={`p-space-md rounded-lg font-body-md text-body-md flex items-center gap-space-sm ${ok ? "bg-tertiary-fixed/20 text-on-tertiary-fixed-variant border border-on-tertiary-container/30" : "bg-error-container/40 text-on-error-container border border-error/20"}`}>
      <span className="material-symbols-outlined text-[18px]">{ok ? "check_circle" : "warning"}</span>
      <span>{message}</span>
      {typeof message === "string" && message.includes("beneficiary") && (
        <span className="font-body-sm text-body-sm opacity-80">— add them under Beneficiaries first</span>
      )}
    </div>
  );
}

export function Field({ label, icon, ...props }) {
  return (
    <label className="flex flex-col gap-space-xs">
      <span className="font-label-md text-label-md text-on-surface">{label}</span>
      <div className="relative flex items-center">
        {icon && (
          <span className="material-symbols-outlined absolute left-3 text-secondary text-[20px] pointer-events-none">{icon}</span>
        )}
        <input
          {...props}
          className={`w-full ${icon ? "pl-10" : "px-space-md"} pr-space-md py-space-sm rounded bg-surface-container-lowest text-on-surface font-body-md text-body-md placeholder:text-outline shadow-sm focus:outline-none focus:ring-2 focus:ring-primary-container transition-all`}
        />
      </div>
    </label>
  );
}

export function PrimaryButton({ loading, children, className = "", ...props }) {
  return (
    <button
      disabled={loading}
      {...props}
      className={`w-full py-space-sm px-space-lg rounded-md bg-primary-container text-on-primary font-title-sm text-title-sm hover:bg-primary transition-all flex items-center justify-center gap-space-xs shadow-md disabled:opacity-60 ${className}`}
    >
      {loading && <span className="material-symbols-outlined text-[18px] animate-spin">progress_activity</span>}
      {children}
    </button>
  );
}

export function Empty({ icon = "inbox", text }) {
  return (
    <div className="py-space-2xl flex flex-col items-center gap-space-sm text-secondary">
      <span className="material-symbols-outlined text-[36px]">{icon}</span>
      <p className="font-body-md text-body-md">{text}</p>
    </div>
  );
}
