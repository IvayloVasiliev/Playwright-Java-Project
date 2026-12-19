package com.demo.qa.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.*;
import java.util.List;

public final class CheckoutOverviewPage {
  private final Page page;

  public CheckoutOverviewPage(Page page) {
    this.page = page;
  }

  public void assertProducts(List<String> names) {
    Locator items = page.locator("[data-test='inventory-item-name']");
    assertThat(items).hasCount(names.size());
    for (String name : names)
      assertThat(items.filter(new Locator.FilterOptions().setHasText(name))).hasCount(1);
  }

  public void finish() {
    page.locator("[data-test='finish']").click();
  }
}
