package org.example.utils;

import net.serenitybdd.core.annotations.findby.By;
import net.serenitybdd.core.pages.PageObject;
import net.serenitybdd.core.pages.WebElementFacade;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.SearchContext;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Properties;

import static org.junit.Assert.assertEquals;

public class CommonLib extends PageObject {
    TestDataReader testDataReader = new TestDataReader();
    Properties prop = testDataReader.init_prop();
    JavascriptExecutor js = (JavascriptExecutor) getDriver();

    //    Get the System mode of Simulator
    public static String get(String uri) throws Exception {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(uri)).build();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body().toString();
    }

    //    set the system mode of simulator
    public static void put(String uri, String SystemMode) throws IOException {
        String queryString = String.format("SystemMode=%s", URLEncoder.encode(SystemMode, StandardCharsets.UTF_8));
        // create url with query string
        URL resourceUrl = new URL(uri + "?" + queryString);
        // create HTTP connection
        HttpURLConnection connection = (HttpURLConnection) resourceUrl.openConnection();
        connection.setRequestMethod("PUT");
        // SEND PUT REQUEST
        int responseCode = connection.getResponseCode();
//        System.out.println("PUT Response code :: " + responseCode);
        // read response from server
        BufferedReader inp = new BufferedReader(new InputStreamReader(connection.getInputStream()));
        String inputLinee;
        StringBuilder response = new StringBuilder();
        while ((inputLinee = inp.readLine()) != null) {
            response.append(inputLinee);
        }
        inp.close();
    }

    //    typing value in text box
    public void typeText(WebElementFacade ele, String text) {
        ele.type(text);
    }

    //    clicking on web element
    public void clickOnWebElement(WebElement e) {
        e.click();
    }

    //    verify file download
    public boolean isFileDownloaded(String downloadPath, String fileName) {
        boolean flag = false;
        File dir = new File(downloadPath);
        File[] dir_contents = dir.listFiles();
        for (int i = 0; i < dir_contents.length; i++) {
            if (dir_contents[i].getName().equals(fileName))
                return flag = true;
        }
        return flag;
    }

    //    for shadow element assertion
    public void checkAssert(String jsPath, String expected) {
        try {
            WebElement ele = (WebElement) js.executeScript(jsPath);
            assertEquals(ele.getText(), expected);
        } catch (Exception e) {

        }
    }

    //    refresh page
    public void refreshPage() {
        getDriver().navigate().refresh();
    }

    //    for shadow element click
    public void clickOnJSElements(String jsPath) {
        WebElement ele = (WebElement) js.executeScript(jsPath);
        ele.click();
    }

    //    for shadow element is present
    public boolean isElementPresent(String jsPath) {
        WebElement ele = (WebElement) js.executeScript(jsPath);
        ele.isDisplayed();
        return true;
    }

    //    get text value
    public String getTextValue(String jsPath) {
        WebElement ele = (WebElement) js.executeScript(jsPath);
        return ele.getText();
    }

    //    find element with css
    public WebElement findElementByCSS(String css) {
        WebElement e = getDriver().findElement(By.cssSelector(css));
        return e;
    }

    //    entertext with sendkeys for jspath elements
    public void enterText(String jsPath, String textValue) {
        WebElement comName = (WebElement) js.executeScript(jsPath);
        comName.sendKeys(textValue);
    }

    //    find shadow element by css
    public WebElement locateShadowElement(WebElement rootElement, String css) {
        SearchContext shadow = rootElement.getShadowRoot();
        WebElement shadowElement = shadow.findElement(By.cssSelector(css));
        return shadowElement;
    }

    //    find shdow elements by css
    public List<WebElement> locateShadowElements(WebElement rootElement, String css) {
        SearchContext shadow = rootElement.getShadowRoot();
        List<WebElement> shadowElementsList = (List<WebElement>) shadow.findElements(By.cssSelector(css));
        return shadowElementsList;
    }

    //find element with xpath
    public WebElement findElementByXpath(String xpath) {
        WebElement e = getDriver().findElement(By.xpath(xpath));
        return e;
    }

    //    assertEquals() with gettext()
    public void checkAssertEquals(WebElement e, String s) {
        assertEquals(e.getText(), s);
    }

    //    wait condition untill invisibility of element
    public void waitConditionUntilInvisibility(int seconds, WebElement e) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(seconds));
        wait.until(ExpectedConditions.invisibilityOf(e));

    }

    //    wiat condition until element attributetobe
    public void waitConditionUntilAttributeTobe(int seconds, WebElement e, String attribute, String s) {
        WebDriverWait wait = new WebDriverWait(getDriver(), Duration.ofSeconds(seconds));
        wait.until(ExpectedConditions.attributeToBe(e, attribute, s));
    }


    //    license utils
//    find shadow element by id
    public WebElement locateShadowElementByID(WebElement rootElement, String ID) {
        SearchContext shadow = rootElement.getShadowRoot();
        WebElement shadowElement = shadow.findElement(By.id(ID));
        return shadowElement;
    }

    //    find shadow element by classname
    public WebElement locateShadowElemenentByClass(WebElement rootElement, String className) {
        SearchContext shadow = rootElement.getShadowRoot();
        WebElement shadowElement = shadow.findElement(By.className(className));
        return shadowElement;
    }


}
