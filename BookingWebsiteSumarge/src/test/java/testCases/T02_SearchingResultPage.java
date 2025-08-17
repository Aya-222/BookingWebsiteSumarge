package testCases;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

import java.time.Duration;
import java.util.List;
import java.util.Set;

public class T02_SearchingResultPage {
    private WebDriver driver;
    private WebDriverWait wait;

    private By hotelCards = By.cssSelector("div[data-testid='property-card']");
    private By nextButton = By.xpath("//div[@class=\"d3ef0e3593 c7bdc96a10\"]//div[115]//button");
    private By seeAvailabilityButton = By.xpath(".//a[@data-testid='availability-cta']");

    public T02_SearchingResultPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public void selectTolipHotel(String hotelName, String checkInDate, String checkOutDate) {
        String originalWindow = driver.getWindowHandle();

        boolean hotelFound = false;
        while (!hotelFound) {
            try {
                wait.until(ExpectedConditions.visibilityOfElementLocated(hotelCards));
                List<WebElement> hotels = driver.findElements(hotelCards);
                for (WebElement hotel : hotels) {
                    WebElement hotelTitle = hotel.findElement(By.cssSelector("div[data-testid='title']"));
                    if (hotelTitle.getText().contains(hotelName)) {
                        WebElement seeAvailabilityBtn = hotel.findElement(seeAvailabilityButton);
                        seeAvailabilityBtn.click();
                        hotelFound = true;
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Could not find hotel cards on current page.");
            }
            if (!hotelFound) {
                try {
                    WebElement nextButtonElement = wait.until(ExpectedConditions.elementToBeClickable(nextButton));
                    if (nextButtonElement.isEnabled()) {
                        nextButtonElement.click();
                    } else {
                        System.err.println("Hotel '" + hotelName + "' not found in search results.");
                        break;
                    }
                } catch (Exception e) {
                    System.err.println("Next page button not found or not clickable.");
                    break;
                }
            }

            wait.until(ExpectedConditions.numberOfWindowsToBe(2));
            Set<String> windowHandles = driver.getWindowHandles();
            for (String windowHandle : windowHandles) {
                if (!originalWindow.contentEquals(windowHandle)) {
                    driver.switchTo().window(windowHandle);
                    break;
                }
            }

            By checkInDateLabel = By.cssSelector("span[data-testid=\"date-display-field-start\"]");
            By checkOutDateLabel = By.cssSelector("span[data-testid=\"date-display-field-end\"]");
            String displayedCheckInDate = wait.until(ExpectedConditions.visibilityOfElementLocated(checkInDateLabel)).getText();
            String displayedCheckOutDate = wait.until(ExpectedConditions.visibilityOfElementLocated(checkOutDateLabel)).getText();

            SoftAssert Assert = new SoftAssert();
            Assert.assertEquals(displayedCheckInDate, checkInDate, "Check-in date on details page is incorrect!");
            Assert.assertEquals(displayedCheckOutDate, checkOutDate, "Check-out date on details page is incorrect!");
            System.out.println("Assertion 1 passed: Dates are correct on details page.");
        }
    }
}

