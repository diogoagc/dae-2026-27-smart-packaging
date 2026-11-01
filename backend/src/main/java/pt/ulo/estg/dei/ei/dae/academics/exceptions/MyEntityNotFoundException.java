package pt.ulo.estg.dei.ei.dae.academics.exceptions;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class MyEntityNotFoundException extends Exception {
    public MyEntityNotFoundException(String message) {
        super(message);
    }
}
