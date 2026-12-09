package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.constants.TestData;
import com.automation.flows.LoginFlow;
import com.automation.pages.HomePage;
import com.automation.pages.MovieDetailPage;
import com.automation.pages.NavigationBar;
import com.automation.pages.PurchasePage;
import com.automation.utils.AssertUtils;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.math.BigInteger;
import java.util.List;

public class PurchaseTest extends BaseTest {
    private final NavigationBar navigationBar = new NavigationBar();
    private final LoginFlow loginFlow = new LoginFlow();
    private final MovieDetailPage movieDetailPage = new MovieDetailPage();
    private final HomePage homePage = new HomePage();
    private final PurchasePage purchasePage = new PurchasePage();

    @Test(priority = 1, description = "TC_01: User select a seat")
    public void testSelectASeat() {
        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);
        homePage.openMovieDetail(TestData.DEFAULT_MOVIE);
        movieDetailPage.selectCinemaBrand();
        movieDetailPage.selectShowtime();

        AssertUtils.assertTrue(purchasePage.isPurchasePageDisplayed(), "Purchase page is not displayed");
        String movie = purchasePage.getSummaryValue("Tên Phim:");
        String cinema = purchasePage.getSummaryValue("Cụm Rạp:");
        String address = purchasePage.getSummaryValue("Địa chỉ:");
        String room = purchasePage.getSummaryValue("Rạp:");
        String showtime = purchasePage.getSummaryValue("Ngày giờ chiếu:");

        AssertUtils.assertEquals(movie, TestData.DEFAULT_MOVIE, "Incorrect movie");
        AssertUtils.assertEquals(cinema, TestData.CINEMA_BRANCH, "Incorrect cinema");
        AssertUtils.assertFalse(address.isBlank(), "Cinema address is empty");
        AssertUtils.assertFalse(room.isBlank(), "Screening room is empty");
        AssertUtils.assertFalse(showtime.isBlank(), "Showtime is empty");
        AssertUtils.assertEquals(purchasePage.getSelectedSeatCount(), 0, "A seat was already selected");
        AssertUtils.assertEquals(purchasePage.getTotalPrice().replaceAll("\\s+", ""), "0VND",
                "Total should be zero before selecting a seat");

        int seatsToSelect = 1;
        List<String> seatNo = purchasePage.selectAvailableSeats(seatsToSelect);
        AssertUtils.assertTrue(purchasePage.isSeatSelected(seatNo), "Selected seats are not marked as selected");
        AssertUtils.assertEquals(purchasePage.getSelectedSeatCount(), seatsToSelect, "Incorrect number of selected seats");

        String displayedPrice = purchasePage.getTotalPrice();

        AssertUtils.assertTrue(PurchasePage.isValidPriceFormat(displayedPrice), "Invalid total price format: " + displayedPrice);

        long expectedTotal = purchasePage.totalPriceAmount();
        long actualTotal = PurchasePage.getPriceAmount(displayedPrice);

        AssertUtils.assertEquals(actualTotal, expectedTotal, "Total price does not match the selected seat types");

        AssertUtils.assertEquals(purchasePage.getSummaryValue("Tên Phim:"), movie, "Movie changed");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Cụm Rạp:"), cinema, "Cinema changed");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Địa chỉ:"), address, "Address changed");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Rạp:"), room, "Room changed");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Ngày giờ chiếu:"), showtime, "Showtime changed");
    }

    @Test(priority = 2, description = "TC_02: User select multiple seats")
    public void testSelectMultipleSeats(){
        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);
        homePage.openMovieDetail(TestData.DEFAULT_MOVIE);
        movieDetailPage.selectCinemaBrand();
        movieDetailPage.selectShowtime();
        AssertUtils.assertTrue(purchasePage.isPurchasePageDisplayed(), "Purchase page is not displayed");
        String movie = purchasePage.getSummaryValue("Tên Phim:");
        String cinema = purchasePage.getSummaryValue("Cụm Rạp:");
        String address = purchasePage.getSummaryValue("Địa chỉ:");
        String room = purchasePage.getSummaryValue("Rạp:");
        String showtime = purchasePage.getSummaryValue("Ngày giờ chiếu:");
        int seatsToSelect = 3;
        List<String> seatNo = purchasePage.selectAvailableSeats(seatsToSelect);
        AssertUtils.assertTrue(purchasePage.isSeatSelected(seatNo), "Selected seats are not marked as selected");
        AssertUtils.assertEquals(purchasePage.getSelectedSeatCount(), seatsToSelect, "Incorrect number of selected seats");

        String displayedPrice = purchasePage.getTotalPrice();

        AssertUtils.assertTrue(PurchasePage.isValidPriceFormat(displayedPrice), "Invalid total price format: " + displayedPrice);

        long expectedTotal = purchasePage.totalPriceAmount();
        long actualTotal = PurchasePage.getPriceAmount(displayedPrice);

        AssertUtils.assertEquals(actualTotal, expectedTotal, "Total price does not match the selected seat types");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Tên Phim:"), movie, "Movie changed");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Cụm Rạp:"), cinema, "Cinema changed");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Địa chỉ:"), address, "Address changed");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Rạp:"), room, "Room changed");
        AssertUtils.assertEquals(purchasePage.getSummaryValue("Ngày giờ chiếu:"), showtime, "Showtime changed");
    }

    @Test(priority = 3, description = "TC_03: User deselect all the selected seat")
    public void testDeselectSeat() {
        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(TestData.VALID_USERNAME, TestData.VALID_PASSWORD);
        homePage.openMovieDetail(TestData.DEFAULT_MOVIE);
        movieDetailPage.selectCinemaBrand();
        movieDetailPage.selectShowtime();
        AssertUtils.assertTrue(purchasePage.isPurchasePageDisplayed(), "Purchase page is not displayed");
        int seatsToSelect = 2;
        List<String> seatNo = purchasePage.selectAvailableSeats(seatsToSelect);
        AssertUtils.assertTrue(purchasePage.isSeatSelected(seatNo), "Selected seats are not marked as selected");
        AssertUtils.assertEquals(purchasePage.getSelectedSeatCount(), seatsToSelect, "Incorrect number of selected seats");
        String displayedPrice = purchasePage.getTotalPrice();
        AssertUtils.assertTrue(purchasePage.isValidPriceFormat(displayedPrice), "Invalid total price format: " + displayedPrice);
        long expectedTotal = purchasePage.totalPriceAmount();
        long actualTotal = purchasePage.getPriceAmount(displayedPrice);
        AssertUtils.assertEquals(actualTotal, expectedTotal, "Total price does not match the selected seat types");

        purchasePage.deselectSeats();

        AssertUtils.assertEquals(purchasePage.getSelectedSeatCount(), 0, "Seats were not deselected");
        String displayedPriceAfterDeselect = purchasePage.getTotalPrice();
        AssertUtils.assertTrue(purchasePage.isValidPriceFormat(displayedPriceAfterDeselect), "Invalid total price format: " + displayedPriceAfterDeselect);
        long expectedTotalAfterDeselecting = purchasePage.totalPriceAmount();
        long actualTotalAfterDeselecting = purchasePage.getPriceAmount(displayedPriceAfterDeselect);
        AssertUtils.assertEquals(actualTotalAfterDeselecting, expectedTotalAfterDeselecting, "Total should be zero after deselecting seats");

    }

}
