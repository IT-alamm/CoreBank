// CoreBank API client — matches Spring Boot backend contract.
// Base: http://localhost:9089/api/v1 (override via localStorage corebank.apiUrl)

export const getApiBase = () =>
  (localStorage.getItem("corebank.apiUrl") || "http://localhost:9089/api/v1").replace(/\/$/, "");

export const getToken = () => localStorage.getItem("corebank.accessToken") || "";

export class ApiError extends Error {
  constructor(message, status, validationErrors) {
    super(message);
    this.status = status;
    this.validationErrors = validationErrors;
  }
}

async function request(path, { method = "GET", body, auth = true } = {}) {
  const headers = { Accept: "application/json" };
  if (auth) {
    const token = getToken();
    if (token) headers.Authorization = `Bearer ${token}`;
  }
  if (body !== undefined) headers["Content-Type"] = "application/json";
  const res = await fetch(`${getApiBase()}${path}`, {
    method,
    headers,
    ...(body !== undefined ? { body: JSON.stringify(body) } : {}),
  });
  const payload = await res.json().catch(() => ({}));
  if (!res.ok || payload.success === false) {
    const message =
      payload.message || payload.error || `Request failed (${res.status})`;
    throw new ApiError(message, payload.status ?? res.status, payload.validationErrors);
  }
  return payload.data ?? payload;
}

export const api = {
  // ── Auth ──
  login: (email, password) =>
    request("/auth/login", { method: "POST", body: { email, password }, auth: false }),
  register: (data) =>
    request("/auth/register", { method: "POST", body: data, auth: false }),
  refresh: (refreshToken) =>
    request("/auth/refresh", { method: "POST", body: { refreshToken }, auth: false }),
  logout: () => request("/auth/logout", { method: "POST" }).catch(() => null),

  // ── Accounts ──
  myAccounts: () => request("/accounts/my"),
  allAccounts: () => request("/accounts"),
  openAccount: (data) => request("/accounts/open", { method: "POST", body: data }),
  updateAccountStatus: (id, status) =>
    request(`/accounts/${id}/status`, { method: "PUT", body: { status } }),
  closeAccount: (id) => request(`/accounts/${id}/close`, { method: "DELETE" }),

  // ── Customers (staff) ──
  deleteCustomer: (id) => request(`/customers/${id}`, { method: "DELETE" }),

  // ── Transfers ──
  executeTransfer: (data) =>
    request("/fund-transfers/execute", { method: "POST", body: data }),
  adminTransfer: (data) =>
    request("/admin/transfers", { method: "POST", body: data }),

  // ── Transactions ──
  accountTransactions: (accountNumber, page = 0, size = 10) =>
    request(`/transactions/account/${encodeURIComponent(accountNumber)}?page=${page}&size=${size}&sortBy=createdAt&direction=DESC`),
  transactionById: (id) => request(`/transactions/${id}`),

  // ── Cards ──
  myCards: () => request("/cards/my"),
  allCards: () => request("/cards"),
  approveCard: (id) => request(`/cards/${id}/approve`, { method: "POST", body: {} }),
  rejectCard: (id) => request(`/cards/${id}/reject`, { method: "POST", body: {} }),
  applyCard: (data) => request("/cards/apply", { method: "POST", body: data }),
  blockCard: (id) => request(`/cards/${id}/block`, { method: "POST", body: {} }),
  unblockCard: (id) => request(`/cards/${id}/unblock`, { method: "POST", body: {} }),
  setCardLimit: (id, dailyLimit) =>
    request(`/cards/${id}/limit`, { method: "PUT", body: { dailyLimit } }),
  changePin: (id, newPin) =>
    request(`/cards/${id}/pin`, { method: "PUT", body: { newPin } }),

  // ── Loans ──
  myLoans: () => request("/loans/my"),
  allLoans: () => request("/loans"),
  applyLoan: (data) => request("/loans/apply", { method: "POST", body: data }),
  approveLoan: (id) => request(`/loans/${id}/approve`, { method: "POST", body: {} }),
  rejectLoan: (id) => request(`/loans/${id}/reject`, { method: "POST", body: {} }),
  payEmi: (data) => request("/loans/pay-emi", { method: "POST", body: data }),
  calculateEmi: (amount, interestRate, durationMonths) =>
    request(
      `/loans/calculate-emi?amount=${amount}&interestRate=${interestRate}&durationMonths=${durationMonths}`
    ),

  // ── Beneficiaries ──
  myBeneficiaries: () => request("/beneficiaries/my"),
  addBeneficiary: (data) =>
    request("/beneficiaries/register", { method: "POST", body: data }),
  removeBeneficiary: (id) => request(`/beneficiaries/${id}/remove`, { method: "DELETE" }),

  // ── Notifications ──
  myNotifications: () => request("/notifications/my"),
  markNotificationRead: (id) => request(`/notifications/${id}/read`, { method: "PUT" }),

  // ── Profile / Admin ──
  myProfile: () => request("/customers/profile"),
  admin: (path) => request(path),
};

export const inr = (n) =>
  n === null || n === undefined || n === ""
    ? "—"
    : `₹${Number(n).toLocaleString("en-IN", { maximumFractionDigits: 2 })}`;
