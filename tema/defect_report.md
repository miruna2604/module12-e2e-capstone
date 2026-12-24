## Defect Report

**Defect ID:** DEF-001  
**Test ID:**  
**Severity:** Critical  
**Status:** Open

### Description
The application accepts a negative payment amount. When the user submits a payment of `-10`, the payment is processed and the sender’s balance increases by 10 instead of rejecting the amount.

### Steps to Reproduce
1. Log in to the local RWA application.
2. Note the current balance.
3. Start a new transaction and select a contact.
4. Enter `-10` as the amount and provide a description.
5. Click **Pay**.
6. Check the sender’s balance.

### Expected Result
The application rejects the negative amount, displays a validation error, and creates no transaction or balance change.

### Actual Result
The payment is accepted, and the sender’s balance increases by 10.

### Evidence
![DEF-001: Negative payment accepted](evidence/DEF_001.png)
![DEF-001: Negative payment accepted](evidence/DEF_001_result.png)


### Environment
- Browser: Chromium 156.0.8078.80
- OS: Windows 11 (Build 262009711)
- Application: RWA, commit `b680008`
- Test Method: Manual UI testing
- Date Found: 2026-11-04

### Root Cause
The amount validation checks that the value is numeric but does not require it to be greater than zero. The backend also accepts negative amounts.

### Resolution
Require the amount to be greater than zero in both the UI and backend before processing a payment.


#
#
#


## Defect Report

**Defect ID:** DEF-002  
**Test ID:**  
**Severity:** High  
**Status:** Open

### Description
An authenticated user can modify another user’s profile through `PATCH /users/{userId}`. The API accepts the change and returns `204` instead of rejecting an update to another user’s account.

### Steps to Reproduce
1. Open Swagger UI for the local RWA API.
2. Log in using a demo account through `POST /login`.
3. Call `GET /users` and select a different user. Note their `userId` and username.
4. Call `PATCH /users/{userId}` using the other user’s ID and a temporarily changed first name, for example `Kristian QA`.
5. Call `GET /users/profile/{username}` for that user.

### Expected Result
The API rejects the request with `401` or `403`, and the other user’s profile remains unchanged.

### Actual Result
The API returns `204`, and `GET /users/profile/{username}` shows the changed first name.

### Evidence


### Environment
- Browser: Chromium 156.0.8078.80
- OS: Windows 11 (Build 262009711)
- Application: RWA, commit `b680008`
- Test Method: Manual API testing via Swagger UI
- Date Found: 2026-11-04

### Root Cause
The endpoint checks that the requester is authenticated but does not check that the requested `userId` belongs to that requester.

### Resolution
Check ownership of `userId` before applying updates, reject requests targeting another user and restrict which profile fields the client can update.
