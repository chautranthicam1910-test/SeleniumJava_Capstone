package com.automation.pages;

import com.automation.constants.TestData;
import com.automation.core.BasePage;
import com.automation.core.DriverManager;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class MovieDetailPage extends BasePage {

    private By getmovieTitle(String movieTitle ) {
        return By.xpath("//h1[contains(text(), '" + movieTitle + "')]");
    }

    private final By btnBuyTicketDetail = By.xpath("//a[normalize-space()='Mua vé']");
    private final By slCinema = By.xpath("//img[@alt='"+ TestData.CINEMA_BRAND + "']");
    private final By slShowTime = By.xpath("//h3[normalize-space()='" + TestData.CINEMA_BRANCH + "']/parent::div/following-sibling::div");

    @Step("Verify Detail page is displayed")
    public boolean isDetailPageDisplayed() {
        return isDisplayed(btnBuyTicketDetail) && DriverManager.getDriver().getCurrentUrl().contains("/detail/");
    }

    @Step("Verify movie title is displayed correctly")
    public boolean isMovieTitleDisplayed(String expectedTitle) {
        String actualTitle = getText(getmovieTitle(expectedTitle));
        return actualTitle.equalsIgnoreCase(expectedTitle);
    }

    @Step("Select Cinema Brand")
    public void selectCinemaBrand() {
        click(slCinema);
    }

    @Step("Select showtime")
    public void selectShowtime() {
        click(slShowTime);
    }

}
