# Bug report: Empty cart can be submitted as an order

**Site:** https://www.saucedemo.com/  
**Tested:** 18 December 2026  
**Account:** `standard_user` / `secret_sauce`  
**Environment:** Desktop Chrome browser session  
**Severity:** Medium  
**Priority:** Medium

## Summary

A customer can proceed through checkout with no products in the cart and receive a successful order confirmation for a $0.00 order.

## Preconditions

- User is authenticated on SauceDemo with an empty cart (no cart badge displayed).

## Steps to reproduce

1. Open https://www.saucedemo.com/ and log in with `standard_user` / `secret_sauce`.
2. Without adding any product, click the cart icon to open `/cart.html`.
3. Confirm there are no product rows in the cart, then click **Checkout**.
4. Enter first name `Alex`, last name `Tester`, and postal code `10001`, then click **Continue**.
5. On `/checkout-step-two.html`, click **Finish**.

## Actual result

The empty cart displays an enabled **Checkout** button. The overview lists no products and shows **Item total: $0** (note the missing cents formatting relative to currency totals), **Tax: $0.00**, and **Total: $0.00**. Clicking **Finish** navigates to `/checkout-complete.html` with **Checkout: Complete!** and **Thank you for your order!**.

## Expected result

Checkout should be blocked when the cart contains no products. The customer should see a clear validation message (or have **Checkout** disabled/hidden) and must not be able to reach `/checkout-complete.html`.

## Reproduction evidence

Observed in a live desktop Chrome session on 18 December 2026 and reproduced consistently across repeated attempts. Route progression: `/inventory.html` → `/cart.html` → `/checkout-step-one.html` → `/checkout-step-two.html` → `/checkout-complete.html`. (Attach screenshots of `/cart.html`, `/checkout-step-two.html`, and `/checkout-complete.html` if required by the submission portal.)

## Impact and rationale

Allows an invalid zero-item order to complete, undermining cart and checkout guardrails and potentially polluting downstream order/analytics records.

- **Severity — Medium:** Breaks business-rule validation and produces a false order confirmation, though no payment is processed and no inventory is corrupted.
- **Priority — Medium:** Easy to trigger via normal UI navigation, but does not block legitimate purchases or core revenue flows.
