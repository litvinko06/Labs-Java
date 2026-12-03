package com.company.lambda;

import java.util.function.LongFunction;
import java.util.function.LongPredicate;
import java.util.function.LongUnaryOperator;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

public final class PerfectNumbers {


    public static final long MAX_LIMIT = 1_000_000;


    public static final LongUnaryOperator SUM_OF_PROPER_DIVISORS = n -> n < 2
            ? 0
            : 1 + LongStream.iterate(2, i -> i * i <= n, i -> i + 1)
                    .filter(i -> n % i == 0)
                    .map(i -> i == n / i ? i : i + n / i)
                    .sum();

    public static final LongPredicate IS_PERFECT =
            n -> n > 1 && SUM_OF_PROPER_DIVISORS.applyAsLong(n) == n;

    public static final LongFunction<String> DECOMPOSITION = n -> n + " = "
            + LongStream.rangeClosed(1, n / 2)
                    .filter(i -> n % i == 0)
                    .mapToObj(Long::toString)
                    .collect(Collectors.joining(" + "));

    public static final Predicate<String> IS_VALID_LIMIT = s -> s != null
            && s.trim().matches("\\d{1,7}")
            && Long.parseLong(s.trim()) >= 1
            && Long.parseLong(s.trim()) <= MAX_LIMIT;

    private PerfectNumbers() {
    }


    public static long[] findPerfectNumbers(long limit) {
        if (limit < 1) {
            throw new IllegalArgumentException("Межа має бути додатним числом: " + limit);
        }
        return LongStream.rangeClosed(2, limit)
                .filter(IS_PERFECT)
                .toArray();
    }
}
