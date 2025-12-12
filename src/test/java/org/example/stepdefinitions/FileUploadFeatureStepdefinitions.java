package org.example.stepdefinitions;

import io.cucumber.java.en.And;
import io.cucumber.java.en.When;
import net.thucydides.core.annotations.Steps;
import org.example.pagesteps.FileUploadFeaturePageSteps;

/**************************************************
 * Purpose: step definitions for ffeatures
 ******************************************************/
public class FileUploadFeatureStepdefinitions {
    /**************************************************
     * Purpose: annotating steps with class object instaces
     ******************************************************/
    @Steps
    FileUploadFeaturePageSteps fileuploadsteps;

    /**************************************************
     * Purpose: step definitions
     ******************************************************/
    @And("user navigates to the tab")
    public void user_navigates_to_the_tab() {
        fileuploadsteps.verifyNavigateToTab();
    }

    @When("user navigates to the software upload section")
    public void user_navigates_to_the_software_upload_section() {

    }

}
