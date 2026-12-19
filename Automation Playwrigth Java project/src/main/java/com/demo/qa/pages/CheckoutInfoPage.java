package com.demo.qa.pages;

import com.microsoft.playwright.Page;

public final class CheckoutInfoPage {
  private final Page page;

  public CheckoutInfoPage(Page page) {
    this.page = page;
  }

  public void enterAndContinue(String first, String last, String postal) {
    page.locator("[data-test='firstName']").fill(first);
    page.locator("[data-test='lastName']").fill(last);
    page.locator("[data-test='postalCode']").fill(postal);
    page.locator("[data-test='continue']").click();
  }
}
