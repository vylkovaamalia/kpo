package gateway.infrastructure.clients;

import gateway.application.exceptions.ServiceCommunicationException;
import org.springframework.web.client.*;

import java.net.SocketTimeoutException;
import java.net.http.HttpTimeoutException;
import java.util.concurrent.TimeoutException;
import java.util.function.Supplier;

final class ServiceCall {
    private final String service;

    ServiceCall(String service) {
        this.service = service;
    }

    <T> T execute(Supplier<T> request) {
        try {
            T result = request.get();
            if (result == null) {
                throw invalidResponse(null);
            }
            return result;
        } catch (RestClientResponseException ex) {
            int code = ex.getStatusCode().value();
            if (code == 504 || code == 408) {
                throw timeout(ex);
            }
            if (code == 503) {
                throw unavailable(ex);
            }
            if (ex.getStatusCode().is4xxClientError()) {
                throw new ServiceCommunicationException(code, service + ": " + ex.getStatusText(), ex);
            }
            throw invalidResponse(ex);
        } catch (RestClientException ex) {
            if (isTimeout(ex)) {
                throw timeout(ex);
            }
            if (ex instanceof ResourceAccessException) {
                throw unavailable(ex);
            }
            throw invalidResponse(ex);
        }
    }

    private boolean isTimeout(Throwable error) {
        for (Throwable cause = error; cause != null; cause = cause.getCause()) {
            if (cause instanceof HttpTimeoutException || cause instanceof SocketTimeoutException
                    || cause instanceof TimeoutException) {
                return true;
            }
        }
        return false;
    }

    ServiceCommunicationException invalidResponse(Throwable cause) {
        return new ServiceCommunicationException(502, service + " returned an invalid response", cause);
    }

    private ServiceCommunicationException unavailable(Throwable cause) {
        return new ServiceCommunicationException(503, service + " is unavailable", cause);
    }

    private ServiceCommunicationException timeout(Throwable cause) {
        return new ServiceCommunicationException(504, service + " timed out", cause);
    }
}
