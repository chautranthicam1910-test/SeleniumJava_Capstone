package com.automation.pages;

import com.automation.core.BasePage;
import io.qameta.allure.Step;
import org.openqa.selenium.By;

public class LogoutPage extends BasePage {

    private final By btnConfirmLogout = By.xpath("//button[contains(text(),'Đồng ý')]");
    private final By btnCancelLogout = By.xpath("//button[contains(text(),'Hủy')]");
    private final By lblLogoutConfirmPopupMessage = By.xpath("//div[@id='swal2-content' and contains(text(),'Bạn có chắc chắn muốn đăng xuất?')]");

    private final By lblLogoutSuccess = By.xpath("//h2[@id='swal2-title' and text()='Đã đăng xuất']");
    private final By lblLogoutConfirmPopupTitle = By.id("swal2-title");

    @Step("Click Confirm Logout")
    public void clickConfirmLogout() {
        click(btnConfirmLogout);
    }

    @Step("Click Cancel Logout")
    public void clickCancelLogout() {
        click(btnCancelLogout);
    }

    @Step("Get Logout Confirm Popup Message")
    public String getLogoutConfirmPopupMessage() {
        return getText(lblLogoutConfirmPopupMessage);
    }

    @Step("Get Logout Success Message")
    public String getLogoutSuccessMessage() {
        return getText(lblLogoutSuccess);
    }

}
