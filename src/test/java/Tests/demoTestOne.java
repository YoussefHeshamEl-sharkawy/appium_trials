package Tests;

import TestUtils.BaseTest;
import Utils.AndroidActions;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;


//@Listeners(TestUtils.Listeners.class)  // ← Add this
public class demoTestOne extends BaseTest {
    @BeforeMethod
//    public void setUp()
//    {
//        Activity activity = new Activity("","");
//        ((JavascriptExecutor)driver).executeScript("mobile: startActivity", ImmutableMap.of("intent",""));
//    }
    @Test
    public void appiumtest() {
        // Initialize AndroidActions for helper methods
        AndroidActions actions = new AndroidActions(driver);
        // Use AndroidActions helper instead of Thread.sleep
        actions.waitFor(5);
        actions.pressHome();

    }
}

