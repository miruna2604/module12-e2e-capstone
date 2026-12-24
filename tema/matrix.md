# Test Design Matrix - RWA (Real World App)

## 3. Test Matrix by Feature

### 3.1 User Profile Feature

| Test ID | Test Case | Scenario | Input | Expected Result | Automation | Status |
|---------|-----------|----------|-------|-----------------|------------|--------|
| PROF-001 | User Settings Page Loads | User opens the profile settings page | N/A | Settings page loads and displays the current user's profile form | Pending (Java automation) | ⏳ Pending |
| PROF-002 | Required Fields Validation | User clears required profile fields | Empty first name, last name, email, or phone number | Validation message is displayed and Save is disabled | Pending (Java automation) | ⏳ Pending |
| PROF-003 | Invalid Email Validation | User enters an invalid email address | `abc` | “Must contain a valid email address” is displayed and Save is disabled | Pending (Java automation) | ⏳ Pending |
| PROF-004 | Invalid Phone Number Validation | User enters an invalid phone number | `615-555-` | “Phone number is not valid” is displayed and Save is disabled | Pending (Java automation) | ⏳ Pending |
| PROF-005 | Update Own Profile | User updates their own profile with valid values | Valid first name, last name, email, and phone number | Changes are saved and the updated profile information is displayed | Pending (Java automation) | ⏳ Pending |
| PROF-006 | Prevent Updating Another User's Profile | Authenticated user sends a profile update for another user through Swagger | Another user's ID and a temporarily changed first name | API rejects the request with `401` or `403`; the other profile remains unchanged | Swagger UI (manual; Java automation pending) | ❌ FAIL (confirmed) |

### 3.2 Bank Accounts Feature

| Test ID | Test Case | Scenario | Input | Expected Result | Automation | Status |
|---------|-----------|----------|-------|-----------------|------------|--------|
| BANK-001 | Bank Accounts Page Loads | User opens the Bank Accounts page | N/A | Page loads and the user's bank accounts are displayed | Pending (Java automation) | ⏳ Pending |
| BANK-002 | Create Bank Account | User adds a bank account with valid details | Bank name: `The Best Bank`; routing number: `987654321`; account number: `123456789` | Account is saved and appears in the bank account list | Pending (Java automation) | ⏳ Pending |
| BANK-003 | Bank Name Validation | User leaves the bank name empty or enters fewer than 5 characters | Empty value; `The` | Required or minimum-length validation message is displayed; Save is disabled | Pending (Java automation) | ⏳ Pending |
| BANK-004 | Routing Number Validation | User enters a routing number with an invalid length | `12345678` (8 digits) | Validation message indicates that the routing number must be valid; Save is disabled | Pending (Java automation) | ⏳ Pending |
| BANK-005 | Account Number Length Validation | User enters an account number below or above the allowed length | `12345678` (8 digits); `1234567891111` (13 digits) | Validation message indicates the allowed length is 9–12 digits; Save is disabled | Pending (Java automation) | ⏳ Pending |
| BANK-006 | Delete Bank Account | User deletes a bank account from the list | Select Delete for an existing account | Account is marked as Deleted and is no longer shown as active | Pending (Java automation) | ⏳ Pending |

### 3.3 Notifications Feature

| Test ID | Test Case | Scenario | Input | Expected Result | Automation | Status |
|---------|-----------|----------|-------|-----------------|------------|--------|
| NOTIF-001 | Notifications Page Loads | User opens the Notifications page | User has unread notifications | Unread notifications are displayed and the page URL is `/notifications` | Pending (Java automation) | ⏳ Pending |
| NOTIF-002 | Like Notification | User A likes a transaction belonging to User B | User A likes User B's transaction | User B receives a notification identifying User A and stating that the transaction was liked | Pending (Java automation) | ⏳ Pending |
| NOTIF-003 | Comment Notification | User A comments on a transaction belonging to User B | Comment: `Thank You` | User B receives a notification identifying User A and stating that a comment was added | Pending (Java automation) | ⏳ Pending |
| NOTIF-004 | Payment Received Notification | User A sends a payment to User B | Payment with a valid amount and description | User B receives a “received payment” notification | Pending (Java automation) | ⏳ Pending |
| NOTIF-005 | Payment Request Notification | User A requests a payment from User C | Payment request with a valid amount and description | User C receives a “requested payment” notification from User A | Pending (Java automation) | ⏳ Pending |
| NOTIF-006 | Dismiss Notification | User clicks dismiss on a notification | Click Dismiss for a notification | Notification is removed from the unread list and the unread count decreases | Pending (Java automation) | ⏳ Pending |
| NOTIF-007 | Empty Notifications State | User has no unread notifications | Empty notification response | “No Notifications” empty-state message is displayed | Pending (Java automation) | ⏳ Pending |


## 4. Test Coverage Summary
| Coverage Metric | Result | Calculation |
|---|---:|---|
| Test cases designed | 100% (19/19) | 6 Profile + 6 Bank Accounts + 7 Notifications |
| Test cases automated | 0% (0/19) | All Java automation is pending |
| Test cases executed | 5.3% (1/19) | 1 test executed manually |
| Passed | 0% (0/19) | No passing result recorded |
| Failed | 5.3% (1/19) | PROF-006 failed |
| Not yet executed | 94.7% (18/19) | 18 test cases pending |