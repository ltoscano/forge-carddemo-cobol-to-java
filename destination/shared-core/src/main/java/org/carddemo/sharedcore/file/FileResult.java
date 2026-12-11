package org.carddemo.sharedcore.file;

import java.util.Optional;

/** A record, when there is one, and the condition the program tests. */
public record FileResult<R>(FileCondition condition, Optional<R> record) {

    public static <R> FileResult<R> of(FileCondition condition, R record) {
        return new FileResult<>(condition, Optional.of(record));
    }

    public static <R> FileResult<R> none(FileCondition condition) {
        return new FileResult<>(condition, Optional.empty());
    }
}
