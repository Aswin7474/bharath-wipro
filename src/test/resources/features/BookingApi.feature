@api @booking
Feature: Restful-Booker API Automation
  As an API consumer
  I want to authenticate and perform CRUD operations on bookings
  So that booking data is managed reliably

  @smoke
  Scenario: Generate authentication token with valid credentials
    When the client requests an auth token with valid configured credentials
    Then the API response status code should be 200
    And the auth response should contain a non-empty token

  @regression
  Scenario: Reject authentication token request with invalid credentials
    When the client requests an auth token with username "invalidUser" and password "wrongPassword"
    Then the API response status code should be 200
    And the auth response reason should be "Bad credentials"

  @smoke
  Scenario: Retrieve all booking IDs
    When the client requests all bookings
    Then the API response status code should be 200
    And the bookings list should not be empty

  @smoke
  Scenario: Create a new booking and verify it by ID
    When the client creates a unique booking via POST
    Then the API response status code should be 200
    And the created booking response should match the submitted payload
    When the client retrieves the created booking by ID
    Then the API response status code should be 200
    And the retrieved booking details should match the created booking

  @regression
  Scenario: Requesting a non-existent booking ID returns 404
    When the client requests booking with ID 999999999
    Then the API response status code should be 404

  @regression
  Scenario: Update an existing booking completely via PUT
    Given an existing booking has been created for the test
    When the client updates the booking completely with PUT using a valid auth token
    Then the API response status code should be 200
    And the updated booking should reflect the new values

  @regression
  Scenario: Partially update an existing booking via PATCH
    Given an existing booking has been created for the test
    When the client partially updates the booking firstname to "Vikram" and additionalneeds to "Airport Shuttle"
    Then the API response status code should be 200
    And the booking firstname should be "Vikram" and additionalneeds should be "Airport Shuttle"

  @regression
  Scenario: Delete an existing booking and verify it is no longer retrievable
    Given an existing booking has been created for the test
    When the client deletes the booking using a valid auth token
    Then the API response status code should be 201
    When the client retrieves the created booking by ID
    Then the API response status code should be 404

  @regression
  Scenario: Reject booking update and deletion without authentication token
    Given an existing booking has been created for the test
    When the client attempts to update the booking without an auth token
    Then the API response status code should be 403
    When the client attempts to delete the booking without an auth token
    Then the API response status code should be 403
