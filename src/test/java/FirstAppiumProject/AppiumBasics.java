package FirstAppiumProject;
import com.google.common.collect.ImmutableMap;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.testng.annotations.Test;
import PageObjects.android.LoginPage;

public class AppiumBasics extends BaseTest_trial {
    @Test
    public void appiumtest() throws InterruptedException {

        LoginPage loginPage = new LoginPage(driver);
        loginPage.setNameField("Youssef");
        //Actual automation
        driver.findElement(By.xpath("//android.widget.Button[@resource-id=\"com.lambdatest.proverbial:id/color\"]")).click();
//        driver.findElement(By.id("com.lambdatest.proverbial:id/notification")).click();
//        String alertTitle = driver.findElement(By.id("com.android.permissioncontroller:id/permission_message")).getText();
//        Assert.assertEquals(alertTitle, "Allow Proverbial to0 send you notifications?");
        driver.findElement(By.id("com.lambdatest.proverbial:id/geoLocation")).click();
        Thread.sleep(5000);

        //scroll until you find an element with the required text
        //driver.findElement(AppiumBy.androidUIAutomator("new UiScrollable(new UiSelector()).scrollIntoView(text(\"write here the expected text\"));"));

        //if you just want to scroll up till the end
        boolean canScrollMore;
        do{
            canScrollMore = (Boolean) ((JavascriptExecutor) driver).executeScript("mobile: scrollGesture", ImmutableMap.of(
                    "left",100,"top",300,"width",200,"height",300,
                    "direction","down",
                    "percent",3.0));
        }while(canScrollMore);
    }
}
