
package reporting;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentManager {
    private static ExtentReports extent;

    public static synchronized ExtentReports getInstance() {
        if (extent == null) {
            ExtentSparkReporter spark = new ExtentSparkReporter("reports/extent/irctc-report.html");
            spark.config().setDocumentTitle("IRCTC Automation Report");
            spark.config().setReportName("IRCTC Search Flow");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
        return extent;
    }
}
