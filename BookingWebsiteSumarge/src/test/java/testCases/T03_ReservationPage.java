package testCases;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.asserts.SoftAssert;

import java.time.Duration;

public class T03_ReservationPage {
    private WebDriver driver;
    private WebDriverWait wait;
    private SoftAssert softAssert;

    private By roomSelect = By.xpath("//th[@class=\"hprt-table-header-cell hprt-table-header-rooms-number\"]//parent::tr//parent::thead//parent::table//tbody//td[4]//select");
    private By reserveButton = By.cssSelector("button[data-testid='cta-btn']");
    private By hotelNameInBox = By.cssSelector("div[data-testid='property-card-title']");

    public T03_ReservationPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        this.softAssert = new SoftAssert();

        String originalWindow = driver.getWindowHandle();
        for (String windowHandle : driver.getWindowHandles()) {
            if (!originalWindow.contentEquals(windowHandle)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }
    }

    public void completReservationSteps(String hotelName) {
        wait.until(ExpectedConditions.visibilityOfElementLocated(roomSelect));
        Select select = new Select(driver.findElement(roomSelect));
        select.selectByValue("1");
        wait.until(ExpectedConditions.elementToBeClickable(reserveButton)).click();

        String displayedHotelName = wait.until(ExpectedConditions.visibilityOfElementLocated(hotelNameInBox)).getText();
        softAssert.assertEquals(displayedHotelName, hotelName, "Hotel name on reservation page is incorrect!");
        System.out.println("Assertion 2 passed: Hotel name is correct on reservation page.");

        softAssert.assertAll();
    }
}