/*
 * Copyright (C) 2026 The Scout Authors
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

package android.os;

import android.content.res.Resources;

/**
 * Taku behavior compiled into this tree stays off for lineage_scout.
 *
 * <p>lineage_scout_taku ({@code SCOUT_TAKU=true}) turns it on with the readonly property
 * {@code ro.scout.taku} or by overlaying {@code config_scout_taku}. Either one is enough.
 * HOME selection still also requires {@code ro.taku.home.package=org.agentos.agent}, which the
 * product makefile sets only for that lunch target.
 *
 * @hide
 */
public final class ScoutTaku {
    public static final String PROPERTY = "ro.scout.taku";

    private ScoutTaku() {}

    public static boolean enabled() {
        if (SystemProperties.getBoolean(PROPERTY, false)) {
            return true;
        }
        try {
            return Resources.getSystem().getBoolean(
                    com.android.internal.R.bool.config_scout_taku);
        } catch (Resources.NotFoundException ignored) {
            return false;
        }
    }
}
