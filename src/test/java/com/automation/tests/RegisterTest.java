package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.dataProvider.DataProviderFactory;
import com.automation.pages.LoginPage;
import com.automation.pages.NavigationBar;
import com.automation.pages.RegisterPage;
import com.automation.utils.AssertUtils;
import com.automation.utils.ConfigReader;
import com.automation.utils.RandomDataUtils;
import com.automation.utils.TestContext;
import io.qameta.allure.Step;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import org.testng.asserts.SoftAssert;

public class RegisterTest extends BaseTest {
    private final NavigationBar navigationBar = new NavigationBar();
    private final RegisterPage registerPage = new RegisterPage();
    private final LoginPage loginPage = new LoginPage();
    SoftAssert softAssert = new SoftAssert();
//    String username = RandomDataUtils.getRandomUsername();
//    String email = RandomDataUtils.getRandomEmail();
//    String password = RandomDataUtils.getRandomPassword();
//    String fullName = RandomDataUtils.getRandomFullName();

    private String username;
    private String email;
    private String password;
    private String fullName;

    @BeforeMethod
    public void prepareTestData() {
        username = RandomDataUtils.getRandomUsername();
        email = RandomDataUtils.getRandomEmail();
        password = RandomDataUtils.getRandomPassword();
        fullName = RandomDataUtils.getRandomFullName();
    }

    String registerdUsername = "user0311";
    String accountInvalidFormat = "1234@#$%";

    @Test (priority = 1, description = "TC_01: Register with valid credentials")
    @Step("Register with valid information")
    public void registerSuccessfully() {
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterEmail(email);
        registerPage.enterFullName(fullName);
        registerPage.clickRegister();
        // Add assertions to verify successful registration
        AssertUtils.assertEquals(registerPage.getRegisterSuccessMessage(), "Đăng ký thành công");
        // Save the registered username and password to TestContext for later use
        TestContext.registeredUsername = username;
        TestContext.registeredPassword = password;
        TestContext.registeredEmail = email;

    }

    @Test (priority = 2, dependsOnMethods = "registerSuccessfully", description = "TC_02: Register with existing email")
    @Step("Register with existing email")
    public void registerWithExistingEmail() {
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterEmail(TestContext.registeredEmail);
        registerPage.enterFullName(fullName);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing email
        AssertUtils.assertEquals(registerPage.getExistingEmailErrorMessage(), "Email đã tồn tại!");
    }

    @Test (priority = 3)
    @Step("Register with account already exists")
    public void registerFailedWithAccountAlreadyExists(){
        navigationBar.clickRegister();
        registerPage.enterUsername(registerdUsername);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getExistingAccountErrorMessage(), "Tài khoản đã tồn tại!");
    }

    @Test (priority = 4)
    @Step("Register failed with missing account")
    public void registerFailedWithMissingAccount() {
        navigationBar.clickRegister();
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getUsernameErrorMessage(), "Đây là trường bắt buộc !");
    }

    @Test (priority = 5)
    @Step("Register failed with missing password")
    public void registerFailedWithMissingPassword(){
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterConfirmPassword(password);
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getPasswordErrorMessage(), "Đây là trường bắt buộc !");
    }

    @Test (priority = 6)
    @Step("Register failed with missing confirm password")
    public void registerFailedWithMissingConfirmPassword(){
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterPassword(password);
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getConfirmPasswordErrorMessageMissing(), "Mật khẩu không khớp !");
    }

    @Test (priority = 7)
    @Step("Register failed with password and confirm password are not match")
    public void registerFailedWithPasswordAndConfirmPasswordNotMatch(){
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password + "123");
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getConfirmPasswordErrorMessageMissing(), "Mật khẩu không khớp !");
    }

    @Test (priority = 8)
    @Step("Register failed with missing full name")
    public void registerFailedWithMissingFullName(){
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getFullNameErrorMessage(), "Đây là trường bắt buộc !");
    }

    @Test (priority = 9, dataProvider = "data_invalid_fullname", dataProviderClass = DataProviderFactory.class)
    @Step("Register failed with invalid format full name")
    public void registerFailedWithInvalidFormatFullName(String fullNameInvalidFormat){
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterFullName(fullNameInvalidFormat);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getFullNameErrorMessage(), "Họ và tên không chứa số !");
    }

    @Test (priority = 10)
    @Step("Register failed with missing email")
    public void registerFailedWithMissingEmail(){
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterFullName(fullName);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getEmailErrorMessage(), "Đây là trường bắt buộc !");
    }

    @Test (priority = 11)
    @Step("Register failed with missing all fields")
    public void registerFailedWithMissingAllFields(){
        navigationBar.clickRegister();
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.softAssertEquals(softAssert, registerPage.getUsernameErrorMessage(), "Đây là trường bắt buộc !");
        AssertUtils.softAssertEquals(softAssert, registerPage.getPasswordErrorMessage(), "Đây là trường bắt buộc !");
        AssertUtils.softAssertEquals(softAssert, registerPage.getConfirmPasswordErrorMessageMissing(), "Đây là trường bắt buộc !");
        AssertUtils.softAssertEquals(softAssert, registerPage.getFullNameErrorMessage(), "Đây là trường bắt buộc !");
        AssertUtils.softAssertEquals(softAssert, registerPage.getEmailErrorMessage(), "Đây là trường bắt buộc !");
        AssertUtils.assertAll(softAssert);
    }

    @Test (priority = 12, dataProvider = "data_invalid_email", dataProviderClass = DataProviderFactory.class)
    @Step("Register failed with invalid format email")
    public void registerFailedWithInvalidFormatEmail(String emailInvalidFormat){
        navigationBar.clickRegister();
        registerPage.enterUsername(RandomDataUtils.getRandomUsername());
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(emailInvalidFormat);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getEmailErrorMessage(), "Email không hợp lệ !");
    }

    @Test (priority = 13)
    @Step("Register failed with invalid format account")
    public void registerFailedWithInvalidFormatAccount(){
        navigationBar.clickRegister();
        registerPage.enterUsername(accountInvalidFormat);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getUsernameErrorMessage(), "Tài khoản không hợp lệ !");
    }

    @Test (priority = 14)
    @Step("Login successfully after registration")
    public void loginSuccessfullyAfterRegistration(){
        navigationBar.clickRegister();
        registerPage.enterUsername(username);
        registerPage.enterPassword(password);
        registerPage.enterConfirmPassword(password);
        registerPage.enterFullName(fullName);
        registerPage.enterEmail(email);
        registerPage.clickRegister();
        // Add assertions to verify registration with existing account
        AssertUtils.assertEquals(registerPage.getRegisterSuccessMessage(), "Đăng ký thành công");
        AssertUtils.assertDialogDisappeared(registerPage.waitDialogDisappear());
        String loginUrl = ConfigReader.get("base.url") + "sign-in";
        registerPage.clickLoginLink();
        loginPage.waitForUrl(loginUrl);
        AssertUtils.assertEquals(loginPage.getCurrentUrl(), loginUrl);
        loginPage.enterUsername(username);
        loginPage.enterPassword(password);
        loginPage.clickLogin();
        // Add assertions to verify login successfully after registration
        AssertUtils.assertEquals(loginPage.getLoginSuccessMessage(), "Đăng nhập thành công");

    }

}