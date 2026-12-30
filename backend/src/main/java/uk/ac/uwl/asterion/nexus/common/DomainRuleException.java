package uk.ac.uwl.asterion.nexus.common;

import org.springframework.http.HttpStatus;

public class DomainRuleException extends RuntimeException {
    private final String ruleCode;
    private final HttpStatus status;

    public DomainRuleException(String ruleCode, HttpStatus status, String message) {
        super(message);
        this.ruleCode = ruleCode;
        this.status = status;
    }

    public String getRuleCode() { return ruleCode; }
    public HttpStatus getStatus() { return status; }
}
