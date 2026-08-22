package io.github.adsa06.ormsql.exception;

public class ObjectRelationMappingException extends RuntimeException {

    public ObjectRelationMappingException(String message) {
        super(message);
    }

    public ObjectRelationMappingException(String message, Throwable cause) {
        super(message, cause);
    }
}
