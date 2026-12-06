@ui @product
Feature: SauceDemo Product Catalog Browsing
  As a logged-in customer
  I want to view, sort, and add products to my cart
  So that I can choose items to purchase

  Background:
    Given the user is logged into SauceDemo as a standard user

  @smoke
  Scenario: Verify product catalog displays all available items
    Then the Products page should display 6 products
    And every product name should be non-empty

  @regression
  Scenario: Sort products by price from low to high
    When the user sorts products by "Price (low to high)"
    Then the product prices should be ordered ascending

  @regression
  Scenario: Add and remove a product directly from the Products page
    When the user adds "Sauce Labs Backpack" to the cart from the Products page
    Then the cart badge count should be 1
    When the user removes "Sauce Labs Backpack" from the Products page
    Then the cart badge count should be 0
