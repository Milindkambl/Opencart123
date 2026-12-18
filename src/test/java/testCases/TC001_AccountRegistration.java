package testCases;

import org.testng.Assert;
import org.testng.annotations.Test;
import PageObjects.Accountregistrationpage;
import PageObjects.HomePage;
import testBase.BaseClass;

public class TC001_AccountRegistration extends BaseClass {

    @Test(groups = {"Sanity","Regression", "Master"})
    public void verifyAccountRegistration() {
        logger.info("***** Starting TC001_AccountRegistrationTest *****");

        try {
            HomePage hp = new HomePage(driver);
            hp.clickMyAccount();
            logger.info("Clicked on 'My Account' link");

            hp.clickRegister();
            logger.info("Clicked on 'Register' link");

            Accountregistrationpage regPage = new Accountregistrationpage(driver);
            logger.info("Providing customer registration details...");

            regPage.setFirstName("John");
            regPage.setLastName("Doe");
            regPage.setEmail(randomEmail()); // Uses randomEmail() from BaseClass
            regPage.setTelephone("9876543210");
            regPage.setPassword("Test@1234");
            regPage.setConfirmPassword("Test@1234");
            regPage.setPrivacyPolicy();
            regPage.clickContinue();
            logger.info("Submitted account registration form");

            logger.info("Validating expected confirmation message...");
            String confMsg = regPage.getConfirmationMsg();

            if (confMsg.equals("Your Account Has Been Created!")) {
                logger.info("Test Passed: Account creation confirmation verified.");
                Assert.assertTrue(true);
            } else {
                logger.error("Test Failed: Expected 'Your Account Has Been Created!', but got '" + confMsg + "'");
                logger.debug("Debug logs: Confirmation message mismatch.");
                Assert.fail("Confirmation message mismatch!");
            }

        } catch (Exception e) {
            logger.error("Test Failed due to unexpected exception: " + e.getMessage());
            logger.debug("Exception stack trace:", e);
            Assert.fail("Exception occurred during registration: " + e.getMessage());
        }

        logger.info("***** Finished TC001_AccountRegistrationTest *****");
    }
}