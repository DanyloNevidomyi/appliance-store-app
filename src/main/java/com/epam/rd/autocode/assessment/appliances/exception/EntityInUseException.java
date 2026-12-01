package com.epam.rd.autocode.assessment.appliances.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class EntityInUseException extends ApplicationException {

    public EntityInUseException(String messageKey, Object... args) {
        super(messageKey, args);
    }
}
