package showcase.infra;

import java.time.Duration;
import java.util.function.Supplier;

public final class Waits {
  private Waits() {}

  public static <T> T retry(Duration timeout, Duration interval, Supplier<T> action) {
    long deadlineNanos = System.nanoTime() + timeout.toNanos();
    RuntimeException last = null;

    while (System.nanoTime() < deadlineNanos) {
      try {
        return action.get();
      } catch (RuntimeException e) {
        last = e;
        sleep(interval);
      }
    }

    if (last != null) {
      throw last;
    }
    throw new IllegalStateException("Retry timed out without exception");
  }

  private static void sleep(Duration duration) {
    try {
      Thread.sleep(duration.toMillis());
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while waiting");
    }
  }
}

