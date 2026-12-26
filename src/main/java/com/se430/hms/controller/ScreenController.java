package com.se430.hms.controller;

import com.se430.hms.ApplicationContext;
import com.se430.hms.service.OperationResult;
import com.se430.hms.util.HospitalException;
import com.se430.hms.view.Navigator;
import java.util.function.Supplier;

/** Behaviour shared by every screen. */
abstract class ScreenController {

    protected final Navigator navigator;
    protected final ApplicationContext context;

    protected ScreenController(Navigator navigator) {
        this.navigator = navigator;
        this.context = navigator.context();
    }

    /** Runs an operation and reports its result. Returns whether it succeeded. */
    protected boolean run(Supplier<OperationResult<?>> operation) {
        try {
            navigator.notifySuccess(operation.get().message());
            return true;
        } catch (HospitalException e) {
            navigator.notifyError(e.getMessage());
            return false;
        }
    }
}
