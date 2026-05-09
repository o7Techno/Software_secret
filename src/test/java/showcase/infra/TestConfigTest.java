package showcase.infra;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

public final class TestConfigTest {
  @Test
  void missingKeepassPathIsRejected() {
    String prev = System.getProperty("keepassxc.exe");
    try {
      System.setProperty("keepassxc.exe", "");
      assertThrows(IllegalStateException.class, TestConfig::fromEnvironment);
    } finally {
      if (prev != null) {
        System.setProperty("keepassxc.exe", prev);
      } else {
        System.clearProperty("keepassxc.exe");
      }
    }
  }
}

