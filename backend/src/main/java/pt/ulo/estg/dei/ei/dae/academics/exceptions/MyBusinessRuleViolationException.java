package pt.ulo.estg.dei.ei.dae.academics.exceptions;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class MyBusinessRuleViolationException extends Exception {
    public MyBusinessRuleViolationException(String message) {
        super(message);
    }
}
