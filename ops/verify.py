"""Regression check for a disposable local Compose project only."""
import datetime as dt
import json
import os
import subprocess
import urllib.error
import urllib.request

if not os.environ.get("COMPOSE_PROJECT_NAME", "").startswith("scverify"):
    raise SystemExit("Use bash ops/smoke.sh")

base = "http://127.0.0.1:18090"
def api(path, data=None, token=None, expected=200):
    headers = {"Content-Type": "application/json"}
    if token:
        headers["Authorization"] = "Bearer " + token
    body = None if data is None else json.dumps(data).encode()
    try:
        result = urllib.request.urlopen(urllib.request.Request(base+path, body, headers), timeout=15)
    except urllib.error.HTTPError as error:
        result = error
    with result:
        if result.status != expected:
            raise RuntimeError(f"{path}: {result.status} (expected {expected})")
        return json.load(result)

with urllib.request.urlopen(base+"/index.html", timeout=10) as page:
    assert b"SmartCampus" in page.read()
account = {"email":"samira.bennani@ensa.ma", "password":"Samira2026!"}
token = api("/api/auth/login", account)["token"]
start = dt.datetime.now().replace(microsecond=0) + dt.timedelta(days=7)
booking = dict(roomId="AMPHI-A", start=start.isoformat(),
               end=(start+dt.timedelta(hours=1)).isoformat(), recurring=False)
created = api("/api/bookings", booking, token, 201)["bookings"][0]
api("/api/bookings", booking, token, 409)
admin = api("/api/auth/login", {"email":"admin@ensa.ma","password":"admin12345"})["token"]
api("/api/bookings/" + created["id"] + "/validate", {}, admin)
def notifications(jwt):
    return api("/api/profile/notifications", token=jwt)["items"]
confirmation = next(n for n in notifications(token)
                    if n["subject"] == "Réservation confirmée" and "AMPHI-A" in n["body"])
assert confirmation not in notifications(admin)
def audit(jwt):
    return api("/api/admin/audit", token=jwt)["events"]

event = next(e for e in audit(admin) if e["type"] == "BOOKING_VALIDATE" and e["details"] == created["id"])
api("/api/admin/audit", token=token, expected=403)
api("/api/auth/forgot-password", {"email": account["email"]})
code = subprocess.check_output(["docker","compose","exec","-T","api","cat","/dev/shm/campus-reset"], text=True).strip()
assert len(code) == 43
subprocess.run(["docker","compose","restart","api"], check=True)
subprocess.run(["docker","compose","up","-d","--wait","--wait-timeout","210"], check=True)
token = api("/api/auth/login", account)["token"]
rows = api("/api/bookings", token=token)["bookings"]
assert any(r["roomId"] == "AMPHI-A" and dt.datetime.fromisoformat(r["start"]) == start for r in rows)
assert confirmation in notifications(token)
assert any(r["id"] == created["id"] and r["status"] == "CONFIRMED" for r in rows)
assert event in audit(admin)
reset = {"token":code,"newPassword":"TemporaryDemo2026!"}
api("/api/auth/reset-password", reset)
api("/api/auth/reset-password", reset, expected=400)
api("/api/auth/login", dict(account, password=reset["newPassword"]))
print("Audit and single-use reset after restart OK")
print("UI, login, booking, conflict, confirmation and notification after restart OK")
