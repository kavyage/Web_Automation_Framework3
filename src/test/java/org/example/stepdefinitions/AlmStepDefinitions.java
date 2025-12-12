package org.example.stepdefinitions;

import io.cucumber.java.After;
import io.cucumber.java.AfterStep;
import io.cucumber.java.Before;
import io.cucumber.java.Scenario;
import io.cucumber.messages.types.TestCaseFinished;
import net.serenitybdd.core.pages.PageObject;
import net.thucydides.core.annotations.Steps;
import org.apache.commons.compress.utils.FileNameUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang.RandomStringUtils;
import org.example.alm.AlmApi;
import org.example.alm.CustomFormatter;
import org.example.alm.GetSet;
import org.example.pages.LoginPage;
import org.example.utils.TestDataReader;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.*;

public class AlmStepDefinitions extends PageObject {
    public static Properties almconf;
    private static String testInstance = null;
    protected Scenario scenario;
    protected TestCaseFinished event;
    InputStream inputStreamalm;
    LoginPage loginPage;
    LoginPage loginpage;
    //LoginPageSteps loignsteps;
    CustomFormatter cust;
    TestDataReader testDataReader = new TestDataReader();
    Properties prop = testDataReader.init_prop();
    private int stepIdcounter = 0;
    private int stepCounter = 0;
    private String scenarioName;
    @Steps
    private GetSet getset;
    @Steps
    private AlmApi almapi;

    //    Fetch the test set details from Test details.properties file
    public String getTestSetId(String featureName) throws IOException {
//        System.out.println("getTestSetId(String featureName)===>");
        String testSetId = "";
        String testSetDetailsProp = "TesetSetdetails.properties";
        inputStreamalm = getClass().getClassLoader().getResourceAsStream(testSetDetailsProp);
        almconf = new Properties();
        if (inputStreamalm != null) {
            almconf.load(inputStreamalm);
        } else {
            throw new FileNotFoundException("property file '" + testSetDetailsProp + "' not found in the classpath");
        }
        Set<String> moduleNamenTestSetmap = almconf.stringPropertyNames();
        for (Iterator iterator = moduleNamenTestSetmap.iterator(); iterator.hasNext(); ) {
            String string = (String) iterator.next();
//            String testString1 = string.replaceAll("[^a-zA-z0-9]", " ");
//            String testString2 = featureName.replaceAll("[^a-zA-z0-9]", " ");
//            if(string.replaceAll("[^a-zA-z0-9]", " ").equalsIgnoreCase(featureName.replaceAll("[^a-zA-z0-9]", " "))){
            testSetId = almconf.getProperty(string);
//            break;
//        }

        }
        return testSetId;
    }

    //    Fetch the test ID tag from feature file
    public String getALMTestId() {
//        System.out.println("getALMTestId()===>");
        LinkedHashMap<String, List<String>> TestData = new LinkedHashMap<>();
        boolean flagTest = false;
        String name = scenarioName;
        Collection<String> scenarios = scenario.getSourceTagNames();
        for (Iterator iterator = scenario.getSourceTagNames().iterator(); iterator.hasNext(); ) {
            String type = (String) iterator.next();
            if (type.contains("test_")) {
                return type;
            }
        }
        return null;
    }

    //        launch url before everything
//        @Before(order=0)
//        public void openApplication(){
//            loginPage.open();
//        }
//        public void loginWithValidCredentials(String username, String password, String type){
//            loginsteps.openApplication();
//            loginsteps.verifyLoginPage();
//            loginsteps.enterCredentials(username,password,type);
//            loginsteps.clickonSignin();
//            loginsteps.verifyLoginSuccess(type);
//        }
    @Before
    public synchronized void beforeScenario(Scenario scenario) throws Exception {
//        System.out.println("beforeScenario(Scenario scenario)===>");
        if ("true".equals(prop.getProperty("alm_updateFlag"))) {
            this.scenario = scenario;
            scenarioName = scenario.getName();
            if (!((getset.getTestCaseNameFromFeature()) == null) && getset.getTestCaseNameFromFeature().replaceAll("[^a-zA-Z0-9]", "").equalsIgnoreCase(scenarioName.replaceAll("[^a-zA-Z0-9]", ""))) {
                getset.setIterCounter(getset.getIterCounter() + 1);
            } else {
                getset.setTestCaseNameFromFeature(scenarioName);
                getset.setThenExecuted(false);
            }
            getset.setTestSetId(getTestSetId(FileNameUtils.getBaseName(scenario.getUri().toString())));
            getset.setThenExecuted(false);
        }
    }

    //        logout cleanup after failure
    @After(order = 0)
    public void logoutOnFailureAfterScenario(Scenario scenario) throws Exception {
        System.out.println("calling logiout on fialure, After Scenario");
        if (scenario.isFailed()) {
            loginPage.clickLogout();
            System.out.println("performed logout on failure, After scenario");
        }
    }

    @After(order = 1)
    public void afterScenario(Scenario scenario) throws Exception {
//        System.out.println("afterScenario(Scenario scenario)===>");
        if ("true".equals(prop.getProperty("alm_updateFlag"))) {
//            && scenario.getStatus().toString().equalsIgnoreCase("Pa"))
//            System.out.println(getAlmTestId());

//            Fetch the test instance details
            testInstance = String.valueOf(almapi.getTestInstance(getALMTestId(), String.valueOf(getset.getIterCounter())));
//            System.out.println(testInstance);
//            monthlyTotals.setIterCounter(monthlyTotals.getIteratorCounter()+1);
//            Thread.sleep(1000);

//            create a run in alm test instance aand set it in nc state
//            if(testInstance==null || testInstance.isEmpty()){
//            throw new Exception ("test instance details are empty, please check if details are provided in test set);
//        }
            almapi.setRunstatustoNC(testInstance, getALMTestId(), prop.getProperty("alm_loggedUser"), "AutomateRun");
//            Thread.sleep(1000)

//            fetch the steps from a test instance (test case) and set runStepId
            ArrayList<Integer> teststepId = almapi.getAllSteps(testInstance, getALMTestId(), prop.getProperty("alm_loggedUser"));
            int runStepId = 0;
            if (stepIdcounter < teststepId.size()) {
                runStepId = teststepId.get(stepIdcounter);
                stepIdcounter++;
            } else {
                stepIdcounter--;
                runStepId = teststepId.get(stepIdcounter);

            }

//            if attachment flag is set to true add attachments at step level in ALM
            if ("true".equals(prop.getProperty("alm_attachmentFlag")) && getset.isThenExecuted()) {
//                && scenario.getStatus().
                stepCounter++;
                File folder = new File("target/alm/seleniumScreenshots/" + getALMTestId().replace("@", "") + "_" + getset.getIterCounter()); // target/site/selemiumScreenshots/
                File[] listOfFiles = folder.listFiles();
                if (listOfFiles != null) {
                    Arrays.sort(listOfFiles, Comparator.comparingLong(File::lastModified));
                    for (int i = 0; i < listOfFiles.length; i++) {
                        if (listOfFiles[i].isFile()) {
                            stepCounter++;
                            System.out.println("File" + listOfFiles[i].getName());
                            almapi.sendAttachmentrunsteplevel(listOfFiles[i], "step" + stepCounter, runStepId);

                        }
                    }

                }

            }
//            add pass or fail in ALM depending on the result
            String actual = "";
            String status = "";
            if (scenario.getStatus().toString().equalsIgnoreCase("passed")) {
//                almapi.login();
                status = "Passed";
                actual = "Passed";
                almapi.runTestCase(testInstance, getALMTestId(), prop.getProperty("alm_loggedUser"), status);
            } else if (!scenario.getStatus().toString().equalsIgnoreCase("passed")) {
//                almapi.login();
                status = "Failed";
                actual = "Failed";
                almapi.runTestCase(testInstance, getALMTestId(), prop.getProperty("alm_loggedUser"), status);
            }
//            Thread.sleep(1000)
            almapi.runTestStep(getALMTestId(), actual, status, almapi.getAllSteps(testInstance, getALMTestId(), prop.getProperty("alm_loggedUser")));

        }
    }

    @AfterStep
//    screenshot code to take screenshot after each step in feature file
    public void afterStep(Scenario sc) throws Exception {
//            System.out.println("afterStep(Scenario sc)===>");
//            System.out.println(getset.isThenExecuted());
//            teststep();
        if ("true".equals(prop.getProperty("alm_attachmentFlag")) && getset.isThenExecuted()) {
//                && scenrio.getStatus().to
            String localRepoPath = RandomStringUtils.random(10, "ABCDEFGHIJKLMNOPQRSTUVWXYZ") + ".png";
            final File screenshot = ((TakesScreenshot) getDriver()).getScreenshotAs(OutputType.FILE);
            File DestFile = new File("taraget/alm/seleniumScreenshots/" + getALMTestId().replace("@", "") + "_" + getset.getIterCounter(), localRepoPath);
            FileUtils.copyFile(screenshot, DestFile);
            System.out.println(screenshot.toURI());
        }
    }

//        @AfterStep(order=1)
//        public void teststep(Scenario sce) throws Exception{
//            List<TestOutcome> Outcomes = StepEventBus.getEvenBus().getBaseStepListener().getTestOutcomes();
////        for(TestOutcome outcome:Lists.reverse(Outcomes)){
////            if(outcome.toString().contains(sce.getName())){
//            if(outcome.currentStep().get.getDescription().contains("Then")&&outcome.currentStep().get().isSuccessful()){
//                ts=outcome.currentStep().get().getDescription();
//            }else if(!outcome.currentStep().get().isSuccessful()){
//                tsf=outcome.currentStep().get().getDescription();
//                er=outcome.currentStep().get().getError();
//            }
//    List<net.thucydies.core.model.TestStep> steps = outcome.getFlattenedTestSteps();
//for(int i=0;i<steps.size();i++)
//    for(net.thucydides.core.model.TestStep steplist:steps){
//        if(steps.get().getDescription().contains("Then")){
//            System.out.println("teststep======>"+steps.get().getDescripttion());
//        }
//    }
//            }
//        }
//            add pass or fail in alm depdending on the result
//            String actual="";
//            String status="";
//            if(scenario.getStaus().toString().equalsIgnoreCase("Passed")){
////                almapi.login();
//                status="Passed";
//                actual="Passed"+" || "+ts;
//                almapi.runTestCase(testInstance, getALMTestId(),prop.getProperty("alm_loggeduser"), status);
//            }else if(!scenario.getStatus.toString().equalsIgnoreCase("passed")){
////                almapi.login();
//                status="Failed"+" || "+tsf;
//                actual="Failed"+" || "+er;
//                almapi.runTestCase(testInstance,getALMTestId(),prop.getProperty("alm_loggeduser"), status);
//            }
//            almapi.runTestStep(getALMTestId(),actual,status,almapi.getAllsteps(testInstance,getALMTestId(),prop.getProperty("alm_loggedUser"),status));
//        }

    public void teststep() throws Exception {
//        List<TestOutcome> Outcomes = StepEventBus.getEvenBus().getBaseStepListener().getTestOutcomes();
//        for(TestOutcome outcome:Lists.reverse(Outcomes)){
//            System.out.println(outcome.toString());
//            System.out.println(scenario.getName());
//            if(outcome.toString().contains(scenario.getName()))){
//    List<net.thucydies.core.model.TestStep> steps = outcome.getFlattenedTestSteps();
//    System.out.println(steps);
//            }
//        }

//            List<TestOutcome> Outcomes = StepEventBus.getEvenBus().getBaseStepListener().getTestOutcomes();
//        for(TestOutcome outcome:Lists.reverse(Outcomes)){
//            System.out.println(outcome.toString());
//            System.out.println(scenario.getName());
//            if(outcome.toString().contains(scenario.getName()))){
//    List<TestStep> steps = outcome.getFlattenedTestSteps();
//            if(steps.get(steps.size()-2.getDescription().contains("Then") || steps.get(steps.size()-1).getDescription().contains("Then")));
//            pageAction.takeScreenshot();
//            break;
//            }
//        }


        //--------
//        Field f = scenario.getClass().getDeclaredField("delegate");
//        f.setAccessible(true);
//        io.cucumber.core.backedn.TesetCaseState sc = (io.cucumber.core.backend.TestCaseState) f.get(scenario);
//        Field f1 = sc.getClass().getDeclaredField("testCase");
//        f1.setAccessible(true);
//        io.cucumber.plugin.event.TestCase testCase = (io.cucumber.plugin.event.TestCase) f1.get(sc);
//
//        List<PickleStepTestStep> testSteps = testCase.getTestSteps().stream.filter(x -> x instanceof PickleStepTestStep).map(x -> (PickleStepTestStep) x).collect(Collectors.toList());
//                for(PickleStepTestStep ts : testSteps){
//                    System.out.println("=====>" + ts.getStep().getKeyword() + ts.getStep().getText());
//                }
        //-----------------------
//                Field delegate = scenario.getClass().getDeclaredField("delegate");
//                delegate.setAccessible(true);
//                TestCaseState state = (TestCaseState) delegate.get(scenario);
//                Field testCaseF = state.getClass().getDeclaredField("testCase");
//                testCaseF.setAccessible(true);
//                TesetCase testCase = (TestCase) testCaseF.get(state);
//                Field pickle = testCase.getClass().getDeclaredField("pickle");
//                pickle.setAccessible(true);
//                Pickle pickleState = (state) pickle.get(testCase) ;
//                List<step steps = pickleState.getSteps();
    }
    //-------------------------
//    Field f = scenario.getClass().getDeclaredField("testCase");
//     f.setAccessible(true);
//    TestCase r = (TestCase) f.get(scenario);
//    List<PickleStepTestStep> testSteps = r.getTestSteps().stream.filter(x -> x instanceof PickleStepTestStep).map(x -> (PickleStepTestStep) x).collect(Collectors.toList());
//                for(PickleStepTestStep ts : testSteps){
//                    System.out.println("=====>" + ts.getStep()); // will print testcase steps
//                }
}
