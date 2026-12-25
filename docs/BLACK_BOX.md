# Section A: Black-box testing

The expected results come from the project PDF and the TA's guidelines, not from the code. We used Equivalence Partitioning (EP) to choose groups of inputs and Boundary Value Analysis (BVA) to test the edges of each group.

Tests: `BlackBoxTest`, 39 test cases, 31 pass and 8 fail. Every failure is a defect in the given code (see the defect list).

## 1. Equivalence partitions

| Input | Valid partitions | Invalid partitions |
|---|---|---|
| Deposit amount | above 0 (BB05) | negative (BB01), zero (BB03) |
| Withdraw amount | above 0 up to the balance (BB13) | negative (BB10), zero (BB11), above the balance (BB16) |
| Transfer amount | above 0 up to $1,000 and up to the balance (BB24) | negative (BB21), zero (BB22), above the limit (BB27), above the balance (BB29) |
| Status for deposit | Verified (BB06) | Suspended (BB07), Closed (BB08), Unverified (BB09) |
| Status for withdraw | Verified (BB17) | Suspended (BB18), Closed (BB19), Unverified (BB20) |
| Source status for transfer | Verified (BB30) | Suspended (BB31), Closed (BB32), Unverified (BB36) |
| Target account for transfer | Verified (BB30) | Suspended (BB34), Closed (BB33), Unverified (BB35), missing (BB37), same account (BB39) |
| Transfers in one day | total up to $1,000 | total above $1,000 (BB38) |
| Client ID (login) | `ACC-` and 4 digits (UI11) | blank (UI02), lowercase prefix (UI05), letter in the digits (UI06) |
| Password (login) | 4 to 8 letters or digits (UI11) | contains a symbol (UI09) |
| Role (login) | Client (UI11), Administrator (UI46) | none selected (UI10) |

The guidelines call Suspended "view-only", so we expect that no money goes in or out of a Suspended account.

## 2. Boundary values

| Input | Boundary | Just below | On the boundary | Just above |
|---|---|---|---|---|
| Deposit amount | 0 | -0.01 → false (BB02) | 0 → false (BB03) | 0.01 → true (BB04) |
| Withdraw amount | 0 | -1 → false (BB10) | 0 → false (BB11) | 0.01 → true (BB12) |
| Withdraw amount | balance 100 | 50 → true (BB13) | 100 → true (BB14) | 100.01 → false (BB15) |
| Transfer amount | 0 | -10 → false (BB21) | 0 → false (BB22) | 0.01 → true (BB23) |
| Transfer amount | limit $1,000.00 | 999.99 → true (BB24) | 1000.00 → true (BB25) | 1000.01 → false (BB26) |
| Transfer amount | balance 300 | - | 300 → true (BB28) | 300.01 → false (BB29) |
| Client ID length | 8 characters | 7 → error (UI03) | 8 → accepted (UI11) | 9 → error (UI04) |
| Password length | minimum 4 | 3 → error (UI07) | 4 → accepted (UI12) | - |
| Password length | maximum 8 | - | 8 → accepted (UI11) | 9 → error (UI08) |

## 3. Deposit test cases
Precondition for BB01 to BB05: Verified, balance 100.

| ID | Input | Precondition | Expected | Actual | Result |
|---|---|---|---|---|---|
| BB01 | deposit -100 | Verified, 100 | false, balance 100 | false, 100 | Pass |
| BB02 | deposit -0.01 | Verified, 100 | false, balance 100 | false, 100 | Pass |
| BB03 | deposit 0 | Verified, 100 | false, balance 100 | false, 100 | Pass |
| BB04 | deposit 0.01 | Verified, 100 | true, balance 100.01 | true, 100.01 | Pass |
| BB05 | deposit 500 | Verified, 100 | true, balance 600 | true, 600 | Pass |
| BB06 | deposit 50 | Verified, 100 | true, balance 150 | true, 150 | Pass |
| BB07 | deposit 50 | Suspended, 100 | false, balance 100 | true, 150 | Fail (DEF-13) |
| BB08 | deposit 50 | Closed, 100 | false, balance 100 | false, 100 | Pass |
| BB09 | deposit 50 | Unverified, 100 | false | true | Fail (DEF-01) |

## 4. Withdraw test cases

| ID | Input | Precondition | Expected | Actual | Result |
|---|---|---|---|---|---|
| BB10 | withdraw -1 | Verified, 100 | false, balance 100 | false, 100 | Pass |
| BB11 | withdraw 0 | Verified, 100 | false, balance 100 | false, 100 | Pass |
| BB12 | withdraw 0.01 | Verified, 100 | true, balance 99.99 | true, 99.99 | Pass |
| BB13 | withdraw 50 | Verified, 100 | true, balance 50 | true, 50 | Pass |
| BB14 | withdraw 100 | Verified, 100 | true, balance 0 | true, 0 | Pass |
| BB15 | withdraw 100.01 | Verified, 100 | false, balance 100 | false, 100 | Pass |
| BB16 | withdraw 500 | Verified, 100 | false, balance 100 | false, 100 | Pass |
| BB17 | withdraw 50 | Verified, 100 | true, balance 50 | true, 50 | Pass |
| BB18 | withdraw 50 | Suspended, 100 | false, balance 100 | false, 100 | Pass |
| BB19 | withdraw 50 | Closed, 100 | false, balance 100 | false, 100 | Pass |
| BB20 | withdraw 50 | Unverified, 100 | false | true | Fail (DEF-01) |

## 5. Transfer test cases
The transfer limit is $1,000.00. Balances of both accounts are checked after each transfer.

| ID | Input | Precondition | Expected | Actual | Result |
|---|---|---|---|---|---|
| BB21 | transfer -10 | both Verified, source 5000 | false | false | Pass |
| BB22 | transfer 0 | both Verified, source 5000 | false | false | Pass |
| BB23 | transfer 0.01 | both Verified, source 5000 | true | true | Pass |
| BB24 | transfer 999.99 | both Verified, source 5000 | true | true | Pass |
| BB25 | transfer 1000.00 | both Verified, source 5000 | true | true | Pass |
| BB26 | transfer 1000.01 | both Verified, source 5000 | false | false | Pass |
| BB27 | transfer 3000 | both Verified, source 5000 | false | false | Pass |
| BB28 | transfer 300 | both Verified, source 300 | true, 0 / 300 | true, 0 / 300 | Pass |
| BB29 | transfer 300.01 | both Verified, source 300 | false, 300 / 0 | false, 300 / 0 | Pass |
| BB30 | transfer 100 | source Verified 500, target Verified | true, 400 / 100 | true, 400 / 100 | Pass |
| BB31 | transfer 100 | source Suspended | false | false | Pass |
| BB32 | transfer 100 | source Closed | false | false | Pass |
| BB33 | transfer 100 | target Closed | false | false | Pass |
| BB34 | transfer 100 | target Suspended | false | true | Fail (DEF-06) |
| BB35 | transfer 100 | target Unverified | false | true | Fail (DEF-06) |
| BB36 | transfer 100 | source Unverified | false | true | Fail (DEF-01) |
| BB37 | transfer 100 | no target account | false, balance 500 | false, 500 | Pass |
| BB38 | transfer 600 twice | both Verified, source 5000 | 2nd transfer false | 2nd transfer true | Fail (DEF-04) |
| BB39 | transfer 100 to itself | Verified, 500 | false | true | Fail (DEF-10) |

## 6. Test run
Maven output without the stack traces. The failures are the defects above.

![black-box run](test-runs/black-box.png)
