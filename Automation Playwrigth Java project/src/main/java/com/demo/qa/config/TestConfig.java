package com.demo.qa.config;

import java.nio.file.Path;

public record TestConfig(
    String baseUrl,
    boolean headless,
    int timeoutMs,
    Path browserExecutable,
    int viewportWidth,
    int viewportHeight) {
  public static TestConfig load() {
    String executable = value("browserExecutable", "BROWSER_EXECUTABLE", "");
    return new TestConfig(
        value("baseUrl", "BASE_URL", "https://www.saucedemo.com"),
        Boolean.parseBoolean(value("headless", "HEADLESS", "false")),
        Integer.parseInt(value("timeoutMs", "TIMEOUT_MS", "15000")),
        executable.isBlank() ? null : Path.of(executable),
        Integer.parseInt(value("viewportWidth", "VIEWPORT_WIDTH", "0")),
        Integer.parseInt(value("viewportHeight", "VIEWPORT_HEIGHT", "0")));
  }

  private static String value(String property, String environment, String fallback) {
    String fromProperty = System.getProperty(property);
    if (fromProperty != null && !fromProperty.isBlank()) return fromProperty;
    String fromEnvironment = System.getenv(environment);
    return fromEnvironment == null || fromEnvironment.isBlank() ? fallback : fromEnvironment;
  }
}
