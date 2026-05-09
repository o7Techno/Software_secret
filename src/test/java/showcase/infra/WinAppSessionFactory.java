package showcase.infra;

import io.appium.java_client.windows.WindowsDriver;
import java.net.URL;
import java.util.concurrent.TimeUnit;
import org.openqa.selenium.remote.DesiredCapabilities;

public final class WinAppSessionFactory {
  private WinAppSessionFactory() {}

  public static WindowsDriver createAppSession(TestConfig config) {
    Exception firstError = null;

    try {
      return createSession(config, new URL(config.winAppDriverUrl().toString()));
    } catch (Exception e) {
      firstError = e;
    }

    try {
      URL sessionUrl = toWdHubUrl(config.winAppDriverUrl().toString());
      return createSession(config, sessionUrl);
    } catch (Exception error) {
      throw new IllegalStateException(
          "Failed to create WinAppDriver session. Checked both root endpoint and /wd/hub. "
              + "Is WinAppDriver running with Developer Mode enabled and KeePassXC path correct?",
          firstError != null ? firstError : error);
    }
  }

  private static WindowsDriver createSession(TestConfig config, URL url) {
    DesiredCapabilities capabilities = new DesiredCapabilities();
    capabilities.setCapability("app", config.keepassxcExe().toString());
    capabilities.setCapability("deviceName", "WindowsPC");
    capabilities.setCapability("platformName", "Windows");

    WindowsDriver driver = new WindowsDriver(url, capabilities);
    driver.manage().timeouts().implicitlyWait(0, TimeUnit.MILLISECONDS);
    return driver;
  }

  private static URL toWdHubUrl(String baseUrl) throws Exception {
    String normalized = baseUrl.endsWith("/") ? baseUrl : baseUrl + "/";
    if (normalized.endsWith("wd/hub/")) {
      return new URL(baseUrl);
    }
    return new URL(normalized + "wd/hub");
  }
}

