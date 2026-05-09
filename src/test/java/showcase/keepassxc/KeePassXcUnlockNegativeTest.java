package showcase.keepassxc;

import io.appium.java_client.windows.WindowsDriver;
import java.nio.file.Path;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import showcase.infra.TestConfig;
import showcase.infra.WinAppSessionFactory;

public final class KeePassXcUnlockNegativeTest {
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
  void unlockWithWrongPasswordFailsAndCorrectPasswordStillWorks(@TempDir Path tempDir) {
    TestConfig config = TestConfig.fromEnvironment();
    driver = WinAppSessionFactory.createAppSession(config);

    String masterPassword = "Master-" + UUID.randomUUID();
    String wrongPassword = masterPassword + "-wrong";

    try (KeePassXcApp app = new KeePassXcApp(driver, config.defaultTimeout())) {
      app.dismissPossibleFirstRunDialogs();
      app.createNewDatabase(tempDir, "negative-unlock", masterPassword);

      app.lockDatabase();
      app.unlockDatabaseExpectFailure(wrongPassword);
      app.unlockDatabase(masterPassword);

      app.closeAppIfOpen();
    }
  }
}

