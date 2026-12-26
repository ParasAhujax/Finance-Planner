"use client";

import { FormEvent, useEffect, useMemo, useState } from "react";
import { Area, AreaChart, CartesianGrid, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";

type Account = { id: string; name: string; type: string; currency: string; openingBalance: number };
type Transaction = { id: string; type: "INCOME" | "EXPENSE" | "TRANSFER"; accountId: string; counterpartyAccountId?: string; amount: number; occurrenceDate: string; settlementDate?: string; description?: string };
type Modal = "account" | "transaction" | null;
const API = process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080/api/v1";
const today = new Date().toISOString().slice(0, 10);

function currency(value: number, code = "INR") { return new Intl.NumberFormat("en-IN", { style: "currency", currency: code, maximumFractionDigits: 0 }).format(value); }
function dateLabel(value: string) { return new Intl.DateTimeFormat("en-IN", { day: "numeric", month: "short" }).format(new Date(`${value}T00:00:00`)); }
function Icon({ name }: { name: string }) { return <span className="icon" aria-hidden="true">{name}</span>; }

export default function Dashboard() {
  const [accounts, setAccounts] = useState<Account[]>([]);
  const [transactions, setTransactions] = useState<Transaction[]>([]);
  const [modal, setModal] = useState<Modal>(null);
  const [notice, setNotice] = useState("");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(true);

  const load = async () => {
    setLoading(true); setError("");
    try {
      const [accountResponse, transactionResponse] = await Promise.all([fetch(`${API}/accounts`), fetch(`${API}/transactions`)]);
      if (!accountResponse.ok || !transactionResponse.ok) throw new Error("The Finance API is not available yet.");
      setAccounts(await accountResponse.json()); setTransactions(await transactionResponse.json());
    } catch (requestError) { setError(requestError instanceof Error ? requestError.message : "Could not load dashboard data."); }
    finally { setLoading(false); }
  };
  useEffect(() => { void load(); }, []);

  const accountById = useMemo(() => new Map(accounts.map((account) => [account.id, account])), [accounts]);
  const income = transactions.filter((entry) => entry.type === "INCOME").reduce((total, entry) => total + Number(entry.amount), 0);
  const expense = transactions.filter((entry) => entry.type === "EXPENSE").reduce((total, entry) => total + Number(entry.amount), 0);
  const balance = accounts.reduce((total, account) => total + Number(account.openingBalance), 0) + income - expense;
  const chartData = [...transactions].reverse().reduce<{ day: string; income: number; expense: number }[]>((points, entry) => {
    const last = points.at(-1); const day = dateLabel(entry.occurrenceDate);
    const point = last?.day === day ? last : (points.push({ day, income: 0, expense: 0 }), points.at(-1)!);
    if (entry.type === "INCOME") point.income += Number(entry.amount); if (entry.type === "EXPENSE") point.expense += Number(entry.amount);
    return points;
  }, []).slice(-8);

  async function submitAccount(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); const data = new FormData(event.currentTarget);
    await submit("/accounts", { name: data.get("name"), type: data.get("type"), currency: String(data.get("currency")).toUpperCase(), openingBalance: data.get("openingBalance") }, "Account added to your workspace.");
  }
  async function submitTransaction(event: FormEvent<HTMLFormElement>) {
    event.preventDefault(); const data = new FormData(event.currentTarget); const type = String(data.get("type"));
    const payload: Record<string, FormDataEntryValue> = { type, accountId: data.get("accountId")!, amount: data.get("amount")!, occurrenceDate: data.get("occurrenceDate")! };
    if (type === "TRANSFER") payload.counterpartyAccountId = data.get("counterpartyAccountId")!;
    if (data.get("description")) payload.description = data.get("description")!;
    await submit("/transactions", payload, "Transaction saved successfully.");
  }
  async function submit(path: string, payload: unknown, message: string) {
    setError("");
    try { const response = await fetch(`${API}${path}`, { method: "POST", headers: { "Content-Type": "application/json" }, body: JSON.stringify(payload) }); if (!response.ok) { const body = await response.json().catch(() => null); throw new Error(body?.detail ?? "Could not save your changes."); } setModal(null); setNotice(message); await load(); }
    catch (requestError) { setError(requestError instanceof Error ? requestError.message : "Could not save your changes."); }
  }

  return <main className="app-shell">
    <aside className="sidebar"><a className="logo" href="#"><i>F</i><span>Finora</span></a><nav><a className="nav-active" href="#dashboard"><Icon name="⌂" />Overview</a><a href="#activity"><Icon name="↗" />Activity</a><a href="#accounts"><Icon name="▣" />Accounts</a><a href="#insights"><Icon name="◔" />Insights</a></nav><div className="sidebar-bottom"><div className="upgrade"><span>✦</span><b>Plan with clarity</b><p>Every decision starts with a view of your money.</p></div><button className="profile"><span>PS</span><b>Personal space</b><small>⌄</small></button></div></aside>
    <section className="workspace" id="dashboard">
      <header><div><p className="overline">Saturday, 24 October</p><h1>Good afternoon, Paras <span>✦</span></h1><p className="subtitle">Here’s your financial pulse for today.</p></div><div className="header-actions"><button className="round-button" aria-label="Refresh dashboard" onClick={() => void load()}>↻</button><button className="primary" onClick={() => setModal("transaction")}><span>＋</span> Add transaction</button></div></header>
      {notice && <div className="notice success">✓ {notice}<button onClick={() => setNotice("")}>×</button></div>}{error && <div className="notice error">! {error}<button onClick={() => setError("")}>×</button></div>}
      <section className="metrics" aria-label="Finance summary"><Metric label="Total balance" value={currency(balance, accounts[0]?.currency)} trend={accounts.length ? `${accounts.length} active accounts` : "Add an account to begin"} accent="blue" /><Metric label="Income" value={currency(income, accounts[0]?.currency)} trend="Recorded transactions" accent="green" /><Metric label="Expenses" value={currency(expense, accounts[0]?.currency)} trend={expense ? `${Math.round((expense / Math.max(income, expense)) * 100)}% of tracked flow` : "No expenses recorded"} accent="coral" /></section>
      <section className="dashboard-grid"><article className="panel chart-panel" id="insights"><div className="panel-heading"><div><p className="overline">Cash flow</p><h2>Income & expenses</h2></div><span className="period">Recent activity</span></div>{chartData.length ? <div className="chart"><ResponsiveContainer width="100%" height="100%"><AreaChart data={chartData}><defs><linearGradient id="income" x1="0" x2="0" y1="0" y2="1"><stop offset="0%" stopColor="#7868f8" stopOpacity=".3"/><stop offset="100%" stopColor="#7868f8" stopOpacity="0"/></linearGradient></defs><CartesianGrid vertical={false} stroke="#eeedf7"/><XAxis dataKey="day" axisLine={false} tickLine={false}/><YAxis hide/><Tooltip formatter={(value) => currency(Number(value ?? 0), accounts[0]?.currency)} /><Area type="monotone" dataKey="income" stroke="#7061e8" strokeWidth={3} fill="url(#income)"/><Area type="monotone" dataKey="expense" stroke="#f08374" strokeWidth={2} fill="transparent"/></AreaChart></ResponsiveContainer></div> : <Empty label={loading ? "Loading your financial story…" : "Add transactions to unlock your cash-flow story."} />}</article>
      <article className="panel account-panel" id="accounts"><div className="panel-heading"><div><p className="overline">Your accounts</p><h2>Where your money lives</h2></div><button className="text-button" onClick={() => setModal("account")}>Add account</button></div><div className="account-list">{accounts.length ? accounts.map((account) => <div className="account-row" key={account.id}><span className={`account-icon ${account.type.toLowerCase()}`}>{account.type === "CASH" ? "₹" : account.type === "BANK" ? "⌑" : "◫"}</span><div><b>{account.name}</b><small>{account.type.replace("_", " ")}</small></div><strong>{currency(Number(account.openingBalance), account.currency)}</strong></div>) : <Empty label={loading ? "Loading accounts…" : "Create your first account to begin."} />}</div></article></section>
      <section className="panel activity-panel" id="activity"><div className="panel-heading"><div><p className="overline">Latest activity</p><h2>Your recent transactions</h2></div><button className="text-button" onClick={() => setModal("transaction")}>Add new</button></div>{transactions.length ? <div className="transaction-list">{transactions.slice(0, 6).map((entry) => <div className="transaction-row" key={entry.id}><span className={`transaction-icon ${entry.type.toLowerCase()}`}>{entry.type === "INCOME" ? "↓" : entry.type === "EXPENSE" ? "↑" : "↔"}</span><div className="transaction-description"><b>{entry.description || entry.type[0] + entry.type.slice(1).toLowerCase()}</b><small>{accountById.get(entry.accountId)?.name ?? "Account"} · {dateLabel(entry.occurrenceDate)}</small></div><strong className={entry.type.toLowerCase()}>{entry.type === "EXPENSE" ? "−" : entry.type === "INCOME" ? "+" : ""}{currency(Number(entry.amount), accountById.get(entry.accountId)?.currency)}</strong></div>)}</div> : <Empty label={loading ? "Loading activity…" : "Your activity will appear here once you add a transaction."} />}</section>
    </section>
    {modal === "account" && <Modal title="Add an account" subtitle="Create a place to track your money." close={() => setModal(null)}><form onSubmit={submitAccount}><label>Account name<input name="name" placeholder="e.g. HDFC Savings" required autoFocus /></label><div className="field-grid"><label>Account type<select name="type"><option value="BANK">Bank account</option><option value="CASH">Cash</option><option value="CREDIT_CARD">Credit card</option><option value="INVESTMENT">Investment</option><option value="LIABILITY">Liability</option></select></label><label>Currency<input name="currency" defaultValue="INR" maxLength={3} required /></label></div><label>Opening balance<input name="openingBalance" type="number" min="0" step="0.01" defaultValue="0" required /></label><button className="primary full" type="submit">Create account</button></form></Modal>}
    {modal === "transaction" && <Modal title="Add a transaction" subtitle="Keep your money story up to date." close={() => setModal(null)}>{accounts.length ? <form onSubmit={submitTransaction}><div className="field-grid"><label>Type<select name="type"><option value="EXPENSE">Expense</option><option value="INCOME">Income</option><option value="TRANSFER">Transfer</option></select></label><label>Amount<input name="amount" type="number" min="0.01" step="0.01" placeholder="0.00" required /></label></div><label>From account<select name="accountId" required>{accounts.map((account) => <option key={account.id} value={account.id}>{account.name}</option>)}</select></label><label>To account <span className="optional">(for transfers)</span><select name="counterpartyAccountId"><option value="">Not a transfer</option>{accounts.map((account) => <option key={account.id} value={account.id}>{account.name}</option>)}</select></label><div className="field-grid"><label>Date<input name="occurrenceDate" type="date" defaultValue={today} required /></label><label>Description<input name="description" maxLength={500} placeholder="What was this for?" /></label></div><button className="primary full" type="submit">Save transaction</button></form> : <Empty label="Create an account before recording a transaction." />}</Modal>}
  </main>;
}

function Metric({ label, value, trend, accent }: { label: string; value: string; trend: string; accent: string }) { return <article className={`metric ${accent}`}><div><p>{label}</p><h2>{value}</h2><small>{trend}</small></div><span className="metric-mark">{accent === "blue" ? "⌁" : accent === "green" ? "↓" : "↑"}</span></article>; }
function Empty({ label }: { label: string }) { return <div className="empty"><span>◌</span><p>{label}</p></div>; }
function Modal({ title, subtitle, close, children }: { title: string; subtitle: string; close: () => void; children: React.ReactNode }) { return <div className="modal-backdrop" role="dialog" aria-modal="true" aria-label={title}><section className="modal"><button className="close" aria-label="Close" onClick={close}>×</button><p className="overline">Finance planner</p><h2>{title}</h2><p className="modal-subtitle">{subtitle}</p>{children}</section></div>; }
