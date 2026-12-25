"""Automated run of the UI test checklist (Section C) in headless Chrome with Playwright.

Each check starts from a clean state (saved accounts and the login session are cleared),
performs the steps like a user would (dashboard checks log in first), compares with the
expected result, saves a screenshot to docs/ui-screenshots/<ID>.png and writes all results
to docs/ui-results.json.

Run from the project root:   python gui/ui_checks.py
(needs: pip install playwright  and Google Chrome installed)
"""
import json
import pathlib
import sys

from playwright.sync_api import sync_playwright

ROOT = pathlib.Path(__file__).resolve().parent.parent
GUI = ROOT / "gui"
SHOTS = ROOT / "docs" / "ui-screenshots"
SHOTS.mkdir(parents=True, exist_ok=True)
CHROME = sys.argv[1] if len(sys.argv) > 1 else None

results = []


def url(page_name):
    return (GUI / page_name).as_uri()


def check(page, cid, title, steps, expected, actual, passed):
    page.screenshot(path=str(SHOTS / f"{cid}.png"), full_page=True)
    results.append({"id": cid, "title": title, "steps": steps, "expected": expected,
                    "actual": actual, "result": "Pass" if passed else "Fail"})
    print(f"{cid} {'PASS' if passed else 'FAIL'}  {title}  | actual: {actual}")


def fresh(page):
    """Clear saved accounts, statements and the login session before a check."""
    page.goto(url("login.html"))
    page.evaluate("() => { localStorage.clear(); sessionStorage.clear(); }")


def login(page, cid="", pw="", role=None):
    fresh(page)
    page.goto(url("login.html"))
    page.fill("#clientId", cid)
    page.fill("#password", pw)
    if role == "Client":
        page.check("#roleClient")
    elif role == "Administrator":
        page.check("#roleAdmin")
    page.click("#loginBtn")


def text(page, sel):
    return page.inner_text(sel).strip()


def dashboard(page, acc="ACC-1001"):
    """Log in as the client of `acc` and wait for the dashboard."""
    login(page, acc, "abcd", "Client")
    page.wait_for_url("**/dashboard.html")


def buttons(page):
    return {b: page.is_enabled(f"#{b}Btn") for b in ["deposit", "withdraw", "transfer", "statement"]}


def do(page, button, amount="", target=None):
    page.fill("#amount", amount)
    if target is not None:
        page.fill("#targetAccount", target)
    page.click(f"#{button}Btn")


with sync_playwright() as p:
    browser = p.chromium.launch(executable_path=CHROME) if CHROME else p.chromium.launch(channel="chrome")
    context = browser.new_context(viewport={"width": 1000, "height": 760})
    page = context.new_page()

    # ---------------- Login page ----------------
    fresh(page)
    page.goto(url("login.html"))
    ok = all(page.is_visible(s) for s in ["#clientId", "#password", "#roleClient", "#roleAdmin", "#loginBtn"])
    check(page, "UI01", "Login page renders all fields", "Open login.html",
          "Client ID, Password, Role (Client/Administrator) and Login button are visible",
          "All fields visible" if ok else "Some fields missing", ok)

    login(page, "", "abcd", "Client")
    a = text(page, "#clientIdError")
    check(page, "UI02", "Blank Client ID", "Client ID = '' , Password = abcd, Role = Client, click Login",
          "Client ID cannot be blank.", a, a == "Client ID cannot be blank.")

    for cid, value, why in [("UI03", "ACC-123", "7 characters (one digit short)"),
                            ("UI04", "ACC-12345", "9 characters (one digit too many)"),
                            ("UI05", "acc-1234", "lowercase prefix"),
                            ("UI06", "ACC-12A4", "letter instead of digit")]:
        login(page, value, "abcd", "Client")
        a = text(page, "#clientIdError")
        check(page, cid, f"Client ID '{value}' ({why})", f"Client ID = {value}, Password = abcd, Role = Client, click Login",
              "Invalid format. Expected format: ACC-XXXX.", a, a == "Invalid format. Expected format: ACC-XXXX.")

    login(page, "ACC-1001", "abc", "Client")
    a = text(page, "#passwordError")
    check(page, "UI07", "Password with 3 characters (below minimum)", "Client ID = ACC-1001, Password = abc, Role = Client",
          "Password must be at least 4 characters long.", a, a == "Password must be at least 4 characters long.")

    login(page, "ACC-1001", "abcdefghi", "Client")
    a = text(page, "#passwordError")
    check(page, "UI08", "Password with 9 characters (above maximum)", "Client ID = ACC-1001, Password = abcdefghi, Role = Client",
          "Password cannot exceed 8 characters.", a, a == "Password cannot exceed 8 characters.")

    login(page, "ACC-1001", "ab#d", "Client")
    a = text(page, "#passwordError")
    check(page, "UI09", "Password with a symbol", "Client ID = ACC-1001, Password = ab#d, Role = Client",
          "Password must contain alphanumeric characters only.", a, a == "Password must contain alphanumeric characters only.")

    login(page, "ACC-1001", "abcd", None)
    a = text(page, "#roleError")
    check(page, "UI10", "No role selected", "Client ID = ACC-1001, Password = abcd, no role",
          "Please select a user role.", a, a == "Please select a user role.")

    login(page, "ACC-1001", "abcdefgh", "Client")
    page.wait_for_url("**/dashboard.html")
    a = f"Opened dashboard for {page.input_value('#accountNumber')}"
    check(page, "UI11", "Valid login, password of exactly 8 characters", "Client ID = ACC-1001, Password = abcdefgh, Role = Client",
          "No errors; dashboard opens for ACC-1001", a, page.input_value("#accountNumber") == "ACC-1001")

    login(page, "ACC-2002", "ab12", "Client")
    page.wait_for_url("**/dashboard.html")
    a = f"Opened dashboard for {page.input_value('#accountNumber')}"
    check(page, "UI12", "Valid login, password of exactly 4 characters", "Client ID = ACC-2002, Password = ab12, Role = Client",
          "No errors; dashboard opens for ACC-2002", a, page.input_value("#accountNumber") == "ACC-2002")

    # ---------------- Dashboard: state-dependent display ----------------
    state_cases = [
        ("UI13", "ACC-1001", "Verified", {"deposit": True, "withdraw": True, "transfer": True, "statement": True}),
        ("UI14", "ACC-3003", "Suspended", {"deposit": False, "withdraw": False, "transfer": False, "statement": True}),
        ("UI15", "ACC-4004", "Closed", {"deposit": False, "withdraw": False, "transfer": False, "statement": True}),
        ("UI16", "ACC-5005", "Unverified", {"deposit": False, "withdraw": False, "transfer": False, "statement": True}),
    ]
    for cid, acc, status, exp in state_cases:
        dashboard(page, acc)
        label = text(page, "#statusLabel")
        btns = buttons(page)
        enabled = ", ".join(b for b, e in exp.items() if e) or "none"
        a = f"Label '{label}'; enabled: " + (", ".join(b for b, e in btns.items() if e) or "none")
        check(page, cid, f"{status} account: status label and buttons", f"View as {acc}",
              f"Label '{status}'; enabled: {enabled}", a, label == status and btns == exp)

    # ---------------- Dashboard: amount validation ----------------
    for cid, value, exp in [("UI17", "-50", "Amount must be greater than 0."),
                            ("UI18", "0", "Amount must be greater than 0."),
                            ("UI19", "abc", "Amount must be a number."),
                            ("UI20", "", "Please enter an amount.")]:
        dashboard(page, "ACC-1001")
        do(page, "deposit", value)
        err = text(page, "#amountError")
        note = text(page, "#notification")
        bal = page.input_value("#balance")
        a = f"Inline error '{err}'; notification '{note}'; balance {bal}"
        check(page, cid, f"Deposit with amount '{value}'", f"ACC-1001, Amount = '{value}', click Deposit",
              f"Inline error '{exp}', nothing submitted, balance $1,500.00", a,
              err == exp and note == "" and bal == "$1,500.00")

    # ---------------- Dashboard: messages and balances ----------------
    dashboard(page, "ACC-1001")
    do(page, "deposit", "100")
    a = f"'{text(page, '#notification')}', balance {page.input_value('#balance')}"
    check(page, "UI21", "Valid deposit", "ACC-1001 (balance $1,500.00), Amount = 100, Deposit",
          "'Deposit successful', balance $1,600.00", a,
          text(page, "#notification") == "Deposit successful" and page.input_value("#balance") == "$1,600.00")

    dashboard(page, "ACC-2002")
    do(page, "withdraw", "250.01")
    a = f"'{text(page, '#notification')}', balance {page.input_value('#balance')}"
    check(page, "UI22", "Withdraw just above balance", "ACC-2002 (balance $250.00), Amount = 250.01, Withdraw",
          "Failure message shown in red, balance stays $250.00", a,
          text(page, "#notification").startswith("Withdrawal failed") and page.input_value("#balance") == "$250.00")

    dashboard(page, "ACC-2002")
    do(page, "withdraw", "250")
    a = f"'{text(page, '#notification')}', balance {page.input_value('#balance')}"
    check(page, "UI23", "Withdraw exactly the balance", "ACC-2002 (balance $250.00), Amount = 250, Withdraw",
          "'Withdrawal successful', balance $0.00", a,
          text(page, "#notification") == "Withdrawal successful" and page.input_value("#balance") == "$0.00")

    dashboard(page, "ACC-1001")
    do(page, "transfer", "1000", "ACC-2002")
    a = f"'{text(page, '#notification')}', balance {page.input_value('#balance')}"
    check(page, "UI24", "Transfer exactly the $1,000.00 limit", "ACC-1001, Amount = 1000, Target = ACC-2002, Transfer",
          "'Transfer successful', balance $500.00", a,
          text(page, "#notification") == "Transfer successful" and page.input_value("#balance") == "$500.00")

    expected_msg = "Transfer failed: Check status, balance, or transfer limit ($1,000.00)"
    dashboard(page, "ACC-1001")
    do(page, "transfer", "1000.01", "ACC-2002")
    a = text(page, "#notification")
    check(page, "UI25", "Transfer above the limit: message format", "ACC-1001, Amount = 1000.01, Target = ACC-2002, Transfer",
          f"'{expected_msg}'", f"'{a}'", a == expected_msg)

    dashboard(page, "ACC-1001")
    do(page, "transfer", "600", "ACC-2002")
    first = text(page, "#notification")
    do(page, "transfer", "600", "ACC-2002")
    second = text(page, "#notification")
    a = f"1st: '{first}', 2nd: '{second}', balance {page.input_value('#balance')}"
    check(page, "UI26", "Daily limit: two transfers of 600", "ACC-1001, transfer 600 to ACC-2002 twice",
          "1st succeeds; 2nd fails (1,200 > $1,000 per day)", a,
          first == "Transfer successful" and second.startswith("Transfer failed"))

    dashboard(page, "ACC-1001")
    do(page, "transfer", "100", "ACC-5005")
    a = text(page, "#notification")
    check(page, "UI27", "Transfer to an Unverified account", "ACC-1001, Amount = 100, Target = ACC-5005 (Unverified), Transfer",
          "Transfer rejected (Unverified accounts cannot receive deposits)", f"'{a}'", a.startswith("Transfer failed"))

    dashboard(page, "ACC-1001")
    do(page, "transfer", "100", "")
    err = text(page, "#targetError")
    check(page, "UI28", "Transfer with blank target", "ACC-1001, Amount = 100, Target = '', Transfer",
          "Inline error 'Target account cannot be blank.', nothing submitted", f"'{err}'",
          err == "Target account cannot be blank." and text(page, "#notification") == "")

    dashboard(page, "ACC-1001")
    do(page, "transfer", "100", "ACC-9999")
    a = text(page, "#notification")
    check(page, "UI29", "Transfer to a non-existing account", "ACC-1001, Amount = 100, Target = ACC-9999, Transfer",
          "'Transfer failed: Account not found'", f"'{a}'", a == "Transfer failed: Account not found")

    dashboard(page, "ACC-1001")
    do(page, "deposit", "50")
    do(page, "withdraw", "20")
    page.click("#statementBtn")
    rows = page.locator("#statementBody tr").count()
    a = f"Statement visible with {rows} rows"
    check(page, "UI30", "View Statement after two transactions", "ACC-1001: deposit 50, withdraw 20, View Statement",
          "Statement shows 2 rows (Deposit 50, Withdrawal 20)", a,
          page.is_visible("#statementCard") and rows == 2)

    dashboard(page, "ACC-4004")
    page.click("#statementBtn")
    a = "Statement opened" if page.is_visible("#statementCard") else "Statement did not open"
    check(page, "UI31", "Closed account can still view statement", "View as ACC-4004 (Closed), View Statement",
          "Statement opens (Closed = view only)", a, page.is_visible("#statementCard"))

    # ---------------- Added after review (Omar's list) ----------------
    login(page, "ACC-9999", "abcd", "Client")
    page.wait_for_timeout(300)
    err = text(page, "#clientIdError")
    on_login = page.url.endswith("login.html")
    a = f"Error '{err}', still on login page: {on_login}"
    check(page, "UI32", "Login with a non-existing account", "Client ID = ACC-9999, Password = abcd, Role = Client, click Login",
          "Error 'No account found with this Client ID.', dashboard does not open", a,
          err == "No account found with this Client ID." and on_login)

    fresh(page)
    page.goto(url("dashboard.html"))
    page.wait_for_url("**/login.html")
    a = "Redirected to " + page.url.rsplit("/", 1)[-1]
    check(page, "UI33", "Open the dashboard without logging in", "Clear session, open dashboard.html directly",
          "Sent back to login.html; no account data shown", a, page.url.endswith("login.html"))

    dashboard(page, "ACC-1001")
    do(page, "deposit", "100")
    first = text(page, "#notification")
    do(page, "deposit", "-5")
    err = text(page, "#amountError")
    note = text(page, "#notification")
    a = f"1st: '{first}'; then inline error '{err}', notification '{note}'"
    check(page, "UI34", "Old message cleared on a new invalid amount", "ACC-1001: deposit 100, then Amount = -5, Deposit",
          "Inline error shown and the old 'Deposit successful' is gone", a,
          first == "Deposit successful" and err == "Amount must be greater than 0." and note == "")

    dashboard(page, "ACC-1001")
    do(page, "deposit", "100")
    page.reload()
    bal = page.input_value("#balance")
    a = f"Balance after reload {bal}"
    check(page, "UI35", "Balance is kept after reloading", "ACC-1001: deposit 100, reload the page",
          "Balance still $1,600.00 (saved in localStorage)", a, bal == "$1,600.00")

    # An admin action in another tab (same steps as admin.html: updateStatus + save)
    dashboard(page, "ACC-1001")
    admin = page.context.new_page()
    admin.goto(url("login.html"))
    admin.evaluate("""() => { const b = loadBank(); b.service.findAccount('ACC-1001').updateStatus('Violation'); b.save(); }""")
    admin.close()
    page.wait_for_timeout(400)
    label = text(page, "#statusLabel")
    btns = buttons(page)
    a = f"Label '{label}'; Deposit enabled: {btns['deposit']}; Withdraw enabled: {btns['withdraw']}; Transfer enabled: {btns['transfer']}"
    check(page, "UI36", "Status change from the admin side shows on the dashboard",
          "Dashboard open for ACC-1001; in a second tab apply 'Violation' to ACC-1001 and save",
          "Without reloading: label 'Suspended', Deposit, Withdraw and Transfer disabled", a,
          label == "Suspended" and not btns["deposit"] and not btns["withdraw"] and not btns["transfer"])

    # Re-enable a disabled button (as a user could with the browser's developer tools) and click it
    forced = [
        ("UI37", "ACC-3003", "Suspended", "withdraw", "$300.00"),
        ("UI38", "ACC-3003", "Suspended", "transfer", "$300.00"),
        ("UI39", "ACC-4004", "Closed", "deposit", "$200.00"),
        ("UI40", "ACC-4004", "Closed", "withdraw", "$200.00"),
        ("UI41", "ACC-4004", "Closed", "transfer", "$200.00"),
        ("UI42", "ACC-5005", "Unverified", "deposit", "$100.00"),
        ("UI43", "ACC-5005", "Unverified", "withdraw", "$100.00"),
        ("UI44", "ACC-5005", "Unverified", "transfer", "$100.00"),
    ]
    for cid, acc, status, op, start in forced:
        dashboard(page, acc)
        page.evaluate(f"() => {{ document.getElementById('{op}Btn').disabled = false; }}")
        do(page, op, "50", "ACC-2002" if op == "transfer" else None)
        note = text(page, "#notification")
        bal = page.input_value("#balance")
        a = f"'{note}', balance {bal}"
        check(page, cid, f"{status}: re-enabled {op.capitalize()} button clicked",
              f"{acc} ({status}), remove 'disabled' from {op.capitalize()} in DevTools, Amount = 50"
              + (", Target = ACC-2002" if op == "transfer" else "") + ", click it",
              f"Rejected by the backend: failure message, balance stays {start}", a,
              "failed" in note and bal == start)

    dashboard(page, "ACC-1001")
    do(page, "transfer", "100", "ACC-1001")
    note = text(page, "#notification")
    a = f"'{note}', balance {page.input_value('#balance')}"
    check(page, "UI45", "Transfer to the same account", "ACC-1001, Amount = 100, Target = ACC-1001, Transfer",
          "Transfer rejected (target must be a different account)", a, note.startswith("Transfer failed"))

    # ---------------- Role routing ----------------
    login(page, "ACC-1001", "abcd", "Administrator")
    page.wait_for_url("**/admin.html")
    a = "Opened " + page.url.rsplit("/", 1)[-1]
    check(page, "UI46", "Administrator login opens the admin page",
          "Client ID = ACC-1001, Password = abcd, Role = Administrator, click Login",
          "admin.html opens directly", a, page.url.endswith("admin.html"))

    dashboard(page, "ACC-1001")
    page.goto(url("admin.html"))
    page.wait_for_url("**/login.html")
    a = "Redirected to " + page.url.rsplit("/", 1)[-1]
    check(page, "UI47", "Client cannot open the admin page", "Log in as a client, then open admin.html directly",
          "Sent back to login.html", a, page.url.endswith("login.html"))

    # ---------------- Admin page ----------------
    names = ["verify", "reject", "suspend", "appeal", "close"]

    def admin_login(p):
        login(p, "ACC-1001", "abcd", "Administrator")
        p.wait_for_url("**/admin.html")

    def row_status(p, acc):
        rows = [r.split() for r in text(p, "#accountsBody").splitlines()]
        words = [w for r in rows for w in r]
        after = words[words.index(acc):]
        return next(w for w in after if w in ("Unverified", "Verified", "Suspended", "Closed"))

    allowed = [("UI48", "ACC-5005", "Unverified", ["verify", "reject"]), ("UI49", "ACC-1001", "Verified", ["suspend", "close"]),
               ("UI50", "ACC-3003", "Suspended", ["appeal", "close"]), ("UI51", "ACC-4004", "Closed", [])]
    for cid, acc, status, exp in allowed:
        admin_login(page)
        got = [n for n in names if page.is_enabled(f"#{n}-{acc}")]
        a = "Enabled: " + (", ".join(got) or "none")
        check(page, cid, f"Admin buttons for {status} account", f"Admin page, row {acc}",
              "Enabled: " + (", ".join(exp) or "none"), a, got == exp and row_status(page, acc) == status)

    dashboard(page, "ACC-1001")
    admin = page.context.new_page()
    admin.goto(url("login.html"))
    admin.fill("#clientId", "ACC-1001")
    admin.fill("#password", "abcd")
    admin.check("#roleAdmin")
    admin.click("#loginBtn")
    admin.wait_for_url("**/admin.html")
    admin.click("#suspend-ACC-1001")
    row = row_status(admin, "ACC-1001")
    page.wait_for_timeout(400)
    btns = buttons(page)
    a = (f"Table '{row}'; dashboard '{text(page, '#statusLabel')}', Deposit enabled: {btns['deposit']}, Withdraw enabled: {btns['withdraw']}, "
         f"Transfer enabled: {btns['transfer']}")
    check(admin, "UI52", "Suspend locks the client's dashboard at once",
          "Dashboard open for ACC-1001; in a second tab the admin clicks Suspend on that row",
          "Table shows Suspended; dashboard shows Suspended with Deposit, Withdraw and Transfer disabled", a,
          row == "Suspended" and text(page, "#statusLabel") == "Suspended" and not btns["deposit"]
          and not btns["withdraw"] and not btns["transfer"])
    admin.close()

    admin_login(page)
    seen = []
    for n in ["verify", "suspend", "appeal", "close"]:
        page.click(f"#{n}-ACC-5005")
        seen.append(row_status(page, "ACC-5005"))
    a = ", ".join(seen)
    check(page, "UI53", "Full account life through the admin buttons", "ACC-5005: Verify, Suspend, Appeal, Close",
          "Verified, Suspended, Verified, Closed", a, a == "Verified, Suspended, Verified, Closed")

    page.reload()
    log = text(page, "#auditBody")
    rows = page.locator("#auditBody tr").count()
    a = f"{rows} entries after reload, newest first: {'Closed' in log.splitlines()[0]}"
    check(page, "UI54", "Activity log records the actions", "After UI53, reload the page and read the activity log",
          "4 entries after reload, newest first: True", a, a == "4 entries after reload, newest first: True")

    admin_login(page)
    page.click("#reject-ACC-5005")
    a = row_status(page, "ACC-5005")
    check(page, "UI55", "Reject an Unverified account", "ACC-5005: Reject", "Closed", a, a == "Closed")

    admin_login(page)
    page.evaluate("() => { document.getElementById('appeal-ACC-4004').disabled = false; }")
    page.click("#appeal-ACC-4004")
    note = text(page, "#notification")
    a = f"'{note}', status {row_status(page, 'ACC-4004')}, in log: {'Blocked' in text(page, '#auditBody')}"
    check(page, "UI56", "Closed account: re-enabled Appeal button clicked",
          "ACC-4004 (Closed), remove 'disabled' from Appeal in DevTools, click it",
          "'Action not allowed: ACC-4004 is Closed', status Closed, in log: True", a,
          a == "'Action not allowed: ACC-4004 is Closed', status Closed, in log: True")

    # ---------------- Suspended is view-only: no money in ----------------
    dashboard(page, "ACC-3003")
    page.evaluate("() => { document.getElementById('depositBtn').disabled = false; }")
    do(page, "deposit", "50", None)
    note = text(page, "#notification")
    bal = page.input_value("#balance")
    check(page, "UI57", "Suspended: re-enabled Deposit button clicked",
          "ACC-3003 (Suspended), remove 'disabled' from Deposit in DevTools, Amount = 50, click it",
          "Rejected by the backend: failure message, balance stays $300.00", f"'{note}', balance {bal}",
          "failed" in note and bal == "$300.00")

    dashboard(page, "ACC-1001")
    do(page, "transfer", "100", "ACC-3003")
    note = text(page, "#notification")
    check(page, "UI58", "Transfer to a Suspended account", "ACC-1001, Amount = 100, Target = ACC-3003, Transfer",
          "Transfer rejected (Suspended accounts are view-only)", f"'{note}'", note.startswith("Transfer failed"))

    browser.close()

(ROOT / "docs" / "ui-results.json").write_text(json.dumps(results, indent=2))
print(f"\n{sum(r['result'] == 'Pass' for r in results)} passed, {sum(r['result'] == 'Fail' for r in results)} failed")
