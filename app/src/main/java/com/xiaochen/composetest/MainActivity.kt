package com.xiaochen.composetest

import android.os.Bundle
import android.util.Log
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDp
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.constraintlayout.compose.ChainStyle
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.xiaochen.composetest.ui.theme.ComposeTestTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    companion object {

    }

    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        viewModel = ViewModelProvider(this, ViewModelProvider.AndroidViewModelFactory.getInstance(application))[MainViewModel::class.java]

        setContent {
            ComposeTestTheme {
                Scaffold(modifier = Modifier
                    .fillMaxSize(),
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding),
                        viewModel
                    )
                }
            }
        }
    }
}

data class User(val name: String, val age: Int)

val localString = compositionLocalOf { "Default Value" }

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier, viewModel: MainViewModel? = null) {
    Log.e("Compose", "重组")

    val context = LocalContext.current
    val list = ArrayList<String>()
    for (i in 0..100) {
        list.add("$i")
    }
    var count by remember { mutableIntStateOf(0) }

    val list2 = remember { mutableStateListOf<String>() }

    val str by remember {
        derivedStateOf { list2.size.toString() } // 将一个或多个 State 对象转换为其他 State
    }

    // 将异步数据转为 Compose State。
    val delayData by produceState("加载中...") {
        Log.e("produceState", "Thread=${Thread.currentThread().name}")
        delay(2000)
        value = "异步任务完成"
    }

    // 在效应中引用某个值，该效应在值改变时不应重启, rememberUpdatedState可以在不中断副作用的情况下感知外界的变化 。
    val currentOnTick by rememberUpdatedState(0)

    val data = viewModel?.liveData?.observeAsState(0)
    val data2 = viewModel?.stateFlow?.collectAsStateWithLifecycle(0)
    val data3 = viewModel?.sharedFlow?.collectAsState(0)

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    lifecycle.addObserver(object : LifecycleEventObserver {
        override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
            Log.e("Event", "$event")
        }
    })
    val scope = rememberCoroutineScope()

    SideEffect { // 每次重组执行
        Log.e("SideEffect", "SideEffect, 每次重组执行")
    }
    LaunchedEffect(key1 = Unit) { // 组件进入时执行
        withContext(Dispatchers.IO) {
            Log.e("LaunchedEffect", "LaunchedEffect, 组件进入时执行")
//            delay(1000)
//            count++
        }
        currentOnTick
        snapshotFlow { name }
            .collect { v ->
                // 当 State 发生变化时， flow 会发送新数据
            }
    }
    DisposableEffect(key1 = Unit) {
        Log.e("DisposableEffect", "$count, Thread=${Thread.currentThread().name}")
        onDispose { // 组件退出时执行
            Log.e("DisposableEffect", "onDispose, 组件退出时执行")
        }
    }

    val scrollState = rememberScrollState()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .background(Color.LightGray)
            .border(2.dp, Color.Red),
        verticalArrangement = Arrangement.Top, // Arrangement: 控制主轴方向上的元素分布, 在 Row 中用 horizontalArrangement 控制水平方向上子项的分布, 在 Column 中用 verticalArrangement 控制垂直方向上子项的分布
        horizontalAlignment = Alignment.Start, // Alignment: 控制交叉轴方向上的元素对齐, 在 Row 中用 verticalAlignment 控制子项在垂直方向上的对齐, 在 Column 中用 horizontalAlignment 控制子项在水平方向上的对齐
    ) {
        CompositionLocalProvider(
            values = arrayOf(localString provides "Hello from CompositionLocal")
        ) {
            Text(
                text = "CompositionLocal value: ${localString.current}",
                modifier = Modifier
                    .padding(5.dp)
                    .background(Color.Yellow)
                    .padding(15.dp),
                style = TextStyle(
                    fontSize = TextUnit(16f, TextUnitType.Sp),
                    fontWeight = FontWeight.Bold
                )
            )
        }
        Text(
            text = "Hello $delayData!",
            style = TextStyle(
                fontSize = TextUnit(50f, TextUnitType.Sp),
                fontWeight = FontWeight(800),
                color = Color.Blue
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier // modifier 从上到下执行, 最外侧 5dp 透明外边距, 红色背景内部 15dp 内边距
                .padding(5.dp)
                .background(Color.Red)
                .padding(15.dp)
                .clickable {
                    Toast
                        .makeText(context, "hi", Toast.LENGTH_LONG)
                        .show()
                },
        )
        val annotatedText = buildAnnotatedString {
            withStyle(style = ParagraphStyle(lineHeight = TextUnit(70f, TextUnitType.Sp))) {
                pushStringAnnotation(tag = "url", annotation = "https://www.baidu.com")
                withStyle(style = SpanStyle(fontSize = TextUnit(30f, TextUnitType.Sp), fontWeight = FontWeight.W900, textDecoration = TextDecoration.Underline, color = Color.Blue)) {
                    append("ClickableText")
                }
                pop()
            }
        }
        ClickableText(
            text = annotatedText,
            onClick = {
                annotatedText.getStringAnnotations(tag = "url", start = 0, end = annotatedText.length)
                    .firstOrNull()
                    .let {
                        Toast
                            .makeText(context, it?.item, Toast.LENGTH_LONG)
                            .show()
                    }
            }
        )
        SelectionContainer {
            Text(text = "可复制Text", color = Color.Yellow)
        }
        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(fontSize = TextUnit(30f, TextUnitType.Sp))) {
                    append("123")
                }
                withStyle(style = SpanStyle(fontSize = TextUnit(40f, TextUnitType.Sp), fontWeight = FontWeight.Bold)) {
                    append("456")
                }
                withStyle(style = ParagraphStyle(lineHeight = TextUnit(70f, TextUnitType.Sp))) {
                    append("abc")
                    withStyle(style = SpanStyle(fontSize = TextUnit(30f, TextUnitType.Sp), fontWeight = FontWeight.W900, textDecoration = TextDecoration.Underline, color = Color.Blue)) {
                        append("def")
                    }
                }
            }
        )
        Box{
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_background),
                contentDescription = "App Icon",
                modifier = Modifier
                    .size(80.dp)
//                    .fillMaxSize()
//                    .matchParentSize()
                    .clip(CircleShape)
            )
            Image(
                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                contentDescription = "App Icon",
                modifier = Modifier
//                    .size(80.dp)
                    .matchParentSize()
                    .clip(CircleShape)
            )
        }
        Button(onClick = {
            count++
            scope.launch {  }
            test()
        },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Cyan,
                contentColor = Color.Magenta
            ),
            modifier = Modifier.size(200.dp, 50.dp)
        ) {
            Text(
                text = "点击 $count",
                modifier = Modifier.padding(8.dp)
            )
            Image(
                painter = rememberAsyncImagePainter(model = "https://miaobi-lite.bj.bcebos.com/miaobi/5mao/b%276Jyh56yU5bCP5paw5oOF5L6j5aS05YOPXzE3Mjg5NDgyODguMjQ1MjcyMg%3D%3D%27/0.png"),
                contentDescription = "",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            DisposableEffect(Unit) {
                onDispose {

                }
            }
        }
        Button(onClick = {
            viewModel?.increase()
        },
            modifier = Modifier.size(200.dp, 50.dp)
        ) {
            Text(
                text = "点击 ${data2?.value}",
                modifier = Modifier.padding(8.dp)
            )
            Image(
                painter = rememberAsyncImagePainter(model = "https://miaobi-lite.bj.bcebos.com/miaobi/5mao/b%276Jyh56yU5bCP5paw5oOF5L6j5aS05YOPXzE3Mjg5NDgyODguMjQ1MjcyMg%3D%3D%27/0.png"),
                contentDescription = "",
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        LazyRow(
            modifier = Modifier.wrapContentHeight()
        ) {
            items(
                count = list.size,
                key = {index -> list[index]}
            ) { index ->
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .padding(10.dp)
                        .clip(CircleShape)
                        .background(Color.Green),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = list[index],
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontSize = TextUnit(30f, TextUnitType.Sp),
                            fontWeight = FontWeight(800),
                            color = Color.Yellow
                        ),
                    )
                }
            }
        }
        AndroidView(
            factory = {
                WebView(it).apply {
                    settings.apply {
                        javaScriptEnabled = true
                        domStorageEnabled = true
                        useWideViewPort = true
                        loadWithOverviewMode = true
                        setSupportZoom(true)
                        builtInZoomControls = true
                        displayZoomControls = false // 隐藏缩放控件

                        // 设置默认缩放
                        setInitialScale(1)
                    }
                    webViewClient = WebViewClient() // 防止外部浏览器打开链接
                    loadUrl("https://cn.bing.com/")
                }
            },
            modifier = Modifier.size(320.dp, 200.dp)
        )
        SecondaryUI(count = data2?.value ?: 0)
        CoolProgressBarDemo()
        FlowLayout(maxWidth = 320.dp) {
            FlowText("My Own Column")
            FlowText("places items")
            FlowText("vertically.")
            FlowText("We've done it by hand!")
            FlowText("final")
        }
        ConstraintLayout(
            modifier = Modifier
                .width(300.dp)
                .height(100.dp)
                .background(Color(0x3300ff00))
        ) {
            val (ref1, ref2, ref3) = remember { createRefs() }
            createHorizontalChain(ref1, ref2, ref3, chainStyle = ChainStyle.Spread)
            Box(
                modifier = Modifier
                    .fillMaxWidth(1/3f)
                    .fillMaxHeight()
//                    .fillMaxWidth()
//                    .width(200.dp)
                    .background(Color.Red)
                    .constrainAs(ref1) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(1/3f)
                    .fillMaxHeight()
//                    .width(200.dp)
                    .background(Color.Blue)
                    .constrainAs(ref2) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                    }
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(1/3f)
                    .fillMaxHeight()
//                    .width(200.dp)
                    .background(Color.Green)
                    .constrainAs(ref3) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        end.linkTo(parent.end)
                    }
            )
        }
        ConstraintLayout(
            modifier = Modifier
                .width(150.dp)
                .height(150.dp)
                .background(Color(0x330000ff))
        ) {
            val (ref1, ref2, ref3, ref4) = remember { createRefs() }
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.Blue)
                    .constrainAs(ref1) {
                        top.linkTo(parent.top)
                        bottom.linkTo(parent.bottom)
                        start.linkTo(parent.start)
                    }
            )
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.Green)
                    .constrainAs(ref2) {
                        top.linkTo(ref1.bottom)
                        start.linkTo(ref1.end, margin = (-10).dp)
                    }
            )
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.Red)
                    .constrainAs(ref3) {
                        top.linkTo(ref1.top, margin = 10.dp)
                        start.linkTo(ref2.end)
                    }
            )
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .background(Color.Yellow)
                    .constrainAs(ref4) {
                        bottom.linkTo(ref3.top)
                        end.linkTo(ref3.start, margin = (-10).dp)
                    }
            )
        }
        Spacer(modifier = Modifier.height(30.dp))
        Text(
            text = "底部内容 - 如果能看到这个，说明滚动正常",
            modifier = Modifier
                .background(Color.Yellow)
                .padding(10.dp)
        )
    }
}

@Composable
fun SecondaryUI(count: Int) {
//    val width by animateDpAsState(targetValue = if (count % 2 == 0) 600.dp else 400.dp, label = "")
//    val height by animateDpAsState(targetValue = if (count % 2 == 0) 200.dp else 80.dp, label = "")
//    Log.e("SecondaryUI", "width=$width, height=$height")
//    val color by animateColorAsState(
//        targetValue = if (count % 2 == 0) Color.Yellow else Color.Blue,
//        label = ""
//    )
//    val offsetX by animateDpAsState(
//        targetValue = if (count % 2 == 0) 100.dp else 0.dp,
//        label = "BoxOffset"
//    )

    val transition = updateTransition(targetState = count, label = "MultiStateTransition")
    val width by transition.animateDp(label = "Size") { c ->
        if (c % 2 == 0) 300.dp else 200.dp
    }
    val height by transition.animateDp(label = "Size") { c ->
        if (c % 2 == 0) 80.dp else 40.dp
    }
    val color by transition.animateColor(label = "Color") { c ->
        if (c % 2 == 0) Color.Red else Color.Green
    }
    val offset by transition.animateDp(label = "Offset") { c ->
        if (c % 2 == 0) 200.dp else 0.dp
    }

    Column(
        modifier = Modifier.animateContentSize { _, _ ->  },
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CompositionLocal value: ${localString.current}",
            modifier = Modifier
                .background(Color.Yellow)
                .padding(8.dp),
            style = TextStyle(
                fontSize = TextUnit(16f, TextUnitType.Sp),
                fontWeight = FontWeight.Bold
            )
        )
        Text(
            text = "SecondaryUI $count",
            style = TextStyle(
                fontSize = TextUnit(20f, TextUnitType.Sp),
                fontWeight = FontWeight(400),
                color = Color.Black
            ),
            modifier = Modifier
                .background(color)
                .size(width, height)
                .wrapContentHeight(Alignment.CenterVertically),
//                .padding(width, height)
            textAlign = TextAlign.Center,
        )
        AnimatedVisibility(visible = count % 2 == 0, enter = expandVertically(), exit = shrinkVertically()) {
            Column(
                Modifier
                    .background(color)
                    .size(width, height),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Sort by Price")
                Text("Sort by Rating")
                Text("Sort by Availability")
            }
        }
    }

}

@Composable
fun CoolProgressBar(
    progress: Float, // 进度 0f - 1f
    modifier: Modifier = Modifier,
    strokeWidth: Float = 20f, // 进度条宽度
    startColor: Color = Color(0xFFFF5722), // 渐变起始色
    endColor: Color = Color(0xFF2196F3) // 渐变结束色
) {
    Canvas(modifier = modifier) {
        val size = size.minDimension
        val radius = size / 2f
        val center = Offset(size / 2f, size / 2f)

        // 绘制背景圆环
        drawCircle(
            color = Color.LightGray.copy(alpha = 0.3f),
            radius = radius - strokeWidth / 2,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // 计算渐变颜色
        val brush = Brush.linearGradient(
            colors = listOf(startColor, endColor),
            start = Offset(0f, 0f),
            end = Offset(size, size)
        )

        // 计算进度角度
        val sweepAngle = progress * 360f

        // 绘制进度条
        drawArc(
            brush = brush,
            startAngle = -90f,
            sweepAngle = sweepAngle,
            useCenter = false,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}

@Composable
fun CoolProgressBarDemo() {
    var progress by remember { mutableFloatStateOf(0.3f) }

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = ""
    )

    Column(
        modifier = Modifier.size(150.dp, 200.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CoolProgressBar(
            progress = animatedProgress,
            modifier = Modifier
                .size(150.dp)
                .clip(CircleShape)
        )

        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = { progress = Random.nextFloat().coerceIn(0.1f, 1f) }) {
            Text("随机进度")
        }
    }
}

@Composable
fun FlowLayout(
    modifier: Modifier = Modifier,
    maxWidth: Dp = 300.dp,
    content: @Composable () -> Unit
) {
    Layout(
        content = content,
        modifier = modifier
    ) { measurables, constraints ->

        val layoutMaxWidth = minOf(maxWidth.roundToPx(), constraints.maxWidth)

        // 测量所有子项
        val placeables = measurables.map { it.measure(constraints.copy(maxWidth = layoutMaxWidth)) }

        var currentX = 0
        var currentY = 0
        var maxHeightInRow = 0
        var totalHeight = 0

        // 第一遍：计算实际需要的高度
        placeables.forEach { placeable ->
            if (currentX + placeable.width > layoutMaxWidth) {
                currentX = 0
                currentY += maxHeightInRow
                totalHeight += maxHeightInRow
                maxHeightInRow = 0
            }

            currentX += placeable.width
            maxHeightInRow = maxOf(maxHeightInRow, placeable.height)
        }
        // 加上最后一行的高度
        totalHeight += maxHeightInRow

        Log.e("FlowLayout", "totalHeight=$totalHeight, maxHeight=${constraints.maxHeight}")

        // 重置变量用于实际放置
        currentX = 0
        currentY = 0
        maxHeightInRow = 0

        // 使用计算出的实际高度，而不是 constraints.maxHeight
        layout(layoutMaxWidth, totalHeight.coerceAtMost(constraints.maxHeight)) {
            placeables.forEach { placeable ->
                if (currentX + placeable.width > layoutMaxWidth) {
                    currentX = 0
                    currentY += maxHeightInRow
                    maxHeightInRow = 0
                }

                placeable.placeRelative(currentX, currentY)
                currentX += placeable.width
                maxHeightInRow = maxOf(maxHeightInRow, placeable.height)
            }
        }
    }
}

@Composable
fun FlowText(text: String) {
    Text(
        text = text,
        modifier = Modifier
            .padding(8.dp)
            .border(1.dp, Color.Gray)
            .padding(8.dp)
    )
}


@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    ComposeTestTheme {
        Greeting("Android")
    }
}

class AScope {
    fun visitA() {
        Log.e("AScope", "visitA")
    }
}

class BScope {
    fun visitB() {
        Log.e("BScope", "visitB")
    }
}

fun funA(scope: AScope.() -> Unit) {
    scope(AScope())
}

fun funB(scope: BScope.() -> Unit) {
    scope(BScope())
}

fun test() {
    funA {
        Log.e("funA", "this=$this")
        funB {
            Log.e("funB", "this=$this")
            visitA()
        }
    }
}