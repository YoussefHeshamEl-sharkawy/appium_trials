package TestUtils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class extentReporterNG { //Report config
    static ExtentReports extent;
    public static ExtentReports getReporterObject(){
        // 1. Sets where the HTML report will be saved
        String path = System.getProperty("user.dir")+"\\reports\\index.html";
        // 2. Creates the HTML reporter
        ExtentSparkReporter reporter = new ExtentSparkReporter(path);
        // 3. Configures the report appearance
        reporter.config().setReportName("Mobile Automation results");
        reporter.config().setDocumentTitle("Automation Results");
        // 4. Creates the main ExtentReports object
        extent = new ExtentReports();
        // 5. Attaches the HTML reporter to ExtentReports
        extent.attachReporter(reporter);
        // 6. Adds system information (shows in report)
        extent.setSystemInfo("Tester", "Youssef");
        return extent;
    }
}
