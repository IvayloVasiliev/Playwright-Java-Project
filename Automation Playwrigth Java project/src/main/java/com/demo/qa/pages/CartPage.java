package com.demo.qa.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;
import java.util.List;

public final class CartPage {
  private final Page page;

  public CartPage(Page page) {
    this.page = page;
  }

  public Locator items() {
    return page.locator("[data-test='inventory-item']");
  }

  public void remove(String name) {
    Locator item = items().filter(new Locator.FilterOptions().setHasText(name));
    assertThat(item).hasCount(1);
    item.getByRole(AriaRole.BUTTON, new Locator.GetByRoleOptions().setName("Remove")).click();
  }

  public void assertOnly(String name) {
    assertItems(List.of(name));
  }

  public void assertItems(List<String> expected) {
    assertThat(items()).hasCount(expected.size());
    List<String> actual = items().locator("[data-test='inventory-item-name']").allTextContents();
    if (!expected.stream().sorted().toList().equals(actual.stream().sorted().toList()))
      throw new AssertionError(
          "Cart product names differ. Expected: " + expected + ", actual: " + actual);
  }

  public InventoryPage continueShopping() {
    page.locator("[data-test='continue-shopping']").click();
    return new InventoryPage(page);
  }

  public void checkout() {
    page.locator("[data-test='checkout']").click();
  }
}
