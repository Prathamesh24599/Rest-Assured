package api.retry;

import java.net.ConnectException;
import java.net.SocketTimeoutException;
import java.net.UnknownHostException;
import javax.net.ssl.SSLException;

public final class InfrastructureFailureDetector {

    private InfrastructureFailureDetector() {
    }

    public static boolean isInfrastructureFailure(Throwable throwable) {
        Throwable current = throwable;

        while (current != null) {
            if (current instanceof SocketTimeoutException
                    || current instanceof ConnectException
                    || current instanceof UnknownHostException
                    || current instanceof SSLException) {
                return true;
            }

            String className = current.getClass().getName();
            String message = current.getMessage();

            if (containsInfrastructureSignal(className)
                    || containsInfrastructureSignal(message)) {
                return true;
            }

            current = current.getCause();
        }

        return false;
    }

    private static boolean containsInfrastructureSignal(String value) {
        if (value == null) {
            return false;
        }

        String normalizedValue = value.toLowerCase();

        return normalizedValue.contains("timeout")
                || normalizedValue.contains("connection reset")
                || normalizedValue.contains("connection refused")
                || normalizedValue.contains("unknownhost")
                || normalizedValue.contains("network is unreachable")
                || normalizedValue.contains("temporary failure")
                || normalizedValue.contains("ssl")
                || normalizedValue.contains("broken pipe")
                || normalizedValue.contains("no route to host")
                || normalizedValue.contains("connection timed out");
    }
}
