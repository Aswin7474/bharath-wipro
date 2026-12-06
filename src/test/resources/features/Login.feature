@ui @login
Feature: SauceDemo User Authentication
  As an e-commerce customer
  I want to log in with valid credentials and receive clear feedback for invalid attempts
  So that my shopping session is secure

  Background:
    Given the user is on the SauceDemo login page

  @smoke
  Scenario: Successful login with valid standard user credentials
    When the user logs in with configured standard credentials
    Then the user should be navigated to the Products page

  @regression
  Scenario Outline: Unsuccessful login with invalid or locked credentials
    When the user attempts to log in with username "<username>" and password "<password>"
    Then a login error message containing "<expectedError>" should be displayed

    Examples:
      | username        | password     | expectedError                                                 |
      | locked_out_user | secret_sauce | Sorry, this user has been locked out.                         |
      | standard_user   | wrong_pass   | Username and password do not match any user in this service   |
      |                 | secret_sauce | Username is required                                          |
      | standard_user   |              | Password is required                                          |
