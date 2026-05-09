package showcase.keepassxc;

import io.appium.java_client.MobileBy;
import io.appium.java_client.windows.WindowsDriver;
import java.nio.file.Files;
import java.nio.file.Path;
import java.awt.AWTException;
import java.awt.Robot;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.KeyEvent;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Keys;
import org.openqa.selenium.Point;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.WebDriver;
import showcase.infra.Waits;

public final class KeePassXcApp implements AutoCloseable {
  private final WindowsDriver driver;
  private final Duration timeout;
  private final Actions actions;
  private final Robot robot;

  public KeePassXcApp(WindowsDriver driver, Duration timeout) {
    this.driver = driver;
    this.timeout = timeout;
    this.actions = new Actions(driver);
    this.robot = createRobotOrNull();
  }

  public void dismissPossibleFirstRunDialogs() {
    clickFirstPresentByNames("Close", "Закрыть");
    clickFirstPresentByNames("OK", "ОК");
    clickFirstPresentByNames("No", "Нет");
  }

  public Path createNewDatabase(Path workDir, String dbName, String masterPassword) {
    if (!Files.isDirectory(workDir)) {
      throw new IllegalArgumentException("workDir must exist: " + workDir);
    }

    press(Keys.ESCAPE);
    pressCtrlShift("n");

    Waits.retry(timeout, Duration.ofMillis(600), () -> {
      settleWizardUiMillis(800);
      if (isMasterPasswordStepVisible()) {
        return true;
      }
      advanceWizardOneStep();
      settleWizardUiMillis(1200);
      if (isMasterPasswordStepVisible()) {
        return true;
      }
      throw new IllegalStateException("Still on a wizard step before master password");
    });

    enterMasterPasswordTwice(masterPassword);
    clickWizardFinish();

    Path dbFile = workDir.resolve(dbName + ".kdbx");
    saveAs(dbFile);
    waitForMainReady();
    return dbFile;
  }

  public void addEntry(String title, String username, String password) {
    pressCtrl("i");
    typeIntoFirstMatchingLabel(title, "Title:", "Название:", "Заголовок:");
    typeIntoFirstMatchingLabel(username, "Username:", "Имя пользователя:", "Логин:");
    typeIntoFirstMatchingLabel(password, "Password:", "Пароль:");
    clickFirstPresentByNames("OK", "ОК");
    waitForMainReady();
  }

  public void lockDatabase() {
    pressCtrl("l");
    Waits.retry(timeout, Duration.ofMillis(250), () -> {
      findAnyByFirstNames("Unlock Database", "Разблокировать базу данных");
      return true;
    });
  }

  public void unlockDatabase(String masterPassword) {
    clickFirstPresentByNames("Unlock Database", "Разблокировать базу данных");
    enterTextWithFallback(masterPassword);
    clickFirstPresentByNames("Unlock", "Разблокировать");
    waitForMainReady();
  }

  public void unlockDatabaseExpectFailure(String wrongPassword) {
    clickFirstPresentByNames("Unlock Database", "Разблокировать базу данных");
    enterTextWithFallback(wrongPassword);
    clickFirstPresentByNames("Unlock", "Разблокировать");
    clickFirstPresentByNames("OK", "ОК");
    clickFirstPresentByNames("Close", "Закрыть");

    Waits.retry(timeout, Duration.ofMillis(250), () -> {
      findAnyByFirstNames("Unlock Database", "Разблокировать базу данных");
      return true;
    });
  }

  public void assertEntryExists(String title) {
    pressCtrl("f");
    type(title);
    press(Keys.ENTER);
    Waits.retry(timeout, Duration.ofMillis(250), () -> {
      findAnyByName(title);
      return true;
    });
    press(Keys.ESCAPE);
  }

  public void assertEntryNotFound(String title) {
    pressCtrl("f");
    type(title);
    press(Keys.ENTER);
    Waits.retry(timeout, Duration.ofMillis(250), () -> {
      if (!driver.findElements(MobileBy.name(title)).isEmpty()) {
        throw new IllegalStateException("Entry unexpectedly found: " + title);
      }
      return true;
    });
    press(Keys.ESCAPE);
  }

  public void closeAppIfOpen() {
    try {
      driver.close();
    } catch (Exception ignored) {
    }
  }

  @Override
  public void close() {
    try {
      closeAppIfOpen();
    } finally {
      try {
        driver.quit();
      } catch (Exception ignored) {
      }
    }
  }

  private void saveAs(Path filePath) {
    pressCtrlShift("s");
    clickFirstPresentByNames("Save", "Сохранить");

    Waits.retry(timeout, Duration.ofMillis(200), () -> {
      WebElement fileName = findFirstEdit();
      fileName.clear();
      fileName.sendKeys(filePath.toString());
      return true;
    });

    clickFirstPresentByNames("Save", "Сохранить");
    clickFirstPresentByNames("Yes", "Да");
  }

  private void waitForMainReady() {
    Waits.retry(timeout, Duration.ofMillis(250), () -> {
      findAnyByFirstNames("Entries", "Записи");
      return true;
    });
  }

  private void press(Keys key) {
    actions.sendKeys(key).perform();
  }

  private void type(String value) {
    actions.sendKeys(value).perform();
  }

  private void typeIntoActiveControl(String value) {
    try {
      WebElement active = ((WebDriver) driver).switchTo().activeElement();
      active.sendKeys(Keys.chord(Keys.CONTROL, "a"));
      active.sendKeys(value);
    } catch (Exception e) {
      type(value);
    }
  }

  private void pasteIntoActiveControl(String value) {
    try {
      Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(value), null);
      WebElement active = ((WebDriver) driver).switchTo().activeElement();
      active.sendKeys(Keys.chord(Keys.CONTROL, "a"));
      settleWizardUiMillis(80);
      active.sendKeys(Keys.chord(Keys.CONTROL, "v"));
    } catch (Exception e) {
      typeIntoActiveControl(value);
    }
  }

  private void robotPaste(String value) {
    if (robot == null) {
      pasteIntoActiveControl(value);
      return;
    }

    try {
      Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(value), null);

      robot.keyPress(KeyEvent.VK_CONTROL);
      robot.keyPress(KeyEvent.VK_A);
      robot.keyRelease(KeyEvent.VK_A);
      robot.keyRelease(KeyEvent.VK_CONTROL);
      robot.delay(60);

      robot.keyPress(KeyEvent.VK_CONTROL);
      robot.keyPress(KeyEvent.VK_V);
      robot.keyRelease(KeyEvent.VK_V);
      robot.keyRelease(KeyEvent.VK_CONTROL);
      robot.delay(80);
    } catch (Exception e) {
      pasteIntoActiveControl(value);
    }
  }

  private static Robot createRobotOrNull() {
    try {
      Robot robot = new Robot();
      robot.setAutoDelay(40);
      return robot;
    } catch (AWTException e) {
      return null;
    }
  }

  private void pressCtrl(String key) {
    actions.keyDown(Keys.CONTROL).sendKeys(key).keyUp(Keys.CONTROL).perform();
  }

  private void pressCtrlShift(String key) {
    actions.keyDown(Keys.CONTROL).keyDown(Keys.SHIFT).sendKeys(key).keyUp(Keys.SHIFT).keyUp(Keys.CONTROL).perform();
  }

  private void typeIntoFirstEdit(String value) {
    Waits.retry(timeout, Duration.ofMillis(200), () -> {
      WebElement edit = findFirstEdit();
      edit.clear();
      edit.sendKeys(value);
      return true;
    });
  }

  private void enterMasterPasswordTwice(String masterPassword) {
    Waits.retry(timeout, Duration.ofMillis(400), () -> {
      settleWizardUiMillis(300);
      List<WebElement> passwordBoxes = driver.findElements(MobileBy.className("PasswordBox"));
      List<WebElement> edits = driver.findElements(MobileBy.className("Edit"));

      if (tryFillMasterPasswordByXpath(masterPassword)) {
        return true;
      }

      if (tryFillMasterPasswordByLabels(masterPassword)) {
        return true;
      }

      if (passwordBoxes.size() >= 2) {
        passwordBoxes.get(0).click();
        passwordBoxes.get(0).clear();
        passwordBoxes.get(0).sendKeys(masterPassword);
        passwordBoxes.get(1).click();
        passwordBoxes.get(1).clear();
        passwordBoxes.get(1).sendKeys(masterPassword);
        return true;
      }

      if (edits.size() >= 2) {
        edits.get(0).click();
        edits.get(0).clear();
        edits.get(0).sendKeys(masterPassword);
        edits.get(1).click();
        edits.get(1).clear();
        edits.get(1).sendKeys(masterPassword);
        return true;
      }

      if (passwordBoxes.size() == 1) {
        passwordBoxes.get(0).click();
        passwordBoxes.get(0).clear();
        passwordBoxes.get(0).sendKeys(masterPassword);
        press(Keys.TAB);
        settleWizardUiMillis(200);
        type(masterPassword);
        return true;
      }

      if (enterTextWithFallback(masterPassword)) {
        press(Keys.TAB);
        settleWizardUiMillis(200);
        type(masterPassword);
        return true;
      }

      throw new IllegalStateException(
          "Cannot fill master password fields. passwordBoxCount="
              + passwordBoxes.size()
              + " editCount="
              + edits.size());
    });
  }

  private boolean tryFillMasterPasswordByXpath(String masterPassword) {
    String[] enterLabels = {"Enter password:", "Введите пароль:"};
    String[] confirmLabels = {"Confirm password:", "Подтвердите пароль:"};

    WebElement enter = findInputAfterAnyLabel(enterLabels);
    WebElement confirm = findInputAfterAnyLabel(confirmLabels);

    if (enter != null && confirm != null) {
      clearAndType(enter, masterPassword);
      clearAndType(confirm, masterPassword);
      return true;
    }

    return false;
  }

  private WebElement findInputAfterAnyLabel(String... labels) {
    for (String label : labels) {
      WebElement found = findInputAfterLabel(label);
      if (found != null) {
        return found;
      }
    }
    return null;
  }

  private WebElement findInputAfterLabel(String label) {
    String[] xps = {
      "//*[@Name='" + label + "']/following::*[@ClassName='PasswordBox'][1]",
      "//*[@Name='" + label + "']/following::*[@ClassName='Edit'][1]"
    };

    for (String xp : xps) {
      try {
        List<WebElement> matches = driver.findElements(MobileBy.xpath(xp));
        if (!matches.isEmpty()) {
          return matches.get(0);
        }
      } catch (Exception ignored) {
      }
    }

    return null;
  }

  private static void clearAndType(WebElement element, String value) {
    element.click();
    try {
      element.clear();
    } catch (Exception ignored) {
    }
    element.sendKeys(value);
  }

  private boolean tryFillMasterPasswordByLabels(String masterPassword) {
    if (clickIfPresentByName("Enter password:") || clickIfPresentByName("Введите пароль:")) {
      press(Keys.TAB);
      robotPaste(masterPassword);
      if (clickIfPresentByName("Confirm password:") || clickIfPresentByName("Подтвердите пароль:")) {
        press(Keys.TAB);
        robotPaste(masterPassword);
        return true;
      }
      press(Keys.TAB);
      robotPaste(masterPassword);
      return true;
    }

    if (clickIfPresentByName("Confirm password:") || clickIfPresentByName("Подтвердите пароль:")) {
      press(Keys.TAB);
      robotPaste(masterPassword);
      return true;
    }

    return false;
  }

  private boolean enterTextWithFallback(String value) {
    List<WebElement> edits = driver.findElements(MobileBy.className("Edit"));
    if (!edits.isEmpty()) {
      WebElement edit = edits.get(0);
      edit.clear();
      edit.sendKeys(value);
      return true;
    }

    List<WebElement> passwordBoxes = driver.findElements(MobileBy.className("PasswordBox"));
    if (!passwordBoxes.isEmpty()) {
      WebElement box = passwordBoxes.get(0);
      box.clear();
      box.sendKeys(value);
      return true;
    }

    if (clickFirstPresentByNames("Password", "Пароль", "Master Password", "Мастер-пароль")) {
      press(Keys.TAB);
      type(value);
      return true;
    }

    return false;
  }

  private WebElement findFirstEdit() {
    List<WebElement> edits = driver.findElements(MobileBy.className("Edit"));
    if (edits.isEmpty()) {
      throw new IllegalStateException("No Edit controls found");
    }
    return edits.get(0);
  }

  private void typeIntoFirstMatchingLabel(String value, String... labels) {
    for (String label : labels) {
      if (clickIfPresentByName(label)) {
        press(Keys.TAB);
        type(value);
        return;
      }
    }
    throw new IllegalStateException("No entry field label matched: " + String.join(", ", labels));
  }

  private static void settleWizardUiMillis(long millis) {
    try {
      Thread.sleep(millis);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while waiting for UI");
    }
  }

  private void advanceWizardOneStep() {
    if (clickFirstPresentByNames(
        "Next",
        "Далее",
        "Continue",
        "Продолжить",
        "Дальше",
        "Further",
        "Вперёд",
        "Вперед")) {
      return;
    }
    if (clickFirstMatchingButtonByNameScan()) {
      return;
    }
    if (clickByWinAppXpathAttempts()) {
      return;
    }
    if (clickRightmostNonExcludedWizardButton()) {
      return;
    }
    press(Keys.ENTER);
  }

  private boolean clickByWinAppXpathAttempts() {
    String[] xpaths = {
      "//Button[contains(@Name,'Продолж')]",
      "//Button[contains(@Name,'продолж')]",
      "//Button[contains(@Name,'Continue')]",
      "//Button[contains(@Name,'continue')]",
      "//Button[contains(@Name,'Далее')]",
      "//Button[contains(@Name,'далее')]"
    };
    for (String xp : xpaths) {
      try {
        List<WebElement> found = driver.findElements(MobileBy.xpath(xp));
        if (!found.isEmpty()) {
          found.get(0).click();
          return true;
        }
      } catch (Exception ignored) {
      }
    }
    return false;
  }

  private boolean clickRightmostNonExcludedWizardButton() {
    List<WebElement> candidates = new ArrayList<>();
    for (String className : WIZARD_BUTTON_CLASS_NAMES) {
      candidates.addAll(driver.findElements(MobileBy.className(className)));
    }
    WebElement best = null;
    int bestRight = Integer.MIN_VALUE;
    int bestY = -1;

    for (WebElement candidate : candidates) {
      String label = readUiLabel(candidate);
      if (label != null
          && (isExcludedWizardFooterButton(label) || isKeyFileOrHardwareKeyRelatedLabel(label))) {
        continue;
      }
      try {
        Point loc = candidate.getLocation();
        Dimension dim = candidate.getSize();
        int right = loc.getX() + dim.getWidth();
        int y = loc.getY();
        if (y > bestY) {
          bestY = y;
        }
        if (right > bestRight) {
          bestRight = right;
          best = candidate;
        }
      } catch (Exception ignored) {
      }
    }

    if (bestY >= 0) {
      int footerThreshold = bestY - 80;
      WebElement footerBest = null;
      int footerBestRight = Integer.MIN_VALUE;
      for (WebElement candidate : candidates) {
        try {
          Point loc = candidate.getLocation();
          if (loc.getY() < footerThreshold) {
            continue;
          }
          String label = readUiLabel(candidate);
          if (label != null
              && (isExcludedWizardFooterButton(label) || isKeyFileOrHardwareKeyRelatedLabel(label))) {
            continue;
          }
          Dimension dim = candidate.getSize();
          int right = loc.getX() + dim.getWidth();
          if (right > footerBestRight) {
            footerBestRight = right;
            footerBest = candidate;
          }
        } catch (Exception ignored) {
        }
      }
      if (footerBest != null) {
        footerBest.click();
        return true;
      }
    }

    if (best != null) {
      best.click();
      return true;
    }
    return false;
  }

  private static boolean isExcludedWizardFooterButton(String label) {
    String trimmed = label.trim();
    if (trimmed.isEmpty()) {
      return true;
    }
    String lower = trimmed.toLowerCase(Locale.ROOT);
    if (lower.contains("cancel") || trimmed.contains("Отмен")) {
      return true;
    }
    if (lower.contains("back") || trimmed.contains("Назад") || trimmed.contains("назад")) {
      return true;
    }
    if (lower.contains("help") || trimmed.contains("Справка")) {
      return true;
    }
    if (isKeyFileOrHardwareKeyRelatedLabel(trimmed)) {
      return true;
    }
    return false;
  }

  private static boolean isKeyFileOrHardwareKeyRelatedLabel(String label) {
    String trimmed = label.trim();
    if (trimmed.isEmpty()) {
      return false;
    }
    String lower = trimmed.toLowerCase(Locale.ROOT);
    if (lower.contains("key file") || lower.contains("keyfile")) {
      return true;
    }
    if (trimmed.contains("файл ключа") || trimmed.contains("Файл ключа")) {
      return true;
    }
    if (lower.contains("add a key") || lower.contains("добавить") && lower.contains("ключ")) {
      return true;
    }
    if (lower.contains("yubikey") || trimmed.contains("ЮбиКей")) {
      return true;
    }
    if (lower.contains("hardware key") || trimmed.contains("аппаратн")) {
      return true;
    }
    if (lower.contains("browse") || trimmed.contains("Обзор")) {
      return true;
    }
    if (lower.contains("challenge")) {
      return true;
    }
    return false;
  }

  private void clickWizardFinish() {
    clickFirstPresentByNames(
        "Done",
        "Готово",
        "Finish",
        "Завершить",
        "Continue",
        "Продолжить",
        "Next",
        "Далее",
        "OK",
        "ОК");
  }

  private static final String[] WIZARD_BUTTON_CLASS_NAMES = {
    "Button", "QPushButton", "AppBarButton", "SplitButton"
  };

  private boolean clickFirstMatchingButtonByNameScan() {
    for (String className : WIZARD_BUTTON_CLASS_NAMES) {
      List<WebElement> candidates = driver.findElements(MobileBy.className(className));
      for (WebElement candidate : candidates) {
        String label = readUiLabel(candidate);
        if (label != null
            && !isKeyFileOrHardwareKeyRelatedLabel(label)
            && isWizardForwardButtonLabel(label)) {
          candidate.click();
          return true;
        }
      }
    }
    return false;
  }

  private static String readUiLabel(WebElement element) {
    try {
      String name = element.getAttribute("Name");
      if (name != null && !name.isBlank()) {
        return name.trim();
      }
      String aid = element.getAttribute("AutomationId");
      if (aid != null && !aid.isBlank()) {
        return aid.trim();
      }
    } catch (Exception ignored) {
    }
    return null;
  }

  private static boolean isWizardForwardButtonLabel(String label) {
    String trimmed = label.trim();
    if (trimmed.isEmpty()) {
      return false;
    }
    if (isKeyFileOrHardwareKeyRelatedLabel(trimmed)) {
      return false;
    }
    String lower = trimmed.toLowerCase(Locale.ROOT);
    if (lower.contains("back")
        || lower.contains("cancel")
        || lower.contains("отмен")
        || lower.contains("назад")
        || lower.contains("предыдущ")) {
      return false;
    }
    if (lower.contains("next") || lower.contains("continue")) {
      return true;
    }
    if (trimmed.contains("Далее") || trimmed.contains("далее")) {
      return true;
    }
    if (trimmed.contains("Продолж") || trimmed.contains("продолж")) {
      return true;
    }
    if (trimmed.contains("Дальше") || trimmed.contains("дальше")) {
      return true;
    }
    if (trimmed.contains("Вперёд") || trimmed.contains("Вперед")) {
      return true;
    }
    if (">".equals(trimmed) || "→".equals(trimmed)) {
      return true;
    }
    return false;
  }

  private boolean isMasterPasswordStepVisible() {
    int passwordBoxes = driver.findElements(MobileBy.className("PasswordBox")).size();
    int edits = driver.findElements(MobileBy.className("Edit")).size();

    if (passwordBoxes >= 2 || edits >= 2) {
      return true;
    }

    if (passwordBoxes == 1) {
      settleWizardUiMillis(900);
      int pb2 = driver.findElements(MobileBy.className("PasswordBox")).size();
      int ed2 = driver.findElements(MobileBy.className("Edit")).size();
      if (pb2 >= 2 || ed2 >= 2) {
        return true;
      }
      return pb2 >= 1;
    }

    return false;
  }

  private void findAnyByFirstNames(String... names) {
    for (String name : names) {
      List<WebElement> matches = driver.findElements(MobileBy.name(name));
      if (!matches.isEmpty()) {
        return;
      }
    }
    throw new IllegalStateException("None of elements found: " + String.join(", ", names));
  }

  private boolean clickFirstPresentByNames(String... names) {
    for (String name : names) {
      if (clickIfPresentByName(name)) {
        return true;
      }
    }
    return false;
  }

  private boolean clickIfPresentByName(String name) {
    List<WebElement> matches = driver.findElements(MobileBy.name(name));
    if (!matches.isEmpty()) {
      matches.get(0).click();
      return true;
    }
    return false;
  }

  private WebElement findAnyByName(String name) {
    List<WebElement> matches = driver.findElements(MobileBy.name(name));
    if (matches.isEmpty()) {
      throw new IllegalStateException("Element not found by name: " + name);
    }
    return matches.get(0);
  }
}

