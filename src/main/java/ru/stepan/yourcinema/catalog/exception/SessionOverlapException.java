package ru.stepan.yourcinema.catalog.exception;

public class SessionOverlapException extends CatalogConflictException {
    public SessionOverlapException(Throwable cause) {
        super("The hall already has a scheduled session during this time", cause);
    }
}
