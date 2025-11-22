package TestUtils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.Properties;

public class BaseTest {

    public AndroidDriver driver;
    public AppiumDriverLocalService service;
    public static ExtentReports extent;
    public static ThreadLocal<ExtentTest> extentTest = new ThreadLocal<>();

    public AppiumDriverLocalService startAppiumService(String ipAddress, int portNumber){
        service = new AppiumServiceBuilder().withAppiumJS(new File("C:\\Users\\Youss\\AppData\\Roaming\\npm\\node_modules\\appium\\build\\lib\\main.js"))
                .withIPAddress(ipAddress).usingPort(portNumber).build();
        service.start();
        return service;
    }

    @BeforeClass
    public void ConfigureAppium() throws IOException, URISyntaxException {
        if (extent == null) {
            extent = extentReporterNG.getReporterObject();
        }
        Properties properties = new Properties();
        FileInputStream fis = new FileInputStream(System.getProperty("user.dir") + "\\src\\main\\resources\\data.properties");
        properties.load(fis);
        String ipAddress = System.getProperty("ipAddress")!=null ? System.getProperty("ipAddress") : properties.getProperty("ipAddress");
        //String ipAddress = properties.getProperty("ipAddress");
        String port = properties.getProperty("port");

        service =  startAppiumService(ipAddress,Integer.parseInt(port));
        UiAutomator2Options options = new UiAutomator2Options();
        options.setDeviceName(properties.getProperty("androidDeviceName"));
        options.setApp(System.getProperty("user.dir") + "\\src\\test\\java\\Resources\\General-Store.apk");
        driver = new AndroidDriver(service.getUrl(),options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(15));
    }

    @AfterClass
    public void TearDown(){
        driver.quit();
        service.stop();

    }

    public ExtentTest getTest() {
        return extentTest.get();
    }
}

