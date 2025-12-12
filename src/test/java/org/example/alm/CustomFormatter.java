package org.example.alm;


import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.*;

public class CustomFormatter implements ConcurrentEventListener {
    public static String stepName;
//    pubilc CustomFormatter(){
//}

    public EventHandler<TestStepStarted> stepHandler = new EventHandler<TestStepStarted>() {
        @Override
        public void receive(TestStepStarted event) {
            handleTestStepStarted(event);
        }
    };

    public EventHandler<TestStepFinished> getExceptionmessage = new EventHandler<TestStepFinished>() {
        @Override
        public void receive(TestStepFinished event) {
            getException(event);
        }
    };

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        // TODO Auto-generated method stub
        publisher.registerHandlerFor(TestStepStarted.class, stepHandler);
        publisher.registerHandlerFor(TestStepFinished.class, getExceptionmessage);
    }

    public void receive(TestStepStarted event) {
        handleTestStepStarted(event);
    }

    private void handleTestStepStarted(TestStepStarted event) {
        if (event.getTestStep() instanceof PickleStepTestStep) {
            PickleStepTestStep testStep = (PickleStepTestStep) event.getTestStep();
//            if(DriverManager.get()!=null){
//            DriverManager.remove()
//            DriverManager.set(testStep);
//            }
            stepName = testStep.getStep().getText();
            System.out.println(stepName + "****** step name");
//            DriverManager.getparam.setStepName(stepName);
        }
    }

    public void getException(TestStepFinished event) {
//       DriverManager.setExec(event);
        if (event.getResult().getError() != null) {
            System.err.println(event.getResult().getError().getMessage() + "Here is Exception");
//            DriverManager.getparam.setExceptionmessage(event.getResult().getError().getMessage().replaceAll("<", "").replaceAll;
        }
    }

}
