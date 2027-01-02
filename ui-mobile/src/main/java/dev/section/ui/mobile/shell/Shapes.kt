package dev.section.ui.mobile.shell

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Rounds the outer corners of a list whose rows are drawn separately. */
internal fun listShape(index: Int, count: Int): RoundedCornerShape {
    val top = if (index == 0) 28.dp else 8.dp
    val bottom = if (index == count - 1) 28.dp else 8.dp
    return RoundedCornerShape(top, top, bottom, bottom)
}

/**
 * Rounds the outer corners of a grid whose cells are drawn separately.
 *
 * @param below whether the grid continues something above it.
 */
internal fun gridShape(
    index: Int,
    count: Int,
    columns: Int,
    below: Boolean = false
): RoundedCornerShape {
    val first = index % columns == 0
    val last = index % columns == columns - 1 || index == count - 1
    val top = index < columns && !below
    val bottom = index + columns >= count
    fun corner(outer: Boolean) = if (outer) 28.dp else 10.dp
    return RoundedCornerShape(
        topStart = corner(top && first),
        topEnd = corner(top && last),
        bottomEnd = corner(bottom && last),
        bottomStart = corner(bottom && first),
    )
}
