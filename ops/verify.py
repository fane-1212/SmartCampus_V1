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
subprocess.run(["docker","compose","restart","api"], check=True)
subprocess.run(["docker","compose","up","-d","--wait","--wait-timeout","210"], check=True)
token = api("/api/auth/login", account)["token"]
rows = api("/api/bookings", token=token)["bookings"]
assert any(r["roomId"] == "AMPHI-A" and dt.datetime.fromisoformat(r["start"]) == start for r in rows)
assert confirmation in notifications(token)
assert any(r["id"] == created["id"] and r["status"] == "CONFIRMED" for r in rows)
print("UI, login, booking, conflict, confirmation and notification after restart OK")
