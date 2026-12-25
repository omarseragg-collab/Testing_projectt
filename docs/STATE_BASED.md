# Section D: State-based testing

An account has four states: Unverified, Verified, Suspended and Closed. Closed is final.

Tests: `StateTransitionTest` (22 cases) and `StateOperationTest` (12 cases). 27 pass. The other 7 show known defects, so they are marked `@Disabled` with the defect number and counted here as failures.

## 1. State diagram

![State diagram](state-diagram.png)

The black dot is the start and the circled dot is the end. The conditions in brackets come from the guidelines. Any event that is not drawn for a state is illegal. The six transitions between states are tested by ST01, ST02, ST08, ST09, ST14 and ST15.

## 2. Transition matrix (expected)

| State | AdminVerify | AdminReject | Violation | AdminClose | Appeal |
|---|---|---|---|---|---|
| Unverified | → Verified | → Closed | illegal | illegal | illegal |
| Verified | illegal | illegal | → Suspended | → Closed | illegal |
| Suspended | illegal | illegal | illegal | → Closed | → Verified |
| Closed | illegal | illegal | illegal | illegal | illegal |

The given code uses these triggers: AdminVerify is `Verify`. AdminReject and AdminClose are both `AdminAction`. After an illegal event the state must not change.

## 3. Transition tests

| ID | State | Event | Expected state | Actual state | Result |
|---|---|---|---|---|---|
| ST01 | Unverified | AdminVerify | Verified | Verified | Pass |
| ST02 | Unverified | AdminReject | Closed | Closed | Pass |
| ST03 | Unverified | Violation | Unverified | Unverified | Pass |
| ST04 | Unverified | AdminClose | Unverified | Closed | Fail (DEF-03) |
| ST05 | Unverified | Appeal | Unverified | Unverified | Pass |
| ST06 | Verified | AdminVerify | Verified | Verified | Pass |
| ST07 | Verified | AdminReject | Verified | Closed | Fail (DEF-03) |
| ST08 | Verified | Violation | Suspended | Suspended | Pass |
| ST09 | Verified | AdminClose | Closed | Closed | Pass |
| ST10 | Verified | Appeal | Verified | Verified | Pass |
| ST11 | Suspended | AdminVerify | Suspended | Suspended | Pass |
| ST12 | Suspended | AdminReject | Suspended | Closed | Fail (DEF-03) |
| ST13 | Suspended | Violation | Suspended | Suspended | Pass |
| ST14 | Suspended | AdminClose | Closed | Closed | Pass |
| ST15 | Suspended | Appeal | Verified | Verified | Pass |
| ST16 | Closed | AdminVerify | Closed | Closed | Pass |
| ST17 | Closed | AdminReject | Closed | Closed | Pass |
| ST18 | Closed | Violation | Closed | Closed | Pass |
| ST19 | Closed | AdminClose | Closed | Closed | Pass |
| ST20 | Closed | Appeal | Closed | Closed | Pass |
| ST21 | Unverified | Verify, Violation, Appeal, AdminClose | Verified, Suspended, Verified, Closed | as expected | Pass |
| ST22 | Verified | unknown trigger | Verified | Verified | Pass |

ST01 to ST20 cover every state with every event. ST21 follows one account through its whole life.

## 4. Operations in each state
Starting balance is 100 and the amount is 50.

| ID | State | Operation | Expected | Actual | Result |
|---|---|---|---|---|---|
| SO01 | Unverified | deposit | rejected, 100 | accepted | Fail (DEF-01) |
| SO02 | Unverified | withdraw | rejected, 100 | accepted | Fail (DEF-01) |
| SO03 | Unverified | transfer | rejected, 100 | accepted | Fail (DEF-01) |
| SO04 | Verified | deposit | accepted, 150 | accepted, 150 | Pass |
| SO05 | Verified | withdraw | accepted, 50 | accepted, 50 | Pass |
| SO06 | Verified | transfer | accepted, 50 | accepted, 50 | Pass |
| SO07 | Suspended | deposit | rejected, 100 | accepted, 150 | Fail (DEF-13) |
| SO08 | Suspended | withdraw | rejected, 100 | rejected, 100 | Pass |
| SO09 | Suspended | transfer | rejected, 100 | rejected, 100 | Pass |
| SO10 | Closed | deposit | rejected, 100 | rejected, 100 | Pass |
| SO11 | Closed | withdraw | rejected, 100 | rejected, 100 | Pass |
| SO12 | Closed | transfer | rejected, 100 | rejected, 100 | Pass |

**What happens if a suspended account tries a transaction?** Withdraw and transfer are rejected and the balance does not change (SO08, SO09). A deposit must be rejected too, because Suspended is view-only, but the code accepts it (SO07, DEF-13).

## 5. Test run
Here the `@Disabled` tests are switched on, to show that they really fail:

![state-based run](test-runs/state-based.png)

## 6. States in the GUI
- The dashboard shows the status and disables the buttons for each state (UI13 to UI16).
- A status change made by the admin appears on the open dashboard without reloading (UI36).
- Clicking a button that was enabled by force is rejected for Suspended and Closed (UI37 to UI41), but accepted for Unverified (UI42 to UI44, DEF-01) and for a deposit in Suspended (UI57, DEF-13).
- Each row of the admin page enables only the actions that are valid for that account (UI48 to UI51). For a Closed account no action is available.
- When the admin clicks Suspend, the table changes at once and the open dashboard is locked (UI52).
- UI53 moves one account through Verified, Suspended, Verified and Closed with the admin buttons. UI55 rejects an Unverified account.
- A forced Appeal on a Closed account is blocked and written in the activity log (UI56).

The admin page after UI53, with the four actions in the activity log:

![UI54](ui-screenshots/UI54.png)
