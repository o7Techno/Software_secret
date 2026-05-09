package showcase.keepassxc;

import io.appium.java_client.windows.WindowsDriver;
import java.nio.file.Path;
import java.time.Duration;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import showcase.infra.TestConfig;
import showcase.infra.WinAppSessionFactory;

public final class KeePassXcE2eTest {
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
  void userCanCreateDatabaseAddEntryLockUnlockAndStillFindEntry(@TempDir Path tempDir) {
    TestConfig config = TestConfig.fromEnvironment();
    driver = WinAppSessionFactory.createAppSession(config);

    String masterPassword = "Master-" + UUID.randomUUID();
    String entryTitle = "VPN " + UUID.randomUUID();
    String username = "user@example.com";
    String password = "Secret-" + UUID.randomUUID();

    try (KeePassXcApp app = new KeePassXcApp(driver, config.defaultTimeout())) {
      app.dismissPossibleFirstRunDialogs();

      app.createNewDatabase(tempDir, "demo-db", masterPassword);

      app.addEntry(entryTitle, username, password);
      app.assertEntryExists(entryTitle);

      app.lockDatabase();
      app.unlockDatabase(masterPassword);

      app.assertEntryExists(entryTitle);
      app.closeAppIfOpen();
    }
  }
}

