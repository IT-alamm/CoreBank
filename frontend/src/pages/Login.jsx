import { useState } from "react";
import { api } from "../api";
import { useAuth } from "../auth";
import { Alert, Logo, PrimaryButton } from "../components/chrome";

const PILLARS = [
  { icon: "sync_alt", title: "RTGS, NEFT & IMPS", desc: "Zero-latency domestic corridors and SWIFT/ISO 20022 clearing pipes." },
  { icon: "account_balance_wallet", title: "Automated Sanctions", desc: "Algorithmic credit lines with dynamic amortized schedule dispatch." },
  { icon: "fingerprint", title: "Multi-Tier Biometrics", desc: "WebAuthn, hardware tokens, and stateless signed bearer tokens." },
  { icon: "policy", title: "Continuous Anti-Fraud", desc: "Sub-second anomalous payload detection and behavioral heuristics." },
];

export default function Login({ onSwitch }) {
  const { persist } = useAuth();
  const [email, setEmail] = useState("john.doe@email.com");
  const [password, setPassword] = useState("User@123");
  const [show, setShow] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");
    try {
      const data = await api.login(email, password);
      persist(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="min-h-screen bg-surface grid lg:grid-cols-12">
      {/* LEFT PANE */}
      <div className="hidden lg:flex lg:col-span-7 flex-col justify-center px-space-3xl py-space-2xl bg-primary-container text-on-primary relative overflow-hidden">
        <div className="absolute -top-24 -right-24 w-96 h-96 rounded-full bg-on-primary/5" />
        <div className="absolute -bottom-32 -left-16 w-80 h-80 rounded-full bg-on-primary/5" />
        <div className="relative max-w-xl">
          <div className="mb-space-lg"><Logo light /></div>
          <span className="inline-flex items-center gap-1 px-space-sm py-space-2xs rounded bg-on-primary/10 font-label-xs text-label-xs uppercase tracking-widest">
            <span className="material-symbols-outlined text-[14px]">security</span> Active Guard
          </span>
          <h1 className="font-headline-xl text-headline-xl tracking-tight mt-space-md">
            Enterprise banking, engineered for trust.
          </h1>
          <p className="font-body-lg text-body-lg text-primary-fixed-dim mt-space-sm">
            Ledgers, clearings and treasury controls — one console for the whole bank.
          </p>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-space-md pt-space-xl">
            {PILLARS.map((p) => (
              <div key={p.title} className="flex items-start gap-space-sm p-space-md rounded-lg bg-on-primary/5 border border-on-primary/10">
                <div className="w-10 h-10 rounded-lg bg-on-primary/10 flex items-center justify-center shrink-0">
                  <span className="material-symbols-outlined text-[20px]">{p.icon}</span>
                </div>
                <div>
                  <h2 className="font-title-sm text-title-sm">{p.title}</h2>
                  <p className="font-body-sm text-body-sm text-primary-fixed-dim mt-space-2xs">{p.desc}</p>
                </div>
              </div>
            ))}
          </div>
          <div className="mt-space-xl p-space-md rounded-xl bg-on-primary/5 border border-on-primary/10 flex items-center gap-space-md">
            <span className="w-2 h-2 rounded-full bg-tertiary-fixed-dim animate-pulse shrink-0" />
            <span className="font-body-sm text-body-sm text-primary-fixed-dim">Ledger Sync: Synchronized — Spring Boot JWT staging cluster active</span>
          </div>
        </div>
      </div>

      {/* RIGHT PANE */}
      <div className="lg:col-span-5 flex items-center justify-center p-space-lg">
        <div className="w-full max-w-lg bg-surface-container-lowest rounded-xl shadow-xl p-space-xl sm:p-space-2xl relative overflow-hidden">
          <div className="absolute top-0 left-0 right-0 h-1.5 bg-gradient-to-r from-primary-container via-surface-tint to-on-tertiary-container" />
          <div className="flex items-center justify-between mb-space-lg">
            <div className="flex items-center gap-space-sm">
              <div className="w-10 h-10 rounded-lg bg-primary-container text-on-primary flex items-center justify-center">
                <span className="material-symbols-outlined text-[24px]">lock</span>
              </div>
              <div className="flex flex-col">
                <span className="font-label-xs text-label-xs text-secondary uppercase tracking-widest">Portal Auth Gateway</span>
                <span className="font-headline-md text-headline-md text-primary">Welcome Back</span>
              </div>
            </div>
            <div className="flex items-center gap-1 bg-surface-container px-space-sm py-space-2xs rounded text-secondary">
              <span className="material-symbols-outlined text-[14px]">shield_locked</span>
              <span className="font-label-xs text-label-xs font-semibold">TLS 1.3</span>
            </div>
          </div>

          <div className="mb-space-lg p-space-sm rounded-lg bg-surface-container-low flex flex-col gap-space-xs">
            <span className="font-label-xs text-label-xs text-secondary uppercase font-semibold">Quick Sandbox Autofill</span>
            <div className="flex flex-wrap gap-space-xs">
              <button type="button" onClick={() => { setEmail("john.doe@email.com"); setPassword("User@123"); }}
                className="px-space-sm py-space-2xs rounded bg-surface font-numeric-sm text-numeric-sm text-secondary hover:text-primary shadow-sm">
                Customer: john.doe@email.com
              </button>
              <button type="button" onClick={() => { setEmail("admin@corebank.com"); setPassword("Admin@123"); }}
                className="px-space-sm py-space-2xs rounded bg-surface font-numeric-sm text-numeric-sm text-secondary hover:text-primary shadow-sm">
                Admin: admin@corebank.com
              </button>
            </div>
          </div>

          <Alert message={error} />
          <form className="space-y-space-lg mt-space-md" onSubmit={submit}>
            <label className="flex flex-col gap-space-xs">
              <span className="font-label-md text-label-md text-primary">Email Address</span>
              <div className="relative flex items-center">
                <span className="material-symbols-outlined absolute left-3 text-secondary text-[20px] pointer-events-none">mail</span>
                <input value={email} onChange={(e) => setEmail(e.target.value)} required autoComplete="username"
                  placeholder="you@corebank.com"
                  className="w-full pl-10 pr-space-md py-space-sm rounded bg-surface-container-lowest text-primary font-body-md text-body-md placeholder:text-outline shadow-sm focus:outline-none focus:ring-2 focus:ring-primary-container" />
              </div>
            </label>
            <label className="flex flex-col gap-space-xs">
              <span className="font-label-md text-label-md text-primary">Password</span>
              <div className="relative flex items-center">
                <span className="material-symbols-outlined absolute left-3 text-secondary text-[20px] pointer-events-none">lock</span>
                <input value={password} onChange={(e) => setPassword(e.target.value)} required autoComplete="current-password"
                  type={show ? "text" : "password"} placeholder="Enter your password"
                  className="w-full pl-10 pr-10 py-space-sm rounded bg-surface-container-lowest text-primary font-body-md text-body-md placeholder:text-outline shadow-sm focus:outline-none focus:ring-2 focus:ring-primary-container" />
                <button type="button" onClick={() => setShow((s) => !s)} aria-label="Toggle password visibility"
                  className="absolute right-3 text-secondary hover:text-primary">
                  <span className="material-symbols-outlined text-[20px]">{show ? "visibility_off" : "visibility"}</span>
                </button>
              </div>
            </label>
            <PrimaryButton loading={loading}>
              Sign In to CoreBank
              <span className="material-symbols-outlined text-[18px]">arrow_forward</span>
            </PrimaryButton>
          </form>

          <p className="font-body-md text-body-md text-secondary text-center mt-space-lg">
            Don&apos;t have a NetBanking ID?{" "}
            <button onClick={onSwitch} className="font-semibold text-primary hover:underline">Register / Open Account</button>
          </p>
        </div>
      </div>
    </div>
  );
}
