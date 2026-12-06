@ui @cart
Feature: SauceDemo Shopping Cart Management
  As a logged-in customer
  I want to add and remove items in my shopping cart
  So that I can review my selections before checkout

  Background:
    Given the user is logged into SauceDemo as a standard user

  @smoke
  Scenario: Add a product to the cart and verify it on the Cart page
    When the user adds "Sauce Labs Bike Light" to the cart from the Products page
    And the user navigates to the Cart page
    Then the Cart page should contain "Sauce Labs Bike Light"
    And the cart item count should be 1

  @regression
  Scenario: Remove a product from the Cart page
    When the user adds "Sauce Labs Bolt T-Shirt" to the cart from the Products page
    And the user navigates to the Cart page
    And the user removes "Sauce Labs Bolt T-Shirt" from the Cart page
    Then the cart item count should be 0

  @regression
  Scenario: Continue shopping from the Cart page returns to Products
    When the user navigates to the Cart page
    And the user clicks Continue Shopping
    Then the user should be navigated to the Products page
