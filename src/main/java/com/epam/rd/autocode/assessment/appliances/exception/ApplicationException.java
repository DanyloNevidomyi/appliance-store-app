package com.epam.rd.autocode.assessment.appliances.exception;

import lombok.Getter;

import java.util.Arrays;

@Getter
public abstract class ApplicationException extends RuntimeException {

    private final String messageKey;
    private final transient Object[] args;

    protected ApplicationException(String messageKey, Object... args) {
        super(messageKey + " " + Arrays.toString(args));
        this.messageKey = messageKey;
        this.args = args;
    }
}
