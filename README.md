# Desktop UI Test Automation Showcase (Java + WinAppDriver) — KeePassXC

## What this showcase is
This repository is a complete, runnable demo project that showcases **Desktop UI automation** on Windows using **WinAppDriver** (Windows Application Driver) and **Java** against the real desktop app **KeePassXC**.

The demo is designed for a customer who does not yet know their exact problem: it demonstrates how UI automation can protect critical user workflows from regressions and reduce manual testing effort.

## Tool / concept explained (WinAppDriver)
**WinAppDriver** is a Microsoft UI automation driver that exposes Windows desktop apps through the **WebDriver** protocol (the same concept used by Selenium for browsers).  
In practice:

- A small server (`WinAppDriver.exe`) runs locally.
- Your test code connects to it and controls a Windows app by sending WebDriver commands.
- This enables end-to-end tests of real installed applications.

## Scenario used for the demo (KeePassXC)
KeePassXC is a password manager. In real organizations, a broken password-manager workflow is a high-impact incident.

**Scenario**: A user creates a new password database, adds a critical entry (e.g. VPN credentials), saves it, locks/unlocks the database, and verifies the entry still exists.

## What problem it solves
- Manual regression testing of desktop apps is slow and error-prone.
- Small UI changes can break critical workflows.
- Teams often discover these issues too late (e.g. during release testing).

## How it helps a customer
- **Confidence**: Key workflows are verified automatically on every change.
- **Speed**: Tests run unattended and repeatedly with consistent results.
- **Traceability**: Failing tests point directly to the broken step.

## What’s included
- **Java test suite** (JUnit 5)
- **WinAppDriver integration** via Appium’s Windows driver
- **Readable Page/Object style API** (no comments in code; intent is expressed in names)
- **Exception handling & edge-case resilience** (timeouts, missing dialogs, cleanup)
- **Reproducible run scripts**:
  - Downloads Maven locally (no preinstalled Maven needed)
  - Runs tests from PowerShell
- **Sources** for externally-provided concepts and tools

## Prerequisites (grader machine)
- Windows 10/11
- Java installed (this machine already has Java)
- KeePassXC installed
- WinAppDriver installed

### Install WinAppDriver
WinAppDriver is provided by Microsoft.

- Recommended download/source: see `SOURCES.md`
- After installation, `WinAppDriver.exe` is typically located at:
  - `C:\Program Files (x86)\Windows Application Driver\WinAppDriver.exe`

### Install KeePassXC
Install KeePassXC (any recent version).

## Quickstart (PowerShell)
### 1) Start WinAppDriver (one terminal)

```powershell
.\scripts\start-winappdriver.ps1
```

Leave it running.

### 2) Configure app path (one-time)
Set the KeePassXC executable path in an environment variable:

```powershell
$env:KEEPASSXC_EXE="C:\Program Files\KeePassXC\KeePassXC.exe"
```

If your path differs, set it accordingly.

### 3) Run the tests (this repo)

Fast checks (no KeePassXC / no WinAppDriver needed):

```powershell
.\scripts\run-infra-tests.ps1
```

Full UI suite (KeePassXC + WinAppDriver needed):

```powershell
.\scripts\run-tests.ps1
```

That script downloads Maven locally into `.\.tools\` and runs `mvn test`.

## Where the important test is
- End-to-end UI test: `src/test/java/showcase/keepassxc/KeePassXcE2eTest.java`
- Negative UI tests: `src/test/java/showcase/keepassxc/KeePassXcUnlockNegativeTest.java`, `src/test/java/showcase/keepassxc/KeePassXcSearchNegativeTest.java`
- Fast (non-UI) tests: `src/test/java/showcase/infra/TestConfigTest.java`, `src/test/java/showcase/infra/WinAppSessionFactoryTest.java`

## What is “important” in this scenario (and what can go wrong)
- **Database creation + save**: ensures users can persist secrets; failures can be caused by broken dialogs, file-permission issues, or wrong default paths.
- **Add entry + find entry**: ensures core credential workflows work; failures can come from UI focus issues, field mapping issues, or regressions in entry views.
- **Lock/unlock**: ensures security-critical behavior; failures can come from changes in unlock prompts, timing, or blocked modal dialogs.
- **Infrastructure checks**: ensures configuration and WinAppDriver availability errors are reported clearly (otherwise the suite is hard to run on another machine).

## Dependency list
All external dependencies are declared in `pom.xml` (JUnit 5, Appium Java client, Selenium support utilities).

## Sources
All externally provided tools/concepts are documented in `SOURCES.md` (links + what is used for what).

