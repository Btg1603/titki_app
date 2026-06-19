package com.ptithcm.tiki_app.utils;

/**
 * Wrapper class for API responses to handle success/error uniformly.
 * Can be used with sealed class pattern or as a simple result holder.
 */
public abstract class ApiResult<T> {

    public static class Success<T> extends ApiResult<T> {
        public final T data;

        public Success(T data) {
            this.data = data;
        }
    }

    public static class Error<T> extends ApiResult<T> {
        public final Exception exception;
        public final String message;
        public final int code;

        public Error(Exception exception, String message, int code) {
            this.exception = exception;
            this.message = message;
            this.code = code;
        }

        public Error(Exception exception, String message) {
            this(exception, message, -1);
        }

        public Error(String message) {
            this(null, message, -1);
        }
    }

    public static class Loading<T> extends ApiResult<T> {
    }

    // Helper methods
    public boolean isSuccess() {
        return this instanceof Success;
    }

    public boolean isError() {
        return this instanceof Error;
    }

    public boolean isLoading() {
        return this instanceof Loading;
    }

    @SuppressWarnings("unchecked")
    public T getOrNull() {
        if (this instanceof Success) {
            return ((Success<T>) this).data;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public Exception getExceptionOrNull() {
        if (this instanceof Error) {
            return ((Error<T>) this).exception;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public String getMessageOrNull() {
        if (this instanceof Error) {
            return ((Error<T>) this).message;
        }
        return null;
    }
}

