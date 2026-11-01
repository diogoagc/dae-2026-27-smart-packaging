package pt.ulo.estg.dei.ei.dae.academics.exceptions;

import jakarta.ejb.ApplicationException;

@ApplicationException(rollback = true)
public class MyEntityExistsException extends Exception {
    public MyEntityExistsException(String message) {
        super(message);
    }
}
