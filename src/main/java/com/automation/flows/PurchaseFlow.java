package com.automation.flows;

import com.automation.constants.TestData;
import com.automation.pages.HomePage;
import com.automation.pages.MovieDetailPage;
import com.automation.pages.NavigationBar;
import com.automation.pages.PurchasePage;
import io.qameta.allure.Step;

import java.util.List;

public class PurchaseFlow {
    private final NavigationBar navigationBar = new NavigationBar();
    private final LoginFlow loginFlow = new LoginFlow();
    private final HomePage homePage = new HomePage();
    private final MovieDetailPage movieDetailPage = new MovieDetailPage();
    private final PurchasePage purchasePage = new PurchasePage();

    @Step("Login and navigate to Purchase page via Movie Detail")
    public void goToPurchasePageViaMovieDetail(String movieName) {
        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);
        homePage.openMovieDetail(movieName);
        movieDetailPage.selectCinemaBrand();
        movieDetailPage.selectShowtime();
    }

    @Step("Login and navigate to Purchase page via Home Search")
    public void goToPurchasePageViaQuickSearch(String movieName, String cinemaBranch) {
        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);
        homePage.selectMovieFromDropdown(movieName);
        homePage.selectCinemaBranchFromDropdown(cinemaBranch);
        homePage.selectShowtimeFromDropdown();
        homePage.clickBuyTicket();
    }

    @Step("Login and navigate to Purchase page via Home Movie Card")
    public void goToPurchasePageViaMovieCard(String movieName) {
        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);
        homePage.clickBuyTicket(movieName);
        movieDetailPage.selectCinemaBrand();
        movieDetailPage.selectShowtime();
    }

    @Step("Login and navigate to Purchase page via Home Cinema Schedule")
    public void goToPurchasePageViaCinemaSchedule(String cinemaBrand, String cinemaBranch, String movieName) {
        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);
        homePage.selectCinemaBrand(cinemaBrand);
        homePage.selectCinemaBranch(cinemaBranch);
        homePage.clickFirstShowtime(movieName);
    }

    @Step("Select {seatCount} seats and confirm booking")
    public List<String> bookSeats(int seatCount) {
        List<String> selectedSeats = purchasePage.selectAvailableSeats(seatCount);
        purchasePage.clickConfirmPurchase();
        return selectedSeats;
    }
}
