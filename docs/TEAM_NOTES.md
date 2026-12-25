# Team notes: Banking System Testing Project

Updated after the TA sent the official code package and guidelines (Dec 2026).

## 1. What is the code under test now
| Package | What | Rule |
|---|---|---|
| `src/main/java/banking/BankingSystemCodePackage.java` | **TA's official code**: `Account`, `AccountService`, `ClientController`, `TransactionProcessor` | **Frozen. Never edit.** Defects are reported, not fixed |
| `com.bank.model` | Our corrected `Account` following the TA's final spec | Reference "fixed" version, can change |
| `com.bank.service.TransactionProcessor` | Our own loop example, written before the TA's code arrived | Extra white-box example only |

The PDF-only `Account` (`com.bank.original`) was removed; the TA's `Account` replaces it.

### Important: where to put tests for the TA's code
The TA's classes are **package-private** (no `public`). Tests can only see them if they are in **exactly** the package `banking`:
```
src/test/java/banking/AccountWhiteBoxTest.java     ✓ works
src/test/java/banking/state/StateTest.java         ✗ cannot see Account
```
So all tests of the TA's code go directly in `src/test/java/banking/`. Use a prefix to keep them apart:
`AccountWhiteBox...Test`, `State...Test`, `Mutation...Test`, `BlackBox...Test`, `Integration...Test`.

Test class names must end in `Test` (or `WBT`), otherwise Maven skips them silently.

## 2. Official rules from the TA (use these everywhere)
**State machine (final):**
| From \ Event | AdminVerify | AdminReject | Violation | AdminClose | Appeal |
|---|---|---|---|---|---|
| Unverified | → Verified | → Closed | illegal | illegal | illegal |
| Verified | illegal | illegal | → Suspended | → Closed | illegal |
| Suspended | illegal | illegal | illegal | → Closed | → Verified |
| Closed | illegal | illegal | illegal | illegal | illegal (terminal) |

**Operations per state:** Unverified: none. Verified: all. Suspended: view-only, no money in or out. Closed: none.

**Transfer:** amount ≤ 0, > balance or > $1,000.00 → false, message
`Transfer failed: Check status, balance, or transfer limit ($1,000.00)`. Limit is per transaction **and per day**.

**Field validation (UI):**
- Client ID: `ACC-` + exactly 4 digits, length 8. Errors: `Client ID cannot be blank.` / `Invalid format. Expected format: ACC-XXXX.`
- Password/PIN: 4–8 chars, alphanumeric only. Errors: `Password must be at least 4 characters long.` / `Password cannot exceed 8 characters.` / `Password must contain alphanumeric characters only.`
- Role: Client or Administrator required. Error: `Please select a user role.`
- Amount: negative, zero or non-numeric → inline error, no submit.

**Credit Score Check (TDD):** see guidelines section 7. Score 300..850 else `IllegalArgumentException("Invalid credit score. Score must be between 300 and 850.")`; Closed/Suspended → false; amount > 500 needs score ≥ 600.

## 3. Ambiguities in the spec (state our choice in the report)
1. Suspended is called "view-only" but the dashboard spec only names Withdraw/Transfer. **Our choice:** view-only means no deposits and no incoming transfers either (DEF-06, DEF-13).
2. Credit check: Closed account with score 900: false (Rule 1) or exception (Rule 2)? Rule 1 says "regardless of credit score" → **false first**.
3. Credit check: Unverified is not listed in Rule 1, but Rule 3 says "if the account is Verified" → **treat Unverified as rejected**.
4. "Per day" transfer limit: the TA's code only checks per transaction.

## 4. Defects found so far in the TA's code (add yours here)
| ID | Severity | Where | Defect | Spec says |
|---|---|---|---|---|
| DEF-01 | High | `Account.deposit/withdraw/transfer` | Allowed when status is `Unverified` | No deposits or withdrawals in Unverified |
| DEF-02 | Low | `Account.updateStatus` | Illegal triggers are silently ignored (no error, no feedback) | Illegal transitions must be blocked by UI or backend |
| DEF-03 | Medium | `Account.updateStatus` | No separate AdminReject trigger; `AdminAction` is used for both reject and close | AdminReject and AdminClose are separate events |
| DEF-04 | High | `Account.transfer` | Limit checked per transaction only | $1,000 per transaction **and per day** |
| DEF-05 | Low | `ClientController.handleTransfer` | Message prints `($1000.0)` | Must be `($1,000.00)` |
| DEF-06 | High | `Account.transfer` | Target account can be `Unverified` or `Suspended` and still receives money | Unverified accounts permit no deposits, Suspended is view-only |
| DEF-07 | Medium | `Account` constructor / `setStatus` | Accept any string (e.g. `"closed"`, `"banana"`) | Only Unverified/Verified/Suspended/Closed |
| DEF-08 | Medium | `AccountService.findAccount` (line 109) | An account with a `null` number makes every search throw `NullPointerException`, even for valid accounts after it (test `lNull_nullAccountNumber_crashes`) | Search should skip it or reject null numbers on creation; fix: `accountNumber.equals(acc.getAccountNumber())` |
| DEF-09 | Low | `ClientController.handleDeposit/handleWithdrawal` | Unknown account number gives `Invalid amount or account closed` (misleading) | Should say the account was not found, like `handleTransfer` does |
| DEF-10 | Low | `Account.transfer` | A transfer from an account to itself succeeds (returns `true`, balance unchanged) | A transfer needs a different target account; reject it |
| DEF-11 | High | `TransactionProcessor.validateTransactionMetrics` | Never uses `balance`: 5000 on a balance of 100 is accepted | An amount above the balance must be rejected |
| DEF-12 | High | `TransactionProcessor.validateTransactionMetrics` | Accepts a Suspended account for amounts up to 100 | Withdrawals and transfers are locked in Suspended |
| DEF-13 | High | `Account.deposit` | Allowed when status is `Suspended` | Suspended is view-only |

## 5. Task division
| | **Omar** | **Logy** | **Shahd** |
|---|---|---|---|
| Sections | B. White-box, E. TDD, report merge | D. State-based, Mutation | A. Black-box, C. UI, Integration |
| Code under test | `Account.deposit/withdraw`, `TransactionProcessor.validateTransactionMetrics`, `AccountService.findAccount` (loop) | `Account.updateStatus` vs final diagram; mutants of `Account.deposit/withdraw` | `Account`, `ClientController` (messages), GUI pages |
| Main deliverables | CFGs, V(G), basis paths, loop tests, JaCoCo report; Credit Score Check via red → green → refactor + TDD summary | Transition matrix (4 states × 5 events) + tests; ≥ 6 mutants, kill table, mutation score | EP + BVA tables ($1,000 limit, field rules); 3 GUI pages + UI tests + bug list; GUI → Controller → Service → Account with Mockito |
| GUI pages (shared) | – | `admin.html` (state actions, fits state-based) | `login.html`, `dashboard.html` |

Shared: same test-case table template (ID, Input, Precondition, Expected, Actual, Pass/Fail); everyone adds to section 4; cross-review Omar → Logy → Shahd → Omar.
