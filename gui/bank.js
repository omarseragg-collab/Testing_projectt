// bank.js - JavaScript copy of the TA's backend (src/main/java/banking/BankingSystemCodePackage.java)
// The GUI pages cannot run the TA's Java code in a browser, so Account, AccountService and
// ClientController are copied here line by line, INCLUDING their defects (reported, not fixed -
// see docs/TEAM_NOTES.md section 4). The messages in the notification box are therefore the
// controller's real messages.
//
// Shared storage (used by login.html, dashboard.html and admin.html):
//   localStorage "bank.accounts.v1"   = JSON array of {accountNumber, balance, status, clientName}
//   localStorage "bank.statements.v1" = JSON object {accountNumber: [{type, amount, after}]}
//   localStorage "bank.audit.v1"      = JSON array of {time, accountNumber, action, change, done}, admin actions
//   sessionStorage "bank.session.v1"  = JSON {clientId, role} of the logged-in user
// Every page calls loadBank() on load and bank.save() after any change, so a status change made
// on the admin page shows on the dashboard (also live, through the "storage" event).

// Java prints a double like 1000.0 as "1000.0"; JS would print "1000". Keep Java's format.
function javaDouble(x) {
  return Number.isInteger(x) ? x.toFixed(1) : String(x);
}

class Account {
  constructor(accountNumber, initialBalance, initialStatus, clientName) {
    this.accountNumber = accountNumber;
    this.balance = initialBalance;
    this.status = initialStatus;
    this.clientName = clientName; // display only (not in the TA's class)
  }

  deposit(amount) {
    if (this.status === "Closed" || amount <= 0) return false;
    this.balance += amount;
    return true;
  }

  withdraw(amount) {
    if (this.status === "Closed" || this.status === "Suspended" || amount <= 0) return false;
    if (amount > this.balance) return false;
    this.balance -= amount;
    return true;
  }

  transfer(targetAccount, amount, transferLimit) {
    if (this.status === "Closed" || this.status === "Suspended") return false;
    if (amount <= 0 || amount > transferLimit || amount > this.balance) return false;
    if (targetAccount == null || targetAccount.getStatus() === "Closed") return false;
    this.balance -= amount;
    targetAccount.deposit(amount);
    return true;
  }

  // Copied from the TA's Account.updateStatus (used by the admin page)
  updateStatus(trigger) {
    switch (trigger) {
      case "Verify":
        if (this.status === "Unverified") this.status = "Verified";
        break;
      case "Violation":
        if (this.status === "Verified") this.status = "Suspended";
        break;
      case "AdminAction":
        this.status = "Closed";
        break;
      case "Appeal":
        if (this.status === "Suspended") this.status = "Verified";
        break;
      default:
        // No change for invalid triggers
        break;
    }
  }

  getBalance() { return this.balance; }
  getStatus() { return this.status; }
  getAccountNumber() { return this.accountNumber; }
}

class AccountService {
  constructor() { this.accounts = []; }
  addAccount(account) { this.accounts.push(account); }
  findAccount(accountNumber) {
    for (const acc of this.accounts) {
      if (acc.getAccountNumber() === accountNumber) return acc;
    }
    return null;
  }
  processDeposit(accountNumber, amount) {
    const acc = this.findAccount(accountNumber);
    if (acc == null) return false;
    return acc.deposit(amount);
  }
  processWithdrawal(accountNumber, amount) {
    const acc = this.findAccount(accountNumber);
    if (acc == null) return false;
    return acc.withdraw(amount);
  }
}

class ClientController {
  constructor(accountService) {
    this.accountService = accountService;
    this.dailyTransferLimit = 1000.0;
  }
  handleDeposit(accountNumber, amount) {
    return this.accountService.processDeposit(accountNumber, amount)
      ? "Deposit successful"
      : "Deposit failed: Invalid amount or account closed";
  }
  handleWithdrawal(accountNumber, amount) {
    return this.accountService.processWithdrawal(accountNumber, amount)
      ? "Withdrawal successful"
      : "Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount";
  }
  handleTransfer(sourceAccNo, targetAccNo, amount) {
    const source = this.accountService.findAccount(sourceAccNo);
    const target = this.accountService.findAccount(targetAccNo);
    if (source == null || target == null) return "Transfer failed: Account not found";
    return source.transfer(target, amount, this.dailyTransferLimit)
      ? "Transfer successful"
      : "Transfer failed: Check status, balance, or transfer limit ($" + javaDouble(this.dailyTransferLimit) + ")";
  }
}

// ---------------- Demo data and shared storage ----------------
const ACCOUNTS_KEY = "bank.accounts.v1";
const STATEMENTS_KEY = "bank.statements.v1";
const AUDIT_KEY = "bank.audit.v1";
const SESSION_KEY = "bank.session.v1";

// Test fixture: one account per state
function demoAccounts() {
  return [
    { accountNumber: "ACC-1001", balance: 1500.0, status: "Verified", clientName: "Sara Ahmed" },
    { accountNumber: "ACC-2002", balance: 250.0, status: "Verified", clientName: "Omar Hassan" },
    { accountNumber: "ACC-3003", balance: 300.0, status: "Suspended", clientName: "Mona Ali" },
    { accountNumber: "ACC-4004", balance: 200.0, status: "Closed", clientName: "Youssef Adel" },
    { accountNumber: "ACC-5005", balance: 100.0, status: "Unverified", clientName: "Nour Samir" }
  ];
}

function readJson(storage, key) {
  try {
    const raw = storage.getItem(key);
    return raw ? JSON.parse(raw) : null;
  } catch (err) {
    return null; // storage blocked or corrupt -> fall back to defaults
  }
}

function writeJson(storage, key, value) {
  try { storage.setItem(key, JSON.stringify(value)); } catch (err) { /* storage unavailable */ }
}

// Loads the accounts from localStorage (first visit: the demo accounts) and returns
// { service, controller, statements, save }. Call save() after every change.
function loadBank() {
  const service = new AccountService();
  const stored = readJson(localStorage, ACCOUNTS_KEY);
  const rows = Array.isArray(stored) && stored.length ? stored : demoAccounts();
  rows.forEach(r => service.addAccount(new Account(r.accountNumber, Number(r.balance), r.status, r.clientName)));
  const statements = readJson(localStorage, STATEMENTS_KEY) || {};

  const bank = {
    service,
    controller: new ClientController(service),
    statements,
    save() {
      writeJson(localStorage, ACCOUNTS_KEY, service.accounts.map(a => ({
        accountNumber: a.getAccountNumber(), balance: a.getBalance(), status: a.getStatus(), clientName: a.clientName
      })));
      writeJson(localStorage, STATEMENTS_KEY, statements);
    }
  };
  if (!Array.isArray(stored) || !stored.length) bank.save();
  return bank;
}

// Activity log of the admin page
function readAudit() { return readJson(localStorage, AUDIT_KEY) || []; }
function addAudit(accountNumber, action, change, done) {
  const log = readAudit();
  log.push({ time: new Date().toLocaleString("en-GB"), accountNumber, action, change, done });
  writeJson(localStorage, AUDIT_KEY, log);
}

// Removes saved accounts, statements and the activity log: the next loadBank() starts from the demo data
function resetBank() {
  try {
    localStorage.removeItem(ACCOUNTS_KEY);
    localStorage.removeItem(STATEMENTS_KEY);
    localStorage.removeItem(AUDIT_KEY);
  } catch (err) { /* storage unavailable */ }
}

function getSession() { return readJson(sessionStorage, SESSION_KEY); }
function setSession(clientId, role) { writeJson(sessionStorage, SESSION_KEY, { clientId, role }); }
function clearSession() { try { sessionStorage.removeItem(SESSION_KEY); } catch (err) { /* ignore */ } }
