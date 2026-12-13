package com.automation.pages;

import com.automation.core.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;
import java.util.List;

public class AccountPage extends BasePage {
    private final By lblAccountSetting = By.xpath("//h1[contains(text(),'Cài đặt tài khoản chung')]"); // Replace with the actual locator
    private final By txtUsername = By.id("taiKhoan"); // Replace with the actual locator
    private final By txtEmail = By.id("email"); // Replace with the actual locator
    private final By txtPhoneNumber = By.id("soDt"); // Replace with the actual locator
    private final By txtPassword = By.id("matKhau");
    private final By ddlUserType = By.id("outlined-age-native-simple");
    private final By btnTogglePassword = By.xpath("//span[@class='MuiIconButton-label']//*[name()='svg']");
    private final By txtFullName = By.id("hoTen"); // Replace with the actual locator
    private final By btnUpdateAccount = By.xpath("//button[contains(@class, 'MuiButton-containedPrimary') and .//span[text()='Cập Nhật']]");
    private final By lblUpdateSuccessMessage = By.id("swal2-title");


    private final By lblBookingHistory = By.xpath("//h1[contains(text(),'Lịch sử đặt vé')]");


    @Step("Get username value")
    public String getUsernameValue() {
        return getAttribute(txtUsername, "value");
    }

    @Step("Get email value")
    public String getEmailValue() {
        return getAttribute(txtEmail, "value");
    }

    @Step("Get phone number value")
    public String getPhoneNumberValue() {
        return getAttribute(txtPhoneNumber, "value");
    }

    @Step("Get full name value")
    public String getFullNameValue() {
        return getAttribute(txtFullName, "value");
    }

    @Step("Get user type value")
    public String getUserTypeValue() {
        return getAttribute(ddlUserType, "value");
    }

    @Step("Get password value")
    public String getPasswordValue() {
        return getAttribute(txtPassword, "value");
    }

    @Step("Get update success message")
    public String getUpdateSuccessMessage() {
        return getText(lblUpdateSuccessMessage);
    }

    @Step("Get booking history")
    public String getBookingHistory() {
        return getText(lblBookingHistory);
    }

    @Step("Verify account setting is displayed")
    public boolean isAccountSettingDisplayed() {
        return isDisplayed(lblAccountSetting);
    }

    @Step("Verify booking history is displayed")
    public boolean isBookingHistoryDisplayed() {
        return isDisplayed(lblBookingHistory);
    }

    @Step("Enter full name: ")
    public void enterFullName(String fullName) {
        clearAndType(txtFullName, fullName);
    }

    @Step("Enter email: ")
    public void enterEmail(String email) {
        clearAndType(txtEmail, email);
    }

    @Step("Enter phone number: ")
    public void enterPhoneNumber(String phone) {
        clearAndType(txtPhoneNumber, phone);
    }

    @Step("Enter password")
    public void enterPassword(String password) {
        clearAndType(txtPassword, password);
    }

    @Step("Click toggle show/hide password")
    public void clickTogglePassword() {
        click(btnTogglePassword);
    }

    @Step("Select user role: ")
    public void selectUserRole(String roleName) {
        // Vì đây là dropdown của Material-UI (thẻ div chứ không phải thẻ select chuẩn) nên cần click mở rồi chọn li
        click(ddlUserType);
        By roleOption = By.xpath("//li[normalize-space()='" + roleName + "']");
        click(roleOption);
    }

    @Step("Click 'Cập Nhật' button")
    public void clickUpdateButton() {
        click(btnUpdateAccount);
    }

    @Step("Verify username field is disabled")
    public boolean isUsernameDisabled() {
        return getAttribute(txtUsername, "disabled") != null;
    }

    @Step("Verify email field is disabled")
    public boolean isEmailDisabled() {
        return getAttribute(txtEmail, "disabled") != null;
    }


    //Booking history
    public boolean isBookingHistoryDisplayed(String bookingDate, String movieName, String bookingPrice, String cinemaBranch, String bookingTheaterAndSeat) {
        scrollToElement(lblBookingHistory);

        By ticketXpath = By.xpath(String.format(
            "//div[contains(@class, 'MuiGrid-grid-md-6') " +
                    "and contains(., 'Ngày đặt: %s') " +
                    "and contains(., 'Tên phim: %s') " +
                    "and contains(., 'Giá vé: %s') " +
                    "and contains(., '%s') " +
                    "and contains(., '%s')]",
            bookingDate, movieName, bookingPrice, cinemaBranch, bookingTheaterAndSeat
        ));

        try {
            return isDisplayed(ticketXpath);
        } catch (Exception e) {
            return false;
        }
    }

    @Step("Verify booking history contains booked tickets for movie: {movieName}, seats: {seatNumbers}")
    public boolean isBookingHistoryDisplayed(String bookingDate, String movieName, String cinemaBranch, String room, List<String> seatNumbers) {
        scrollToElement(lblBookingHistory);

        for (String seat : seatNumbers) {
            // Bỏ số 0 ở đầu nếu web hiển thị "Ghế số:5" thay vì "Ghế số:05" (hoặc giữ nguyên tùy web)
            String formattedSeat = String.valueOf(Integer.parseInt(seat));

            By ticketItem = By.xpath(String.format(
                    "//div[contains(@class, 'MuiGrid-grid-md-6')" +
                            " and contains(., 'Ngày đặt: %s')" +
                            " and contains(., 'Tên phim: %s')" +
                            " and contains(., '%s')" +
                            " and contains(., '%s')" +
                            " and (contains(., 'Ghế số:%s') or contains(., 'Ghế số:%s'))]",
                    bookingDate, movieName, cinemaBranch, room, seat, formattedSeat
            ));

            if (!isDisplayed(ticketItem)) {
                return false;
            }
        }
        return true;
    }


}
