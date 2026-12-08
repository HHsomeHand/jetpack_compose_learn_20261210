package com.example.wechat.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp


@Composable
fun LoveTextFieldV1(
    text: String,
    onTextChange: (String) -> Unit,
) {
    BasicTextField(
        text,
        onTextChange,
        textStyle = TextStyle(
            textAlign = TextAlign.Center
        ),
        decorationBox = { innerTextField ->
            Box(modifier = Modifier
                .borderBottom(Color.Black, 2.dp)
                .width(IntrinsicSize.Min)
                .defaultMinSize(minWidth = 20.dp)
            ) {
                innerTextField()

//                HorizontalDivider(
//                    thickness = 2.dp,
//                    modifier = Modifier
//                        .matchParentSize()
//                        .background(Color.Black)
//                )
            }
        },
//        singleLine = true,
//        modifier = Modifier.width(40.dp)
//        modifier = Modifier.wrapContentWidth()
    )
}

fun Modifier.borderBottom(color: Color, thickness: Dp) = this
    .lineBottom(color, thickness)
    .paddingBottom(thickness)

fun Modifier.lineBottom(color: Color, thickness: Dp) = this.drawWithContent {
    drawContent()

    val thicknessPx = thickness.toPx()

    val y = size.height - thicknessPx

    drawLine(
        color = color,
        start = Offset(0f, y),
        end =  Offset(size.width, y),
        strokeWidth = thicknessPx,
    )
}

fun Modifier.paddingBottom(padding: Dp) = this.padding(
    PaddingValues(bottom = padding)
)