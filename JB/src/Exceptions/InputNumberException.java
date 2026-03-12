package Exceptions;

import java.lang.Exception;

public class InputNumberException extends Exception {
    public InputNumberException() {
        super("Expected a number, received something different.");
    }
}
