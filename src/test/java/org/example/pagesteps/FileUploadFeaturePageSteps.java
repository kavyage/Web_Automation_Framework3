package org.example.pagesteps;

import net.thucydides.core.annotations.Step;
import org.example.pages.FileUploadFeaturePage;

/****************************************
 * Purpose: FileUploadPageSteps factory
 ************************/

public class FileUploadFeaturePageSteps {

    /***************************************
     * purpose: annotating steps with actions
     ************************/
//    @Step
    /***
     * purpose: class object instaces
     */
    FileUploadFeaturePage fileuploadpage;

    {
        fileuploadpage.navigateToTab();
    }

    @Step
    public void verifSoftwareUploadLable() {
        fileuploadpage.isSoftwareUploadLablePresent();
    }

    public void verifyNavigateToTab() {
    }
}
