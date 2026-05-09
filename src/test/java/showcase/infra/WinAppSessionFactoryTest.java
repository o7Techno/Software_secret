package showcase.infra;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;

public final class WinAppSessionFactoryTest {
  @Test
  void unreachableWinAppDriverIsReportedCleanly() {
    TestConfig config =
        TestConfig.of(
            URI.create("http://127.0.0.1:59999"),
            Path.of("C:\\does-not-matter-for-this-test.exe"),
            Duration.ofSeconds(1));

    assertThrows(IllegalStateException.class, () -> WinAppSessionFactory.createAppSession(config));
  }
}

