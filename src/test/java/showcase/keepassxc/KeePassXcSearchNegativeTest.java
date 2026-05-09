package showcase.keepassxc;

import io.appium.java_client.windows.WindowsDriver;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import showcase.infra.TestConfig;
import showcase.infra.WinAppSessionFactory;

public final class KeePassXcSearchNegativeTest {
  private WindowsDriver driver;

  @AfterEach
  void cleanup() {
    if (driver != null) {
      try {
        driver.quit();
      } catch (Exception ignored) {
      }
    }
  }

  @Test
  void searchingForMissingEntryDoesNotAccidentallyMatch(@TempDir Path tempDir) {
    TestConfig config = TestConfig.fromEnvironment();
    driver = WinAppSessionFactory.createAppSession(config);

    String masterPassword = "Master-" + UUID.randomUUID();
    String existingTitle = "Existing " + UUID.randomUUID();
    String missingTitle = "Missing " + UUID.randomUUID();

    try (KeePassXcApp app = new KeePassXcApp(driver, config.defaultTimeout())) {
      app.dismissPossibleFirstRunDialogs();
      app.createNewDatabase(tempDir, "negative-search", masterPassword);
      app.addEntry(existingTitle, "user@example.com", "Secret-" + UUID.randomUUID());

      app.assertEntryExists(existingTitle);
      app.assertEntryNotFound(missingTitle);

      app.closeAppIfOpen();
    }
  }
}

