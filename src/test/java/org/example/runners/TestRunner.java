package org.example.runners;

import io.cucumber.junit.CucumberOptions;
import net.serenitybdd.cucumber.CucumberWithSerenity;
import org.junit.runner.RunWith;

@RunWith(CucumberWithSerenity.class)
@CucumberOptions(
        plugin = {"pretty",
                "me.jvt.cucumber.report.PrettyReports:target/cucumberTestRun/cucumber",
//                "html:target/cucumberTestRun/HtmlReport/HtmlReports.html",
//                "json:target/cucumberTestRun/JsonReport/JsonReports.json",
                "pretty:target/cucumberTestRun/cucumber-pretty.txt",
                "usage: target/cucumberTestRun/cucumber-usage.json",
                "junit:target/cucumberTestRun/cucumber-results.xml",
//               "timeline:target/cucumberTestRun/Timeline",
//                "com.aventstack.extentreports.cucumber.adapter.ExtentCucumberAdapter:",
                "rerun: target/cucumberTestRun/fail.txt",
//                "org.example.serenity.aggregator.ReportAggregator"
        },
        features = "test/features",
        glue = {"org.example.stepdefinitions"},
        tags = "not @test_1234"
//        monochrome = true
)
public class TestRunner {
}
