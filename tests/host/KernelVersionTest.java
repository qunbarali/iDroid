// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

/** Host JVM unit tests for the kernel floor (KernelVersion), OnePlus 8T included. */
public final class KernelVersionTest {
    private static void check(boolean cond, String msg) {
        if (!cond) throw new AssertionError(msg);
    }

    public static void main(String[] args) {
        // The OnePlus 8T on stock OxygenOS 13: Snapdragon 865 (no PAuth), kernel 4.19.
        check(KernelVersion.atLeast("4.19.157-perf+", 4, 19), "8T kernel meets 4.19");
        check(KernelVersion.experimental("4.19.157-perf+", Boolean.FALSE),
                "8T kernel is experimental, not refused");
        check("4.19".equals(KernelVersion.needed(Boolean.FALSE)), "non-PAuth floor is 4.19");

        // Below the floor stays refused; at the old floor it is no longer experimental.
        check(!KernelVersion.atLeast("4.14.190-perf+", 4, 19), "4.14 is below 4.19");
        check(!KernelVersion.experimental("4.14.190-perf+", Boolean.FALSE),
                "4.14 is refused, not experimental");
        check(KernelVersion.atLeast("5.10.43-android12-9-00001", 4, 19), "5.10 meets 4.19");
        check(!KernelVersion.experimental("5.10.43-android12-9-00001", Boolean.FALSE),
                "5.10 is not experimental");
        check(KernelVersion.experimental("5.4.210-perf+", Boolean.FALSE),
                "5.4 is allowed but experimental");
        check(KernelVersion.atLeast("4.19.0", 4, 19), "4.19.0 meets 4.19 exactly");
        check(KernelVersion.atLeast("6.1.75-android14-11", 5, 13), "6.1 meets 5.13");
        check(!KernelVersion.atLeast("5.10.43", 5, 13), "5.10 does not meet 5.13");

        // PAuth and unknown processors keep the 5.13 floor in words.
        check("5.13".equals(KernelVersion.needed(Boolean.TRUE)), "PAuth floor is 5.13");
        check("5.13".equals(KernelVersion.needed(null)), "unknown floor is 5.13");
        check(!KernelVersion.experimental("4.19.157-perf+", Boolean.TRUE),
                "a PAuth processor gets no 4.19 floor");
        check(!KernelVersion.experimental("4.19.157-perf+", null),
                "an unknown processor gets no 4.19 floor");

        // An unreadable release does not block the device on its shape alone.
        check(KernelVersion.atLeast("unknown", 5, 13), "unreadable release is not refused");

        System.out.println("done");
    }
}
