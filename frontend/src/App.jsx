import { useState } from "react";
import { AuthProvider, useAuth } from "./auth";
import { Sidebar } from "./components/chrome";
import Login from "./pages/Login";
import Register from "./pages/Register";
import Dashboard from "./pages/Dashboard";
import Accounts from "./pages/Accounts";
import Transfer from "./pages/Transfer";
import Transactions from "./pages/Transactions";
import Cards from "./pages/Cards";
import Loans from "./pages/Loans";
import Beneficiaries from "./pages/Beneficiaries";
import Notifications from "./pages/Notifications";
import Admin from "./pages/Admin";

function Shell() {
  const { signedIn, isStaff } = useAuth();
  const [authView, setAuthView] = useState("login");
  const [section, setSection] = useState("Dashboard");

  if (!signedIn) {
    return authView === "login" ? (
      <Login onSwitch={() => setAuthView("register")} />
    ) : (
      <Register onSwitch={() => setAuthView("login")} />
    );
  }

  const go = (s) => setSection(s === "Transfers" ? "Transfers" : s);
  let effective = section === "Admin" && !isStaff ? "Dashboard" : section;
  // Cards & Beneficiaries are customer-only — staff have no customer profile
  if ((effective === "Cards" || effective === "Beneficiaries") && isStaff) {
    effective = "Dashboard";
  }

  return (
    <div className="min-h-screen bg-surface">
      <Sidebar active={effective} onNavigate={go} />
      {effective === "Dashboard" && <Dashboard onNavigate={go} />}
      {effective === "Accounts" && <Accounts onNavigate={go} />}
      {effective === "Transfers" && <Transfer onNavigate={go} />}
      {effective === "Transactions" && <Transactions onNavigate={go} />}
      {effective === "Cards" && <Cards onNavigate={go} />}
      {effective === "Loans" && <Loans onNavigate={go} />}
      {effective === "Beneficiaries" && <Beneficiaries onNavigate={go} />}
      {effective === "Notifications" && <Notifications onNavigate={go} />}
      {effective === "Admin" && <Admin onNavigate={go} />}
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <Shell />
    </AuthProvider>
  );
}
