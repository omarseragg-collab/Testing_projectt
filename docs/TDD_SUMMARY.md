# Section E: TDD, Client Credit Score Check

- Code: `src/main/java/com/bank/service/CreditScoreCheck.java`
- Tests: `src/test/java/com/bank/tdd/CreditScoreCheckTest.java`

## 1. Feature
Before a high-value withdrawal, transfer or loan, the system checks the client's credit score.
`isApproved(creditScore, amount, accountStatus)` returns true or false. `getMessage()` gives the reason when a low score is denied.

## 2. Expected behavior
| Rule | Result |
|---|---|
| Status is not Verified | false, whatever the score is |
| Score below 300 or above 850 | `IllegalArgumentException`: `Invalid credit score. Score must be between 300 and 850.` |
| Amount up to $500.00, valid score | true |
| Amount above $500.00, score 600 or more | true |
| Amount above $500.00, score below 600 | false, `Transaction denied: Credit score below 600 threshold for high-value requests.` |

Our choices where the spec is not clear:
- Status is checked before the score, because the spec says Closed and Suspended are rejected "regardless of credit score".
- Unverified is rejected, because the spec permits transactions only if the account is Verified.

## 3. Test plan
| ID | Status | Score | Amount | Expected | Actual | Result |
|---|---|---|---|---|---|---|
| TDD01 | Verified | 700 | 400 | true | true | Pass |
| TDD02 | Closed / Suspended / Unverified | 700 | 400 | false | false | Pass |
| TDD03 | Verified | 299 / 851 | 400 | exception | exception | Pass |
| TDD04 | Verified | 300 / 850 | 400 | true | true | Pass |
| TDD05 | Verified | 599 | 500.01 | false | false | Pass |
| TDD05 | Verified | 600 | 500.01 | true | true | Pass |
| TDD05 | Verified | 599 | 500 | true | true | Pass |
| TDD06 | Verified | 599 | 500.01 | denial message | denial message | Pass |
| TDD07 | Verified | 599, then 700 | 500.01, then 400 | message is empty after the second request | empty | Pass |
| TDD08 | Closed / Suspended | 200 | 400 | false, no exception | false, no exception | Pass |

15 test runs in total (some rows run once per value).

## 4. Stub
The first version only compiled, so the first test could run and fail:
```java
public boolean isApproved(int creditScore, double amount, String accountStatus) {
    return false;
}
```

## 5. Red, green, refactor
Every step is a separate commit ("TDD red", "TDD green", "TDD refactor").

| Cycle | Red: failing test | Green: code added |
|---|---|---|
| 1 | TDD01: expected true, was false | return true |
| 2 | TDD02: expected false, was true (3 statuses) | check that status is Verified |
| 3 | TDD03: nothing was thrown for 299 and 851 | range check with exception |
| 4 | TDD05: 599 with 500.01 was approved | reject score below 600 above $500 |
| 5 | TDD06: message was empty | set the denial message |
| 6 | TDD07: old message was still there | clear the message on every request |

TDD04, two of the TDD05 cases and TDD08 passed the first time. They were added to protect the boundaries and the order of the checks.

**Refactor:** the numbers became constants and the range check moved to `validateScore`. All 15 tests stayed green.

## 6. What we learned
- Writing the test first forced us to settle unclear rules before coding, such as a Closed account with an invalid score.
- Small steps made failures easy to understand, because only one thing changed each time.
- Boundary values (299/300, 850/851, 599/600, 500/500.01) decide if the conditions use the right operator.
- Refactoring was safe because the tests showed right away that nothing broke.
