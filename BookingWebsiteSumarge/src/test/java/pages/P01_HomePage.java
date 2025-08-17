package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import testCases.T01_HomePage;

public class P01_HomePage {

    public WebElement nextMonth()
    {
        return T01_HomePage.driver.findElement(By.xpath("//span[@data-date=\"2025-09-01\"]//parent::td//parent::tr//parent::tbody//parent::table//parent::div//parent::div//parent::div//button//span//span"));
    }

}
