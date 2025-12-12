package org.example.alm;

import io.restassured.RestAssured;
import io.restassured.http.Header;
import io.restassured.http.Headers;
import io.restassured.response.ValidatableResponse;
import io.restassured.specification.RequestSpecification;
import net.thucydides.core.annotations.Steps;
import org.example.utils.TestDataReader;

import java.io.File;
import java.net.InetAddress;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class AlmApi {
    static public String testSetId;
    private static String cookies = "";
    private static String xsrfHeaderValue = "";
    private static String testConfigId;
    private static String testRunId;
    private static String testRunStepId;
    private static String testActual;
    @Steps
    GetSet getset;
    TestDataReader testDataReader = new TestDataReader();
    Properties prop = testDataReader.init_prop();
    private Headers cookieName;
    private String testSetID;
    private String testcaseId;
    private String testcaseName;
    private String finaltestId;

    public static void main(String[] args) {
        AlmApi a = new AlmApi();
    }

    public void setTestIdALM() {
        this.testSetId = getset.getTestSetId();
    }

    public void login() {
        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        ValidatableResponse response = request
                .given().relaxedHTTPSValidation().contentType("application/json")
                .log().all()
                .body("{\"clientId\":\"" + prop.getProperty("alm.clientId") + "\",\"secret\":\"" + prop.getProperty("alm.secret") + "\"}")
                .post("rest/oauth2/login")
                .then().log().all().assertThat().statusCode(200).log().all();
        cookieName = response.extract().headers();
        List<Header> name = cookieName.getList("Set-Cookie");
        cookies = "";
        System.err.println(name.size());
        for (int i = 0; i < name.size(); i++) {
            String content = name.get(i).toString().replace("Set-Cookie=", "");
            cookies = cookies + ";";
            if (content.contains("XSRF-TOKEN")) {
                System.out.println(content + "**");
                xsrfHeaderValue = name.get(i).getValue().split("=")[1];
            }
        }
    }

    public boolean isauthenticated() {
        try {
            RequestSpecification request = RestAssured.given();
            request.baseUri(prop.getProperty("alm.baseURL"));
            ValidatableResponse response = request
                    .given()
                    .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                    .header("Cookie", cookies)
                    .header("cache-control", "cache-control")
                    .relaxedHTTPSValidation()
                    .contentType("application / xml")
                    .log().all()
                    .body("").get("rest/is-authenticated")
                    .then().log().all().assertThat().statusCode(200).log().all();
        } catch (AssertionError e) {
            return false;
        }
        return true;
    }

    public void logout() {
        try {
            RequestSpecification request = RestAssured.given();
            request.baseUri(prop.getProperty("alm.baseURL"));
            ValidatableResponse response = request
                    .given()
                    .relaxedHTTPSValidation()
                    .contentType("application / json")
                    .log().all()
                    .get("/authentication-point/logout")
                    .then().log().all().assertThat().statusCode(200).log().all();
        } catch (AssertionError e) {
        }
    }

    public Object getTestInstance(String testcase, String testid) throws Exception {
        login();
        testcase = testcase.replaceAll("[^a-zA-z0-9]", "");
//        HashMap<String, String> para = new HashMap<>();
//        para.put("cycle-id", "1234");
//        para.put("test-id", "1234");
        setTestIdALM();

        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        ValidatableResponse response = request
                .given()
                .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                .header("Cookie", cookies)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .header("cache-control", "cache-control")
                .relaxedHTTPSValidation()
                .log().all()
                .queryParam("query", "{cycle-id[" + testSetId + "];test-id[" + testid + "]}")
                .get("rest/domains/DEFAULT/projects/test-instances")
                .then().assertThat();
        List<String> jsonString = response.extract().jsonPath().getList("entities.Fields");
        if (jsonString.isEmpty()) {
            throw new Exception("No Test Instance found.Check if the test case  is present in test set");
        }
        HashMap<String, String> map = new HashMap<>();

//        testcaseName=
//        response.extract().jsonPath().getString("entities[0].Fields[27].values[0]).split(":")[1];
        for (Iterator iterator = jsonString.iterator(); iterator.hasNext(); ) {
            ArrayList string = (ArrayList) iterator.next();
//            System.out.println(string);
            for (Iterator iterator2 = string.iterator(); iterator2.hasNext(); ) {
                HashMap object = (HashMap) iterator2.next();
//                System.err.println(object.get("Name"));
                System.err.println(object.get("values"));
                if (object.get("Name").toString().equals("id")) {
                    testcaseId = object.get("values").toString();
                    System.out.println(testcaseId);
                }
                if (object.get("Name").toString().equals("name")) {
                    testcaseName = object.get("values").toString();
                    System.out.println(testcaseName);
                }
                if (!(testcaseName == null) && !(testcaseId == null)) {
                    map.put(testcaseName, testcaseId);
                }
            }
            testcaseName = null;
            testcaseId = null;
        }
        System.out.println(map);
        for (Map.Entry<String, String> entry : map.entrySet()) {
            String key = entry.getKey();
            String val = entry.getValue();
            key = key.replaceAll("[^a-zA-z0-9]", "");
            if (key.contains(testcase)) {
                finaltestId = val.substring(val.indexOf("=") + 1, val.length());
                System.err.println(finaltestId + "**");
            }
        }
        return testcase;
    }

    public ArrayList<Integer> getTesTInstance(String testid) throws Exception {
        login();
        setTestIdALM();
        ValidatableResponse response;
        try {
            RequestSpecification request = RestAssured.given();
            request.baseUri(prop.getProperty("alm.baseURL"));
            response = request
                    .given()
                    .header("X-XSRF-TOKEN", xsrfHeaderValue.split(";")[0])
                    .header("Cookie", cookies)
//                            .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
//                    .header("cache-control", "cache-control")
                    .relaxedHTTPSValidation()
                    .log().all()
                    .queryParam("query", "{cycle-id[" + testSetId + "];test-id[" + testid.replace("@test_", "") + "]}")
                    .get("rest/domains/DEFAULT/projects/test-instances")
                    .then().log().all().assertThat().log().all();
        } catch (Exception e) {
            RequestSpecification request = RestAssured.given();
            request.baseUri(prop.getProperty("alm.baseURL"));
            response = request
                    .given()
                    .header("X-XSRF-TOKEN", xsrfHeaderValue.split(";")[0])
                    .header("Cookie", cookies)
//                            .header("Content-Type", "application/json")
                    .header("Accept", "application/json")
//                    .header("cache-control", "cache-control")
                    .relaxedHTTPSValidation()
                    .log().all()
                    .queryParam("query", "{cycle-id[" + testSetId + "];test-id[" + testid.replace("@test_", "") + "]}")
                    .get("rest/domains/DEFAULT/projects/test-instances").then().log().all().assertThat().log().all();
        }

        List<String> jsonString = response.extract().jsonPath().getList("entities.Fields");
        if (jsonString.isEmpty()) {
            throw new Exception("No Test Instance found.Check if the test case  is present in test set");
        }
        ArrayList<Integer> testId = new ArrayList<>();
        for (Iterator iterator = jsonString.iterator(); iterator.hasNext(); ) {
            ArrayList string = (ArrayList) iterator.next();
//            System.out.println(string);
            for (Iterator iterator2 = string.iterator(); iterator2.hasNext(); ) {
                HashMap object = (HashMap) iterator2.next();
                System.err.println(object.get("Name"));
                String teststring4 = object.get("Name").toString();
                System.err.println(object.get("values"));
                if (object.get("Name").toString().equals("id")) {
                    testcaseId = object.get("values").toString();
                    System.out.println(testcaseId);
                }
                if (testcaseId != null) {
                    testId.add(Integer
                            .parseInt(testcaseId.substring(testcaseId.indexOf("=") + 1, testcaseId.indexOf("}"))));
                    break;
                }
            }
            testcaseId = null;
        }
        Collections.sort(testId);
        return testId;
    }

    public void setRunstatustoNC(String testinstanceid, String testid, String owner, String testcaseName) {
        login();
        setTestIdALM();
        String body = "<Entity Type=\"run\">\n" +
                "<Fields>\n" +
                "<Field Name=\"name\"><Value>" + testcaseName + "</Value></Field>\n" +
                "<Field Name=\"testcycl-id\"><Value>" + testinstanceid + "</Value></Field>\n" +
                "<Field Name=\"cycle-id\"><Value>" + testSetID + "</Value></Field>\n" +
                "<Field Name=\"test-id\"><Value>" + testid.replace("@test_", "") + "</Value></Field>\n" +
                "<Field Name=\"subtype-id\"><Value>hp.qc.run.MANUAL</Value></Field>\n" +
                "<Field Name=\"status\"><Value>Not Completed</Value></Field>\n" +
                "<Field Name=\"owner\"><Value>" + owner + "</Value></Field>\n" +
                "<Field Name=\"user-01\"><Value>" + 1 + "</Value></Field>\n" +
                "<Field Name=\"user-02\"><Value>" + 2 + "</Value></Field>\n" +
                "<Field Name=\"user-03\"><Value>" + 3 + "</Value></Field>\n" +
                "</Fields>\n" +
                "</Entity>";
        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        ValidatableResponse response = request
                .given()
                .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                .header("Cookie", cookies)
                .header("Content-Type", "application/xml")
                .header("Accept", "application/json")
//                .header("cache-control", "cache-control")
                .relaxedHTTPSValidation()
                .log().all()
                .body(body)
                .post("rest/domains/DEFAULT/projects/runs")
                .then().log().all().assertThat().log().all();
        System.err.println(response.extract().asString());
//        System.err.println(respoonse.extract().jsonPath().toString());

        List<String> jsonString = response.extract().jsonPath().getList("Fields");
        testConfigId = "";
        testRunId = "";
        boolean flagrunid = false;
        boolean flagtestConfigId = false;
        for (Iterator iterator2 = jsonString.iterator(); iterator2.hasNext(); ) {
            HashMap object = (HashMap) iterator2.next();
//            System.err.println(object.get("Name"));
            System.err.println(object.get("values"));
            if (object.get("Name").toString().equals("test-config-id")) {
                testConfigId = object.get("values").toString();
                System.out.println(testConfigId + "test config");
            }
            if (testConfigId != "" && !flagtestConfigId) {
                testConfigId = testConfigId.substring(testConfigId.indexOf("=") + 1, testConfigId.indexOf("}"));
                flagtestConfigId = true;
//                break;
            }
            if (object.get("Name").toString().equals("id")) {
                testRunId = object.get("values").toString();
                System.out.println(testRunId);
            }
            if (testRunId != "" && !flagrunid) {
                testRunId = testRunId.substring(testRunId.indexOf("=") + 1, testRunId.indexOf("}"));
                flagrunid = true;
//                break
            }
        }
    }

    public ArrayList<Integer> getAllSteps(String testinstanceid, String testid, String owner) throws Exception {
        login();
        LocalDate dateObj = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String date = dateObj.format(formatter);
        testRunStepId = null;
        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        ValidatableResponse response = request
                .given()
                .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                .header("Cookie", cookies)
                .header("Content-Type", "application/xml")
                .header("Accept", "application/json")
//                .header("cache-control", "cache-control")
                .relaxedHTTPSValidation()
                .log().all()
                .get("rest/domains/DEFAULT/projects/runs/" + testRunId + "/run-steps")
                .then().assertThat().log().all();
        System.err.println(response.extract().asString());
        List<String> jsonString = response.extract().jsonPath().getList("entities.Fields");
        if (jsonString.isEmpty()) {
            throw new Exception("No Test Instance found.Check if the test case  is present in test set");
        }
        ArrayList<Integer> teststepId = new ArrayList<>();

//        testcaseName=
//        response.extract().jsonPath().getString("entities[0].Fields[27].values[0]).split(":")[1];
        for (Iterator iterator = jsonString.iterator(); iterator.hasNext(); ) {
            ArrayList string = (ArrayList) iterator.next();
//            System.out.println(string);
            for (Iterator iterator2 = string.iterator(); iterator2.hasNext(); ) {
                HashMap object = (HashMap) iterator2.next();
//                object.computeIfAbsernt(teststepId, null);
//                System.err.println(object.get("Name"));
                System.err.println(object.get("values"));
                if (object.get("Name").toString().equals("id")) {
                    testRunStepId = object.get("values").toString();
                    System.out.println(testRunStepId);
                }
                if (testRunStepId != null) {
                    teststepId.add(Integer
                            .parseInt(testRunStepId.substring(testRunStepId.indexOf("=") + 1, testRunStepId.indexOf("}"))));
                    break;
                }
            }
            testRunStepId = null;
        }
        Collections.sort(teststepId);
        return teststepId;
    }

    public void sendAttachmentrunsteplevel(File file, String stepname, int runstepid) {
//    File avatarFile = new File("path/to/file.png");
        login();
        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        ValidatableResponse response = request
                .given()
                .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                .header("Cookie", cookies)
                .header("Content-Type", "application/octet-stream")
                .header("Accept", "application/json")
                .header("cache-control", "cache-control")
                .header("Slug", stepname + ".png")
                .relaxedHTTPSValidation()
                .log().all()
                .body(file)
                .post("rest/domains/DEFAULT/projects/run-steps/" + runstepid + "/attachments")
                .then().log().all().assertThat().statusCode(201).log().all();
        String clientId = response.extract().jsonPath().toString();
    }

    public void runTestCase(String testinstanceid, String testid, String owner, String status) {
        login();
        setTestIdALM();
        LocalDate dateObj = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String date = dateObj.format(formatter);

        String body = "<Entity Type=\"run\">\n" +
                "<Fields>\n" +
                "<Field Name=\"test-instance\"><Value>1</Value></Field>\n" +
                "<Field Name=\"execution-date\"><Value>" + date + "</Value></Field>\n" +
                "<Field Name=\"ver-stamp\"><Value>1</Value></Field>\n" +
                "<Field Name=\"test-config-id\"><Value>" + testConfigId + "</Value></Field>\n" +
                "<Field Name=\"has-linkage\"><Value>N</Value></Field>\n" +
                "<Field Name=\"testcycl-id\"><Value>" + testinstanceid + "</Value></Field>\n" +
                "<Field Name=\"cycle-id\"><Value>" + testSetID + "</Value></Field>\n" +
                "<Field Name=\"host\"><Value>windows</Value></Field>\n" +
                "<Field Name=\"status\"><Value>" + status + "</Value></Field>\n" +
                "<Field Name=\"test-id\"><Value>" + testid.replace("@test_", "") + "</Value></Field>\n" +
                "<Field Name=\"subtype-id\"><Value>hp.qc.run.MANUAL</Value></Field>\n" +
                "<Field Name=\"draft\"><Value>N</Value></Field>\n" +
                "<Field Name=\"duration\"><Value>0</Value></Field>\n" +
                "</Fields>\n" +
                "</Entity>";

        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        ValidatableResponse response = request
                .given()
                .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                .header("Cookie", cookies)
                .header("Content-Type", "application/xml")
                .header("Accept", "application/json")
//                .header("cache-control", "cache-control")
                .relaxedHTTPSValidation()
                .log().all()
                .body(body)
                .post("rest/domains/DEFAULT/projects/runs" + testRunId)
                .then().log().all();
        System.err.println(response.extract().asString());
        List<String> jsonString = response.extract().jsonPath().getList("entities.Fields");
    }

    public void runTestStep(String testid, String actual, String status, ArrayList<Integer> stepIds) throws Exception {
        login();
        LocalDate dateObj = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String date = dateObj.format(formatter);

        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        for (Iterator iterator = stepIds.iterator(); iterator.hasNext(); ) {
            Integer stepID = (Integer) iterator.next();
            if (actual.equalsIgnoreCase("Passed")) {
//               actual = getExpectedFromStepId(testRunId, stepID);
                actual = "";
            }
            String body = "<Entity Type=\"run-step\">\n" +
                    "<Fields>\n" +
                    "<Field Name=\"test-id\"><Value>" + testid.replace("@test_", "") + "</Value></Field>\n" +
                    "<Field Name=\"actual\"><Value>" + actual + "\n" + "Actual:" + status +
                    ", For detailed results Please refer the attached automaton test result in testset." +
                    "\n" + "\n" + "Setup Details:" + "\n" + "\n" + "Laptops OS Version:Windows 10 Enterprise" + "\n" + "\n" +
                    "Serial Number of Laptop:" + String.valueOf(InetAddress.getLocalHost()).split("/")[0] + "\n" +
                    "\n" + "app or product software verison:" + prop.getProperty("softwareVersion") + "\n" + "\n" +
                    "Browser used: Google Chrome" + "\n" + "\n" + "Data Source: app or product web ip" +
                    "</Value></Field>\n" +
                    "<Field Name=\"status\"><Value>" + status + "</Value></Field>\n" +
                    "</Fields>\n" +
                    "</Entity>";
            ValidatableResponse response = request
                    .given()
                    .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                    .header("Cookie", cookies)
                    .header("Content-Type", "application/xml")
                    .header("Accept", "application/json")
//                    .header("cache-control", "cache-control")
                    .relaxedHTTPSValidation()
                    .log().all()
                    .body(body)
                    .post("rest/domains/DEFAULT/projects/runs/" + testRunId + "/run-steps/" + stepID)
                    .then().assertThat().log().all();
            System.err.println(response.extract().asString());
        }
    }

    public void sendAttachemnt(File file, String stepname, String testcaseid) {
//    File avatarFile = new File("path/to/file.png");
        login();
        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        ValidatableResponse response = request
                .given()
                .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                .header("Cookie", cookies)
                .header("Content-Type", "application/octet-stream")
                .header("Accept", "application/json")
                .header("cache-control", "cache-control")
                .header("slug", stepname)
                .relaxedHTTPSValidation()
                .log().all()
                .body(file)
                .post("rest/domains/DEFAULT/projects/runs/" + testcaseid + "/attachments")
                .then().log().all().assertThat().statusCode(201).log().all();
        String clientId = response.extract().jsonPath().toString();
    }

    public void runTestStepNC(String testinstanceid, String testid, String owner, String status) throws Exception {
        login();
        LocalDate dateObj = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        String date = dateObj.format(formatter);

        String body = "<Entity Type=\"run-step\">\n" +
                "<Fields>\n" +
                "<Field Name=\"test-id\"><Value>" + testid.replace("@test_", "") + "</Value></Field>\n" +
                "<Field Name=\"actual\"><Value>" + status + "</Value></Field>\n" +
                "<Field Name=\"status\"><Value>" + status + "</Value></Field>\n" +
                "</Fields>\n" +
                "</Entity>";

        RequestSpecification request = RestAssured.given();
        request.baseUri(prop.getProperty("alm.baseURL"));
        ValidatableResponse response = request
                .given()
                .header("X-XSRF-TOKEN", xsrfHeaderValue, xsrfHeaderValue.split(";")[0])
                .header("Cookie", cookies)
                .header("Content-Type", "application/xml")
                .header("Accept", "application/json")
//                .header("cache-control", "cache-control")
                .relaxedHTTPSValidation()
                .log().all()
                .body(body)
                .post("rest/domains/DEFAULT/projects/runs/" + testRunId + "/run-steps")
                .then().log().all();
        System.err.println(response.extract().asString());
        List<String> jsonString = response.extract().jsonPath().getList("Fields");
        if (jsonString.isEmpty()) {
            throw new Exception("No Test Instance found.Check if the test case  is present in test set");
        }
        HashMap<String, String> map = new HashMap<>();
        testRunStepId = "";
        testActual = "";
//        testcaseName=
//        response.extract().jsonPath().getString("entities[0].Fields[27].values[0]).split(":")[1];
//        for(Iterator iterator = jsonString.iterator(); iterator.hasNext();){
//            ArrayList string = (ArrayList) iterator.next();
//        System.out.println(string);
        for (Iterator iterator2 = jsonString.iterator(); iterator2.hasNext(); ) {
            HashMap object = (HashMap) iterator2.next();
//                System.err.println(object.get("Name"));
            System.err.println(object.get("values"));
            if (object.get("Name").toString().equals("id")) {
                testRunStepId = object.get("values").toString();
                System.out.println(testRunStepId);
            }
            if (object.get("Name").toString().equals("expected")) {
                testActual = object.get("values").toString();
                System.out.println(testActual);
            }
        }
    }
}
