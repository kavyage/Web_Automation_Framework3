package org.example.alm;

public class GetSet {
    static public String testCaseNameFromFeature = null;
    static public int iterCounter;
    static public String testSetId;
    static public boolean isThenExecuted;

    public String getTestCaseNameFromFeature() {
        return testCaseNameFromFeature;
    }

    public void setTestCaseNameFromFeature(String testCaseNameFromFeature) {
        GetSet.testCaseNameFromFeature = testCaseNameFromFeature;
    }

    public int getIterCounter() {
        return iterCounter;
    }

    public void setIterCounter(int iterCounter) {
        GetSet.iterCounter = iterCounter;
    }

    public String getTestSetId() {
        return testSetId;
    }

    public void setTestSetId(String testSetId) {
        GetSet.testSetId = testSetId;
    }

    public boolean isThenExecuted() {
        return isThenExecuted;
    }

    public void setThenExecuted(boolean isThenExecuted) {
        GetSet.isThenExecuted = isThenExecuted;
    }
}
