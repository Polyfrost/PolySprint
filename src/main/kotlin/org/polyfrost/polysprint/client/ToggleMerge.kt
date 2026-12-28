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

package org.polyfrost.polysprint.client

internal const val UNSYNCED = -1

/**
 * Picks between the PolySprint value and the one in options.txt. [synced] is what options.txt held when PolySprint last
 * read or wrote it, so a [stored] value that differs from it was changed outside of PolySprint
 */
internal fun mergeToggle(config: Boolean, stored: Boolean?, synced: Int): Boolean =
    if (stored == null || synced == UNSYNCED || syncedValue(stored) == synced) config else stored

internal fun syncedValue(value: Boolean?): Int = when (value) {
    null -> UNSYNCED
    true -> 1
    false -> 0
}
