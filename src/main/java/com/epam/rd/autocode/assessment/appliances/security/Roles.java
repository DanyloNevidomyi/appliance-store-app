package com.epam.rd.autocode.assessment.appliances.security;

public final class Roles {

    public static final String ADMIN = "ADMIN";
    public static final String EMPLOYEE = "EMPLOYEE";
    public static final String CLIENT = "CLIENT";

    public static final String STAFF_ONLY = "hasAnyRole('ADMIN', 'EMPLOYEE')";

    private Roles() {
    }
}
