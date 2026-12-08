package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.constants.TestData;
import com.automation.flows.LoginFlow;
import com.automation.pages.AccountPage;
import com.automation.pages.NavigationBar;
import com.automation.utils.AssertUtils;
import com.automation.utils.TestContext;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AccountTest extends BaseTest {

    private final NavigationBar navigationBar = new NavigationBar();
    private final LoginFlow loginFlow = new LoginFlow();
    private final AccountPage accountPage = new AccountPage();

    private String currentUsername;
    private String currentPassword;

    @BeforeMethod
    public void setUpAccountTest() {
        currentUsername = (TestContext.registeredUsername != null) ?
                TestContext.registeredUsername : TestData.VALID_USERNAME;
        currentPassword = (TestContext.registeredPassword != null) ?
                TestContext.registeredPassword : TestData.VALID_PASSWORD;

        navigationBar.clickLogin();
        loginFlow.loginAsValidUser(currentUsername, currentPassword);
        navigationBar.clickAccount();
    }

    @Test(priority = 1, description = "Account_03: Verify user can't edit username")
    public void verifyUserCannotEditUsername() {

        String expectedUsername = (TestContext.registeredUsername != null) ?
                TestContext.registeredUsername : TestData.VALID_USERNAME;

        // Username field should be disabled (read-only)
        AssertUtils.assertTrue(accountPage.isUsernameDisabled(), "Username field should be disabled!");

        // Username field should display the correct username
        AssertUtils.assertEquals(accountPage.getUsernameValue(), expectedUsername);
    }

    @Test(priority = 2, description = "Account_02: Verify displaying username matches the logged-in user")
    public void verifyDisplayingUsername() {

        String expectedUsername = (TestContext.registeredUsername != null) ?
                TestContext.registeredUsername : TestData.VALID_USERNAME;

        // Username field should display the correct username
        AssertUtils.assertEquals(accountPage.getUsernameValue(), expectedUsername);
    }

    @Test(priority = 3, description = "Account_04: Verify user can't edit email")
    public void verifyUserCannotEditEmail() {
        // Email field should be disabled (read-only)
        AssertUtils.assertTrue(accountPage.isEmailDisabled(), "Email field should be disabled!");
    }

    @Test(priority = 4, description = "Account_05: Verify user can update phone number successfully")
    public void verifyUpdatePhoneNumberSuccessfully() {

        String newPhoneNumber = "0987654321"; // New phone number to update
        accountPage.enterPhoneNumber(newPhoneNumber);
        accountPage.clickUpdateButton();

        // Verify the success message after updating the phone number
        AssertUtils.assertEquals(accountPage.getUpdateSuccessMessage(), "Cập nhật thành công");
    }

    @Test(priority = 5, description = "Account_05: Verify user can update full name successfully")
    public void verifyUpdateFullNameSuccessfully() {

        String newFullName = "Full name"; // New full name to update
        accountPage.enterFullName(newFullName);
        accountPage.clickUpdateButton();

        // Verify the success message after updating the full name
        AssertUtils.assertEquals(accountPage.getUpdateSuccessMessage(), "Cập nhật thành công");
    }




}
