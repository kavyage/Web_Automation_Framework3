package org.example.pages;

import net.serenitybdd.core.annotations.findby.By;
import net.serenitybdd.core.annotations.findby.FindBy;
import net.serenitybdd.core.pages.WebElementFacade;
import org.example.utils.CommonLib;
import org.example.utils.TestDataReader;
import org.junit.Assert;
import org.junit.platform.commons.logging.Logger;
import org.junit.platform.commons.logging.LoggerFactory;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Properties;
import java.util.function.Supplier;

import static net.serenitybdd.core.Serenity.getDriver;

/*********************************************************************
 * Purpose: File Upload Feature Page Object
 ******************************************************************/

public class FileUploadFeaturePage {
    static final Logger log = LoggerFactory.getLogger(FileUploadFeaturePage.class);

    /*********************************************************************
     * Purpose: class object instances
     ******************************************************************/
    JavascriptExecutor js = (JavascriptExecutor) getDriver();
    TestDataReader testDataReader = new TestDataReader();
    Properties prop = testDataReader.init_prop();
    LoginPage loginpage = new LoginPage();
    CommonLib commonLib = new CommonLib();

    /*********************************************************************
     * Purpose:constants
     ******************************************************************/
    int uploadWait = 600;
    /*********************************************************************
     * Purpose: locators
     ******************************************************************/
    //sample locators
    @FindBy(css = "#")
    WebElementFacade leftMenu;

    //XPATH for file input
    String fileInputXPATH = "//input[@type='file']";

    //sample jspath elements
    String cancelFile = "document.querySelector('#Sysconfig_software_pi').shadowRoot.querySelector('#progress-cancel')" + ".click()";
    String cancelPoupHead = "return document.querySelector(\'#Sysconfig_software_modal_confirm\').shadowRoot.querySelector('#progress-header').innerText;";
    String confirmButton = "";
    String cancelButton = "";

    //sample css elements
    String leftMenuListCSS = "";

    /*********************************************************************
     * Purpose: action methods
     ******************************************************************/
    //validate  tab not present
    public void validateTabNotPresent() {
        try {
            for (WebElement leftMenuList : commonLib.locateShadowElements(leftMenu, leftMenuListCSS)) {
                Assert.assertTrue(!leftMenuList.getText().equals(prop.getProperty("string")));
            }
        } catch (Exception e) {
            log.error((Supplier<String>) e);
            throw (e);
        }
    }

    //verify no file selected message
    public void verifyNoFileSelected(String MSG_NO_FILE_SELECTED) {
        try {
            commonLib.checkAssert("noFileselectedJSPath", MSG_NO_FILE_SELECTED);
        } catch (Exception e) {
            log.error((Supplier<String>) e);
            throw (e);
        }
    }

    //validation of selecting the option from dropdown
    public void validateSelectOption(String option) throws InterruptedException {
        try {
            SearchContext shadow = getDriver().findElement(By.xpath("")).getShadowRoot();
            WebElement select = shadow.findElement(By.cssSelector(""));
            select.click();
            List<WebElement> dd = shadow.findElements(By.cssSelector(""));
            for (int i = 0; i < dd.size(); i++) {
                if (dd.get(i).getText().equals(option)) {
                    dd.get(i).click();
                    break;
                }
            }

        } catch (Exception e) {
            log.error((Supplier<String>) e);
            throw (e);
        }
    }

    public void navigateToTab() {
    }

    public void isSoftwareUploadLablePresent() {
    }
}
