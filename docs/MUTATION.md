# Mutation testing

We made one small change at a time in `Account.deposit` and `Account.withdraw` and ran the tests against each changed version. A mutant is killed when at least one test fails because of the change.

## 1. Test suite
All tests check the return value and the balance after the operation.

| Required case | Test | Input | Precondition | Expected | Actual |
|---|---|---|---|---|---|
| Valid deposit | SO04 | deposit 50 | Verified, 100 | true, 150 | true, 150 |
| Valid withdrawal | SO05 | withdraw 50 | Verified, 100 | true, 50 | true, 50 |
| Zero deposit | MT1 | deposit 0 | Verified, 100 | false, 100 | false, 100 |
| Negative deposit | D2 | deposit -5 | Verified, 100 | false, 100 | false, 100 |
| Withdrawal above the balance | W3 | withdraw 200 | Verified, 100 | false, 100 | false, 100 |
| Withdrawal from Suspended | SO08 | withdraw 50 | Suspended, 100 | false, 100 | false, 100 |
| Deposit to Closed | SO10 | deposit 50 | Closed, 100 | false, 100 | false, 100 |
| Withdrawal from Closed | SO11 | withdraw 50 | Closed, 100 | false, 100 | false, 100 |
| Withdrawal equal to the balance | MT3 | withdraw 100 | Verified, 100 | true, 0 | true, 0 |
| Zero withdrawal (extra) | MT2 | withdraw 0 | Verified, 100 | false, 100 | false, 100 |

MT tests are in `MutationAccountTest`, SO tests in `StateOperationTest`, D and W tests in `AccountWhiteBoxTest`.

## 2. Mutants

| ID | Method | Original | Mutated | Defect it represents |
|---|---|---|---|---|
| M1 | deposit | `status.equals("Closed") \|\| amount <= 0` | `amount <= 0` | Closed accounts can receive deposits |
| M2 | deposit | `amount <= 0` | `amount < 0` | a deposit of 0 is accepted |
| M3 | deposit | `balance += amount` | `balance -= amount` | a deposit takes money away |
| M4 | withdraw | Closed check | removed | money can be taken from a Closed account |
| M5 | withdraw | Suspended check | removed | money can be taken from a Suspended account |
| M6 | withdraw | `amount <= 0` | `amount < 0` | a withdrawal of 0 is accepted |
| M7 | withdraw | `amount > balance` | `amount >= balance` | the full balance cannot be withdrawn |
| M8 | withdraw | `balance -= amount` | `balance += amount` | a withdrawal adds money |

## 3. Kill table

| Mutant | Test input | Original result | Mutant result | Killed by | Outcome |
|---|---|---|---|---|---|
| M1 | deposit 50, Closed, 100 | false, 100 | true, 150 | SO10 | Killed |
| M2 | deposit 0, Verified, 100 | false | true | MT1 | Killed |
| M3 | deposit 50, Verified, 100 | true, 150 | true, 50 | SO04 | Killed |
| M4 | withdraw 50, Closed, 100 | false, 100 | true, 50 | SO11 | Killed |
| M5 | withdraw 50, Suspended, 100 | false, 100 | true, 50 | SO08 | Killed |
| M6 | withdraw 0, Verified, 100 | false | true | MT2 | Killed |
| M7 | withdraw 100, Verified, 100 | true, 0 | false, 100 | MT3 | Killed |
| M8 | withdraw 50, Verified, 100 | true, 50 | true, 150 | SO05 | Killed |

The run of every mutant, with the tests that failed (the 4 skipped tests are the `@Disabled` ones):

![mutation run](test-runs/mutation.png)

## 4. Mutation score
Total mutants: 8. Killed: 8. Survived: 0. Equivalent: 0.

**Mutation score = 100 × 8 / (8 - 0) = 100%**

M2, M6 and M7 change only the boundary. The white-box basis paths have 100% branch coverage and still do not catch them, because none of them uses 0 or the exact balance. That is why MT1, MT2 and MT3 were added.
