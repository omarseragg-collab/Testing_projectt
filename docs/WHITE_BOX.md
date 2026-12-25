# Section B: White-box testing

For each method: control flow graph (CFG), cyclomatic complexity V(G), basis paths, then test cases.
`||` and `&&` are drawn as separate decisions because Java evaluates them one at a time.

| Method | N | E | V(G) = E - N + 2 | Decisions + 1 | Branch coverage |
|---|---|---|---|---|---|
| `Account.deposit` | 7 | 8 | 3 | 2 + 1 | 4/4 (100%) |
| `Account.withdraw` | 10 | 13 | 5 | 4 + 1 | 8/8 (100%) |
| `TransactionProcessor.validateTransactionMetrics` | 13 | 18 | 7 | 6 + 1 | 12/12 (100%) |
| `AccountService.findAccount` (loop) | 7 | 8 | 3 | 2 + 1 | 4/4 (100%) |
| `processWithdrawals` (our own loop example) | 16 | 20 | 6 | 5 + 1 | 10/10 (100%) |

All 41 white-box tests pass.

## 1. Account.deposit
![deposit CFG](cfg/cfg-deposit.png)

Tests: `AccountWhiteBoxTest`. Starting balance is 100.

| ID | Path | Status | Amount | Expected | Actual | Result |
|---|---|---|---|---|---|---|
| D1 | Closed?(T) → return false | Closed | 500 | false, balance 100 | false, 100 | Pass |
| D2 | Closed?(F) → amount<=0?(T) → return false | Verified | -5 | false, balance 100 | false, 100 | Pass |
| D3 | Closed?(F) → amount<=0?(F) → balance += amount → return true | Verified | 500 | true, balance 600 | true, 600 | Pass |

## 2. Account.withdraw
![withdraw CFG](cfg/cfg-withdraw.png)

Tests: `AccountWhiteBoxTest`. Starting balance is 100.

| ID | Path | Status | Amount | Expected | Actual | Result |
|---|---|---|---|---|---|---|
| W1 | Closed?(T) → return false | Closed | 50 | false, balance 100 | false, 100 | Pass |
| W2 | Closed?(F) → Suspended?(T) → return false | Suspended | 30 | false, balance 100 | false, 100 | Pass |
| W3 | Closed?(F) → Suspended?(F) → amount<=0?(F) → amount>balance?(T) → return false | Verified | 200 | false, balance 100 | false, 100 | Pass |
| W4 | Closed?(F) → Suspended?(F) → amount<=0?(F) → amount>balance?(F) → balance -= amount → return true | Verified | 70 | true, balance 30 | true, 30 | Pass |
| W5 | Closed?(F) → Suspended?(F) → amount<=0?(T) → return false | Verified | -5 | false, balance 100 | false, 100 | Pass |

The code in the project PDF had no `amount <= 0` check in `withdraw`, so a negative withdrawal increased the balance. The final code adds the check, which adds one decision and one path (W5).

## 3. TransactionProcessor.validateTransactionMetrics
![validateTransactionMetrics CFG](cfg/cfg-validateTransactionMetrics.png)

Tests: `TransactionProcessorWhiteBoxTest`. Balance is 1000 in every test.

| ID | Path | Status | Amount | Score | Expected | Actual | Result |
|---|---|---|---|---|---|---|---|
| T1 | 1-2(T)-3-13 | Closed | 50 | 700 | false | false | Pass |
| T2 | 1-2(F)-4(T)-5-13 | Verified | -10 | 700 | false | false | Pass |
| T3 | 1-2(F)-4(F)-6(T)-7(T)-8-13 | Suspended | 150 | 700 | false | false | Pass |
| T4 | 1-2(F)-4(F)-6(T)-7(F)-9(F)-12-13 | Suspended | 50 | 700 | true | true | Pass |
| T5 | 1-2(F)-4(F)-6(F)-9(F)-12-13 | Verified | 300 | 700 | true | true | Pass |
| T6 | 1-2(F)-4(F)-6(F)-9(T)-10(T)-11-13 | Verified | 600 | 550 | false | false | Pass |
| T7 | 1-2(F)-4(F)-6(F)-9(T)-10(F)-12-13 | Verified | 300 | 550 | true | true | Pass |

Boundary tests, to catch mistakes such as `>` instead of `>=`:

| ID | Status | Amount | Score | Expected | Actual | Result |
|---|---|---|---|---|---|---|
| B1 | Suspended | 100 | 700 | true | true | Pass |
| B2 | Verified | 501 | 599 | false | false | Pass |
| B3 | Verified | 500 | 550 | true | true | Pass |
| B4 | Verified | 600 | 600 | true | true | Pass |

## 4. AccountService.findAccount
![findAccount CFG](cfg/cfg-findAccount.png)

Tests: `AccountServiceWhiteBoxTest`. "Same object" means the test checks that the exact account that was added is returned.

Basis paths (these also cover 0 and 1 loop iterations):

| ID | Path | Accounts | Search for | Expected | Actual | Result |
|---|---|---|---|---|---|---|
| F1 | 1-2(F)-6-7 | none | ACC-1001 | null | null | Pass |
| F2 | 1-2(T)-3-4(T)-5-7 | ACC-1001 | ACC-1001 | same object | same object | Pass |
| F3 | 1-2(T)-3-4(F)-2(F)-6-7 | ACC-1001 | ACC-1551 | null | null | Pass |

Loop tests with three accounts:

| ID | Case | Search for | Iterations | Expected | Actual | Result |
|---|---|---|---|---|---|---|
| Lm-first | match is first | ACC-1001 | 1 | 1st account | 1st account | Pass |
| Lm-middle | match is in the middle | ACC-1002 | 2 | 2nd account | 2nd account | Pass |
| Lm-last | match is last | ACC-1003 | 3 | 3rd account | 3rd account | Pass |
| Lm-miss | no match | ACC-1203 | 3 | null | null | Pass |
| L-dup | first two accounts share a number | ACC-1001 | 1 | 1st account | 1st account | Pass |

L-null uses two accounts, and the first one has a null number. Searching for the second, ACC-1002, throws `NullPointerException`. The test passes because it records this current behavior, but the behavior is a defect (DEF-08).

## 5. processWithdrawals (extra loop example)
This is our own method, `com.bank.service.TransactionProcessor`, not the given code. It has a longer loop with a `break`.

![processWithdrawals CFG](cfg/cfg-processWithdrawals.png)

Tests: `LoopWBT`. The daily limit is 5000.

| ID | Path | Balance | Amounts | Expected | Actual | Result |
|---|---|---|---|---|---|---|
| P1 | 1-2(T)-4-16 | null account | 300 | 0 | 0 | Pass |
| P2 | 1-2(F)-3(F)-5-6-7-8(F)-15-16 | 700 | empty | 0, balance 700 | 0, 700 | Pass |
| P3 | 1-2(F)-3(F)-5-6-7-8(T)-9(T)-11-15-16 | 6000 | 5005 | 0, balance 6000 | 0, 6000 | Pass |
| P4 | 1-2(F)-3(F)-5-6-7-8(T)-9(F)-10(T)-12-13-14-8(T)-9(T)-11-15-16 | 7000 | 300, 4900 | 1, balance 6700 | 1, 6700 | Pass |
| P5 | 1-2(F)-3(F)-5-6-7-8(T)-9(F)-10(F)-14-8(F)-15-16 | 300 | 400 | 0, balance 300 | 0, 300 | Pass |
| P6 | 1-2(F)-3(T)-4-16 | 800 | null | 0, balance 800 | 0, 800 | Pass |

Loop tests, starting balance 10000:

| ID | Case | Amounts | Expected | Actual | Result |
|---|---|---|---|---|---|
| L0 | 0 iterations | empty | 0, balance 10000 | 0, 10000 | Pass |
| L1 | 1 iteration | 200 | 1, balance 9800 | 1, 9800 | Pass |
| L2 | 2 iterations | 200, 300 | 2, balance 9500 | 2, 9500 | Pass |
| Lm | 4 iterations | 200, 300, 300, 100 | 4, balance 9100 | 4, 9100 | Pass |
| Lb- | total 4999, under the limit | 2000, 2999 | 2, balance 5001 | 2, 5001 | Pass |
| Lb | total 5000, at the limit | 2000, 3000 | 2, balance 5000 | 2, 5000 | Pass |
| Lb+ | total 5001, over the limit | 2000, 3001 | 1, balance 8000 | 1, 8000 | Pass |

## 6. Coverage
Coverage of every method is in [coverage-report.txt](coverage-report.txt) (full test suite). The screenshots show the results of the white-box tests:

![test results](screenshots/whitebox-test-results.png)
![Account coverage](screenshots/whitebox-coverage-account.png)
![TransactionProcessor coverage](screenshots/whitebox-coverage-transactionprocessor.png)
![AccountService coverage](screenshots/whitebox-coverage-accountservice.png)

## 7. Findings
1. `validateTransactionMetrics` never uses `balance`, so a transaction of 5000 on a balance of 100 is accepted when the status is Verified and the score is good (DEF-11).
2. `validateTransactionMetrics` accepts a Suspended account for amounts up to 100 (T4). The guidelines say withdrawals and transfers are locked in Suspended (DEF-12).
3. One account with a null number makes `findAccount` fail for the accounts after it (DEF-08).
4. 100% branch coverage does not prove the code is correct. The tests cover the paths that exist, so they cannot show missing logic, such as the check for Unverified accounts (DEF-01). Black-box tests found that one.
