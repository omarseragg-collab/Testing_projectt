# Integration testing

Flow under test: GUI → `ClientController` → `AccountService` → `Account`.

Tests: `IntegrationTest`, 17 test cases, 16 pass and 1 fails.

- **Part 1 (IT01 to IT08)** uses Mockito. `AccountService` and `Account` are mocks, so only the controller is tested: does it call the right method with the right values, and does it return the right message?
- **Part 2 (IT09 to IT17)** uses the real classes together, and checks the message and the balances.
- **GUI messages** are checked in the browser by the UI tests (for example UI21, UI22 and UI29).

The pages run in a browser and cannot call the Java classes directly, so `gui/bank.js` is a JavaScript copy of the given Java code with the same messages and the same defects. This means the GUI-to-Java step itself is not tested. The controller, service and account are tested together in Java.

## Part 1: controller with mocks

| ID | Input | Mock behavior | Expected | Actual | Result |
|---|---|---|---|---|---|
| IT01 | deposit 100 | service accepts | `Deposit successful`, service called once | as expected | Pass |
| IT02 | deposit -50 | service rejects | `Deposit failed: Invalid amount or account closed` | as expected | Pass |
| IT03 | withdraw 40 | service accepts | `Withdrawal successful`, deposit never called | as expected | Pass |
| IT04 | withdraw 999 | service rejects | `Withdrawal failed: Insufficient funds, suspended/closed account, or invalid amount` | as expected | Pass |
| IT05 | transfer 100 | source not found | `Transfer failed: Account not found`, target not touched | as expected | Pass |
| IT06 | transfer 500 | transfer accepted | `Transfer successful`, limit 1000 passed to `Account.transfer` | as expected | Pass |
| IT07 | transfer 1500 | transfer rejected | message ends with `($1,000.00)` | message ends with `($1000.0)` | Fail (DEF-05) |
| IT08 | deposit 10 | service accepts | only `processDeposit` is called | as expected | Pass |

## Part 2: real classes together

| ID | Input | Precondition | Expected | Actual | Result |
|---|---|---|---|---|---|
| IT09 | deposit 50 | Verified, 1000 | `Deposit successful`, balance 1050 | as expected | Pass |
| IT10 | deposit 50 | Closed, 200 | deposit failed, balance 200 | as expected | Pass |
| IT11 | withdraw 50 | Suspended, 300 | withdrawal failed, balance 300 | as expected | Pass |
| IT12 | deposit 50 | account does not exist | deposit failed, no balance changed | as expected | Pass |
| IT13 | transfer 500 | Verified 1000 to Verified 0 | `Transfer successful`, 500 / 500 | as expected | Pass |
| IT14 | transfer 1000.01 | Verified 1000 to Verified 0 | transfer failed, 1000 / 0 | as expected | Pass |
| IT15 | transfer 100 | target Closed | transfer failed, balances unchanged | as expected | Pass |
| IT16 | transfer 100 | target does not exist | `Transfer failed: Account not found` | as expected | Pass |
| IT17 | withdraw 50 | account does not exist | withdrawal failed, no balance changed | as expected | Pass |

IT12 passes, but the message says "Invalid amount or account closed" when the real reason is that the account does not exist (DEF-09).

## Test run

![integration run](test-runs/integration.png)
