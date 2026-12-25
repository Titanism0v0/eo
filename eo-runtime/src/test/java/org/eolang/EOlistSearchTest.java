/*
 * SPDX-FileCopyrightText: Copyright (c) 2016-2026 Objectionary.com
 * SPDX-License-Identifier: MIT
 */

package org.eolang;

import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Tests list searches on elements that expose only as-bytes.
 * @since 0.73.3
 */
final class EOlistSearchTest {

    @ParameterizedTest
    @CsvSource({
        "index-of,42,1",
        "index-of,99,-1",
        "last-index-of,42,2",
        "last-index-of,99,-1"
    })
    void findsIndexByBytes(final String method, final byte wanted, final int expected) {
        MatcherAssert.assertThat(
            "the index must be found by comparing as-bytes",
            new Dataized(EOlistSearchTest.search(method, wanted)).asNumber().intValue(),
            Matchers.equalTo(expected)
        );
    }

    @ParameterizedTest
    @CsvSource({"42,true", "99,false"})
    void findsMembershipByBytes(final byte wanted, final boolean expected) {
        MatcherAssert.assertThat(
            "membership must be found by comparing as-bytes",
            new Dataized(EOlistSearchTest.search("contains", wanted)).asBool(),
            Matchers.equalTo(expected)
        );
    }

    /**
     * Search a list of bytes-only objects, including a repeated value.
     * @param method List search method
     * @param wanted Byte to search for
     * @return Search result
     */
    private static Phi search(final String method, final byte wanted) {
        final Phi list = new PhApplication(
            Phi.Φ.take("list"),
            0,
            new Data.ToPhi(
                new Phi[] {
                    EOlistSearchTest.element((byte) 23),
                    EOlistSearchTest.element((byte) 42),
                    EOlistSearchTest.element((byte) 42)
                }
            )
        );
        return new PhApplication(list.take(method), 0, EOlistSearchTest.element(wanted));
    }

    /**
     * Make an object that provides only as-bytes, without a decorator or eq.
     * @param value Byte value
     * @return Bytes-only object
     */
    private static Phi element(final byte value) {
        return new PhDefault(
            new Attrs(
                new Attr(
                    "as-bytes",
                    new AtComposite(new PhDefault(), self -> new Data.ToPhi(new byte[] {value}))
                )
            )
        );
    }
}
