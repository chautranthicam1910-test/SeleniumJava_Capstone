package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.constants.TestData;
import com.automation.flows.LoginFlow;
import com.automation.flows.PurchaseFlow;
import com.automation.pages.*;
import com.automation.utils.AssertUtils;
import org.testng.annotations.Test;

import java.util.List;

public class PurchaseTest extends BaseTest {
    private final NavigationBar navigationBar = new NavigationBar();
    private final LoginFlow loginFlow = new LoginFlow();
    private final MovieDetailPage movieDetailPage = new MovieDetailPage();
    private final HomePage homePage = new HomePage();
    private final PurchasePage purchasePage = new PurchasePage();
    private final PurchaseFlow purchaseFlow = new PurchaseFlow();
    private final AccountPage accountPage = new AccountPage();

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

    //Booking

    // Perform booking
    private List<String> completeBookingAndVerify(int seatCount) {
        AssertUtils.assertTrue(purchasePage.isPurchasePageDisplayed(), "(False: Purchase page is not displayed)");
        List<String> selectedSeats = purchaseFlow.bookSeats(1);
        AssertUtils.assertEquals(purchasePage.getBookingMessage(), "Đặt vé thành công", "(False: Booking message mismatch)");
        purchasePage.clickConfirmBookingPopup();
        return selectedSeats;
    }

    // Verify booking history in Account page
    private void verifyBookingHistory(PurchasePage.BookingSummary summary, List<String> bookedSeats) {
        String todayDate = java.time.LocalDate.now()
                .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));

        navigationBar.clickAccount();
        AssertUtils.assertTrue(accountPage.isBookingHistoryDisplayed(), "(False: Booking history is not displayed)");
        AssertUtils.assertTrue(
                accountPage.isBookingHistoryDisplayed(todayDate, summary.movie(), summary.cinema(), summary.room(), bookedSeats),
                "(False: Booked tickets were not found in Booking History)"
        );
    }


    @Test(priority = 4, description = "TC_04: Book ticket successfully via Movie Detail")
    public void bookTicketViaMovieDetail() {
        purchaseFlow.goToPurchasePageViaMovieDetail(TestData.DEFAULT_MOVIE);
        PurchasePage.BookingSummary summary = purchasePage.getBookingSummary();
        List<String> bookedSeats = completeBookingAndVerify(1);
        verifyBookingHistory(summary, bookedSeats);
    }

    @Test(priority = 5, description = "TC_05: Book ticket successfully via HP Search")
    public void bookTicketViaSearch() {
        purchaseFlow.goToPurchasePageViaQuickSearch(TestData.DEFAULT_MOVIE, TestData.CINEMA_BRANCH);
        PurchasePage.BookingSummary summary = purchasePage.getBookingSummary();
        List<String> bookedSeats = completeBookingAndVerify(1);
        verifyBookingHistory(summary, bookedSeats);
    }

    @Test(priority = 6, description = "TC_06: Book ticket successfully via HP Movie Section")
    public void bookTicketViaMovieSection() {
        purchaseFlow.goToPurchasePageViaMovieCard(TestData.DEFAULT_MOVIE);
        PurchasePage.BookingSummary summary = purchasePage.getBookingSummary();
        List<String> bookedSeats = completeBookingAndVerify(1);
        verifyBookingHistory(summary, bookedSeats);
    }

    @Test(priority = 7, description = "TC_07: Book ticket successfully via HP Cinema Section")
    public void bookTicketViaCinemaSection() {
        purchaseFlow.goToPurchasePageViaCinemaSchedule(TestData.CINEMA_BRAND, TestData.CINEMA_BRANCH, TestData.DEFAULT_MOVIE);
        PurchasePage.BookingSummary summary = purchasePage.getBookingSummary();
        List<String> bookedSeats = completeBookingAndVerify(1);
        verifyBookingHistory(summary, bookedSeats);
    }


    @Test(priority = 8, description = "TC_08: Click 'Xác nhận' button without selecting any seat")
    public void confirmBookingWithoutSelectingSeat() {
        purchaseFlow.goToPurchasePageViaMovieDetail(TestData.DEFAULT_MOVIE);
        purchasePage.clickConfirmPurchase();
        AssertUtils.assertEquals(purchasePage.getBookingMessage(), "Bạn chưa chọn ghế", "(False: Booking error message mismatch)");
        purchasePage.clickUnderstandButton();

    }




}
