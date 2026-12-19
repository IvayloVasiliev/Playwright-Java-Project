package com.demo.qa.extensions;

import com.demo.qa.config.TestConfig;
import com.demo.qa.core.PlaywrightFactory;
import com.microsoft.playwright.*;
import io.qameta.allure.Allure;
import java.io.ByteArrayInputStream;
import java.nio.file.*;
import org.junit.jupiter.api.extension.*;

public final class PlaywrightTestExtension
    implements BeforeEachCallback, AfterEachCallback, ParameterResolver {
  private static final ExtensionContext.Namespace NS =
      ExtensionContext.Namespace.create(PlaywrightTestExtension.class);

  @Override
  public void beforeEach(ExtensionContext context) {
    TestConfig config = TestConfig.load();
    PlaywrightFactory factory = new PlaywrightFactory(config);
    PlaywrightFactory.Session session = factory.newSession(config);
    session
        .context()
        .tracing()
        .start(new Tracing.StartOptions().setScreenshots(true).setSnapshots(true).setSources(true));
    context.getStore(NS).put("factory", factory);
    context.getStore(NS).put("session", session);
  }

  @Override
  public void afterEach(ExtensionContext context) throws Exception {
    PlaywrightFactory.Session session =
        context.getStore(NS).remove("session", PlaywrightFactory.Session.class);
    PlaywrightFactory factory = context.getStore(NS).remove("factory", PlaywrightFactory.class);
    if (session == null) return;
    try {
      if (context.getExecutionException().isPresent()) {
        Path directory = Path.of("target", "playwright-artifacts", safe(context.getUniqueId()));
        Files.createDirectories(directory);
        try {
          byte[] screenshot =
              session.page().screenshot(new Page.ScreenshotOptions().setFullPage(true));
          Files.write(directory.resolve("failure.png"), screenshot);
          Allure.addAttachment(
              "Failure screenshot", "image/png", new ByteArrayInputStream(screenshot), ".png");
        } catch (Exception e) {
          System.err.println("Screenshot capture failed: " + e.getMessage());
        }
        try {
          Path trace = directory.resolve("trace.zip");
          session.context().tracing().stop(new Tracing.StopOptions().setPath(trace));
          Allure.addAttachment(
              "Playwright trace", "application/zip", Files.newInputStream(trace), ".zip");
        } catch (Exception e) {
          System.err.println("Trace capture failed: " + e.getMessage());
        }
      } else session.context().tracing().stop();
    } finally {
      factory.close();
    }
  }

  private String safe(String value) {
    return value.replaceAll("[^A-Za-z0-9._-]", "_");
  }

  @Override
  public boolean supportsParameter(ParameterContext parameter, ExtensionContext context) {
    return parameter.getParameter().getType() == Page.class;
  }

  @Override
  public Object resolveParameter(ParameterContext parameter, ExtensionContext context) {
    return context.getStore(NS).get("session", PlaywrightFactory.Session.class).page();
  }
}
