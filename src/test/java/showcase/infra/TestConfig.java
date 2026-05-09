package showcase.infra;

import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Optional;

public final class TestConfig {
  private final URI winAppDriverUrl;
  private final Path keepassxcExe;
  private final Duration defaultTimeout;

  private TestConfig(URI winAppDriverUrl, Path keepassxcExe, Duration defaultTimeout) {
    this.winAppDriverUrl = winAppDriverUrl;
    this.keepassxcExe = keepassxcExe;
    this.defaultTimeout = defaultTimeout;
  }

  static TestConfig of(URI winAppDriverUrl, Path keepassxcExe, Duration defaultTimeout) {
    return new TestConfig(winAppDriverUrl, keepassxcExe, defaultTimeout);
  }

  public static TestConfig fromEnvironment() {
    URI url =
        URI.create(Optional.ofNullable(System.getProperty("winappdriver.url"))
            .orElse(Optional.ofNullable(System.getenv("WINAPPDRIVER_URL"))
                .orElse("http://127.0.0.1:4723")));

    String exeRaw = Optional.ofNullable(System.getProperty("keepassxc.exe"))
        .orElse(Optional.ofNullable(System.getenv("KEEPASSXC_EXE")).orElse(""));

    if (exeRaw.isBlank()) {
      throw new IllegalStateException("Missing KeePassXC exe path. Set KEEPASSXC_EXE.");
    }

    Duration timeout = Duration.ofSeconds(25);

    return new TestConfig(url, Path.of(exeRaw), timeout);
  }

  public URI winAppDriverUrl() {
    return winAppDriverUrl;
  }

  public Path keepassxcExe() {
    return keepassxcExe;
  }

  public Duration defaultTimeout() {
    return defaultTimeout;
  }
}

