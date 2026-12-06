package com.hybrid.automation.hooks;

import io.cucumber.plugin.ConcurrentEventListener;
import io.cucumber.plugin.event.EventPublisher;
import io.cucumber.plugin.event.TestCaseFinished;
import io.cucumber.plugin.event.TestStepFinished;

/**
 * Lightweight Cucumber event listener that captures the exact Throwable from any failed
 * step or hook on the current thread so ExtentReportManager logs full failure details.
 */
public class CucumberErrorListener implements ConcurrentEventListener {

    private static final ThreadLocal<Throwable> LAST_ERROR = new ThreadLocal<>();

    @Override
    public void setEventPublisher(EventPublisher publisher) {
        publisher.registerHandlerFor(TestStepFinished.class, event -> {
            if (event.getResult().getError() != null) {
                LAST_ERROR.set(event.getResult().getError());
            }
        });
        publisher.registerHandlerFor(TestCaseFinished.class, event -> LAST_ERROR.remove());
    }

    public static Throwable consumeLastError() {
        Throwable error = LAST_ERROR.get();
        LAST_ERROR.remove();
        return error;
    }
}
