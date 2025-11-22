package PageObjects.android;

import Utils.AndroidActions;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.pagefactory.AndroidFindBy;
import io.appium.java_client.pagefactory.AppiumFieldDecorator;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;

import java.util.List;

public class LoginPage extends AndroidActions {
    AndroidDriver driver;
    public LoginPage(AndroidDriver driver) {
        super(driver);
        this.driver = driver;
        PageFactory.initElements(new AppiumFieldDecorator(driver), this);
    }

    @AndroidFindBy(id="com.androidsample.generalstore:id/nameField")
    private WebElement nameField;
    @AndroidFindBy(id = "com.androidsample.generalstore:id/productPrice")
    private List<WebElement> allProductPrices;

    public void countAndValidateProducts() {
        int numberOfPrices = allProductPrices.size();
        System.out.println("Total number of products found: " + numberOfPrices);
        WebElement firstProductPrice = allProductPrices.get(0);
        String priceText = firstProductPrice.getText();
        System.out.println("The price of the first product is: " + priceText);
    }

    public void setNameField(String name){
        nameField.clear();
        nameField.sendKeys(name);
    }
}
