Feature: Purchase journey on SauceDemo
  As a customer
  I want to purchase selected products
  So that I receive an order confirmation for the items in my cart

  Background:
    Given I open "https://www.saucedemo.com/" in a fresh browser session

  @positive
  Scenario: Complete a purchase of one product and log out
    When I log in with username "standard_user" and password "secret_sauce"
    And I add "Sauce Labs Backpack" to the cart
    And I open the cart
    Then the cart badge should show "1"
    And the cart should contain "Sauce Labs Backpack" with quantity "1"
    When I proceed to checkout
    And I enter first name "Alex", last name "Tester", and postal code "10001"
    And I continue to the order overview
    Then the overview should list "Sauce Labs Backpack" with price "$29.99"
    And the order total should equal the item price plus the displayed tax "Total: $32.39"
    When I finish the order
    Then I should see "Checkout: Complete!"
    And I should see "Thank you for your order!"
    When I click "Back Home"
    And I open the menu and click "Logout"
    Then I should be redirected to the login page

  @negative
  Scenario: Reject login with an incorrect password
    When I enter username "standard_user" and password "wrong_password"
    And I submit the login form
    Then I should remain on the login page
    And I should see the error "Epic sadface: Username and password do not match any user in this service"
    And I should not be able to access the product catalog

  @negative
  Scenario: Require postal code before continuing checkout
    Given I log in with username "standard_user" and password "secret_sauce"
    And I add "Sauce Labs Backpack" to the cart
    And I open the cart
    And I proceed to checkout
    When I enter first name "Alex" and last name "Tester"
    And I leave the postal code empty
    And I click "Continue"
    Then I should remain on "Checkout: Your Information"
    And I should see the error "Error: Postal Code is required"
    And I should not reach the order overview

  @edge_case
  Scenario: Preserve checkout overview state after refreshing the page before finishing the order
    Given I log in with username "standard_user" and password "secret_sauce"
    And I add "Sauce Labs Backpack" to the cart
    And I open the cart
    And I proceed to checkout
    And I enter first name "Alex", last name "Tester", and postal code "10001"
    And I continue to the order overview
    When I refresh the browser page
    Then I should remain logged in on "Checkout: Overview"
    And the cart badge should show "1"
    And the overview should list "Sauce Labs Backpack" with price "$29.99"
    And the order total should equal the item price plus the displayed tax "Total: $32.39"
    And the payment, shipping, and price summary sections should remain intact without missing data
    And the "Finish" button should remain visible and enabled