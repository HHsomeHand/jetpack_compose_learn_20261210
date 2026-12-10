package com.example.wechat

import android.R
import android.R.attr.data
import android.os.Bundle
import android.util.Log.v
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.gestures.rememberTransformableState
import androidx.compose.foundation.gestures.transformable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.draw
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.wechat.ui.LoveTextFieldV1
import com.example.wechat.ui.MyP166Test
import com.example.wechat.ui.P166Test
import com.example.wechat.ui.theme.WeChatTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.text.Typography.degree
import kotlin.time.Duration.Companion.milliseconds
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            WeChatTheme {
                val hostState = remember { SnackbarHostState() }
                val coroutineScope = rememberCoroutineScope()

                val showSnackbar = showSnackbar@{ message: String ->
                    coroutineScope.launch {
                        hostState.showSnackbar(message)
                    }

                    return@showSnackbar
                }

                val hideSnackbar = hideSnackbar@{
                    hostState.currentSnackbarData?.dismiss()

                    return@hideSnackbar
                }

                Scaffold(
                    snackbarHost = { SnackbarHost(hostState = hostState) },
                    modifier = Modifier.fillMaxSize(),
                    ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .padding(innerPadding)
                    ) {
                        MainPage(showSnackbar, hideSnackbar)
                    }
                }
            }
        }
    }
}

@Composable
fun MainPage(
    showSnackbar: (String) -> Unit,
    hideSnackbar: () -> Unit
) {
    TransformerDemo()
}

@Composable
fun TransformerDemo() {
    var boxSize = 100.dp
    var offset by remember { mutableStateOf(Offset.Zero) }
    var rotationAngle by remember { mutableStateOf(0f) }
    var scale by remember { mutableStateOf(1f) }
    var transformableState = rememberTransformableState {
            zoomChange: Float, panChange: Offset, rotationChange: Float ->
        scale *= zoomChange
        offset += panChange
        rotationAngle += rotationChange
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .size(boxSize)
                .offset {
                    IntOffset(offset.x.roundToInt(), offset.y.roundToInt())
                }
                .rotate(rotationAngle) // 需要注意 offset 与 rotate 调用先后顺序
                .scale(scale)
                .background(Color.Green)
                .transformable(
                    state = transformableState,
                    lockRotationOnZoomPan = false
                )
        )
    }
}

@Composable
fun Favorite() {
    var isBig by remember { mutableStateOf(false) }
    var isFavorite by remember { mutableStateOf(false) }

    val buttonSize by animateDpAsState(
        targetValue = if (isBig) 32.dp else 24.dp
    )

    val buttonColor by animateColorAsState(
        targetValue = if (isFavorite) Color.Red else Color.Gray
    )

    if (buttonSize == 32.dp) {
        isBig = false
    }

    IconButton(
        onClick = {
            isFavorite = !isFavorite
            isBig = true
        },
    ) {
        Icon(
            Icons.Rounded.Favorite,
            contentDescription = null,
            tint = buttonColor,
            modifier = Modifier.size(buttonSize),
        )
    }
}

@Composable
fun AnimateContentSizeTest() {
    var isExpand by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.animateContentSize()
    ) {
        Button(onClick = {isExpand = !isExpand}) {
            if (isExpand) {
                Text("收起")
            } else {
                Text("展开")
            }
        }

        if (isExpand) {
            Text("""
                我好想做嘉然小姐的狗啊。

                可是嘉然小姐说她喜欢的是猫，我哭了。

                我知道既不是狗也不是猫的我为什么要哭的。因为我其实是一只老鼠。

                我从没奢望嘉然小姐能喜欢自己。我明白的，所有人都喜欢理解余裕上手天才打钱的萌萌的狗狗或者猫猫，没有人会喜欢阴湿带病的老鼠。

                但我还是问了嘉然小姐:“我能不能做你的狗?”

                我知道我是注定做不了狗的。但如果她喜欢狗，我就可以一直在身边看着她了，哪怕她怀里抱着的永远都是狗。

                可是她说喜欢的是猫。

                她现在还在看着我，还在逗我开心，是因为猫还没有出现，只有我这老鼠每天蹑手蹑脚地从洞里爬出来，远远地和她对视。

                等她喜欢的猫来了的时候，我就该重新滚回我的洞了吧。

                但我还是好喜欢她，她能在我还在她身边的时候多看我几眼吗？

                嘉然小姐说接下来的每个圣诞夜都要和大家一起过。我不知道大家指哪些人。好希望这个集合能够对我做一次胞吞。

                猫猫还在害怕嘉然小姐。

                我会去把她爱的猫猫引来的。

                我知道稍有不慎，我就会葬身猫口。

                那时候嘉然小姐大概会把我的身体好好地装起来扔到门外吧。

                那我就成了一包鼠条，嘻嘻。

                我希望她能把我扔得近一点，因为我还是好喜欢她。会一直喜欢下去的。

                我的灵魂透过窗户向里面看去，挂着的铃铛在轻轻鸣响，嘉然小姐慵懒地靠在沙发上，表演得非常温顺的橘猫坐在她的肩膀。壁炉的火光照在她的脸庞，我冻僵的心脏在风里微微发烫。
            """.trimIndent())
        }
    }
}

@Composable
fun PageSwitchTest() {
    var flag by remember { mutableStateOf(false) }

    AnimatedContent(
        targetState = flag,
        transitionSpec = {
            if (targetState) {
                // false -> true：新页从右进，旧页向左出
                slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
            } else {
                // true -> false：新页从左进，旧页向右出
                slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
            }
        }
    ) { curFlag ->
        if (curFlag) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xF1E7171))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {flag = !flag},
                contentAlignment = Alignment.Center,
            ) {
                Text("1")
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF3BDDCE))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {flag = !flag},
                contentAlignment = Alignment.Center,
            ) {
                Text("2")
            }
        }
    }
}

@Composable
fun AnimatedContentTest() {
    Row {
        var cnt by remember { mutableStateOf(0) }

        Button(onClick = { cnt++ }) {
            Text("Add")
        }

        AnimatedContent(targetState = cnt) { cnt ->
            Text("Count: $cnt")
        }
    }
}

@Composable
fun ClickToProcess() {
    var percent by remember { mutableStateOf(0.1f) }
    val percentAnim = animateFloatAsState(percent)

    Box(
        modifier = Modifier.size(400.dp),
        contentAlignment = Alignment.Center
    ) {
        MyDrawCircle(percentAnim.value)

        Button(onClick = {
            percent += 0.1f
        }) {
            Text("click me")
        }
    }
}

@Composable
fun MyDrawCircle(percent: Float) {
    val degree = percent * 360

    Canvas(modifier = Modifier
        .fillMaxSize()
        .padding(30.dp)
    ) {
        val minSide = min(size.width, size.height)

        val topLeft = Offset(
            x = (size.width - minSide) / 2,
            y = (size.height - minSide) / 2,
        )

        val size = Size(minSide, minSide)

        drawArc(
            color = Color(0xF1E7171), // 总进度圆环的背景色
            startAngle = 0f,
            sweepAngle = 360f,
            useCenter = false,
            topLeft = topLeft,
            size = size,
            style = Stroke(width = 20.dp.toPx())
        )

        drawArc(
            color = Color(0xFF3BDDCE), // 总进度圆环的背景色
            startAngle = -90f,
            sweepAngle = degree,
            useCenter = false,
            topLeft = topLeft,
            size = size,
            style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun DrawCircle() {
    Canvas(modifier = Modifier
        .size(375.dp)
        // .padding(30.dp)
    ) {
        drawCircle(
            color = Color(0xF1E7171), // 总进度圆环的背景色
            center = Offset(drawContext.size.width / 2f, drawContext.size.height / 2f),
            style = Stroke(width = 20.dp.toPx())
        )
        drawArc(
            color = Color(0xFF3BDDCE), // 加载进度圆弧的颜色
            startAngle = -90f,
            sweepAngle = 162f,
            useCenter = true,
            // style = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Round)
        )
    }
}

@Composable
fun Test() {
    val state = remember { mutableStateOf("1") }

    Column {
        Button(onClick = {
            state.value += "1"
        }) {
            Text("click me")
        }

        TestSub(state)
    }
}

@Composable
fun TestSub(s: MutableState<String>) {
    Text(s.value)
}

// class MutableData(var data: String)

@Stable
class MutableData(var data: String) {
    override fun equals(other: Any?): Boolean {
        if (javaClass != other?.javaClass) return false

        other as MutableData

        return data == other.data
    }

    override fun hashCode(): Int {
        return data.hashCode()
    }
}

@Composable
fun MutableDemo() {
    val mutable = remember { MutableData("Hello") }
    var state by remember { mutableStateOf(false) }
    if (state) {
        mutable.data = "World"
    }
    //WrapperText 显示会随着 state 的变化而变化
    Button(onClick = { state = true }) {
        WrapperText(mutable)
    }
}

@Composable
fun WrapperText(data: MutableData) {
    Text(data.data)
}

@Composable
fun ButtonPaddingTest() {
    Button(onClick = {}, modifier = Modifier.padding(20.dp).fillMaxWidth()) {
        Text("hello world")
    }
}

@Composable
fun IconButtonSample() {
    IconButton(
        onClick = {}
    ) {
        Column {
            BorderClip()

            Text("another")
        }
    }
}

@Composable
fun BorderClip() {
    val color = Color(0xFF1a73e8)

    Column {
        Box(modifier = Modifier
            .border(width = 5.dp, color = color)
            .clip(RoundedCornerShape(12.dp))
            .size(90.dp)
        )

        Spacer(modifier = Modifier.height(80.dp))

        Box(modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .border(width = 5.dp, color = color)
            .size(90.dp)
        )

        Spacer(modifier = Modifier.height(80.dp))

        Box(modifier = Modifier
            .border(
                width = 5.dp,
                color = color,
                shape = RoundedCornerShape(12.dp),
            )
            .size(90.dp)
        )
    }
}

@Composable
fun ScreenLoveTextField() {
    var text by remember { mutableStateOf("") }

    Column {
        LoveTextFieldV1(
            text,
            onTextChange = { newText ->
                text = newText
            }
        )

        LoveTextFieldV1(
            text,
            onTextChange = { newText ->
                text = newText
            }
        )

        LoveTextFieldV1(
            text,
            onTextChange = { newText ->
                text = newText
            }
        )
    }
}

@Composable
fun ScrollList() {
    var offsetY by remember { mutableStateOf(0f) }

    Column(
        modifier = Modifier
            .offset { IntOffset(0, offsetY.roundToInt()) }
            .draggable(
                state = rememberDraggableState {
                    offsetY += it
                },
                orientation = Orientation.Vertical
            )
    ) {
        for (i in 1 .. 100) {
            Text("item $i")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBarTest() {
    Column {
        LazyColumn {
            items(99) {
                Text("hello world")
            }
        }
    }
}

@Composable
fun DragTest() {
    var offsetX by remember { mutableStateOf(0f) }

    Text("Hello!", modifier = Modifier
        .offset { IntOffset(offsetX.roundToInt(), 0) }
        .draggable(
            state = rememberDraggableState {
                offsetX += it
            },
            orientation = Orientation.Horizontal
        )
    )
}

@Composable
fun ExpandAnimTest() {
    var isExpand by remember { mutableStateOf(false) }
    var lastExpandState by remember { mutableStateOf(false) }
    val heightAnim = remember { Animatable(0, Int.VectorConverter) }
    val scope = rememberCoroutineScope()
    val expandHeight = with(LocalDensity.current) { remember { 200.dp.roundToPx() } }

    Column {
        Text("hello world", modifier = Modifier.layout({ measurable, constraints ->
            val placeable = measurable.measure(constraints)

            if (heightAnim.value == 0) {
                scope.launch {
                    heightAnim.snapTo(placeable.height)
                }
            }

            if (isExpand != lastExpandState) {
                lastExpandState = isExpand

                scope.launch {
                    heightAnim.animateTo(if (isExpand) expandHeight else placeable.height)
                }
            }

            layout(placeable.width,heightAnim.value) {
                placeable.placeRelative(0, 0)
            }
        }).clickable {isExpand = !isExpand})

        Text("hello hell")
    }
}

@Composable
fun TwoMeasureTest() {
    Column {
        Text("hello world", modifier = Modifier.layout({measurable, constraints ->
            measurable.measure(constraints)
            measurable.measure(constraints)
            measurable.measure(constraints)
            measurable.measure(constraints)
            val a = measurable.measure(constraints)

            val placeable = measurable.measure(Constraints.fixed(a.width, a.height*2))

            layout(placeable.width,placeable.height) {
                placeable.placeRelative(0, 0)
            }
        }))

        Text("hello hell")
    }
}

@Composable
fun SideEffectTest01() {
    var cnt = 0
    val names = arrayOf("hzx", "hcl", "wife")

    // 这里不可以用 Column，因为 Column 是 inline fn，Button 不是
    Button (onClick = {}) {
        var flag by remember { mutableStateOf(false) }

        Button(onClick = {flag = !flag}) {
            Text("click me")
        }

        for (name in names) {
            cnt++
        }

        Text(if(flag) {"on"} else {"off"} + "一共 $cnt 个元素")
    }
}

@Composable
fun SideEffectTest02() {
    var cnt = 0
    val names = arrayOf("hzx", "hcl", "wife")
    var str = ""

    // 这里不可以用 Column，因为 Column 是 inline fn，Button 不是
    Button (onClick = {}) {
        var flag by remember { mutableStateOf(false) }

        Button(onClick = {flag = !flag}) {
            Text("click me")
        }


        // side effect 会延后执行，等 compose + layout(measure + layout) + repaint 结束后才执行
        SideEffect {
            for (name in names) {
                str += name

                cnt++
            }
        }

        Text(if(flag) {"on"} else {"off"} + str + "一共 $cnt 个元素")
    }
}

@Composable
fun AnimTest01() {
    var big by remember { mutableStateOf(false) }

    val size by animateDpAsState(if(big) {96.dp} else {48.dp})

    Box(
        modifier = Modifier
            .background(Color.Cyan)
            .clickable(onClick = {big = !big})
            .size(size)
    )
}

@Composable
fun AnimTest02() {
    var flag by remember { mutableStateOf(false) }

    var v = "str"


    Button(onClick = {
        flag = !flag
        v += "str"
        println("corn_corn_corn $v")
    }) {
        Text(text =  if(flag) {"hello"} else {"goodbye"} + "corn_corn_corn $v")
    }
}

@Composable
fun AnimTest03() {
    var isBig by remember { mutableStateOf(false) }

    val size = remember(isBig) {
        if(isBig) {96.dp} else {48.dp}
    }

    val anim = remember { Animatable(48.dp, Dp.VectorConverter) }

    var firstTime by remember {
        mutableStateOf(true)
    }

    LaunchedEffect(isBig) {
        if (firstTime) {
            firstTime = false

            return@LaunchedEffect
        }

        anim.snapTo(if(isBig) {196.dp} else {0.dp})
        anim.animateTo(size)
    }

    Box(
        modifier = Modifier
            .background(Color.Cyan)
            .clickable(onClick = {isBig = !isBig})
            .size(anim.value)
    )
}

@Composable
fun AnimTest04() {
    val anim = remember { Animatable(0.dp, Dp.VectorConverter) }

    LaunchedEffect(Unit) {
        anim.animateTo(800.dp, tween(4000))
    }

//    LaunchedEffect(Unit) {
//        delay(2000.milliseconds)
//        anim.animateTo(100.dp)
//    }

    Box(
        modifier = Modifier
            .padding(0.dp, anim.value, 0.dp, 0.dp)
            .background(Color.Cyan)
            .size(48.dp)
    )
}