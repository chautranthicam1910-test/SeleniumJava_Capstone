package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.constants.TestData;
import com.automation.flows.LoginFlow;
import com.automation.pages.LogoutPage;
import com.automation.pages.NavigationBar;
import com.automation.utils.AssertUtils;
import com.automation.utils.TestContext;
import org.testng.annotations.Test;

public class LogoutTest extends BaseTest {
    private final NavigationBar navigationBar = new NavigationBar();
    private final LoginFlow loginFlow = new LoginFlow();
    private final LogoutPage logoutPage = new LogoutPage();


    @Test(description = "Logout_03: Logout successfully")
    public void logoutSuccessfully() {

        String username = (TestContext.registeredUsername != null) ?
                TestContext.registeredUsername : TestData.VALID_USERNAME;
        String password = (TestContext.registeredPassword != null) ?
                TestContext.registeredPassword : TestData.VALID_PASSWORD;

        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(username, password);

        navigationBar.clickLogout();
        logoutPage.clickConfirmLogout();
        AssertUtils.assertEquals(logoutPage.getLogoutSuccessMessage(), "Đã đăng xuất");
    }
}
