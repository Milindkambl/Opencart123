package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import PageObjects.HomePage;
import PageObjects.Loginpage;
import PageObjects.Myaccountpage;
import testBase.BaseClass;
import Utilities.DataProviders;

/*
Data is valid   - login success - test pass  - logout
Data is valid   - login failed  - test fail
Data is invalid - login success - test fail  - logout
Data is invalid - login failed  - test pass
*/

public class TC003_LoginDDT extends BaseClass {

    @Test(dataProvider = "LoginData", dataProviderClass = DataProviders.class, groups = {"Datadriven"})
    public void verify_loginDDT(String email, String pwd, String exp) {
        logger.info("***** Starting TC003_LoginDDT *****");
        logger.info("Testing with Email: " + email + " | Expected: " + exp);

        try {
            // 1. HomePage
            HomePage hp = new HomePage(driver);
            hp.clickMyAccount();
            hp.clickLogin();

            // 2. LoginPage
            Loginpage lp = new Loginpage(driver);
            lp.setEmail(email);
            lp.setPassword(pwd);
            lp.clickLogin();

            // 3. MyAccountPage
            Myaccountpage macc = new Myaccountpage(driver);
            boolean targetPage = macc.isMyAccountPageExists();

            // 4. Validate outcome against expected result ("Valid" / "Invalid")
            if (exp.equalsIgnoreCase("Valid")) {
                if (targetPage) {
                    logger.info("Valid credentials -> Login Success (Test Passed)");
                    macc.clickLogout();
                    Assert.assertTrue(true);
                } else {
                    logger.error("Valid credentials -> Login Failed (Test Failed)");
                    Assert.assertTrue(false);
                }
            }

            if (exp.equalsIgnoreCase("Invalid")) {
                if (targetPage) {
                    logger.error("Invalid credentials -> Login Success (Test Failed)");
                    macc.clickLogout();
                    Assert.assertTrue(false);
                } else {
                    logger.info("Invalid credentials -> Login Failed as expected (Test Passed)");
                    Assert.assertTrue(true);
                }
            }

        } catch (Exception e) {
            logger.error("Exception in TC003_LoginDDT: " + e.getMessage());
            Assert.fail("An exception occurred: " + e.getMessage());
        }

        logger.info("***** Finished TC003_LoginDDT *****");
    }
}