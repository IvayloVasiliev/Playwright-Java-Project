package com.demo.qa.pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class LoginPage {
  private final Page page;

  public LoginPage(Page page) {
    this.page = page;
  }

  public Credentials readStandardCredentials() {
    String text = page.locator("body").innerText();
    Matcher users =
        Pattern.compile(
                "Accepted usernames are:\\s*(.*?)\\s*Password for all users:", Pattern.DOTALL)
            .matcher(text);
    if (!users.find()
        || !Pattern.compile("(?m)^\\s*standard_user\\s*$").matcher(users.group(1)).find())
      throw new IllegalStateException(
          "standard_user was not found in the login screen credential list");
    Matcher password = Pattern.compile("Password for all users:\\s*([^\\s]+)").matcher(text);
    if (!password.find())
      throw new IllegalStateException("Password was not found on the login screen");
    return new Credentials(
        users
            .group(1)
            .lines()
            .map(String::trim)
            .filter("standard_user"::equals)
            .findFirst()
            .orElseThrow(),
        password.group(1).trim());
  }

  public void login(Credentials credentials) {
    page.locator("[data-test='username']").fill(credentials.username());
    page.locator("[data-test='password']").fill(credentials.password());
    page.locator("[data-test='login-button']").click();
  }

  public void assertVisible() {
    assertThat(page.locator("[data-test='login-button']")).isVisible();
  }

  public record Credentials(String username, String password) {}
}
