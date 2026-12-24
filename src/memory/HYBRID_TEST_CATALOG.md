# Hybrid Test Catalog

Local index of implemented Gherkin scenarios that combine API and UI behavior. Check this catalog and Java source before proposing a new hybrid test. Update it whenever an approved hybrid test is added, changed, or removed.

| Feature file | Scenario | API operations | UI coverage |
| --- | --- | --- | --- |
| `src/test/features/hybrid/api_session.feature` | My Account loads using the API login session cookie | `POST /users`; `POST /login` | Transfers the API login session cookie to the browser, navigates to My Account, and checks that “User Settings” is visible. |
