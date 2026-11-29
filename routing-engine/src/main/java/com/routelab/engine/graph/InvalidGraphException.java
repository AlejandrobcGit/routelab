package com.routelab.engine.graph;

/**
 * Fallo de validación del dominio: lleva un código estable, un motivo legible y el elemento
 * ofensor, para que quien recibe el error sepa qué debe cambiar.
 */
public class InvalidGraphException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final GraphErrorCode errorCode;
    private final String reason;
    private final String offendingElement;

    public InvalidGraphException(GraphErrorCode errorCode, String reason, String offendingElement) {
        super(reason + (offendingElement == null || offendingElement.isBlank()
                ? ""
                : " Elemento ofensor: " + offendingElement + "."));
        this.errorCode = errorCode;
        this.reason = reason;
        this.offendingElement = offendingElement;
    }

    public GraphErrorCode errorCode() {
        return errorCode;
    }

    public String reason() {
        return reason;
    }

    public String offendingElement() {
        return offendingElement;
    }
}
