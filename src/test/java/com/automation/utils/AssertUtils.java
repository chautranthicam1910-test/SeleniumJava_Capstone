package com.automation.utils;


// Step common


import io.qameta.allure.Step;
import org.testng.Assert;
import org.testng.asserts.SoftAssert;

public class AssertUtils {

    //Verify displayed message
    @Step("Verify message hiển thị: Expected [{expected}] - Actual [{actual}]")
    public static void assertEquals(Object actual, Object expected) {
        LogUtils.info("Asserting equals -> Expected: [" + expected + "], Actual: [" + actual + "]");
        Assert.assertEquals(actual, expected);
    }

    @Step("Verify message hiển thị: Expected [{expected}] - Actual [{actual}]")
    public static void assertEquals(Object actual, Object expected, String message) {
        LogUtils.info("Asserting equals -> Expected: [" + expected + "], Actual: [" + actual + "]");
        Assert.assertEquals(actual, expected, message);
    }

    @Step("Verify condition is True: {message}")
    public static void assertTrue(boolean condition, String message) {
        LogUtils.info("Asserting true -> " + message);
        Assert.assertTrue(condition, message);
    }

    @Step("Verify condition is False: {message}")
    public static void assertFalse(boolean condition, String message) {
        LogUtils.info("Asserting false -> " + message);
        Assert.assertFalse(condition, message);
    }

    @Step("Verify message hiển thị: Expected [{expected}] - Actual [{actual}]")
    public static void softAssertEquals(SoftAssert softAssert, Object actual, Object expected) {
        LogUtils.info("Soft asserting equals -> Expected: [" + expected + "], Actual: [" + actual + "]");
        softAssert.assertEquals(actual, expected);
    }

    @Step("Verify all soft assertions")
    public static void assertAll(SoftAssert softAssert) {
        softAssert.assertAll();
    }

    @Step("Verify the dialog is disappeared")
    public static void assertDialogDisappeared(boolean isDisappeared) {
        LogUtils.info("Asserting dialog disappeared -> " + isDisappeared);
        Assert.assertTrue(isDisappeared, "The dialog did not disappear as expected.");
    }
}

