package ru.stepan.yourcinema.common.persistence;

import lombok.experimental.UtilityClass;
import org.hibernate.exception.ConstraintViolationException;
import org.postgresql.util.PSQLException;
import org.postgresql.util.ServerErrorMessage;

@UtilityClass
public class DatabaseConstraints {
    public static boolean isViolationOf(Throwable error, String constraintName) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof ConstraintViolationException violation
                    && constraintName.equals(violation.getConstraintName())) {
                return true;
            }
            // Hibernate can omit the constraint name for PostgreSQL exclusion violations.
            if (cause instanceof PSQLException postgresError) {
                ServerErrorMessage detail = postgresError.getServerErrorMessage();
                if (detail != null && constraintName.equals(detail.getConstraint())) {
                    return true;
                }
            }
        }
        return false;
    }
}
