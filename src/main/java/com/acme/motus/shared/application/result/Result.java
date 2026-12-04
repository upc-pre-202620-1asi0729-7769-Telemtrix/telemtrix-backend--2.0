package com.acme.motus.shared.application.result;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Railway-oriented result type returned by command services.
 *
 * @param <T> success value type
 * @param <E> failure type (usually {@link ApplicationError})
 */
public sealed interface Result<T, E> permits Result.Success, Result.Failure {

    record Success<T, E>(T value) implements Result<T, E> {
    }

    record Failure<T, E>(E error) implements Result<T, E> {
    }

    static <T, E> Result<T, E> success(T value) {
        return new Success<>(value);
    }

    static <T, E> Result<T, E> failure(E error) {
        return new Failure<>(error);
    }

    default boolean isSuccess() {
        return this instanceof Success<T, E>;
    }

    default boolean isFailure() {
        return this instanceof Failure<T, E>;
    }

    /**
     * Transforms the success value, leaving a failure untouched.
     */
    default <U> Result<U, E> map(Function<? super T, ? extends U> mapper) {
        return switch (this) {
            case Success<T, E> s -> new Success<U, E>(mapper.apply(s.value()));
            case Failure<T, E> f -> new Failure<U, E>(f.error());
        };
    }

    /**
     * Chains another operation that itself returns a Result.
     */
    default <U> Result<U, E> flatMap(Function<? super T, Result<U, E>> mapper) {
        return switch (this) {
            case Success<T, E> s -> mapper.apply(s.value());
            case Failure<T, E> f -> new Failure<U, E>(f.error());
        };
    }

    /**
     * Transforms the failure, leaving a success untouched.
     */
    default <F> Result<T, F> mapError(Function<? super E, ? extends F> mapper) {
        return switch (this) {
            case Success<T, E> s -> new Success<T, F>(s.value());
            case Failure<T, E> f -> new Failure<T, F>(mapper.apply(f.error()));
        };
    }

    /**
     * Turns a failure into a success using the given recovery function.
     */
    default Result<T, E> recover(Function<? super E, ? extends T> recovery) {
        return switch (this) {
            case Success<T, E> s -> s;
            case Failure<T, E> f -> new Success<T, E>(recovery.apply(f.error()));
        };
    }

    /**
     * @return the success value wrapped in an Optional, or empty for a failure.
     */
    default Optional<T> toOptional() {
        return switch (this) {
            case Success<T, E> s -> Optional.ofNullable(s.value());
            case Failure<T, E> f -> Optional.empty();
        };
    }

    /**
     * @return the success value, or {@code other} when this is a failure.
     */
    default T getOrElse(T other) {
        return switch (this) {
            case Success<T, E> s -> s.value();
            case Failure<T, E> f -> other;
        };
    }

    default T getOrElseGet(Supplier<? extends T> supplier) {
        return switch (this) {
            case Success<T, E> s -> s.value();
            case Failure<T, E> f -> supplier.get();
        };
    }

    /**
     * Collapses both branches into a single value.
     */
    default <R> R fold(Function<? super T, ? extends R> onSuccess, Function<? super E, ? extends R> onFailure) {
        return switch (this) {
            case Success<T, E> s -> onSuccess.apply(s.value());
            case Failure<T, E> f -> onFailure.apply(f.error());
        };
    }
}
