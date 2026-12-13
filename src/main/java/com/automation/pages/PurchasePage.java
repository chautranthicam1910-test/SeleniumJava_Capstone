package com.automation.pages;

import com.automation.constants.TestData;
import com.automation.core.BasePage;
import com.automation.core.DriverManager;
import com.automation.utils.ConfigReader;
import com.automation.utils.LogUtils;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.Color;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.*;

public class PurchasePage extends BasePage {

    private final By btnConfirmPurchase = By.xpath("//span[contains(text(),'ĐẶT VÉ')]");
    //private final By optSeat = By.xpath("//button[not(@disabled)]");
    private final By totalPrice = By.xpath("//h3[normalize-space()='Cụm Rạp:']/parent::div/preceding-sibling::div[1]/p");
    private final By selectedSeats = By.xpath("//h3[normalize-space()='Chọn:']/following-sibling::h3/span");
    private final By selectedSeatsLocator = By.xpath("//button[contains(@class, 'jss554')]");
    private final By optSeat = By.xpath("//p[normalize-space()='Đã đặt']/parent::div/parent::div/preceding-sibling::div[1]//button[not(@disabled)]");

    private final Map<String, Long> selectedSeatPrices = new LinkedHashMap<>();




    private record SeatOption(String number, long price) {
    }

    private By seatLocator(String number) {
        return By.xpath(
                "//p[normalize-space()='Đã đặt']/parent::div/parent::div"
                        + "/preceding-sibling::div[1]"
                        + "//button[normalize-space()='" + number + "']"
        );
    }
    private long getSeatPriceBeforeSelection(WebElement seat) {
        String color = Color.fromString(
                seat.getCssValue("background-color")
        ).asHex();

        return switch (color) {
            case "#e9e9e9" -> TestData.PRICE_REGULAR;
            case "#ffa500" -> TestData.PRICE_VIP;
            default -> throw new IllegalStateException(
                    "Unsupported seat color: " + color
                            + ", seat: " + seat.getText()
            );
        };
    }

    private By summaryValue(String label) {
        return By.xpath("//h3[normalize-space()='" + label + "']/following-sibling::h3");
    }

    private By getmovieName(String movieName ) {
        return By.xpath("//h3[normalize-space()='" + movieName + "']");
    }

    @Step("Verify Purchase page is displayed")
    public boolean isPurchasePageDisplayed() {
        return isDisplayed(btnConfirmPurchase) && DriverManager.getDriver().getCurrentUrl().contains("/purchase/");

    }

    @Step("Verify movie name is displayed: {movieName}")
    public boolean isMovieNameDisplayed(String movieName) {
        return isDisplayed(getmovieName(movieName));
    }

    @Step("Select {seatCount} random available seats")
    public List<String> selectAvailableSeats(int seatCount) {
        if (seatCount <= 0) {
            throw new IllegalArgumentException("Seat count must be greater than zero");
        }

        if (getSelectedSeatCount() != 0) {
            throw new IllegalStateException(
                    "This method requires no seats to be selected beforehand"
            );
        }

        selectedSeatPrices.clear();

        WebDriverWait wait = new WebDriverWait(
                DriverManager.getDriver(),
                Duration.ofSeconds(Integer.parseInt(ConfigReader.get("timeout")))
        );

        List<SeatOption> options = wait.until(driver -> {
            List<SeatOption> candidates = new ArrayList<>();

            for (WebElement seat : driver.findElements(optSeat)) {
                String number = seat.getText().trim();

                if (seat.isDisplayed() && seat.isEnabled()
                        && number.matches("\\d+")) {
                    candidates.add(
                            new SeatOption(number, getSeatPriceBeforeSelection(seat))
                    );
                }
            }

            // Return null so Selenium continues waiting for enough available seats.
            return candidates.size() >= seatCount ? candidates : null;
        });

        Collections.shuffle(options);
        List<String> selectedNumbers = new ArrayList<>();

        for (SeatOption option : options.subList(0, seatCount)) {
            WebElement seat = wait.until(
                    ExpectedConditions.elementToBeClickable(
                            seatLocator(option.number())
                    )
            );

            long price = getSeatPriceBeforeSelection(seat);
            if (price != option.price()) {
                throw new IllegalStateException(
                        "Seat type changed before selection: " + option.number()
                );
            }

            seat.click();

            wait.until(ExpectedConditions.textToBePresentInElementLocated(
                    summaryValue("Chọn:"), "Ghế " + option.number() + ","
            ));

            selectedNumbers.add(option.number());
            selectedSeatPrices.put(option.number(), price);

            LogUtils.stepLog(
                    "Selected seat: " + option.number()
                            + " | Expected price: " + price + "VND"
            );
        }

        return selectedNumbers;
    }

    @Step("Deselect all selected seats")
    public void deselectSeats() {
        if (selectedSeatPrices.isEmpty()) {
            throw new IllegalStateException(
                    "No selected seats recorded. Select seats first."
            );
        }

        if (getSelectedSeatCount() != selectedSeatPrices.size()) {
            throw new IllegalStateException(
                    "Selected seats on UI do not match recorded seats."
            );
        }

        WebDriverWait wait = new WebDriverWait(
                DriverManager.getDriver(),
                Duration.ofSeconds(Integer.parseInt(ConfigReader.get("timeout")))
        );

        // Copy keys because the map is updated after each deselection.
        List<String> seatNumbers = new ArrayList<>(selectedSeatPrices.keySet());

        for (String number : seatNumbers) {
            WebElement seat = DriverManager.getDriver().findElement(
                    seatLocator(number)
            );

            String color = Color.fromString(
                    seat.getCssValue("background-color")
            ).asHex();

            if (!"#008000".equals(color)) {
                throw new IllegalStateException(
                        "Seat is not marked as selected: " + number
                );
            }

            ((JavascriptExecutor) DriverManager.getDriver()).executeScript(
                    "arguments[0].scrollIntoView({block: 'center'});",
                    seat
            );

            wait.until(
                    ExpectedConditions.elementToBeClickable(seatLocator(number))
            ).click();

            // Wait until this seat is removed from the selected-seat summary.
            wait.until(driver -> driver.findElements(selectedSeats).stream()
                    .noneMatch(element ->
                            element.getText().trim().equals("Ghế " + number + ",")
                    ));

            selectedSeatPrices.remove(number);

            LogUtils.stepLog("Deselected seat: " + number);
        }
    }

    @Step("Get purchase summary: {label}")
    public String getSummaryValue(String label) {
        return getText(summaryValue(label)).trim();
    }

    @Step("Calculate expected total from selected seat types")
    public long totalPriceAmount() {
        long total = 0;
        for (Long price : selectedSeatPrices.values()) {
            total += price;
        }
        LogUtils.stepLog("Expected total: " + total + "VND");
        return total;
    }

    @Step("Get total ticket price")
    public String getTotalPrice() {
        return getText(totalPrice).trim();
    }

    @Step("Valid price format: {price}")
    public static boolean isValidPriceFormat(String price) {
        return price.replaceAll("\\s+", "")
                .matches("\\d+VND");
    }

    @Step("Get price amount: {price}")
    public static long getPriceAmount(String price) {
        String normalizedPrice = price.replaceAll("\\s+", "");
        return Long.parseLong(normalizedPrice.replace("VND", ""));
    }

    @Step("Count selected seats")
    public int getSelectedSeatCount() {
        return DriverManager.getDriver().findElements(selectedSeats).size();
    }

    @Step("Verify selected seat: {seatNo}")
    public boolean isSeatSelected(List<String> seatNo) {
        for (String seat : seatNo) {
            By selectedSeat = By.xpath("//p[normalize-space()='Đã đặt']/parent::div/parent::div"
                    + "/preceding-sibling::div[1]//button[normalize-space()='" + seat + "']");
            String style = DriverManager.getDriver().findElement(selectedSeat).getDomAttribute("style");
            if (style == null || !style.contains("background-color: green")) {
                return false;
            }
        }
        return true;
    }

    @Step("Get selected seat numbers")
    public List<String> getSelectedSeatNumbersInDetail() {
        List<WebElement> selectedSeatElements = DriverManager.getDriver().findElements(selectedSeats);
        List<String> selectedSeatNumbers = new ArrayList<>();
        for (WebElement seatElement : selectedSeatElements) {
            selectedSeatNumbers.add(seatElement.getText().trim());
        }
        return selectedSeatNumbers;
    }


    //Booking
    private final By lblPopupTitle = By.id("swal2-title");
    private final By btnConfirmBookingPopup = By.xpath("//button[contains(text(),'Đồng ý')]");
    private final By btnUnderstand = By.xpath("//button[contains(text(),'Đã hiểu')]");

    @Step("Click confirm booking Popup")
    public void clickConfirmBookingPopup() {
        click(btnConfirmBookingPopup);
    }

    @Step("Get booking message")
    public String getBookingMessage() {
        return getText(lblPopupTitle).trim();
    }

    @Step("Click confirm purchase")
    public void clickConfirmPurchase() {
        click(btnConfirmPurchase);

    }

    @Step("Click 'Đã hiểu' button on alert")
    public void clickUnderstandButton() {
        click(btnUnderstand);
    }

    @Step("Verify seat is marked as selected: {seatNo}")
    public boolean areSeatsBooked(List<String> seatNumbers) {
        for (String number : seatNumbers) {
            By disabledSeat = By.xpath(
                    "//p[normalize-space()='Đã đặt']/parent::div/parent::div"
                            + "/preceding-sibling::div[1]"
                            + "//button[@disabled and normalize-space()='" + number + "']"
            );
            if (!isDisplayed(disabledSeat)) {
                return false;
            }
        }
        return true;
    }


    // Booking summary record
    public record BookingSummary(
            String movie,
            String cinema,
            String address,
            String room,
            String showtime
    ) {}

    @Step("Get booking summary details")
    public BookingSummary getBookingSummary() {
        return new BookingSummary(
                getSummaryValue("Tên Phim:"),
                getSummaryValue("Cụm Rạp:"),
                getSummaryValue("Địa chỉ:"),
                getSummaryValue("Rạp:"),
                getSummaryValue("Ngày giờ chiếu:")
        );
    }


}


