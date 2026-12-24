# Test Run History

This file is maintained by the test report interpreter. Each test keeps its latest 10 observations; skipped observations are retained but excluded from success/failure and flaky calculations.

<!-- BEGIN GENERATED TEST HISTORY -->
## Processed reports

| Run | Fingerprint |
| ---: | --- |
| 1 | a87eac4429d25b85fff76d37199f18ce92e2e63ad74fcdf96bc3d918198e05e1 |

## Test observations (last 10 per test)

| Run | Test | Status | Failure reason |
| ---: | --- | --- | --- |
| 1 | RunCucumberTest#API Bank accounts - Creating and deleting a bank account is synced to SQLite | success |  |
| 1 | RunCucumberTest#API Contacts - Adding and removing a contact is synced to SQLite | success |  |
| 1 | RunCucumberTest#API Likes, comments and notifications - A comment and its notifications are synced to SQLite | success |  |
| 1 | RunCucumberTest#API Likes, comments and notifications - A like and its notifications are synced to SQLite | success |  |
| 1 | RunCucumberTest#API Likes, comments and notifications - Marking a notification as read is synced to SQLite | success |  |
| 1 | RunCucumberTest#API Login - Successful API login and list bank accounts | success |  |
| 1 | RunCucumberTest#API Login - Successful API login with configured credentials | success |  |
| 1 | RunCucumberTest#API Transactions - A payment above the balance triggers a bank withdrawal | success |  |
| 1 | RunCucumberTest#API Transactions - A request and its acceptance are synced to SQLite | success |  |
| 1 | RunCucumberTest#API Transactions - A sender with enough balance makes &lt;payments&gt; payments and likes &lt;likes&gt; of them - Examples - A sender with enough balance makes 1 payments and likes 0 of them | success |  |
| 1 | RunCucumberTest#API Transactions - A sender with enough balance makes &lt;payments&gt; payments and likes &lt;likes&gt; of them - Examples - A sender with enough balance makes 2 payments and likes 2 of them | success |  |
| 1 | RunCucumberTest#API Transactions - Several payments are all present in both databases | success |  |
| 1 | RunCucumberTest#API Users - A created user &lt;firstName&gt; &lt;lastName&gt; is stored in JSON and SQLite - Examples - A created user Ada Lovelace is stored in JSON and SQLite | success |  |
| 1 | RunCucumberTest#API Users - A created user &lt;firstName&gt; &lt;lastName&gt; is stored in JSON and SQLite - Examples - A created user Grace Hopper is stored in JSON and SQLite | success |  |
| 1 | RunCucumberTest#API Users - A logged-in user cannot update another user's account | skipped |  |
| 1 | RunCucumberTest#API Users - A signup without the required fields is rejected and changes neither database | success |  |
| 1 | RunCucumberTest#API Users - An update with only an email is rejected and leaves the stored user unchanged | success |  |
| 1 | RunCucumberTest#API Users - Creating a user and logging in returns the created user details | success |  |
| 1 | RunCucumberTest#API Users - Updating a user is synced to SQLite | success |  |
| 1 | RunCucumberTest#Browser session created by the API - My Account loads using the API login session cookie | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - bankaccounts.userId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - banktransfers.transactionId has no orphaned references to transactions in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - banktransfers.userId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - comments.transactionId has no orphaned references to transactions in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - comments.userId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - contacts.contactUserId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - contacts.userId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - likes.transactionId has no orphaned references to transactions in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - likes.userId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - notifications.commentId has no orphaned references to comments in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - notifications.likeId has no orphaned references to likes in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - notifications.transactionId has no orphaned references to transactions in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - notifications.userId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - transactions.receiverId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - &lt;child&gt;.&lt;column&gt; has no orphaned references to &lt;parent&gt; in JSON or SQLite - Examples - transactions.senderId has no orphaned references to users in JSON or SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Boolean fields are consistent between the databases | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every notification refers to exactly one kind in both databases | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every row of &lt;table&gt; has the same values in JSON and SQLite - Examples - Every row of bankaccounts has the same values in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every row of &lt;table&gt; has the same values in JSON and SQLite - Examples - Every row of banktransfers has the same values in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every row of &lt;table&gt; has the same values in JSON and SQLite - Examples - Every row of comments has the same values in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every row of &lt;table&gt; has the same values in JSON and SQLite - Examples - Every row of contacts has the same values in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every row of &lt;table&gt; has the same values in JSON and SQLite - Examples - Every row of likes has the same values in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every row of &lt;table&gt; has the same values in JSON and SQLite - Examples - Every row of notifications has the same values in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every row of &lt;table&gt; has the same values in JSON and SQLite - Examples - Every row of transactions has the same values in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - Every row of &lt;table&gt; has the same values in JSON and SQLite - Examples - Every row of users has the same values in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - The ids of &lt;table&gt; are unique in JSON and SQLite - Examples - The ids of bankaccounts are unique in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - The ids of &lt;table&gt; are unique in JSON and SQLite - Examples - The ids of banktransfers are unique in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - The ids of &lt;table&gt; are unique in JSON and SQLite - Examples - The ids of comments are unique in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - The ids of &lt;table&gt; are unique in JSON and SQLite - Examples - The ids of contacts are unique in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - The ids of &lt;table&gt; are unique in JSON and SQLite - Examples - The ids of likes are unique in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - The ids of &lt;table&gt; are unique in JSON and SQLite - Examples - The ids of notifications are unique in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - The ids of &lt;table&gt; are unique in JSON and SQLite - Examples - The ids of transactions are unique in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite data integrity validation - The ids of &lt;table&gt; are unique in JSON and SQLite - Examples - The ids of users are unique in JSON and SQLite | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON and SQLite hold the same number of rows in &lt;table&gt; - Examples - JSON and SQLite hold the same number of rows in bankaccounts | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON and SQLite hold the same number of rows in &lt;table&gt; - Examples - JSON and SQLite hold the same number of rows in banktransfers | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON and SQLite hold the same number of rows in &lt;table&gt; - Examples - JSON and SQLite hold the same number of rows in comments | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON and SQLite hold the same number of rows in &lt;table&gt; - Examples - JSON and SQLite hold the same number of rows in contacts | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON and SQLite hold the same number of rows in &lt;table&gt; - Examples - JSON and SQLite hold the same number of rows in likes | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON and SQLite hold the same number of rows in &lt;table&gt; - Examples - JSON and SQLite hold the same number of rows in notifications | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON and SQLite hold the same number of rows in &lt;table&gt; - Examples - JSON and SQLite hold the same number of rows in transactions | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON and SQLite hold the same number of rows in &lt;table&gt; - Examples - JSON and SQLite hold the same number of rows in users | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - JSON collections and SQLite tables have the same names | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - SQLite declares the reference columns of &lt;table&gt; as foreign keys - Examples - SQLite declares the reference columns of bankaccounts as foreign keys | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - SQLite declares the reference columns of &lt;table&gt; as foreign keys - Examples - SQLite declares the reference columns of banktransfers as foreign keys | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - SQLite declares the reference columns of &lt;table&gt; as foreign keys - Examples - SQLite declares the reference columns of comments as foreign keys | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - SQLite declares the reference columns of &lt;table&gt; as foreign keys - Examples - SQLite declares the reference columns of contacts as foreign keys | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - SQLite declares the reference columns of &lt;table&gt; as foreign keys - Examples - SQLite declares the reference columns of likes as foreign keys | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - SQLite declares the reference columns of &lt;table&gt; as foreign keys - Examples - SQLite declares the reference columns of notifications as foreign keys | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - SQLite declares the reference columns of &lt;table&gt; as foreign keys - Examples - SQLite declares the reference columns of transactions as foreign keys | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - Several pooled connections read the same data | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The JSON file can be read and exposes the expected collections | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite columns of &lt;table&gt; are exactly the JSON fields - Examples - The SQLite columns of bankaccounts are exactly the JSON fields | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite columns of &lt;table&gt; are exactly the JSON fields - Examples - The SQLite columns of banktransfers are exactly the JSON fields | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite columns of &lt;table&gt; are exactly the JSON fields - Examples - The SQLite columns of comments are exactly the JSON fields | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite columns of &lt;table&gt; are exactly the JSON fields - Examples - The SQLite columns of contacts are exactly the JSON fields | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite columns of &lt;table&gt; are exactly the JSON fields - Examples - The SQLite columns of likes are exactly the JSON fields | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite columns of &lt;table&gt; are exactly the JSON fields - Examples - The SQLite columns of notifications are exactly the JSON fields | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite columns of &lt;table&gt; are exactly the JSON fields - Examples - The SQLite columns of transactions are exactly the JSON fields | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite columns of &lt;table&gt; are exactly the JSON fields - Examples - The SQLite columns of users are exactly the JSON fields | success |  |
| 1 | RunCucumberTest#JSON and SQLite structure validation - The SQLite connection pool is established and answers queries | success |  |
| 1 | RunCucumberTest#UI Login - Successful login with configured credentials | success |  |
| 1 | RunCucumberTest#UI My Account - A logged-in user can navigate to My Account | success |  |
| 1 | RunCucumberTest#UI Payments - A user pays another user &lt;amount&gt; with the description &lt;description&gt; - Disabled, the old test targeted the amount field wrapper instead of the input - A user pays another user 50 with the description Dinner payment | skipped |  |
| 1 | RunCucumberTest#UI Payments - A user pays another user &lt;amount&gt; with the description &lt;description&gt; - Disabled, the old test targeted the amount field wrapper instead of the input - A user pays another user 75 with the description Shared expenses | skipped |  |
| 1 | RunCucumberTest#UI Payments - A user pays another user &lt;amount&gt; with the description &lt;description&gt; - Examples - A user pays another user 25 with the description Lunch payment | success |  |
| 1 | RunCucumberTest#UI changes are stored in JSON and SQLite - A bank account created in the onboarding dialog is stored in JSON and SQLite | success |  |
| 1 | RunCucumberTest#UI changes are stored in JSON and SQLite - A bank account deleted in the UI is marked deleted in JSON and SQLite | success |  |
| 1 | RunCucumberTest#UI changes are stored in JSON and SQLite - A like and a comment added in the UI are stored in JSON and SQLite | success |  |
| 1 | RunCucumberTest#UI changes are stored in JSON and SQLite - A notification marked as read in the UI is stored in JSON and SQLite | success |  |
| 1 | RunCucumberTest#UI changes are stored in JSON and SQLite - A payment made in the UI is stored in JSON and SQLite | success |  |
| 1 | RunCucumberTest#UI changes are stored in JSON and SQLite - A request made in the UI and accepted in the UI is stored in JSON and SQLite | success |  |
| 1 | RunCucumberTest#UI changes are stored in JSON and SQLite - Signing up in the UI stores the user in JSON and SQLite | success |  |
<!-- END GENERATED TEST HISTORY -->
