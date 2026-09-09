import { useState } from "react";
import { api } from "../api";
import { useAuth } from "../auth";
import { Alert, Logo, PrimaryButton } from "../components/chrome";

const STEPS = [
  { icon: "badge", title: "Identity", desc: "KYC details & credentials" },
  { icon: "verified", title: "Verify", desc: "Aadhaar & PAN validation" },
  { icon: "account_balance", title: "Activate", desc: "Instant JWT session" },
];

export default function Register({ onSwitch }) {
  const { persist } = useAuth();
  const [form, setForm] = useState({
    name: "", email: "", mobile: "", password: "", aadhaar: "", pan: "", dob: "", address: "",
  });
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");
  const [ok, setOk] = useState("");

  const set = (k) => (e) => setForm({ ...form, [k]: e.target.value });

  const submit = async (e) => {
    e.preventDefault();
    setLoading(true);
    setError("");
    setOk("");
    try {
      const data = await api.register({
        ...form,
        role: "CUSTOMER",
        aadhaar: form.aadhaar || undefined,
        pan: form.pan || undefined,
        dob: form.dob || undefined,
        address: form.address || undefined,
      });
      setOk("Account created — signing you in…");
      setTimeout(() => persist(data), 700);
    } catch (err) {
      let msg = err.message;
      if (err.validationErrors) {
        msg += ": " + Object.entries(err.validationErrors).map(([k, v]) => `${k} ${v}`).join("; ");
      }
      setError(msg);
    } finally {
      setLoading(false);
    }
  };

  const input = "w-full pl-11 pr-space-md py-space-sm bg-surface-container-lowest rounded text-on-surface placeholder:text-outline shadow-sm focus:outline-none focus:ring-2 focus:ring-primary-container font-body-md text-body-md";

  return (
    <div className="min-h-screen bg-surface grid lg:grid-cols-12">
      {/* LEFT */}
      <div className="hidden lg:flex lg:col-span-5 flex-col justify-center px-space-3xl py-space-2xl bg-primary-container text-on-primary relative overflow-hidden">
        <div className="absolute -top-24 -right-24 w-96 h-96 rounded-full bg-on-primary/5" />
        <div className="relative max-w-md">
          <div className="mb-space-lg"><Logo light /></div>
          <h1 className="font-headline-xl text-headline-xl tracking-tight">Open your account in minutes.</h1>
          <p className="font-body-lg text-body-lg text-primary-fixed-dim mt-space-sm">
            Verified identity, instant ledger provisioning, cards and loans from day one.
          </p>
          <div className="mt-space-xl space-y-space-lg">
            {STEPS.map((s, i) => (
              <div key={s.title} className="relative">
                <div className="flex items-start gap-space-md">
                  <div className="w-10 h-10 rounded-lg bg-on-primary/10 flex items-center justify-center shrink-0">
                    <span className="material-symbols-outlined text-[20px]">{s.icon}</span>
                  </div>
                  <div>
                    <div className="font-label-xs text-label-xs uppercase tracking-widest text-tertiary-fixed-dim">Step {i + 1}</div>
                    <h2 className="font-title-sm text-title-sm">{s.title}</h2>
                    <p className="font-body-sm text-body-sm text-primary-fixed-dim">{s.desc}</p>
                  </div>
                </div>
                {i < STEPS.length - 1 && <div className="absolute left-5 top-11 bottom-[-24px] w-px bg-on-primary/20" />}
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* RIGHT */}
      <div className="lg:col-span-7 flex items-center justify-center p-space-lg">
        <div className="w-full max-w-2xl bg-surface-container-lowest rounded-xl shadow-xl p-space-xl sm:p-space-2xl relative overflow-hidden">
          <div className="absolute top-0 left-0 right-0 h-1.5 bg-gradient-to-r from-primary-container via-surface-tint to-on-tertiary-container" />
          <h2 className="font-headline-lg text-headline-lg text-primary">Open a NetBanking Account</h2>
          <p className="font-body-md text-body-md text-secondary mt-space-xs mb-space-lg">POST /auth/register — all fields validated server-side</p>

          <Alert message={error} />
          {ok && <Alert kind="success" message={ok} />}
          <form className="space-y-space-lg mt-space-md" onSubmit={submit}>
            <label className="flex flex-col gap-space-xs">
              <span className="font-label-md text-label-md">Full Name</span>
              <div className="relative flex items-center">
                <span className="material-symbols-outlined absolute left-3 text-secondary text-[20px]">person</span>
                <input required value={form.name} onChange={set("name")} placeholder="John Doe" className={input} />
              </div>
            </label>
            <div className="grid sm:grid-cols-2 gap-space-lg">
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Email Address</span>
                <div className="relative flex items-center">
                  <span className="material-symbols-outlined absolute left-3 text-secondary text-[20px]">mail</span>
                  <input required type="email" value={form.email} onChange={set("email")} placeholder="john@email.com" className={input} />
                </div>
              </label>
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Mobile Number</span>
                <div className="relative flex items-center">
                  <span className="absolute left-3 font-numeric-sm text-numeric-sm text-secondary">+91</span>
                  <input required value={form.mobile} onChange={set("mobile")} placeholder="9876543210" pattern="[0-9]{10}"
                    className="w-full pl-12 pr-space-md py-space-sm bg-surface-container-lowest rounded placeholder:text-outline shadow-sm focus:outline-none focus:ring-2 focus:ring-primary-container font-numeric-md text-numeric-md" />
                </div>
              </label>
            </div>
            <label className="flex flex-col gap-space-xs">
              <span className="font-label-md text-label-md">Password (min 6 chars)</span>
              <div className="relative flex items-center">
                <span className="material-symbols-outlined absolute left-3 text-secondary text-[20px]">lock</span>
                <input required type="password" minLength={6} value={form.password} onChange={set("password")} placeholder="Choose a strong password" className={input} />
              </div>
            </label>
            <div className="grid sm:grid-cols-2 gap-space-lg">
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Aadhaar (12 digits)</span>
                <div className="relative flex items-center">
                  <span className="material-symbols-outlined absolute left-3 text-secondary text-[20px]">badge</span>
                  <input value={form.aadhaar} onChange={set("aadhaar")} placeholder="123456789012" className={input} />
                </div>
              </label>
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">PAN</span>
                <div className="relative flex items-center">
                  <span className="material-symbols-outlined absolute left-3 text-secondary text-[20px]">id_card</span>
                  <input value={form.pan} onChange={set("pan")} placeholder="ABCDE1234F" className={input} />
                </div>
              </label>
            </div>
            <div className="grid sm:grid-cols-2 gap-space-lg">
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Date of Birth</span>
                <input type="date" value={form.dob} onChange={set("dob")} className="w-full px-space-md py-space-sm bg-surface-container-lowest rounded shadow-sm focus:outline-none focus:ring-2 focus:ring-primary-container font-body-md text-body-md" />
              </label>
              <label className="flex flex-col gap-space-xs">
                <span className="font-label-md text-label-md">Address</span>
                <input value={form.address} onChange={set("address")} placeholder="123 Wall Street, Mumbai" className="w-full px-space-md py-space-sm bg-surface-container-lowest rounded placeholder:text-outline shadow-sm focus:outline-none focus:ring-2 focus:ring-primary-container font-body-md text-body-md" />
              </label>
            </div>
            <PrimaryButton loading={loading}>Create Account</PrimaryButton>
          </form>
          <p className="font-body-md text-body-md text-secondary text-center mt-space-lg">
            Already have an account?{" "}
            <button onClick={onSwitch} className="font-semibold text-primary hover:underline">Sign in</button>
          </p>
        </div>
      </div>
    </div>
  );
}
