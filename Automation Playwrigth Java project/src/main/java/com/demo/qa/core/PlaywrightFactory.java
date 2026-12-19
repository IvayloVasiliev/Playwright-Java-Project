package com.demo.qa.core;

import com.demo.qa.config.TestConfig;
import com.microsoft.playwright.*;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.util.ArrayList;
import java.util.List;

public final class PlaywrightFactory implements AutoCloseable {
  private static final int FALLBACK_VIEWPORT_WIDTH = 1280;
  private static final int FALLBACK_VIEWPORT_HEIGHT = 720;
  private final Playwright playwright;
  private final Browser browser;
  private final List<BrowserContext> contexts = new ArrayList<>();

  public PlaywrightFactory(TestConfig config) {
    playwright = Playwright.create();
    BrowserType.LaunchOptions options =
        new BrowserType.LaunchOptions().setHeadless(config.headless());
    if (config.browserExecutable() != null) options.setExecutablePath(config.browserExecutable());
    browser = playwright.chromium().launch(options);
  }

  public Session newSession(TestConfig config) {
    int[] viewport = resolveViewport(config.viewportWidth(), config.viewportHeight());
    BrowserContext context =
        browser.newContext(
            new Browser.NewContextOptions().setViewportSize(viewport[0], viewport[1]));
    context.setDefaultTimeout(config.timeoutMs());
    context.setDefaultNavigationTimeout(config.timeoutMs());
    contexts.add(context);
    return new Session(context, context.newPage());
  }

  private int[] resolveViewport(int configuredWidth, int configuredHeight) {
    int width = configuredWidth;
    int height = configuredHeight;

    if (width <= 0 || height <= 0) {
      try {
        if (!GraphicsEnvironment.isHeadless()) {
          var displayMode =
              GraphicsEnvironment.getLocalGraphicsEnvironment()
                  .getDefaultScreenDevice()
                  .getDisplayMode();
          if (width <= 0) width = displayMode.getWidth();
          if (height <= 0) height = displayMode.getHeight();
        }
      } catch (HeadlessException | SecurityException ignored) {
        // Use the fixed fallback for environments without desktop access.
      }
    }

    if (width <= 0) width = FALLBACK_VIEWPORT_WIDTH;
    if (height <= 0) height = FALLBACK_VIEWPORT_HEIGHT;
    return new int[] {width, height};
  }

  @Override
  public void close() {
    for (BrowserContext context : contexts) context.close();
    browser.close();
    playwright.close();
  }

  public record Session(BrowserContext context, Page page) {}
}
