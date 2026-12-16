/*
 * Copyright (C) 2026 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.internal.os;

/**
 * Formatting for ContactsProvider2 freeze diagnostics.
 *
 * <p>Records caller, target, cached-connection use and thaw
 * reason. Does not thaw a process or exempt anyone from the freezer.
 */
public final class ContactsProviderFreezeTrace {
    public static final String PROVIDER_CLASS =
            "com.android.providers.contacts.ContactsProvider2";
    private static final long CLIENT_CACHE_LOG_WINDOW_MS = 10_000L;

    private static long sLastClientCacheLogMs;

    private ContactsProviderFreezeTrace() {}

    public static boolean isContactsProviderClass(String className) {
        return PROVIDER_CLASS.equals(className);
    }

    /** Authorities published by {@link #PROVIDER_CLASS}. */
    public static boolean isContactsAuthority(String authority) {
        return "com.android.contacts".equals(authority) || "contacts".equals(authority);
    }

    public static boolean isDialerProcess(String processName) {
        return "com.android.dialer".equals(processName)
                || "com.android.incallui".equals(processName);
    }

    /**
     * Trace an existing-provider return that observed a frozen or pending host
     * before oom update. Callers leave the process frozen unless some other
     * path thaws it.
     */
    public static boolean shouldTraceFrozenAcquisition(boolean contactsProvider,
            boolean frozenBefore, boolean pendingBefore) {
        return contactsProvider && (frozenBefore || pendingBefore);
    }

    public static String acquisitionMessage(int callerPid, int callerUid, String callerPackage,
            String callerProcess, int hostPid, String hostProcess, boolean frozenBefore,
            boolean pendingBefore, boolean frozenAfter, boolean pendingAfter,
            boolean cachedConnection, boolean stable) {
        return "Scout contacts acquire"
                + " caller=" + callerPid + "/" + callerUid
                + " pkg=" + text(callerPackage)
                + " proc=" + text(callerProcess)
                + " host=" + hostPid + "/" + text(hostProcess)
                + " frozen=" + frozenBefore + "->" + frozenAfter
                + " pending=" + pendingBefore + "->" + pendingAfter
                + " cached=" + cachedConnection
                + " stable=" + stable;
    }

    public static String thawMessage(int pid, String processName, int reason, boolean frozen) {
        return "Scout contacts thaw pid=" + pid
                + " " + text(processName)
                + " reason=" + reason
                + " wasFrozen=" + frozen;
    }

    public static String clientCacheMessage(String processName, String authority, boolean stable) {
        return "Scout contacts cached-provider proc=" + text(processName)
                + " auth=" + text(authority)
                + " stable=" + stable;
    }

    /** Only BR_FROZEN_REPLY provides a sender. The thaw-time check has no caller. */
    public static String killMessage(int targetPid, int fromPid, String reason) {
        return "Scout contacts freezer-kill target=" + targetPid
                + " caller=" + (fromPid > 0 ? Integer.toString(fromPid) : "unknown")
                + " reason=" + reason;
    }

    /** One Dialer cache-hit line per process per window. */
    public static boolean shouldLogClientCacheHit(long nowMs) {
        if (nowMs < sLastClientCacheLogMs + CLIENT_CACHE_LOG_WINDOW_MS) {
            return false;
        }
        sLastClientCacheLogMs = nowMs;
        return true;
    }

    private static String text(String value) {
        return value == null ? "?" : value;
    }
}
