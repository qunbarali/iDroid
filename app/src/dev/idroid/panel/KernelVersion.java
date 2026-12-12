// SPDX-License-Identifier: GPL-3.0-or-later

package dev.idroid.panel;

/**
 * The Linux kernel floor for a processor, kept free of Android types so the version
 * comparisons can be checked in host tests (tests/host/KernelVersionTest.java).
 */
final class KernelVersion {
    private KernelVersion() { }

    /** The release ikernel needs, as words for the guide: see Setup.kernelOk for why. */
    static String needed(Boolean pauth) {
        return Boolean.FALSE.equals(pauth) ? "4.19" : "5.13";
    }

    /** Whether a kernel release ("4.19.157-perf+", "5.10.43-android12-...") is at least major.minor. */
    static boolean atLeast(String release, int majorNeeded, int minorNeeded) {
        String[] v = release.split("[.-]");
        try {
            int major = Integer.parseInt(v[0]), minor = Integer.parseInt(v[1]);
            return major > majorNeeded || (major == majorNeeded && minor >= minorNeeded);
        } catch (RuntimeException e) {
            return true;  // unreadable: do not block a device on a version string's shape
        }
    }

    /** Allowed only by the experimental 4.19 floor: below the 5.10 floor used before it. */
    static boolean experimental(String release, Boolean pauth) {
        return Boolean.FALSE.equals(pauth) && atLeast(release, 4, 19)
                && !atLeast(release, 5, 10);
    }
}
