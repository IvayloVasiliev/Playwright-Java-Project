package com.demo.qa.models;

import com.microsoft.playwright.Locator;
import java.math.BigDecimal;

public record ProductItem(String name, BigDecimal price, Locator row) {
  public void addToCart() {
    row.getByRole(
            com.microsoft.playwright.options.AriaRole.BUTTON,
            new Locator.GetByRoleOptions().setName("Add to cart"))
        .click();
  }

  public void removeFromCart() {
    row.getByRole(
            com.microsoft.playwright.options.AriaRole.BUTTON,
            new Locator.GetByRoleOptions().setName("Remove"))
        .click();
  }
}
