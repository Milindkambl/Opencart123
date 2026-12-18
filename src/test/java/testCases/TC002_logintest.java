package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import PageObjects.HomePage;
import PageObjects.Loginpage;
import PageObjects.Myaccountpage;
import testBase.BaseClass;

public class TC002_logintest extends BaseClass {

    @Test(groups = {"Sanity", "Master"})
    public void verifyLogin() {
        logger.info("***** Starting TC002_LoginTest *****");

        try {
            // HomePage
            HomePage hp = new HomePage(driver);
            hp.clickMyAccount();
            logger.info("Clicked on My Account link");
            hp.clickLogin();
            logger.info("Clicked on Login link");

            // LoginPage
            Loginpage lp = new Loginpage(driver);
            logger.info("Entering email and password from config1.properties...");
            lp.setEmail(p.getProperty("email"));
            lp.setPassword(p.getProperty("password"));
            lp.clickLogin();
            logger.info("Clicked on Login button");

            // MyAccountPage validation
            Myaccountpage macc = new Myaccountpage(driver);
            boolean targetPage = macc.isMyAccountPageExists();

            if (targetPage) {
                logger.info("Login Test Passed: My Account page displayed.");
                Assert.assertTrue(true);
            } else {
                logger.error("Login Test Failed: My Account page not displayed.");
                Assert.fail("Login failed: My Account heading not found!");
            }

        } catch (Exception e) {
            logger.error("Login Test Failed due to exception: " + e.getMessage());
            Assert.fail("Exception occurred during login: " + e.getMessage());
        }

        logger.info("***** Finished TC002_LoginTest *****");
    }
}