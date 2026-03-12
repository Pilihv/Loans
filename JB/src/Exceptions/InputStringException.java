package Exceptions;

import java.lang.Exception;

public class InputStringException extends Exception {
    public InputStringException() {
        super("Expected a string, received something different.");
    }
}
