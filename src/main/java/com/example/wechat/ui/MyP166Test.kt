package com.example.wechat.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max

@Composable
fun MyP166Test() {
    MyRow(
        left = {
            Text("left")
        },
        mid = {
            VerticalDivider(
                color = Color.Black,
                thickness = 4.dp
            )
        },
        right = {
            Text(
                text = "right",
                fontSize = 40.sp
            )
        }
    )
}

@Composable
fun MyRow(
    left: @Composable () -> Unit,
    mid: @Composable () -> Unit,
    right: @Composable () -> Unit,
    // modifier: Modifier = Modifier.width(200.dp)
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    val content = @Composable {
        Box(
            modifier = Modifier
                .wrapContentWidth(Alignment.Start)
//                .layoutId("aside")
        ) {
            left()
        }

        Box(
            modifier = Modifier
                .wrapContentWidth(Alignment.CenterHorizontally)
                .layoutId("divider")
        ) {
            mid()
        }

        Box(
            modifier = Modifier
                .wrapContentWidth(Alignment.End)
//                .layoutId("aside")
        ) {
            right()
        }
    }

    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->
        lateinit var divMeasure: Measurable

        var maxWidth = 0
        var maxHeight = 0

        var placeables = measurables.mapNotNull lb_map@{
            if (it.layoutId == "divider") {
                divMeasure = it
                return@lb_map null
            }

            val placeable = it.measure(constraints)

            maxWidth = max(maxWidth, placeable.width)
            maxHeight = max(maxHeight, placeable.height)

            placeable
        }

        placeables = placeables + divMeasure.measure(constraints.copy(maxHeight = maxHeight))

        layout(width = maxWidth, height = maxHeight) {
            placeables.forEach {
                it.place(0, 0)
            }
        }
    }
}