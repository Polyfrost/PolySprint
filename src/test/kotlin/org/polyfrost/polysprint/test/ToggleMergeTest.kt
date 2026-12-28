/*
 * PolySprint - Toggle sprint and sneak with a keybind.
 *  Copyright (C) 2023  Polyfrost
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU Affero General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package org.polyfrost.polysprint.test

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.polyfrost.polysprint.client.UNSYNCED
import org.polyfrost.polysprint.client.mergeToggle
import org.polyfrost.polysprint.client.syncedValue

class ToggleMergeTest {
    private val booleans = listOf(true, false)

    @Test
    fun `config wins when options txt has no value`() {
        for (config in booleans) {
            for (synced in listOf(UNSYNCED, 0, 1)) {
                assertEquals(config, mergeToggle(config, null, synced))
            }
        }
    }

    @Test
    fun `config wins when the options txt value was never synced`() {
        for (config in booleans) {
            for (stored in booleans) {
                assertEquals(config, mergeToggle(config, stored, UNSYNCED))
            }
        }
    }

    @Test
    fun `config wins while options txt still holds the synced value`() {
        for (config in booleans) {
            for (stored in booleans) {
                assertEquals(config, mergeToggle(config, stored, syncedValue(stored)))
            }
        }
    }

    @Test
    fun `options txt wins when it changed since the last sync`() {
        for (config in booleans) {
            for (stored in booleans) {
                assertEquals(stored, mergeToggle(config, stored, syncedValue(!stored)))
            }
        }
    }
}
