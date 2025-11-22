package Utils;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.google.common.collect.ImmutableMap;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import org.apache.commons.io.FileUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.openqa.selenium.*;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.interactions.Pause;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.File;
import java.time.Duration;
import java.util.List;
import java.util.Map;

public class AndroidActions {
    AndroidDriver driver;
    private static final Logger logger = LogManager.getLogger(AndroidActions.class);

    public AndroidActions(AndroidDriver driver) {
        this.driver = driver;
    }
    /**
     * Gets ExtentTest using reflection (no import needed)
     */
    private ExtentTest getExtentTest() {
        try {
            Class<?> baseTestClass = Class.forName("TestUtils.BaseTest");
            ThreadLocal<ExtentTest> extentTest =
                    (ThreadLocal<ExtentTest>) baseTestClass.getField("extentTest").get(null);
            return extentTest.get();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Logs to both detailed log file and HTML report
     */
    private void log(Status reportStatus, String message) {
        // Log to file with timestamp
        switch (reportStatus) {
            case PASS:
                logger.info("✓ PASS: " + message);
                break;
            case FAIL:
                logger.error("✗ FAIL: " + message);
                break;
            case INFO:
                logger.info("ℹ INFO: " + message);
                break;
            case WARNING:
                logger.warn("⚠ WARNING: " + message);
                break;
            default:
                logger.info(message);
        }

        // Log to HTML report
        try {
            ExtentTest test = getExtentTest();
            if (test != null) {
                test.log(reportStatus, message);
            }
        } catch (Exception e) {
            // HTML report not available, continue with file logging only
        }
    }

    /**
     * Takes screenshot and attaches to HTML report
     */
    private void attachScreenshot(String stepName) {
        try {
            String screenshotPath = System.getProperty("user.dir") +
                    "/reports/screenshots/" + stepName + "_" + System.currentTimeMillis() + ".png";

            new File(System.getProperty("user.dir") + "/reports/screenshots/").mkdirs();

            File screenshot = ((TakesScreenshot)driver).getScreenshotAs(OutputType.FILE);
            org.apache.commons.io.FileUtils.copyFile(screenshot, new File(screenshotPath));

            ExtentTest test = getExtentTest();
            if (test != null) {
                test.addScreenCaptureFromPath(screenshotPath, stepName);
            }

            logger.info("Screenshot saved: " + screenshotPath);
        } catch (Exception e) {
            logger.error("Could not capture screenshot: " + e.getMessage());
        }
    }


    /**
     * Simulates pressing the physical device Back button.
     * Use this to exit a screen, close a dialog, or dismiss the soft keyboard.
     */
    public void goBack() {
        try {
            driver.navigate().back();
            System.out.println("SUCCESS: Performed device 'Back' navigation.");
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not perform device 'Back' action.", e);
        }
    }
    /**
     * Presses the Android home button.
     */
    public void pressHome() {
        try {
            log(Status.INFO, "Attempting to press home button");
            driver.executeScript("mobile: pressKey", Map.of("keycode", 3));
            log(Status.PASS, "Successfully pressed home button");
        } catch (Exception e) {
            log(Status.FAIL, "Failed to press home button: " + e.getMessage());
            throw new RuntimeException("FAIL: Could not press home button.", e);
        }
    }

    /**
     * Takes a screenshot and saves it to the specified path.
     * @param filePath The full file path where the screenshot should be saved.
     */
    public void takeScreenshot(String filePath) {
        try {
            File screenshot = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            FileUtils.copyFile(screenshot, new File(filePath));
            System.out.println("SUCCESS: Screenshot saved to: " + filePath);
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not take screenshot. Path: " + filePath, e);
        }
    }
    /**
     * Waits for a specific amount of time (explicit wait).
     * @param seconds Number of seconds to wait.
     */
    public void waitFor(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
            System.out.println("SUCCESS: Waited for " + seconds + " seconds.");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("FAIL: Wait was interrupted.", e);
        }
    }
    /**
     * Hides the keyboard if it's currently displayed.
     */
    public void hideKeyboard() {
        try {
            // You can check if the keyboard is shown before hiding (optional)
            if (driver.isKeyboardShown()) {
                driver.hideKeyboard();
                System.out.println("SUCCESS: Soft keyboard hidden.");
            } else {
                System.out.println("INFO: Soft keyboard was not visible.");
            }
        } catch (Exception e) {
            // Appium often throws a harmless exception if the keyboard wasn't open,
            // but wrapping it ensures control flow is maintained.
            System.out.println("INFO: Attempted to hide keyboard, encountered minor issue: " + e.getMessage());
        }
    }
    /**
     * Ensures the soft keyboard is displayed by clicking the target input field.
     * @param inputField The WebElement to focus on to bring up the keyboard.
     */
    public void showKeyboard(WebElement inputField) {
        try {
            // Use your visibility helper for stability
            waitForElementVisibility(inputField, 10);

            // Clicking the field usually brings up the keyboard
            inputField.click();

            // Optional: Check if the driver reports the keyboard is shown
            if (driver.isKeyboardShown()) {
                System.out.println("SUCCESS: Soft keyboard shown by focusing on input field.");
            } else {
                System.out.println("WARNING: Clicked input field, but keyboard is not reported as shown.");
            }
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not force the soft keyboard to show.", e);
        }
    }
    /**
     * Performs a tap at specific coordinates on the screen.
     * @param x X coordinate.
     * @param y Y coordinate.
     */
    public void tapAtCoordinates(int x, int y) {
        try {
            PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
            Sequence tap = new Sequence(finger, 0);

            tap.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), x, y));
            tap.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
            tap.addAction(new Pause(finger, Duration.ofMillis(50)));
            tap.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

            driver.perform(List.of(tap));
            System.out.println("SUCCESS: Tapped at coordinates (" + x + ", " + y + ").");
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not tap at coordinates (" + x + ", " + y + ").", e);
        }
    }
    /**
     * Checks if the specified WebElement is currently visible on the screen.
     * This is the standard method for verifying element presence to the user.
     * @param element The WebElement to check (e.g., loginPage.logoElement).
     * @return true if the element is currently visible, false otherwise.
     */
    public boolean isVisible(WebElement element) {
        try {
            // We do NOT use the full waitForElementVisibility here,
            // as the goal of this method is to quickly check the current status.

            boolean displayed = element.isDisplayed();

            if (displayed) {
                System.out.println("SUCCESS: Element is currently visible.");
            } else {
                // The element is in the DOM but hidden (e.g., hidden with CSS/layout properties)
                System.out.println("INFO: Element is present in the DOM but is reported as NOT displayed.");
            }
            return displayed;

        } catch (NoSuchElementException e) {
            // If the element is not found in the DOM at all
            System.out.println("INFO: Element is NOT present in the DOM (NoSuchElementException).");
            return false;

        } catch (Exception e) {
            // Catch any other unexpected error
            System.err.println("WARNING: Error encountered while checking visibility: " + e.getMessage());
            return false;
        }
    }
    /**
     * Selects text within an input field or text area by performing a long press.
     * This action typically triggers text selection and/or reveals the Cut/Copy/Paste context menu.
     * * @param element The input field or text area containing the text to be selected.
     */
    public void selectText(WebElement element) {
        try {
            // 1. Ensure the element is visible and ready for interaction
            waitForElementVisibility(element, 10);

            // 2. Execute the long press action (which is the user's gesture for selection)
            longPressAction(element);

            System.out.println("SUCCESS: Performed long press on element to initiate text selection.");

            // Optional Next Step: You might add logic here to check for the visibility of the context menu

        } catch (RuntimeException re) {
            // Catches errors thrown by longPressAction or waitForElementVisibility
            throw new RuntimeException(
                    "FAIL: Could not select text via long-press on the element. Check if the element accepts long-press.", re);
        } catch (Exception e) {
            throw new RuntimeException(
                    "FAIL: An unexpected error occurred while attempting text selection.", e);
        }
    }
    /**
     * Waits for a provided WebElement to be visible in the DOM and on the screen.
     * * @param element The WebElement object to wait for.
     * @param timeoutInSeconds Maximum time to wait for the element.
     * @throws RuntimeException if the element is not visible within the timeout.
     */
    public void waitForElementVisibility(WebElement element, int timeoutInSeconds) {
        try {
            // 1. Instantiate the WebDriverWait object
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));

            // 2. Wait until the specific WebElement object is visible
            wait.until(ExpectedConditions.visibilityOf(element));

            System.out.println("SUCCESS: WebElement is now visible after waiting.");

        } catch (TimeoutException e) {
            // 3. Throw a clean, descriptive error on timeout
            throw new RuntimeException(
                    "FAIL: The WebElement was not visible on the screen after " +
                            timeoutInSeconds + " seconds. Check app state or locator.", e);
        } catch (Exception e) {
            // 4. Catch any other unexpected error
            throw new RuntimeException(
                    "FAIL: An unexpected error occurred while waiting for the WebElement.", e);
        }
    }
    /**
     * Clears the text from a WebElement (input field).
     * @param element The WebElement (input field) to clear.
     */
    public void clearInputField(WebElement element) {
        try {
            waitForElementVisibility(element, 10);
            element.clear();
            System.out.println("SUCCESS: Cleared input field.");
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not clear the input field.", e);
        }
    }
    /**
     * Retrieves the text content from the WebElement.
     * @param element The WebElement to get text from.
     * @return The String text content of the element.
     */
    public String getText(WebElement element) {
        try {
            waitForElementVisibility(element, 10);
            String text = element.getText();
            System.out.println("SUCCESS: Retrieved text: " + text);
            return text;
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not get text from the element.", e);
        }
    }
    /**
     * Retrieves a specific attribute value (e.g., 'resource-id', 'checked') from the WebElement.
     * @param element The WebElement to query.
     * @param attributeName The name of the attribute (e.g., "checked", "selected").
     * @return The String value of the requested attribute.
     */
    public String getAttribute(WebElement element, String attributeName) {
        try {
            waitForElementVisibility(element, 10);
            String value = element.getAttribute(attributeName);
            System.out.println("SUCCESS: Retrieved attribute '" + attributeName + "': " + value);
            return value;
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not get attribute '" + attributeName + "' from the element.", e);
        }
    }
    /**
     * Checks if the element (e.g., checkbox, radio button) is selected.
     * @param element The WebElement to check.
     * @return true if the element is selected, false otherwise.
     */
    public boolean isElementSelected(WebElement element) {
        try {
            waitForElementVisibility(element, 5); // Use a shorter wait since we're only checking state
            boolean isSelected = element.isSelected();
            System.out.println("SUCCESS: Element selected state is: " + isSelected);
            return isSelected;
        } catch (Exception e) {
            // It's often better to return false on error for status checks,
            // but throwing an exception ensures the test fails if the check is critical.
            throw new RuntimeException("FAIL: Could not determine if element is selected.", e);
        }
    }
    /**
     * Clicks a provided WebElement after ensuring its visibility, handling potential exceptions.
     * This version is designed for elements initialized via @AndroidFindBy.
     * @param element The WebElement to click.
     */
    public void clickElement(WebElement element) {
        try {
            // Use the visibility wait (assuming you have this helper) to ensure the element is ready
            waitForElementVisibility(element, 10);

            element.click();

            System.out.println("SUCCESS: Clicked the provided WebElement.");

        } catch (StaleElementReferenceException e) {
            // This occurs if the page refreshed after the element was initialized
            throw new RuntimeException(
                    "FAIL: Element is stale (page refreshed). Reinitialize the Page Object or check test timing.", e);
        } catch (Exception e) {
            throw new RuntimeException(
                    "FAIL: Could not click the provided WebElement. See inner exception.", e);
        }
    }
    /**
     * Checks if an element is enabled.
     * @param element The WebElement to check.
     * @return true if the element is enabled, false otherwise.
     */
    public boolean isElementEnabled(WebElement element) {
        try {
            boolean isEnabled = element.isEnabled();
            System.out.println("SUCCESS: Element enabled status: " + isEnabled);
            return isEnabled;
        } catch (Exception e) {
            System.out.println("INFO: Element is not enabled.");
            return false;
        }
    }
    /**
     * Generic swipe method using W3C Actions.
     *
     * @param startX Starting X coordinate.
     * @param startY Starting Y coordinate.
     * @param endX   Ending X coordinate.
     * @param endY   Ending Y coordinate.
     */
    private void swipe(int startX, int startY, int endX, int endY) {
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 0);

        swipe.addAction(finger.createPointerMove(Duration.ZERO, PointerInput.Origin.viewport(), startX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(800),
                PointerInput.Origin.viewport(), endX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));

        driver.perform(List.of(swipe));
    }
    /**
     * Swipes on a specific element from one point to another.
     * @param element The WebElement to swipe on.
     * @param direction Direction to swipe: "UP", "DOWN", "LEFT", "RIGHT".
     */
    public void swipeOnElement(WebElement element, String direction) {
        try {
            waitForElementVisibility(element, 10);
            Point location = element.getLocation();
            Dimension size = element.getSize();

            int centerX = location.getX() + (size.width / 2);
            int centerY = location.getY() + (size.height / 2);

            int startX, startY, endX, endY;

            switch (direction.toUpperCase()) {
                case "UP":
                    startX = endX = centerX;
                    startY = location.getY() + (int)(size.height * 0.8);
                    endY = location.getY() + (int)(size.height * 0.2);
                    break;
                case "DOWN":
                    startX = endX = centerX;
                    startY = location.getY() + (int)(size.height * 0.2);
                    endY = location.getY() + (int)(size.height * 0.8);
                    break;
                case "LEFT":
                    startY = endY = centerY;
                    startX = location.getX() + (int)(size.width * 0.8);
                    endX = location.getX() + (int)(size.width * 0.2);
                    break;
                case "RIGHT":
                    startY = endY = centerY;
                    startX = location.getX() + (int)(size.width * 0.2);
                    endX = location.getX() + (int)(size.width * 0.8);
                    break;
                default:
                    throw new IllegalArgumentException("Invalid direction: " + direction);
            }

            swipe(startX, startY, endX, endY);
            System.out.println("SUCCESS: Swiped " + direction + " on the element.");
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not swipe on element in direction: " + direction, e);
        }
    }
    /**
     * Waits for an Android Toast Message to appear and returns its text content.
     * @param timeoutInSeconds Maximum time to wait for the Toast message.
     * @return The text content (String) of the Toast message.
     * @throws RuntimeException if the Toast message is not found within the timeout.
     */
    public String getToastMessage(int timeoutInSeconds) {
        // The common XPath for Android Toast messages (may vary slightly by OS version)
        By toastLocator = By.xpath("//android.widget.Toast");

        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));

            // Wait for the element to be present (it's often not 'visible' in the traditional sense)
            WebElement toastElement = wait.until(ExpectedConditions.presenceOfElementLocated(toastLocator));

            // Return the text content
            String message = toastElement.getText();
            System.out.println("SUCCESS: Captured Toast message: " + message);
            return message;

        } catch (TimeoutException e) {
            throw new RuntimeException(
                    "FAIL: Toast message was not found on screen after " + timeoutInSeconds + " seconds. Timeout occurred.", e);
        } catch (NoSuchElementException e) {
            throw new RuntimeException(
                    "FAIL: Toast message locator failed. Check the XPath used: " +
                            toastLocator.toString() + " or verify Toast was triggered.", e);
        }
    }
    /**
     * Types the specified text into the WebElement after waiting for its visibility.
     * @param element The WebElement (input field) to type into.
     * @param text The text string to send.
     */
    public void sendKeys(WebElement element, String text) {
        try {
            // Use the visibility wait to ensure the element is ready before typing
            waitForElementVisibility(element, 10);
            element.sendKeys(text);
            System.out.println("SUCCESS: Typed '" + text + "' into the element.");
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not send keys to the element. Text: " + text, e);
        }
    }
    public void longPressAction(WebElement element){
        ((JavascriptExecutor) driver).executeScript("mobile: longClickGesture",
                ImmutableMap.of("elementId",((RemoteWebElement)element).getId(),
                "duration",2000));
    }

    public void swipeAction(WebElement element, String direction){
        ((JavascriptExecutor) driver).executeScript("mobile: swipeGesture", ImmutableMap.of(
                "elementId", ((RemoteWebElement)element).getId(),
                "direction",direction,
                "percent",0.75
        ));
    }

    public void scrollToText(String text){
        driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector()).scrollIntoView(text(\""+text+"\"));"));

    }

    public void dragAndDropAction(WebElement element, int endX, int endY) {
        ((JavascriptExecutor) driver).executeScript("mobile: dragGesture", ImmutableMap.of(
                "elementId", ((RemoteWebElement)element).getId(),
                "endX", endX, // X coordinate to drop the element at
                "endY", endY, // Y coordinate to drop the element at
                "speed", 500 // Speed of the gesture in pixels/second (optional)
        ));
    }

    public void scrollToEndAction(){
        boolean canScrollMore;
        do{
            canScrollMore = (Boolean) ((JavascriptExecutor) driver).executeScript("mobile: scrollGesture", ImmutableMap.of(
                    "left",100,"top",300,"width",200,"height",300,
                    "direction","down",
                    "percent",3.0
            ));
        }while(canScrollMore);
    }

    public void scrollToEndActionUpdated() {
        // Cast the driver once outside the loop for cleaner code (Fixes potential warning)
        JavascriptExecutor js = (JavascriptExecutor) driver;
        boolean canScrollMore;

        // 1. Get the coordinates of the entire screen to scroll the full view
        int screenHeight = driver.manage().window().getSize().getHeight();
        int screenWidth = driver.manage().window().getSize().getWidth();

        // Define the area to scroll (e.g., center 50% of the screen)
        int startX = screenWidth / 2;
        int startY = screenHeight * 3 / 4; // Start scroll 75% down the screen
        int endY = screenHeight / 4;       // End scroll 25% up the screen (to scroll down)

        do {
            // 2. Execute the scroll gesture using the correct coordinates and direction
            // Note: We use executeScript, but the preferred is mobile: scrollGesture or flingGesture
            canScrollMore = (Boolean) js.executeScript("mobile: scrollGesture", ImmutableMap.of(
                    "left", startX,
                    "top", endY, // Define the area where the scroll happens (e.g., top half of screen)
                    "width", screenWidth / 2,
                    "height", screenHeight / 2,
                    "direction", "down", // Scroll content down (by swiping UP)
                    "percent", 0.75 // Scroll 75% of the defined area
            ));
        } while (canScrollMore);

        System.out.println("SUCCESS: Scrolled to the end of the screen.");
    }
    /**
     * Accepts/clicks the positive button on an Android Alert Dialog (e.g., "OK", "Accept", "Allow").
     */
    public void acceptAlert() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            // Try multiple common locators for positive buttons
            By[] positiveButtonLocators = {
                    By.id("android:id/button1"),  // Standard Android positive button
                    By.xpath("//android.widget.Button[@text='OK']"),
                    By.xpath("//android.widget.Button[@text='Allow']"),
                    By.xpath("//android.widget.Button[@text='Accept']"),
                    By.xpath("//android.widget.Button[@text='Yes']"),
                    By.xpath("//android.widget.Button[@text='Continue']")
            };

            for (By locator : positiveButtonLocators) {
                try {
                    WebElement button = wait.until(ExpectedConditions.elementToBeClickable(locator));
                    assert button != null;
                    button.click();
                    System.out.println("SUCCESS: Accepted alert dialog.");
                    return;
                } catch (TimeoutException e) {
                    // Try next locator
                }
            }

            throw new RuntimeException("FAIL: Could not find positive button on alert dialog.");

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not accept alert dialog.", e);
        }
    }

    /**
     * Dismisses/clicks the negative button on an Android Alert Dialog (e.g., "Cancel", "Reject", "Deny").
     */
    public void dismissAlert() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            // Try multiple common locators for negative buttons
            By[] negativeButtonLocators = {
                    By.id("android:id/button2"),  // Standard Android negative button
                    By.xpath("//android.widget.Button[@text='Cancel']"),
                    By.xpath("//android.widget.Button[@text='Deny']"),
                    By.xpath("//android.widget.Button[@text='Reject']"),
                    By.xpath("//android.widget.Button[@text='No']"),
                    By.xpath("//android.widget.Button[@text='Dismiss']")
            };

            for (By locator : negativeButtonLocators) {
                try {
                    WebElement button = wait.until(ExpectedConditions.elementToBeClickable(locator));
                    assert button != null;
                    button.click();
                    System.out.println("SUCCESS: Dismissed alert dialog.");
                    return;
                } catch (TimeoutException e) {
                    // Try next locator
                }
            }

            throw new RuntimeException("FAIL: Could not find negative button on alert dialog.");

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not dismiss alert dialog.", e);
        }
    }

    /**
     * Clicks a button on an alert dialog by its exact text.
     * @param buttonText The exact text of the button to click (e.g., "OK", "Cancel", "Allow").
     */
    public void clickAlertButton(String buttonText) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            By buttonLocator = By.xpath("//android.widget.Button[@text='" + buttonText + "']");

            WebElement button = wait.until(ExpectedConditions.elementToBeClickable(buttonLocator));
            assert button != null;
            button.click();
            System.out.println("SUCCESS: Clicked alert button with text: '" + buttonText + "'");

        } catch (TimeoutException e) {
            throw new RuntimeException("FAIL: Alert button with text '" + buttonText + "' not found within timeout.", e);
        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not click alert button with text: '" + buttonText + "'", e);
        }
    }

    /**
     * Checks if an alert dialog is currently displayed.
     * @param timeoutInSeconds Maximum time to wait for the alert.
     * @return true if alert is displayed, false otherwise.
     */
    public boolean isAlertDisplayed(int timeoutInSeconds) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(timeoutInSeconds));

            By[] alertLocators = {
                    By.id("android:id/alertTitle"),
                    By.id("android:id/message"),
                    By.className("android.app.AlertDialog")
            };

            for (By locator : alertLocators) {
                try {
                    wait.until(ExpectedConditions.presenceOfElementLocated(locator));
                    System.out.println("SUCCESS: Alert dialog is displayed.");
                    return true;
                } catch (TimeoutException e) {
                    // Try next locator
                }
            }

            System.out.println("INFO: Alert dialog is not displayed.");
            return false;

        } catch (Exception e) {
            System.out.println("INFO: Alert dialog is not displayed.");
            return false;
        }
    }

    /**
     * Gets the text/title from an alert dialog.
     * @return The alert message or title text.
     */
    public String getAlertText() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            By[] textLocators = {
                    By.id("android:id/alertTitle"),
                    By.id("android:id/message"),
                    By.className("android.widget.TextView")
            };

            for (By locator : textLocators) {
                try {
                    WebElement textElement = wait.until(ExpectedConditions.presenceOfElementLocated(locator));
                    String text = textElement.getText();
                    if (!text.isEmpty()) {
                        System.out.println("SUCCESS: Retrieved alert text: '" + text + "'");
                        return text;
                    }
                } catch (TimeoutException e) {
                    // Try next locator
                }
            }

            throw new RuntimeException("FAIL: Could not retrieve text from alert dialog.");

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not get alert text.", e);
        }
    }

    /**
     * Handles Android system permission pop-ups (e.g., Location, Camera, Storage).
     * @param action "allow" to grant permission, "deny" to reject.
     */
    public void handlePermissionPopup(String action) {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));
            By buttonLocator;

            if (action.equalsIgnoreCase("allow")) {
                // Try different permission allow button IDs for different Android versions
                By[] allowLocators = {
                        By.id("com.android.permissioncontroller:id/permission_allow_button"),
                        By.id("com.android.permissioncontroller:id/permission_allow_foreground_only_button"),
                        By.id("com.android.packageinstaller:id/permission_allow_button"),
                        By.xpath("//android.widget.Button[@text='Allow']"),
                        By.xpath("//android.widget.Button[contains(@text, 'Allow')]")
                };

                for (By locator : allowLocators) {
                    try {
                        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(locator));
                        assert button != null;
                        button.click();
                        System.out.println("SUCCESS: Allowed permission.");
                        return;
                    } catch (TimeoutException e) {
                        // Try next locator
                    }
                }

            } else if (action.equalsIgnoreCase("deny")) {
                // Try different permission deny button IDs
                By[] denyLocators = {
                        By.id("com.android.permissioncontroller:id/permission_deny_button"),
                        By.id("com.android.packageinstaller:id/permission_deny_button"),
                        By.xpath("//android.widget.Button[@text='Deny']"),
                        By.xpath("//android.widget.Button[contains(@text, 'Deny')]")
                };

                for (By locator : denyLocators) {
                    try {
                        WebElement button = wait.until(ExpectedConditions.elementToBeClickable(locator));
                        assert button != null;
                        button.click();
                        System.out.println("SUCCESS: Denied permission.");
                        return;
                    } catch (TimeoutException e) {
                        // Try next locator
                    }
                }
            }

            throw new RuntimeException("FAIL: Could not " + action + " permission popup.");

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not handle permission popup with action: " + action, e);
        }
    }

    /**
     * Handles "While using the app" permission option (Android 10+).
     */
    public void allowPermissionWhileUsingApp() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(10));

            By[] whileUsingLocators = {
                    By.id("com.android.permissioncontroller:id/permission_allow_foreground_only_button"),
                    By.xpath("//android.widget.Button[contains(@text, 'While using')]"),
                    By.xpath("//android.widget.Button[contains(@text, 'Only this time')]")
            };

            for (By locator : whileUsingLocators) {
                try {
                    WebElement button = wait.until(ExpectedConditions.elementToBeClickable(locator));
                    assert button != null;
                    button.click();
                    System.out.println("SUCCESS: Allowed permission while using app.");
                    return;
                } catch (TimeoutException e) {
                    // Try next locator
                }
            }

            throw new RuntimeException("FAIL: Could not find 'While using app' permission button.");

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not allow permission while using app.", e);
        }
    }

    /**
     * Dismisses Android notification by swiping it away.
     * @param notificationText Partial text of the notification to dismiss.
     */
    public void dismissNotification(String notificationText) {
        try {
            // Open notification shade first
            openNotificationShade();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            By notificationLocator = By.xpath("//android.widget.TextView[contains(@text, '" + notificationText + "')]");

            WebElement notification = wait.until(ExpectedConditions.presenceOfElementLocated(notificationLocator));

            // Swipe left to dismiss
            swipeOnElement(notification, "LEFT");
            System.out.println("SUCCESS: Dismissed notification containing text: '" + notificationText + "'");

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not dismiss notification with text: '" + notificationText + "'", e);
        } finally {
            goBack(); // Close notification shade
        }
    }

    /**
     * Opens the Android notification shade by swiping down from the top.
     */
    public void openNotificationShade() {
        try {
            Dimension size = driver.manage().window().getSize();
            int startX = size.width / 2;
            int startY = 0;
            int endY = size.height / 2;

            swipe(startX, startY, startX, endY);
            System.out.println("SUCCESS: Opened notification shade.");
            waitFor(1); // Wait for animation

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not open notification shade.", e);
        }
    }

    /**
     * Clicks on a notification with specific text.
     * @param notificationText Partial text of the notification to click.
     */
    public void clickNotification(String notificationText) {
        try {
            openNotificationShade();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));
            By notificationLocator = By.xpath("//android.widget.TextView[contains(@text, '" + notificationText + "')]");

            WebElement notification = wait.until(ExpectedConditions.elementToBeClickable(notificationLocator));
            assert notification != null;
            notification.click();
            System.out.println("SUCCESS: Clicked notification containing text: '" + notificationText + "'");

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not click notification with text: '" + notificationText + "'", e);
        }
    }

    /**
     * Clears all notifications from the notification shade.
     */
    public void clearAllNotifications() {
        try {
            openNotificationShade();

            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(5));

            By[] clearAllLocators = {
                    By.xpath("//android.widget.Button[@content-desc='Clear all notifications.']"),
                    By.xpath("//android.widget.TextView[@text='Clear all']"),
                    By.id("com.android.systemui:id/dismiss_text")
            };

            for (By locator : clearAllLocators) {
                try {
                    WebElement clearButton = wait.until(ExpectedConditions.elementToBeClickable(locator));
                    assert clearButton != null;
                    clearButton.click();
                    System.out.println("SUCCESS: Cleared all notifications.");
                    return;
                } catch (TimeoutException e) {
                    // Try next locator
                }
            }

            System.out.println("INFO: No 'Clear all' button found or no notifications to clear.");

        } catch (Exception e) {
            throw new RuntimeException("FAIL: Could not clear all notifications.", e);
        } finally {
            goBack(); // Close notification shade
        }
    }
}

