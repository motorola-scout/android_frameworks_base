/*
 * Copyright (C) 2026 Taku OS contributors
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

package com.android.server.audio;

import android.os.Process;

import java.util.Set;

/** Publishes window-manager ownership without making audio calls under the window lock. */
public final class DedicatedDisplayAudioPolicy {
    private static final String DISPLAY_NAME = "Taku-Independent-Screen";
    private static volatile Set<Integer> sMutedUids = Set.of();
    private static Runnable sOnChange;

    private DedicatedDisplayAudioPolicy() {}

    public static boolean isDedicatedHost(int ownerUid, String name) {
        return (ownerUid == Process.ROOT_UID || ownerUid == Process.SYSTEM_UID
                || ownerUid == Process.SHELL_UID)
                && name != null
                && (DISPLAY_NAME.equals(name) || name.startsWith(DISPLAY_NAME + "-"));
    }

    static boolean shouldMute(int uid) {
        return sMutedUids.contains(uid);
    }

    static synchronized void setOnChange(Runnable onChange) {
        sOnChange = onChange;
    }

    /** The listener only queues work on the playback monitor's handler. */
    public static synchronized void publish(Set<Integer> mutedUids) {
        if (!sMutedUids.equals(mutedUids)) {
            sMutedUids = Set.copyOf(mutedUids);
            if (sOnChange != null) {
                sOnChange.run();
            }
        }
    }
}
