@ui @checkout
Feature: SauceDemo End-to-End Checkout Workflow
  As a logged-in customer with an item in my cart
  I want to complete the checkout process
  So that I receive an order confirmation

  Background:
    Given the user is logged into SauceDemo as a standard user
    And the user has added "Sauce Labs Backpack" to the cart and opened the Cart page

  @smoke
  Scenario: Complete checkout workflow and verify order confirmation
    When the user proceeds to checkout
    And the user enters valid checkout information from test data
    And the user reviews the checkout overview and finishes the order
    Then the order confirmation header "Thank you for your order!" should be displayed

  @regression
  Scenario Outline: Validation errors when checkout customer information is incomplete
    When the user proceeds to checkout
    And the user submits checkout info with first name "<firstName>", last name "<lastName>", and postal code "<postalCode>"
    Then a checkout error message containing "<expectedError>" should be displayed

    Examples:
      | firstName | lastName | postalCode | expectedError              |
      |           | Sharma   | 560001     | First Name is required     |
      | Aarav     |          | 560001     | Last Name is required      |
      | Aarav     | Sharma   |            | Postal Code is required    |
