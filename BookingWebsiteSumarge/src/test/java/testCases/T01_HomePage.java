package testCases;

import io.github.bonigarcia.wdm.WebDriverManager;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;
import pages.P01_HomePage;
import utilities.ExcelUtils;

import java.io.IOException;
import java.time.Duration;
import java.util.List;

import static org.openqa.selenium.By.cssSelector;


public class T01_HomePage {
    P01_HomePage Hlocs = new P01_HomePage();
    public static ChromeDriver driver ;
    //
    public WebDriverWait wait;
    public SoftAssert softAssert;

    public String location;
    public String checkInDate;
    public String checkOutDate;
    public String hotelName;

    @BeforeClass
    public void setup() {
        WebDriverManager.chromedriver().setup();
        ChromeOptions options = new ChromeOptions();
        options.addArguments("--start-maximized", "--disable-notifications");
        driver = new ChromeDriver(options);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void handlePopup() {
        try {
            wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//div[@class=\"a4ac75716e f546354b44 fab9d44163 cc045b173b\"]//parent::h2//parent::div//parent::div//parent::div//button"))).click();
        } catch (Exception e) {
            System.out.println("close popup successfully");
        }
        try {
            By cookieConsentButton = By.id("onetrust-accept-btn-handler");
            wait.until(ExpectedConditions.visibilityOfElementLocated(cookieConsentButton)).click();
        } catch (Exception e) {
            System.out.println("No cookie consent popup appeared.");
        }
    }

    private String convertDateForLocator(String date) {
        String[] parts = date.split("-");

        String day = parts[0];
        String month = parts[1];
        String year =  parts[2]; // إضافة "20" للسنة
        String monthNumber = "01";

        switch (month.toLowerCase()) {
            case "jan": monthNumber = "01"; break;
            case "feb": monthNumber = "02"; break;
            case "mar": monthNumber = "03"; break;
            case "apr": monthNumber = "04"; break;
            case "may": monthNumber = "05"; break;
            case "jun": monthNumber = "06"; break;
            case "jul": monthNumber = "07"; break;
            case "aug": monthNumber = "08"; break;
            case "sep": monthNumber = "09"; break;
            case "oct": monthNumber = "10"; break;
            case "nov": monthNumber = "11"; break;
            case "dec": monthNumber = "12"; break;
        }
        if (day.length() == 1) {day = " " + day;}
        return year + "-" + monthNumber + "-" + day;
    }

    @DataProvider(name = "bookingData")
    public Object[][] getBookingData() throws IOException {
        return ExcelUtils.readExcelData("./src/main/resources/TestData.xlsx", "bookingData");
    }

    @Test(dataProvider = "bookingData")
    public void testBookingScenario(String location, String checkInDate, String checkOutDate) {
        this.location = location;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.hotelName = "Tolip Hotel Alexandria";

        driver.get("https://www.booking.com");
        handlePopup();

        //Searching by location.
        wait.until(ExpectedConditions.visibilityOfElementLocated(cssSelector("input[name=\"ss\"]"))).sendKeys(location);

        //Clicked on calender button
        wait.until(ExpectedConditions.elementToBeClickable(cssSelector("span[data-testid=\"date-display-field-start\"]"))).click();

        //Clicked next month button
        Hlocs.nextMonth().click();

        // Determine th dates
        String convertedCheckInDate = convertDateForLocator(checkInDate);
        String convertedCheckOutDate = convertDateForLocator(checkOutDate);

        String targetMonth = "October 2025";
        By calendarHeader = By.xpath("//h3[@class=\"e7addce19e af236b7586\"]//parent::div//parent::div//div[2]//h3");
        By nextMonthButton = By.xpath("//span[@data-date=\\\"2025-09-01\\\"]//parent::td//parent::tr//parent::tbody//parent::table//parent::div//parent::div//parent::div//button//span");

        while (true) {
            WebElement header = wait.until(ExpectedConditions.visibilityOfElementLocated(calendarHeader));
            if (header.getText().equals(targetMonth)) {
                break;
            } else {
                wait.until(ExpectedConditions.elementToBeClickable(nextMonthButton)).click();
            }
        }

        //Days form 1 to 14 october 2025
        String checkInDateLocator = String.format("//button[@id=\"calendar-searchboxdatepicker-tab-trigger\"]//parent::li//parent::ul//parent::div//parent::nav//div[2]//div//div//div//div[2]//table//tbody//tr//td[3]//span", convertedCheckInDate.substring(8));
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(checkInDateLocator))).click();

        String checkOutDateLocator = String.format("//button[@id=\"calendar-searchboxdatepicker-tab-trigger\"]//parent::li//parent::ul//parent::div//parent::nav//div[2]//div//div//div//div[2]//table//tbody//tr[3]//td[2]//span", convertedCheckOutDate.substring(8));
        wait.until(ExpectedConditions.elementToBeClickable(By.xpath(checkOutDateLocator))).click();

        wait.until(ExpectedConditions.elementToBeClickable(cssSelector("button[type='submit']"))).click();

        T02_SearchingResultPage searchResultsPage = new T02_SearchingResultPage(driver);
        searchResultsPage.selectTolipHotel(hotelName, checkInDate, checkOutDate);

        T03_ReservationPage reservationPage = new T03_ReservationPage(driver);
        reservationPage.completReservationSteps(hotelName);
    }

    @AfterClass
    public void teardown() {
        if (driver != null) {
            driver.quit();
        }
    }
}
