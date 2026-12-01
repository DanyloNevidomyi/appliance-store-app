package com.epam.rd.autocode.assessment.appliances.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class OrderLockedException extends ApplicationException {

    public OrderLockedException(Long orderId) {
        super("error.order.locked", orderId);
    }
}
