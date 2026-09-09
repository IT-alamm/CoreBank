import { useEffect, useState } from "react";
import { api } from "../api";
import { Alert, Card, Empty, Page, PrimaryButton } from "../components/chrome";

export default function Beneficiaries({ onNavigate }) {
  const [list, setList] = useState([]);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [form, setForm] = useState({ beneficiaryAccount: "", bankName: "", ifsc: "", nickname: "" });
  const [saving, setSaving] = useState(false);

  const load = async () => {
    try {
      setList(await api.myBeneficiaries());
    } catch (err) {
      setError(err.message);
    }
  };
  useEffect(() => { load(); }, []);

  const add = async (e) => {
    e.preventDefault();
    setSaving(true);
    setError("");
    setNotice("");
    try {
      await api.addBeneficiary(form);
      setNotice("Beneficiary registered — you can now transfer to this account.");
      setForm({ beneficiaryAccount: "", bankName: "", ifsc: "", nickname: "" });
      load();
    } catch (err) {
      let msg = err.message;
      if (err.validationErrors) msg += ": " + Object.values(err.validationErrors).join("; ");
      setError(msg);
    } finally {
      setSaving(false);
    }
  };

  const remove = async (id) => {
    if (!confirm("Remove this beneficiary?")) return;
    try {
      await api.removeBeneficiary(id);
      setNotice("Beneficiary removed.");
      load();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <Page title="Beneficiaries" subtitle="Register payees before transferring — /beneficiaries" onNavigate={onNavigate}>
      <Alert message={error} />
      {notice && <div className="mb-space-md"><Alert kind="success" message={notice} /></div>}

      {list.length === 0 ? (
        <Card className="mb-space-md"><Empty icon="group" text="No beneficiaries yet — register your first payee below." /></Card>
      ) : (
        <div className="grid gap-space-md sm:grid-cols-2 lg:grid-cols-3 mb-space-xl">
          {list.map((b) => (
            <Card key={b.beneficiaryId} className="flex items-center gap-space-md">
              <div className="w-11 h-11 rounded-full bg-primary-container/10 flex items-center justify-center shrink-0">
                <span className="material-symbols-outlined text-primary-container">person</span>
              </div>
              <div className="min-w-0 flex-1">
                <div className="font-title-sm text-title-sm truncate">{b.nickname || b.beneficiaryAccount}</div>
                <div className="font-numeric-sm text-numeric-sm text-secondary">{b.beneficiaryAccount}</div>
                <div className="font-body-sm text-body-sm text-secondary">{b.bankName} · {b.ifsc}</div>
              </div>
              <button onClick={() => remove(b.beneficiaryId)} aria-label="Remove beneficiary"
                className="p-space-xs rounded text-secondary hover:bg-error-container hover:text-on-error-container">
                <span className="material-symbols-outlined">delete</span>
              </button>
            </Card>
          ))}
        </div>
      )}

      <Card>
        <h2 className="font-headline-md text-headline-md mb-space-xs">Register Beneficiary</h2>
        <p className="font-body-sm text-body-sm text-secondary mb-space-md">POST /beneficiaries/register</p>
        <form onSubmit={add} className="grid sm:grid-cols-2 gap-space-md items-end">
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Account number</span>
            <input required value={form.beneficiaryAccount} onChange={(e) => setForm({ ...form, beneficiaryAccount: e.target.value })}
              placeholder="5–18 digits"
              className="bg-surface-container-low rounded px-space-md py-space-sm font-numeric-md text-numeric-md placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary-container" />
          </label>
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Nickname</span>
            <input required value={form.nickname} onChange={(e) => setForm({ ...form, nickname: e.target.value })}
              placeholder="e.g. Mom"
              className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary-container" />
          </label>
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">Bank name</span>
            <input required value={form.bankName} onChange={(e) => setForm({ ...form, bankName: e.target.value })}
              placeholder="CoreBank"
              className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary-container" />
          </label>
          <label className="flex flex-col gap-space-xs">
            <span className="font-label-md text-label-md">IFSC</span>
            <input required value={form.ifsc} onChange={(e) => setForm({ ...form, ifsc: e.target.value })}
              placeholder="CORE0001234"
              className="bg-surface-container-low rounded px-space-md py-space-sm font-body-md text-body-md placeholder:text-outline focus:outline-none focus:ring-2 focus:ring-primary-container" />
          </label>
          <div className="sm:col-span-2"><PrimaryButton loading={saving}>Register Payee</PrimaryButton></div>
        </form>
      </Card>
    </Page>
  );
}
