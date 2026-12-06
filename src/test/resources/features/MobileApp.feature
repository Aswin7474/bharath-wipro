@mobile @regression
Feature: Android ApiDemos Preference Settings Automation
  As a mobile user
  I want to configure WiFi preferences in the Android ApiDemos application
  So that preference toggles and text inputs persist properly

  Scenario: Enable WiFi preference and save WiFi settings name on Android
    Given the ApiDemos Android application is launched
    When the user navigates to Preference Dependencies
    And the user enables the WiFi checkbox and sets WiFi name to "HybridQA_WiFi"
    Then the WiFi checkbox should remain enabled
    And the saved WiFi settings name should be "HybridQA_WiFi"
