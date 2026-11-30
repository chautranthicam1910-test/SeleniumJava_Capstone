package com.automation.dataProvider;

import com.automation.utils.RandomDataUtils;
import org.testng.annotations.DataProvider;

public class DataProviderFactory {
    @DataProvider(name = "data_invalid_fullname")
    public Object[][] dataInvalidFullName(){
        return new Object[][] {{"Nguyen Van 123"},{"1234%%$"}};
    }

    @DataProvider(name = "data_invalid_email")
    public Object[][] dataInvalidEmail(){
        return new Object[][] {{RandomDataUtils.getRandomUsername() + "#$#@example"}, {RandomDataUtils.getRandomUsername()}, {RandomDataUtils.getRandomUsername() + "@.com"}};
    }
}
