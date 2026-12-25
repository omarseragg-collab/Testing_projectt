# Section C: UI testing

Pages tested: `login.html`, `dashboard.html` and `admin.html`. The script `gui/ui_checks.py` runs 58 checks in Chrome and takes a screenshot of each one. 49 pass and 9 fail.

## 1. UI bug list
Severity: High = money moves when it must not. Medium = wrong behavior in a limited case. Low = wrong message or a small annoyance.

### BUG-01: Transfer limit is shown in the wrong format
- **Severity:** Low
- **Steps:** ACC-1001, transfer 1000.01 to ACC-2002.
- **Expected:** message ends with `($1,000.00)`.
- **Actual:** message ends with `($1000.0)`.
- **Defect:** DEF-05, check UI25

![UI25](ui-screenshots/UI25.png)

### BUG-02: Daily transfer limit is not applied
- **Severity:** High
- **Steps:** ACC-1001, transfer 600 to ACC-2002 twice.
- **Expected:** the second transfer is rejected, because 1,200 is above the $1,000 daily limit.
- **Actual:** both transfers succeed.
- **Defect:** DEF-04, check UI26

![UI26](ui-screenshots/UI26.png)

### BUG-03: Money can be sent to Unverified and Suspended accounts
- **Severity:** High
- **Steps:** ACC-1001, transfer 100 to ACC-5005 (Unverified), then to ACC-3003 (Suspended).
- **Expected:** both transfers are rejected.
- **Actual:** `Transfer successful` for both.
- **Defect:** DEF-06, checks UI27 and UI58

![UI27](ui-screenshots/UI27.png)

### BUG-04: Unverified accounts can deposit, withdraw and transfer
- **Severity:** High
- **Steps:** ACC-5005, enable a disabled button with the browser tools, amount 50, click it.
- **Expected:** the request is rejected and the balance stays $100.00.
- **Actual:** all three operations succeed. Only the disabled button protects the account.
- **Defect:** DEF-01, checks UI42, UI43 and UI44

![UI42](ui-screenshots/UI42.png)
![UI43](ui-screenshots/UI43.png)
![UI44](ui-screenshots/UI44.png)

### BUG-05: An account can transfer to itself
- **Severity:** Low
- **Steps:** ACC-1001, transfer 100 to ACC-1001.
- **Expected:** the transfer is rejected.
- **Actual:** `Transfer successful`, and the balance does not change.
- **Defect:** DEF-10, check UI45

![UI45](ui-screenshots/UI45.png)

### BUG-06: Amounts below one cent are accepted
- **Severity:** Low
- **Steps:** Verified account, deposit 0.001.
- **Expected:** an error, because the smallest amount is $0.01.
- **Actual:** `Deposit successful`, but the balance on the screen does not change.
- **Found:** by hand while checking the dashboard. The guidelines do not mention it.

### BUG-07: A Suspended account can deposit
- **Severity:** High
- **Steps:** ACC-3003, enable the Deposit button with the browser tools, amount 50, click it.
- **Expected:** the deposit is rejected and the balance stays $300.00.
- **Actual:** `Deposit successful`, balance $350.00. Only the disabled button protects the account.
- **Defect:** DEF-13, check UI57

![UI57](ui-screenshots/UI57.png)

## 2. UX problems found and fixed

| Problem | Fix | Checked by |
|---|---|---|
| Login accepted an account that does not exist | error on the login page | UI32 |
| The dashboard opened without logging in | sends the user to the login page | UI33 |
| "Deposit successful" stayed on the screen next to a new error | message is cleared on every action | UI34 |
| Balances were reset when the page was reloaded | accounts are saved in the browser | UI35 |
| After an admin login the user had to click a link | opens the admin page directly | UI46 |

The checks that fail:

![UI run](test-runs/ui.png)

## 3. All checks

| ID | Check | Expected | Actual | Result |
|---|---|---|---|---|
| UI01 | Login page renders all fields | Client ID, Password, Role (Client/Administrator) and Login button are visible | All fields visible | Pass |
| UI02 | Blank Client ID | Client ID cannot be blank. | Client ID cannot be blank. | Pass |
| UI03 | Client ID 'ACC-123' (7 characters (one digit short)) | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| UI04 | Client ID 'ACC-12345' (9 characters (one digit too many)) | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| UI05 | Client ID 'acc-1234' (lowercase prefix) | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| UI06 | Client ID 'ACC-12A4' (letter instead of digit) | Invalid format. Expected format: ACC-XXXX. | Invalid format. Expected format: ACC-XXXX. | Pass |
| UI07 | Password with 3 characters (below minimum) | Password must be at least 4 characters long. | Password must be at least 4 characters long. | Pass |
| UI08 | Password with 9 characters (above maximum) | Password cannot exceed 8 characters. | Password cannot exceed 8 characters. | Pass |
| UI09 | Password with a symbol | Password must contain alphanumeric characters only. | Password must contain alphanumeric characters only. | Pass |
| UI10 | No role selected | Please select a user role. | Please select a user role. | Pass |
| UI11 | Valid login, password of exactly 8 characters | No errors; dashboard opens for ACC-1001 | Opened dashboard for ACC-1001 | Pass |
| UI12 | Valid login, password of exactly 4 characters | No errors; dashboard opens for ACC-2002 | Opened dashboard for ACC-2002 | Pass |
| UI13 | Verified account: status label and buttons | Label 'Verified'; enabled: deposit, withdraw, transfer, statement | Label 'Verified'; enabled: deposit, withdraw, transfer, statement | Pass |
| UI14 | Suspended account: status label and buttons | Label 'Suspended'; enabled: statement | Label 'Suspended'; enabled: statement | Pass |
| UI15 | Closed account: status label and buttons | Label 'Closed'; enabled: statement | Label 'Closed'; enabled: statement | Pass |
| UI16 | Unverified account: status label and buttons | Label 'Unverified'; enabled: statement | Label 'Unverified'; enabled: statement | Pass |
| UI17 | Deposit with amount '-50' | Inline error 'Amount must be greater than 0.', nothing submitted, balance $1,500.00 | Inline error 'Amount must be greater than 0.'; notification (empty); balance $1,500.00 | Pass |
| UI18 | Deposit with amount '0' | Inline error 'Amount must be greater than 0.', nothing submitted, balance $1,500.00 | Inline error 'Amount must be greater than 0.'; notification (empty); balance $1,500.00 | Pass |
| UI19 | Deposit with amount 'abc' | Inline error 'Amount must be a number.', nothing submitted, balance $1,500.00 | Inline error 'Amount must be a number.'; notification (empty); balance $1,500.00 | Pass |
| UI20 | Deposit with amount (empty) | Inline error 'Please enter an amount.', nothing submitted, balance $1,500.00 | Inline error 'Please enter an amount.'; notification (empty); balance $1,500.00 | Pass |
| UI21 | Valid deposit | 'Deposit successful', balance $1,600.00 | 'Deposit successful', balance $1,600.00 | Pass |
| UI22 | Withdraw just above balance | Failure message shown in red, balance stays $250.00 | 'Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount', balance $250.00 | Pass |
| UI23 | Withdraw exactly the balance | 'Withdrawal successful', balance $0.00 | 'Withdrawal successful', balance $0.00 | Pass |
| UI24 | Transfer exactly the $1,000.00 limit | 'Transfer successful', balance $500.00 | 'Transfer successful', balance $500.00 | Pass |
| UI25 | Transfer above the limit: message format | 'Transfer failed: Check status, balance, or transfer limit ($1,000.00)' | 'Transfer failed: Check status, balance, or transfer limit ($1000.0)' | Fail |
| UI26 | Daily limit: two transfers of 600 | 1st succeeds; 2nd fails (1,200 > $1,000 per day) | 1st: 'Transfer successful', 2nd: 'Transfer successful', balance $300.00 | Fail |
| UI27 | Transfer to an Unverified account | Transfer rejected (Unverified accounts cannot receive deposits) | 'Transfer successful' | Fail |
| UI28 | Transfer with blank target | Inline error 'Target account cannot be blank.', nothing submitted | 'Target account cannot be blank.' | Pass |
| UI29 | Transfer to a non-existing account | 'Transfer failed: Account not found' | 'Transfer failed: Account not found' | Pass |
| UI30 | View Statement after two transactions | Statement shows 2 rows (Deposit 50, Withdrawal 20) | Statement visible with 2 rows | Pass |
| UI31 | Closed account can still view statement | Statement opens (Closed = view only) | Statement opened | Pass |
| UI32 | Login with a non-existing account | Error 'No account found with this Client ID.', dashboard does not open | Error 'No account found with this Client ID.', still on login page: True | Pass |
| UI33 | Open the dashboard without logging in | Sent back to login.html; no account data shown | Redirected to login.html | Pass |
| UI34 | Old message cleared on a new invalid amount | Inline error shown and the old 'Deposit successful' is gone | 1st: 'Deposit successful'; then inline error 'Amount must be greater than 0.', notification (empty) | Pass |
| UI35 | Balance is kept after reloading | Balance still $1,600.00 (saved in localStorage) | Balance after reload $1,600.00 | Pass |
| UI36 | Status change from the admin side shows on the dashboard | Without reloading: label 'Suspended', Deposit, Withdraw and Transfer disabled | Label 'Suspended'; Deposit enabled: False; Withdraw enabled: False; Transfer enabled: False | Pass |
| UI37 | Suspended: re-enabled Withdraw button clicked | Rejected by the backend: failure message, balance stays $300.00 | 'Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount', balance $300.00 | Pass |
| UI38 | Suspended: re-enabled Transfer button clicked | Rejected by the backend: failure message, balance stays $300.00 | 'Transfer failed: Check status, balance, or transfer limit ($1000.0)', balance $300.00 | Pass |
| UI39 | Closed: re-enabled Deposit button clicked | Rejected by the backend: failure message, balance stays $200.00 | 'Deposit failed: Invalid amount or account closed', balance $200.00 | Pass |
| UI40 | Closed: re-enabled Withdraw button clicked | Rejected by the backend: failure message, balance stays $200.00 | 'Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount', balance $200.00 | Pass |
| UI41 | Closed: re-enabled Transfer button clicked | Rejected by the backend: failure message, balance stays $200.00 | 'Transfer failed: Check status, balance, or transfer limit ($1000.0)', balance $200.00 | Pass |
| UI42 | Unverified: re-enabled Deposit button clicked | Rejected by the backend: failure message, balance stays $100.00 | 'Deposit successful', balance $150.00 | Fail |
| UI43 | Unverified: re-enabled Withdraw button clicked | Rejected by the backend: failure message, balance stays $100.00 | 'Withdrawal successful', balance $50.00 | Fail |
| UI44 | Unverified: re-enabled Transfer button clicked | Rejected by the backend: failure message, balance stays $100.00 | 'Transfer successful', balance $50.00 | Fail |
| UI45 | Transfer to the same account | Transfer rejected (target must be a different account) | 'Transfer successful', balance $1,500.00 | Fail |
| UI46 | Administrator login opens the admin page | admin.html opens directly | Opened admin.html | Pass |
| UI47 | Client cannot open the admin page | Sent back to login.html | Redirected to login.html | Pass |
| UI48 | Admin buttons for Unverified account | Enabled: verify, reject | Enabled: verify, reject | Pass |
| UI49 | Admin buttons for Verified account | Enabled: suspend, close | Enabled: suspend, close | Pass |
| UI50 | Admin buttons for Suspended account | Enabled: appeal, close | Enabled: appeal, close | Pass |
| UI51 | Admin buttons for Closed account | Enabled: none | Enabled: none | Pass |
| UI52 | Suspend locks the client's dashboard at once | Table shows Suspended; dashboard shows Suspended with Deposit, Withdraw and Transfer disabled | Table 'Suspended'; dashboard 'Suspended', Deposit enabled: False, Withdraw enabled: False, Transfer enabled: False | Pass |
| UI53 | Full account life through the admin buttons | Verified, Suspended, Verified, Closed | Verified, Suspended, Verified, Closed | Pass |
| UI54 | Activity log records the actions | 4 entries after reload, newest first: True | 4 entries after reload, newest first: True | Pass |
| UI55 | Reject an Unverified account | Closed | Closed | Pass |
| UI56 | Closed account: re-enabled Appeal button clicked | 'Action not allowed: ACC-4004 is Closed', status Closed, in log: True | 'Action not allowed: ACC-4004 is Closed', status Closed, in log: True | Pass |
| UI57 | Suspended: re-enabled Deposit button clicked | Rejected by the backend: failure message, balance stays $300.00 | 'Deposit successful', balance $350.00 | Fail |
| UI58 | Transfer to a Suspended account | Transfer rejected (Suspended accounts are view-only) | 'Transfer successful' | Fail |
