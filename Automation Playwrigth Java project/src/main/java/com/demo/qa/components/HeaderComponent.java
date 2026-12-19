package com.demo.qa.components;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.demo.qa.pages.CartPage;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public final class HeaderComponent {
  private final Page page;

  public HeaderComponent(Page page) {
    this.page = page;
  }

  public Locator cartBadge() {
    return page.locator("[data-test='shopping-cart-badge']");
  }

  public CartPage openCart() {
    page.locator("[data-test='shopping-cart-link']").click();
    return new CartPage(page);
  }

  public void openMenu() {
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Open Menu")).click();
  }

  public void logout() {
    openMenu();
    page.locator("[data-test='logout-sidebar-link']").click();
  }

  public void assertCartCount(int expected) {
    if (expected == 0) assertCartEmpty();
    else assertThat(cartBadge()).hasText(Integer.toString(expected));
  }

  public void assertCartEmpty() {
    assertThat(cartBadge()).hasCount(0);
  }
}
