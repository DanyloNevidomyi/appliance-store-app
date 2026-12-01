package com.epam.rd.autocode.assessment.appliances.aspect;

import com.epam.rd.autocode.assessment.appliances.exception.ApplicationException;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class LoggingServices {

    @Pointcut("within(com.epam.rd.autocode.assessment.appliances.service.impl..*)")
    public void serviceLayer() {
    }

    @Around("serviceLayer()")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String method = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        log.debug("-> {}", method);
        try {
            Object result = joinPoint.proceed();
            log.debug("<- {} finished in {} ms", method, System.currentTimeMillis() - start);
            return result;
        } catch (ApplicationException e) {
            log.warn("<- {} rejected: {}", method, e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("<- {} failed: {}", method, e.toString());
            throw e;
        }
    }

    @AfterReturning("serviceLayer() && @annotation(loggable)")
    public void logBusinessEvent(JoinPoint joinPoint, Loggable loggable) {
        String event = loggable.value().isEmpty() ? joinPoint.getSignature().getName() : loggable.value();
        log.info("BUSINESS EVENT: {} (by {})", event, currentUser());
    }

    private String currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication == null ? "system" : authentication.getName();
    }
}
