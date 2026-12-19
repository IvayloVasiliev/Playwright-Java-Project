package com.demo.qa.tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.demo.qa.base.BaseUiTest;
import com.demo.qa.components.HeaderComponent;
import com.demo.qa.config.TestConfig;
import com.demo.qa.models.ProductItem;
import com.demo.qa.pages.*;
import com.microsoft.playwright.Page;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

public final class PurchaseJourneyTest extends BaseUiTest {
  @Test
  void purchasesSelectedProductsAndLogsOut(Page page) {
    page.navigate(TestConfig.load().baseUrl());

    LoginPage login = new LoginPage(page);
    login.login(login.readStandardCredentials());

    InventoryPage inventory = new InventoryPage(page).assertVisible();
    List<ProductItem> products = inventory.products();
    assertTrue(products.size() >= 2, "Expected at least two inventory products");

    ProductItem high =
        products.stream().max(Comparator.comparing(ProductItem::price)).orElseThrow();
    ProductItem low = products.stream().min(Comparator.comparing(ProductItem::price)).orElseThrow();

    inventory.addProduct(high.name());
    inventory.addProduct(low.name());

    HeaderComponent header = new HeaderComponent(page);
    header.assertCartCount(2);

    CartPage cart = header.openCart();
    cart.remove(high.name());
    cart.assertOnly(low.name());
    header.assertCartCount(1);

    inventory = cart.continueShopping().sortNameAscending();
    List<ProductItem> sorted = inventory.products();
    assertEquals(
        sorted.stream().map(ProductItem::name).toList(),
        sorted.stream().map(ProductItem::name).sorted(String.CASE_INSENSITIVE_ORDER).toList(),
        "Inventory is not sorted A to Z");

    ProductItem last = sorted.get(sorted.size() - 1);
    inventory.addProduct(last.name());

    List<String> expectedItems =
        low.name().equals(last.name()) ? List.of(low.name()) : List.of(low.name(), last.name());

    cart = header.openCart();
    cart.assertItems(expectedItems);
    cart.checkout();

    new CheckoutInfoPage(page).enterAndContinue("Alex", "Tester", "10001");
    CheckoutOverviewPage overview = new CheckoutOverviewPage(page);
    overview.assertProducts(expectedItems);
    overview.finish();

    new CheckoutCompletePage(page).assertComplete();
    header.assertCartEmpty();
    assertThat(header.openCart().items()).hasCount(0);

    header.logout();
    login.assertVisible();
  }
}
