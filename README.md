# Appium Android Test Automation Framework

## 📋 Table of Contents
- [Overview](#overview)
- [Framework Architecture](#framework-architecture)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Project Structure](#project-structure)
- [Running Tests](#running-tests)
- [Writing Tests](#writing-tests)
- [Configuration](#configuration)
- [Troubleshooting](#troubleshooting)

## 🎯 Overview

This is a Java-based mobile test automation framework built using Appium, TestNG, and the Page Object Model (POM) design pattern. The framework is designed to test Android applications on Android Studio Emulator using IntelliJ IDEA as the development environment.

## 🏗️ Framework Architecture

### Page Object Model (POM) Structure

The framework follows the **Page Object Model** design pattern, which provides better code maintainability, reusability, and readability.
```
src/
├── main/java/
│   ├── pageObjects.android/
│   │   └── LoginPage.java          # Page Object classes for Android screens
│   ├── Utils/
│   │   └── AndroidActions.java     # Reusable helper methods for Android gestures
│   └── resources/
│       └── data.properties         # Configuration and test data
└── test/java/
    ├── FirstAppiumProject/         # Test package
    ├── Resources/
    │   ├── General-Store.apk       # Android app under test
    │   └── proverbial_android.apk  # Sample test app
    ├── Tests/
    │   └── demoTestOne.java        # Test classes
    └── TestUtils/
        ├── BaseTest.java           # Base test setup and teardown
        ├── extentReporterNG.java   # Test reporting configuration
        └── Listeners.java          # TestNG listeners
```

### Key Components

#### 1. **Page Objects (`pageObjects.android/`)**
- Contains classes representing each screen/page of the Android application
- Each page class encapsulates the UI elements and actions for that specific screen
- Uses `@AndroidFindBy` annotations to locate elements
- Implements methods that represent user actions on that page

**Example:**
```java
public class LoginPage extends AndroidActions {
    @AndroidFindBy(id = "com.example:id/username")
    private WebElement usernameField;
    
    public void login(String username, String password) {
        sendKeys(usernameField, username);
        // ... more actions
    }
}
```

#### 2. **Utils (`Utils/AndroidActions.java`)**
The `AndroidActions` class contains reusable helper methods for common mobile operations:

##### Gesture Actions
- `swipeUp(int duration)` - Swipe from bottom to top
- `swipeDown(int duration)` - Swipe from top to bottom
- `swipeLeft(int duration)` - Swipe from right to left
- `swipeRight(int duration)` - Swipe from left to right
- `swipeOnElement(WebElement element, String direction)` - Swipe on specific element
- `longPress(WebElement element, int durationInSeconds)` - Long press gesture
- `dragAndDrop(WebElement source, WebElement target)` - Drag and drop between elements

##### Scrolling Methods
- `scrollToText(String text)` - Scroll until text is visible
- `scrollToTextContains(String partialText)` - Scroll until partial text match

##### Element Interaction
- `click(WebElement element)` - Click on element with wait
- `sendKeys(WebElement element, String text)` - Type text into field
- `clearAndSendKeys(WebElement element, String text)` - Clear and type
- `getText(WebElement element)` - Get element text
- `getAttribute(WebElement element, String attributeName)` - Get element attribute
- `isElementDisplayed(WebElement element)` - Check visibility
- `isElementEnabled(WebElement element)` - Check if enabled

##### Alert & Dialog Handling
- `acceptAlert()` - Click positive button (OK, Accept, Allow)
- `dismissAlert()` - Click negative button (Cancel, Deny)
- `clickAlertButton(String buttonText)` - Click specific button by text
- `isAlertDisplayed(int timeoutInSeconds)` - Check if alert exists
- `getAlertText()` - Get alert message text

##### Permission Handling
- `handlePermissionPopup(String action)` - Allow/Deny system permissions
- `allowPermissionWhileUsingApp()` - Grant "While using app" permission

##### Notification Management
- `openNotificationShade()` - Open notification panel
- `clickNotification(String notificationText)` - Click specific notification
- `dismissNotification(String notificationText)` - Swipe notification away
- `clearAllNotifications()` - Clear all notifications

##### Toast Messages
- `getToastMessage(int timeoutInSeconds)` - Capture Android toast messages

##### Device Actions
- `hideKeyboard()` - Hide on-screen keyboard
- `pressBack()` - Press Android back button
- `pressHome()` - Press Android home button
- `tapAtCoordinates(int x, int y)` - Tap at specific coordinates

##### Utilities
- `takeScreenshot(String filePath)` - Capture screenshot
- `waitFor(int seconds)` - Explicit wait

#### 3. **Test Classes (`Tests/`)**
- Contains TestNG test classes
- Extends `BaseTest` for setup and teardown
- Uses Page Objects to interact with the application
- Implements test scenarios and assertions

#### 4. **BaseTest (`TestUtils/BaseTest.java`)**
- Handles Appium driver initialization
- Configures desired capabilities
- Manages test lifecycle (setup/teardown)
- Provides common methods for all tests

#### 5. **Test Resources (`Resources/`)**
- Stores APK files for testing
- Contains test data files
- Configuration files

## 📋 Prerequisites

Before setting up the framework, ensure you have the following installed:

### Required Software

1. **Java Development Kit (JDK)**
   - Version: JDK 11 or higher
   - Download: [Oracle JDK](https://www.oracle.com/java/technologies/downloads/) or [OpenJDK](https://openjdk.org/)
   - Verify installation: `java -version`

2. **Android Studio**
   - Download: [Android Studio](https://developer.android.com/studio)
   - Required for Android Emulator and Android SDK

3. **Node.js**
   - Version: 14.x or higher
   - Download: [Node.js](https://nodejs.org/)
   - Verify installation: `node -v`

4. **Appium Server**
   - Install globally via npm: `npm install -g appium`
   - Verify installation: `appium -v`

5. **Appium Inspector** (Optional but recommended)
   - Download: [Appium Inspector](https://github.com/appium/appium-inspector/releases)
   - Used for element inspection

6. **IntelliJ IDEA**
   - Download: [IntelliJ IDEA](https://www.jetbrains.com/idea/download/)
   - Community or Ultimate edition

### Environment Variables

Set up the following environment variables:

#### Windows:
```bash
JAVA_HOME = C:\Program Files\Java\jdk-11.x.x
ANDROID_HOME = C:\Users\\AppData\Local\Android\Sdk

PATH = %JAVA_HOME%\bin
PATH = %ANDROID_HOME%\platform-tools
PATH = %ANDROID_HOME%\tools
PATH = %ANDROID_HOME%\emulator
```

#### macOS/Linux:
```bash
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-11.x.x.jdk/Contents/Home
export ANDROID_HOME=$HOME/Library/Android/sdk

export PATH=$PATH:$JAVA_HOME/bin
export PATH=$PATH:$ANDROID_HOME/platform-tools
export PATH=$PATH:$ANDROID_HOME/tools
export PATH=$PATH:$ANDROID_HOME/emulator
```

Add these to your `~/.bash_profile`, `~/.zshrc`, or `~/.bashrc` file.

## 🚀 Installation & Setup

### Step 1: Clone the Repository
```bash
git clone 
cd 
```

### Step 2: Install Dependencies

If using Maven, dependencies will be automatically downloaded. Ensure your `pom.xml` includes:
```xml

    
    
        io.appium
        java-client
        8.3.0
    
    
    
    
        org.seleniumhq.selenium
        selenium-java
        4.15.0
    
    
    
    
        org.testng
        testng
        7.8.0
    
    
    
    
        commons-io
        commons-io
        2.11.0
    

```

Run: `mvn clean install`

### Step 3: Setup Android Emulator

1. Open Android Studio
2. Go to **Tools** → **AVD Manager**
3. Click **Create Virtual Device**
4. Select a device (e.g., Pixel 6)
5. Select a system image (e.g., Android 13 - API Level 33)
6. Click **Finish**
7. Start the emulator

Verify emulator is running:
```bash
adb devices
```

### Step 4: Start Appium Server
```bash
appium
```

Or use Appium Inspector to start the server with GUI.

Default server runs on: `http://127.0.0.1:4723`

### Step 5: Configure `data.properties`

Update `src/main/resources/data.properties`:
```properties
# Device Configuration
deviceName=Android Emulator
platformName=Android
platformVersion=13.0
automationName=UIAutomator2

# App Configuration
appPackage=com.example.yourapp
appActivity=com.example.yourapp.MainActivity
appPath=/path/to/your/app.apk

# Appium Server
appiumServerURL=http://127.0.0.1:4723
```

### Step 6: Open Project in IntelliJ IDEA

1. Open IntelliJ IDEA
2. **File** → **Open** → Select project folder
3. Wait for Maven to sync dependencies
4. Right-click on `pom.xml` → **Maven** → **Reload Project**

## ▶️ Running Tests

### Run via IntelliJ IDEA

1. Navigate to `src/test/java/Tests/demoTestOne.java`
2. Right-click on the test class or specific test method
3. Select **Run 'demoTestOne'**

### Run via Maven Command Line
```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=demoTestOne

# Run with testng.xml
mvn test -DsuiteXmlFile=testng.xml
```

### Run via TestNG XML

Create `testng.xml` in project root:
```xml

<!DOCTYPE suite SYSTEM "http://testng.org/testng-1.0.dtd">

    
        
            
        
    

```

Right-click `testng.xml` → **Run**

## ✍️ Writing Tests

### Example Test Structure
```java
package Tests;

import TestUtils.BaseTest;
import pageObjects.PageObjects.android.LoginPage;
import org.testng.annotations.Test;

public class LoginTests extends BaseTest {
    
    @Test
    public void loginWithValidCredentials() {
        LoginPage loginPage = new LoginPage(driver);
        
        // Perform actions
        loginPage.login("testuser", "password123");
        
        // Handle permissions if needed
        loginPage.handleLocationPermission();
        
        // Verify success
        String toastMessage = loginPage.getToastMessage(5);
        Assert.assertEquals(toastMessage, "Login Successful");
    }
    
    @Test
    public void loginWithInvalidCredentials() {
        LoginPage loginPage = new LoginPage(driver);
        
        loginPage.login("invalid", "wrong");
        
        String errorMessage = loginPage.getErrorMessage();
        Assert.assertTrue(errorMessage.contains("Invalid credentials"));
    }
}
```

### Best Practices

1. **One assertion per test** - Keep tests focused
2. **Use Page Objects** - Never write driver code in tests
3. **Descriptive test names** - Clear intent from method name
4. **Clean up after tests** - Use @AfterMethod for cleanup
5. **Independent tests** - Each test should run standalone
6. **Use data providers** - For data-driven testing

## ⚙️ Configuration

### Desired Capabilities

Configure in `BaseTest.java`:
```java
DesiredCapabilities caps = new DesiredCapabilities();
caps.setCapability("deviceName", "Android Emulator");
caps.setCapability("platformName", "Android");
caps.setCapability("platformVersion", "13");
caps.setCapability("automationName", "UiAutomator2");
caps.setCapability("app", "/path/to/app.apk");
caps.setCapability("appPackage", "com.example.app");
caps.setCapability("appActivity", ".MainActivity");
caps.setCapability("noReset", true);
```

### Common Capabilities

- `noReset: true` - Don't reset app state between sessions
- `fullReset: false` - Don't uninstall app after session
- `autoGrantPermissions: true` - Auto-grant app permissions
- `autoAcceptAlerts: true` - Auto-accept system alerts

## 🔧 Troubleshooting

### Issue: Appium server not starting
**Solution:** 
- Check Node.js installation: `node -v`
- Reinstall Appium: `npm uninstall -g appium && npm install -g appium`

### Issue: Emulator not detected
**Solution:**
- Verify ADB: `adb devices`
- Restart ADB: `adb kill-server && adb start-server`
- Check ANDROID_HOME path

### Issue: Element not found
**Solution:**
- Use Appium Inspector to verify element locators
- Add explicit waits in AndroidActions methods
- Check if element is inside a scrollable view

### Issue: Session not created
**Solution:**
- Verify desired capabilities match emulator configuration
- Check app package and activity names
- Ensure emulator is fully booted before running tests

### Issue: Screenshot failure
**Solution:**
- Ensure Apache Commons IO dependency is added
- Check file path permissions
- Use absolute paths for screenshot storage

## 📊 Test Reporting

The framework uses ExtentReports for test reporting. Reports are generated in:
```
test-output/ExtentReport.html
```

## 🤝 Contributing

1. Create a feature branch
2. Follow existing code structure and naming conventions
3. Add tests for new functionality
4. Update README if adding new features
5. Submit pull request

## 📝 Additional Resources

- [Appium Documentation](http://appium.io/docs/en/about-appium/intro/)
- [Selenium Documentation](https://www.selenium.dev/documentation/)
- [TestNG Documentation](https://testng.org/doc/documentation-main.html)
- [Android Developer Guide](https://developer.android.com/guide)

## 📧 Contact

For questions or issues, please contact the test automation team or create an issue in the repository.

---
