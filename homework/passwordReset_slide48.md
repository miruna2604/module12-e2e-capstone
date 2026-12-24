# Password Reset Test Package

## User Story

As a learner, I want to request a password reset using my email address, so that I can regain access to my account if I forget my password.

## Acceptance Criteria

- **AC-01:** The response to a password reset request must not reveal whether the submitted email address is registered or not.
- **AC-02:** A reset link is issued for an email address associated with an existing account.
- **AC-03:** A reset link expires 15 minutes after it is issued. A link used after that period is rejected.
- **AC-04:** A reset link can be used only once. Any later attempt to use the same link is rejected.

## Questions

- Does a link remain valid at exactly 15 minutes, or does it expire as soon as the 15-minute limit is reached?
- When is a link considered used: when it is clicked and opened, or only after a successful password reset?
- Should registered and unregistered email addresses receive the exact same message?

## Assumptions

- **A-01:** A reset link is issued to the registered email address. No link is issued for an unregistered address.
- **A-02:** A link is consumed after a successful password reset.
- **A-03:** A link is valid before the 15-minute limit and rejected after it. The behavior at exactly 15 minutes is still unclear.
- **A-04:** Registered and unregistered email addresses receive the same user-visible response. This assumption needs confirmation.

## Examples

### AC-01 and AC-02 - Compare the registered and unregistered email cases

| ID | Example | Expected result |
|---|---|---|
| **EX-01** | Request a reset using the registered email address `registered.user@example.com`. | The system displays a response that does not reveal whether the address is registered. A reset link is issued to that address. *(AC-01, AC-02; A-01, A-04)* |
| **EX-02** | Request a reset using the timestamped, unregistered email address `unregistered+20261204110355461@example.com`. | The system displays the same response as in EX-01. No reset link is issued. *(AC-01, AC-02; A-01, A-04; compare with EX-01)* |

### AC-03 - Check link expiration

| ID | Example | Expected result |
|---|---|---|
| **EX-03** | Use a reset link less than 15 minutes after it was issued. | The link is accepted for password reset. *(AC-03, A-03)* |
| **EX-04** | Use a reset link more than 15 minutes after it was issued. | The link is rejected because it has expired. *(AC-03, A-03)* |

### AC-04 - Check single use

| ID | Example | Expected result |
|---|---|---|
| **EX-05** | Successfully reset the password, then try to use the same link again. | The second attempt is rejected because the link has already been used. *(AC-04, A-02)* |

## Gherkin Scenarios

```gherkin
@EX-01 @CHK-01 @AC-01 @AC-02
Scenario: A registered email receives a reset link and a non-revealing response
  Given a learner has a registered email address
  When the learner requests a password reset
  Then the system displays a response that does not reveal whether the email address is registered
  And the system issues a reset link to that email address

@EX-02 @negative @CHK-02 @AC-01 @AC-02
Scenario: An unregistered email receives a non-revealing response but no reset link
  Given a learner has an unregistered email address
  When the learner requests a password reset
  Then the system displays the same response as for a registered email address
  And the system does not issue a reset link
  # The same-response behavior is assumption A-04.

@EX-03 @CHK-03 @AC-03
Scenario: A reset link is accepted before it expires
  Given a reset link was issued less than 15 minutes ago
  When the learner uses the reset link
  Then the system accepts the link for password reset

@EX-04 @negative @CHK-04 @AC-03
Scenario: An expired reset link is rejected
  Given a reset link was issued more than 15 minutes ago
  When the learner uses the reset link
  Then the system rejects the link because it has expired

@EX-05 @negative @CHK-05 @AC-04
Scenario: A reset link is rejected after it has already been used
  Given the learner has successfully reset the password using a reset link
  When the learner tries to use the same link again
  Then the system rejects the link because it has already been used
```

## Risk-Focused Test Charter

### Mission

Evaluate whether the password reset flow protects account privacy and enforces the reset link rules defined in the acceptance criteria.

### Main risks

| Priority | Risk | Related acceptance criteria |
|---|---|---|
| High | The response reveals whether an email address is registered. | AC-01 |
| High | An expired reset link is accepted. | AC-03 |
| High | A reset link can be used more than once. | AC-04 |
| Medium | A reset link is not issued to an email address associated with an existing account. | AC-02 |

## Traceability Matrix

| Requirement | Linked example(s) | Check ID | Gherkin scenario / check |
|---|---|---|---|
| **AC-01** - The response must not reveal whether the email address is registered. | EX-01, EX-02 | CHK-01, CHK-02 | Compare the response for a registered email with the response for an unregistered email. |
| **AC-02** - A reset link is issued for an email address associated with an existing account. | EX-01, EX-02 | CHK-01, CHK-02 | Check that a registered email receives a link and an unregistered email does not. |
| **AC-03** - A reset link expires 15 minutes after it is issued. | EX-03, EX-04 | CHK-03, CHK-04 | Check that a link used before 15 minutes is accepted and a link used after 15 minutes is rejected. |
| **AC-04** - A reset link can be used only once. | EX-05 | CHK-05 | Check that the same link is rejected after a successful password reset. |
| **EX-01** - Registered email address. | EX-01 | CHK-01 | A registered email receives a reset link and a non-revealing response. |
| **EX-02** - Unregistered email address. | EX-02 | CHK-02 | An unregistered email receives a non-revealing response but no reset link. |
| **EX-03** - Link used before the 15-minute limit. | EX-03 | CHK-03 | A reset link is accepted before it expires. |
| **EX-04** - Link used after the 15-minute limit. | EX-04 | CHK-04 | An expired reset link is rejected. |
| **EX-05** - Link used again after a successful reset. | EX-05 | CHK-05 | A reset link is rejected after it has already been used. |

## Change: Expiration Updated from 30 to 15 Minutes

| Affected | Original value | Updated value |
|---|---|---|
| AC-03 | 30 minutes | 15 minutes |
| Expiration boundary question | 30 minutes | 15 minutes |
| Assumption A-03 | 30-minute limit | 15-minute limit |
| Examples EX-03 and EX-04 | Less than / more than 30 minutes | Less than / more than 15 minutes |
| Gherkin scenarios EX-03 and EX-04 | 30 minutes | 15 minutes |
| Traceability matrix checks CHK-03 and CHK-04 | 30-minute limit | 15-minute limit |