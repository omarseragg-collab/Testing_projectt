// bank.js - JavaScript port of the TA's backend (src/main/java/banking/BankingSystemCodePackage.java)
// The GUI calls ClientController exactly like the Java GUI would, so the messages shown in the
// notification box are the controller's real messages. Logic is copied 1:1 from the TA's code,
// INCLUDING its defects (they are reported, not fixed - see docs/TEAM_NOTES.md section 4).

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

// Demo data (test fixture): one account per state
function createDemoBank() {
  const service = new AccountService();
  service.addAccount(new Account("ACC-1001", 1500.0, "Verified", "Sara Ahmed"));
  service.addAccount(new Account("ACC-2002", 250.0, "Verified", "Omar Hassan"));
  service.addAccount(new Account("ACC-3003", 300.0, "Suspended", "Mona Ali"));
  service.addAccount(new Account("ACC-4004", 200.0, "Closed", "Youssef Adel"));
  service.addAccount(new Account("ACC-5005", 100.0, "Unverified", "Nour Samir"));
  return { service, controller: new ClientController(service) };
}
