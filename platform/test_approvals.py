import subprocess, json, sys

CLIENT = 'vve-backend'
SECRET = 'Lfp5QixniLrQ8S6Xesb9xa0ZMvAyqwEOMm7oZK5K99aDSKyZwugez89wPyNPZEOsyQAPs0UZ96fPYpUxKeOA4Y'
TOKEN_URL = 'http://localhost:8080/realms/vve-platform/protocol/openid-connect/token'
API_BASE  = 'http://localhost:8081/api/v1'

USERS = {
    'MANAGER':    ('acme-corp-manager@worksuite.test', 'Manager@1234'),
    'HR_MANAGER': ('acme-corp-hr@worksuite.test',      'HrAdmin@1234'),
    'EMPLOYEE':   ('acme-corp-emp1@worksuite.test',    'Employee@1234'),
}

ENDPOINTS = ['summary', 'leave', 'attendance', 'timesheet', 'expense', 'overtime']

def get_token(user, pw):
    r = subprocess.run(['curl','-s','-X','POST', TOKEN_URL,
        '-H','Content-Type: application/x-www-form-urlencoded',
        '-d', f'grant_type=password&client_id={CLIENT}&client_secret={SECRET}&username={user}&password={pw}'],
        capture_output=True, text=True)
    d = json.loads(r.stdout)
    return d.get('access_token'), d.get('error')

def call_api(token, path):
    r = subprocess.run(['curl','-s','-o','-','-w','\\n__STATUS__%{http_code}',
        f'{API_BASE}{path}', '-H', f'Authorization: Bearer {token}'],
        capture_output=True, text=True)
    parts = r.stdout.rsplit('\n__STATUS__', 1)
    body = parts[0].strip()
    status = parts[1].strip() if len(parts) > 1 else '???'
    try:
        body_parsed = json.loads(body)
        body_short = json.dumps(body_parsed)[:120]
    except:
        body_short = body[:120]
    return status, body_short

print('=' * 70)
print('STEP 1: Obtain tokens')
print('=' * 70)
tokens = {}
for role, (user, pw) in USERS.items():
    t, err = get_token(user, pw)
    tokens[role] = t
    print(f'  {role:12s}: {"OK" if t else "FAIL - " + str(err)}')

print()
print('=' * 70)
print('STEP 2: Test /approvals/inbox/* endpoints')
print('=' * 70)
for role, token in tokens.items():
    if not token:
        print(f'\n[{role}] SKIPPED — no token')
        continue
    print(f'\n[{role}]')
    for ep in ENDPOINTS:
        status, body = call_api(token, f'/approvals/inbox/{ep}')
        ok = 'OK' if status == '200' else 'FAIL'
        print(f'  [{ok}] GET /approvals/inbox/{ep:<12s} -> HTTP {status}  {body}')

print()
print('=' * 70)
print('STEP 3: Check TenantContext — decode manager JWT companyId claim')
print('=' * 70)
mgr_token = tokens.get('MANAGER')
if mgr_token:
    import base64
    payload_b64 = mgr_token.split('.')[1]
    payload_b64 += '=' * (4 - len(payload_b64) % 4)
    payload = json.loads(base64.b64decode(payload_b64))
    print(f'  sub (userId):    {payload.get("sub")}')
    print(f'  email:           {payload.get("email")}')
    print(f'  companyId claim: {payload.get("companyId")}')
    print(f'  realm_access:    {payload.get("realm_access", {}).get("roles", [])}')
    print(f'  resource_access: {list(payload.get("resource_access", {}).keys())}')
