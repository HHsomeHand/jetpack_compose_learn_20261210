package com.example.wechat.ui

import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun P166Test() {
    IntrinsicRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Text(
            text = "left",
            modifier = Modifier
                .wrapContentWidth(Alignment.Start)
                .layoutId("main")
        )
        VerticalDivider(
            color = Color.Black,
            thickness = 4.dp,
            modifier = Modifier
                .wrapContentWidth(Alignment.CenterHorizontally)
                .fillMaxHeight()
                .layoutId("divider")
        )
        Text(
            text = "Right",
            fontSize = 90.sp,
            modifier = Modifier
                .wrapContentWidth(Alignment.End)
                .layoutId("main")
        )

    }
}

@Composable
fun IntrinsicRow(modifier: Modifier, content: @Composable () -> Unit) {
    Layout(
        content = content,
        modifier = modifier,
        measurePolicy = object : MeasurePolicy {
            override fun MeasureScope.measure(
                measurables: List<Measurable>,
                constraints: Constraints
            ): MeasureResult {
//                var divideConstraints = constraints.copy(minWidth = 0)
//                var mainPlaceables = measurables.filter {
//                    it.layoutId == "main"
//                }.map {
//                    it.measure(constraints)
//                }
//
//                var devidePlaceable = measurables.first { it.layoutId == "divider" }.measure(divideConstraints)
//                var midPos = constraints.maxWidth / 2
//                return layout(constraints.maxWidth, constraints.maxHeight) {
//                    mainPlaceables.forEach {
//                        it.placeRelative(0, 0)
//                    }
//                    devidePlaceable.placeRelative(midPos, 0)
//                }

                val placeables = measurables.map { measurable ->
                    measurable.measure(constraints)
                }

                return layout(constraints.maxWidth, constraints.maxHeight) {
                    placeables.forEach { placeable ->
                        placeable.placeRelative(0, 0)
                    }
                }
            }

            override fun IntrinsicMeasureScope.minIntrinsicHeight(
                measurables: List<IntrinsicMeasurable>,
                width: Int
            ): Int {
                var maxHeight = 0
                measurables.forEach {
                    maxHeight = it.minIntrinsicHeight(width).coerceAtLeast(maxHeight)
                }
                return maxHeight
            }
        }
    )
}

