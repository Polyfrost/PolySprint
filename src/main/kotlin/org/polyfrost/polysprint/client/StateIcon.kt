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

import org.polyfrost.compose.render.PolyColor
import org.polyfrost.compose.render.RenderContext

enum class StateIcon(vararg rows: String) {
    SPRINT(
        ".....##.",
        ".....##.",
        "..#####.",
        ".#..##.#",
        "....##..",
        "...#..#.",
        "..#...#.",
        ".#....##",
    ),
    SNEAK(
        "........",
        "...##...",
        "...##...",
        ".######.",
        "...##...",
        "..####..",
        ".#....#.",
        ".##..##.",
    ),
    FLY(
        "...##...",
        "..####..",
        ".######.",
        "##.##.##",
        "...##...",
        "...##...",
        "...##...",
        "...##...",
    );

    private val runs: IntArray = buildList {
        rows.forEachIndexed { row, line ->
            var col = 0
            while (col < line.length) {
                if (line[col] != '#') {
                    col++
                    continue
                }
                val start = col
                while (col < line.length && line[col] == '#') col++
                add(start)
                add(row)
                add(col - start)
            }
        }
    }.toIntArray()

    fun draw(ctx: RenderContext, x: Float, y: Float, pixel: Float, color: PolyColor) {
        for (i in runs.indices step 3) {
            ctx.rect(x + runs[i] * pixel, y + runs[i + 1] * pixel, runs[i + 2] * pixel, pixel, color)
        }
    }

    companion object {
        const val SIZE = 8
    }
}
