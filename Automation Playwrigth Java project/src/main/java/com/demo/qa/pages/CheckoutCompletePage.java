package com.demo.qa.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;

public final class CheckoutCompletePage {
  private final Page page;

  public CheckoutCompletePage(Page page) {
    this.page = page;
  }

  public void assertComplete() {
    assertThat(page.locator("[data-test='title']")).hasText("Checkout: Complete!");
    assertThat(page.locator("[data-test='complete-header']")).hasText("Thank you for your order!");
  }
}
