package com.demo.qa.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.demo.qa.models.ProductItem;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class InventoryPage {
  private final Page page;

  public InventoryPage(Page page) {
    this.page = page;
  }

  public InventoryPage assertVisible() {
    assertThat(page.locator("[data-test='inventory-container']")).isVisible();
    return this;
  }

  public List<ProductItem> products() {
    Locator rows = page.locator("[data-test='inventory-item']");
    List<ProductItem> result = new ArrayList<>();
    for (int i = 0; i < rows.count(); i++) {
      Locator row = rows.nth(i);
      String name = row.locator("[data-test='inventory-item-name']").innerText().trim();
      BigDecimal price =
          new BigDecimal(
              row.locator("[data-test='inventory-item-price']")
                  .innerText()
                  .replace("$", "")
                  .trim());
      result.add(new ProductItem(name, price, row));
    }
    return result;
  }

  public void addProduct(String name) {
    ProductItem product =
        products().stream()
            .filter(item -> item.name().equals(name))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Product not found: " + name));
    Locator add = product.row().locator("[data-test^='add-to-cart']");
    if (add.count() == 1) {
      add.click();
    } else if (product.row().locator("[data-test^='remove']").count() != 1) {
      throw new IllegalStateException("Product has neither Add nor Remove action: " + name);
    }
  }

  public InventoryPage sortNameAscending() {
    page.locator("[data-test='product-sort-container']").selectOption("az");
    return this;
  }
}
