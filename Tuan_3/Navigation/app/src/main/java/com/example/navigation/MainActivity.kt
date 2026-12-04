package com.example.navigation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// =========================================================================
// 1. CÁC MÀN HÌNH CỦA APP
// =========================================================================
enum class Screen {
    WELCOME,            // Màn hình chào: "I'm ready"
    COMPONENTS_LIST,    // Danh sách các thành phần UI
    TEXT_DETAIL,        // Màn hình Text
    IMAGES_DETAIL,      // Màn hình Images (link & local)
    TEXT_FIELD_DETAIL,  // Màn hình TextField (nhấn Enter xuống dòng dưới)
    PASSWORD_FIELD_DETAIL, // Màn hình PasswordField
    ROW_LAYOUT,         // Màn hình Row (3 cột ngang)
    COLUMN_LAYOUT       // Màn hình Column (3 cột dọc)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme {
                AppNavigation()
            }
        }
    }
}

// =========================================================================
// 2. ĐIỀU HƯỚNG CHÍNH (NAVIGATION)
// =========================================================================
@Composable
fun AppNavigation() {
    var currentScreen by remember { mutableStateOf(Screen.WELCOME) }

    // Bắt sự kiện nút Back vật lý của điện thoại
    BackHandler(enabled = currentScreen != Screen.WELCOME) {
        currentScreen = if (currentScreen == Screen.COMPONENTS_LIST) {
            Screen.WELCOME
        } else {
            Screen.COMPONENTS_LIST
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentScreen) {
                Screen.WELCOME -> WelcomeScreen(
                    onReadyClick = { currentScreen = Screen.COMPONENTS_LIST }
                )
                Screen.COMPONENTS_LIST -> ComponentsListScreen(
                    onNavigate = { currentScreen = it }
                )
                Screen.TEXT_DETAIL -> TextDetailScreen(
                    onBack = { currentScreen = Screen.COMPONENTS_LIST }
                )
                Screen.IMAGES_DETAIL -> ImagesDetailScreen(
                    onBack = { currentScreen = Screen.COMPONENTS_LIST }
                )
                Screen.TEXT_FIELD_DETAIL -> TextFieldDetailScreen(
                    onBack = { currentScreen = Screen.COMPONENTS_LIST }
                )
                Screen.PASSWORD_FIELD_DETAIL -> PasswordFieldDetailScreen(
                    onBack = { currentScreen = Screen.COMPONENTS_LIST }
                )
                Screen.ROW_LAYOUT -> RowLayoutScreen(
                    onBack = { currentScreen = Screen.COMPONENTS_LIST }
                )
                Screen.COLUMN_LAYOUT -> ColumnLayoutScreen(
                    onBack = { currentScreen = Screen.COMPONENTS_LIST }
                )
            }
        }
    }
}

// =========================================================================
// 3. MÀN HÌNH WELCOME ("I'M READY")
// =========================================================================
@Composable
fun WelcomeScreen(onReadyClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(50.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            JetpackComposeLogo(modifier = Modifier.size(120.dp))

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "Jetpack Compose",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Jetpack Compose is a modern UI toolkit for building native Android applications using a declarative programming approach.",
                fontSize = 13.sp,
                color = Color(0xFF6B7280),
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = onReadyClick,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 32.dp)
                .height(48.dp),
            shape = RoundedCornerShape(24.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
        ) {
            Text(
                text = "I'm ready",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

// =========================================================================
// 4. MÀN HÌNH DANH SÁCH ("UI COMPONENTS LIST")
// =========================================================================
@Composable
fun ComponentsListScreen(onNavigate: (Screen) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "UI Components List",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E88E5),
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Nhóm Display
        SectionHeader("Display")
        ComponentCard("Text", "Displays text") { onNavigate(Screen.TEXT_DETAIL) }
        Spacer(modifier = Modifier.height(8.dp))
        ComponentCard("Image", "Displays an image") { onNavigate(Screen.IMAGES_DETAIL) }

        Spacer(modifier = Modifier.height(20.dp))

        // Nhóm Input
        SectionHeader("Input")
        ComponentCard("TextField", "Input field for text") { onNavigate(Screen.TEXT_FIELD_DETAIL) }
        Spacer(modifier = Modifier.height(8.dp))
        ComponentCard("PasswordField", "Input field for passwords") { onNavigate(Screen.PASSWORD_FIELD_DETAIL) }

        Spacer(modifier = Modifier.height(20.dp))

        // Nhóm Layout
        SectionHeader("Layout")
        ComponentCard("Column", "Arranges elements vertically") { onNavigate(Screen.COLUMN_LAYOUT) }
        Spacer(modifier = Modifier.height(8.dp))
        ComponentCard("Row", "Arranges elements horizontally") { onNavigate(Screen.ROW_LAYOUT) }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFF2E384D),
        modifier = Modifier.padding(bottom = 6.dp)
    )
}

@Composable
fun ComponentCard(title: String, subtitle: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = Color(0xFFD2E4FC),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1C274C))
            Text(text = subtitle, fontSize = 12.sp, color = Color(0xFF4A5568))
        }
    }
}

// =========================================================================
// 5. MÀN HÌNH "TEXT DETAIL"
// =========================================================================
@Composable
fun TextDetailScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        ScreenTopBar(title = "Text Detail", onBack = onBack)

        Spacer(modifier = Modifier.weight(1f))

        // Hiển thị đoạn text phong phú chuẩn theo hình mẫu bài tập
        val styledText = buildAnnotatedString {
            append("The ")
            withStyle(SpanStyle(textDecoration = TextDecoration.LineThrough)) {
                append("quick")
            }
            append(" ")
            withStyle(
                SpanStyle(
                    color = Color(0xFFA6642C),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Serif
                )
            ) {
                append("Brown")
            }
            append("\n")
            append("fox  j  u  m  p  s  ")
            withStyle(
                SpanStyle(
                    fontWeight = FontWeight.Bold,
                    fontStyle = FontStyle.Italic
                )
            ) {
                append("over")
            }
            append("\n")
            withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                append("the")
            }
            append(" ")
            withStyle(SpanStyle(fontStyle = FontStyle.Italic)) {
                append("lazy dog.")
            }
        }

        Text(
            text = styledText,
            fontSize = 24.sp,
            lineHeight = 38.sp,
            color = Color.Black
        )

        Spacer(modifier = Modifier.weight(1.5f))
    }
}

// =========================================================================
// 6. MÀN HÌNH "IMAGES" (1 ẢNH LINK & 1 ẢNH LOCAL)
// =========================================================================
@Composable
fun ImagesDetailScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        ScreenTopBar(title = "Images", onBack = onBack)

        Spacer(modifier = Modifier.height(16.dp))

        // 1. Ảnh từ Link (URL)
        AsyncImage(
            model = "https://giaothongvantaitphcm.edu.vn/wp-content/uploads/2025/01/Logo-GTVT.png",
            contentDescription = "Ảnh từ URL",
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "https://giaothongvantaitphcm.edu.vn/wp-content/uploads/2025/01/Logo-GTVT.png",
            fontSize = 10.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 2. Ảnh có trong App (res/drawable)
        // Để hiển thị ảnh thật: Image(painter = painterResource(id = R.drawable.ten_anh), ...)
        Image(
            painter = painterResource(id = R.drawable.uma),
            contentDescription = "Ảnh trong app",
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .clip(RoundedCornerShape(12.dp)),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = "in app",
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// =========================================================================
// 7. MÀN HÌNH "TEXTFIELD" (NHẬP CHỮ & NHẤN ENTER SẼ GHI THÀNH DÒNG DƯỚI)
// =========================================================================
@Composable
fun TextFieldDetailScreen(onBack: () -> Unit) {
    var textInput by remember { mutableStateOf("") }
    var submittedText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        ScreenTopBar(title = "TextField", onBack = onBack)

        Spacer(modifier = Modifier.height(40.dp))

        // Ô nhập chữ bo góc mềm mại
        OutlinedTextField(
            value = textInput,
            onValueChange = { textInput = it },
            modifier = Modifier
                .fillMaxWidth()
                .onKeyEvent { keyEvent ->
                    // Bắt phím Enter trên bàn phím máy tính hoặc emulator
                    if (keyEvent.key == Key.Enter) {
                        submittedText = textInput
                        true
                    } else {
                        false
                    }
                },
            placeholder = {
                Text(text = "Thông tin nhập", color = Color(0xFF9E9E9E), fontSize = 14.sp)
            },
            singleLine = true,
            shape = RoundedCornerShape(24.dp),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(
                onDone = { submittedText = textInput }
            )
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Dòng chữ đỏ hiển thị dữ liệu sau khi nhấn Enter
        Text(
            text = submittedText.ifEmpty { "Tự động cập nhật dữ liệu theo textfield" },
            fontSize = 13.sp,
            color = Color(0xFFE53935),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// =========================================================================
// 8. MÀN HÌNH "PASSWORDFIELD"
// =========================================================================
@Composable
fun PasswordFieldDetailScreen(onBack: () -> Unit) {
    var password by remember { mutableStateOf("") }
    var isVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp)
    ) {
        ScreenTopBar(title = "PasswordField", onBack = onBack)

        Spacer(modifier = Modifier.height(40.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Nhập mật khẩu...", color = Color(0xFF9E9E9E), fontSize = 14.sp) },
            singleLine = true,
            visualTransformation = if (isVisible) VisualTransformation.None else PasswordVisualTransformation(),
            shape = RoundedCornerShape(24.dp),
            trailingIcon = {
                Text(
                    text = if (isVisible) "Ẩn" else "Hiện",
                    color = Color(0xFF1E88E5),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clickable { isVisible = !isVisible }
                        .padding(end = 12.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Mã hóa dấu chấm tròn",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// =========================================================================
// 9. MÀN HÌNH "ROW LAYOUT" (TEST 3 CỘT NGANG)
// =========================================================================
@Composable
fun RowLayoutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        ScreenTopBar(title = "Row Layout", onBack = onBack)

        Spacer(modifier = Modifier.height(40.dp))

        // Giao diện Row gồm 3 khối xếp theo hàng ngang
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(70.dp)
                    .background(Color(0xFFB3CEFB), RoundedCornerShape(12.dp))
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(70.dp)
                    .background(Color(0xFF3B82F6), RoundedCornerShape(12.dp))
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(70.dp)
                    .background(Color(0xFFB3CEFB), RoundedCornerShape(12.dp))
            )
        }
    }
}

// =========================================================================
// 10. MÀN HÌNH "COLUMN LAYOUT" (TEST 3 CỘT DỌC)
// =========================================================================
@Composable
fun ColumnLayoutScreen(onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp)
    ) {
        ScreenTopBar(title = "Column Layout", onBack = onBack)

        Spacer(modifier = Modifier.height(40.dp))

        // Giao diện Column gồm 3 khối xếp theo hàng dọc
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(Color(0xFF3B82F6), RoundedCornerShape(12.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(Color(0xFFB3CEFB), RoundedCornerShape(12.dp))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(Color(0xFF60A5FA), RoundedCornerShape(12.dp))
            )
        }
    }
}

// =========================================================================
// 11. CÁC THÀNH PHẦN TIỆN ÍCH DÙNG CHUNG
// =========================================================================

/**
 * Thanh tiêu đề có nút Back hình mũi tên `<`
 */
@Composable
fun ScreenTopBar(title: String, onBack: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(36.dp)
                .clip(CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(16.dp)) {
                val path = Path().apply {
                    moveTo(size.width * 0.7f, size.height * 0.15f)
                    lineTo(size.width * 0.25f, size.height * 0.5f)
                    lineTo(size.width * 0.7f, size.height * 0.85f)
                }
                drawPath(
                    path = path,
                    color = Color(0xFF6B7280),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(
                        width = 2.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    )
                )
            }
        }

        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E88E5),
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

/**
 * Logo 3D Jetpack Compose vẽ bằng Canvas
 */
@Composable
fun JetpackComposeLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = minOf(size.width, size.height) * 0.45f

        // Mặt trên
        val topPath = Path().apply {
            moveTo(cx, cy - radius)
            lineTo(cx + radius * 0.866f, cy - radius * 0.5f)
            lineTo(cx, cy)
            lineTo(cx - radius * 0.866f, cy - radius * 0.5f)
            close()
        }
        drawPath(topPath, color = Color(0xFF38D58B))

        // Mặt trái
        val leftPath = Path().apply {
            moveTo(cx - radius * 0.866f, cy - radius * 0.5f)
            lineTo(cx, cy)
            lineTo(cx, cy + radius)
            lineTo(cx - radius * 0.866f, cy + radius * 0.5f)
            close()
        }
        drawPath(leftPath, color = Color(0xFF1B6BF3))

        // Mặt phải
        val rightPath = Path().apply {
            moveTo(cx, cy)
            lineTo(cx + radius * 0.866f, cy - radius * 0.5f)
            lineTo(cx + radius * 0.866f, cy + radius * 0.5f)
            lineTo(cx, cy + radius)
            close()
        }
        drawPath(rightPath, color = Color(0xFF0F3287))

        // Lỗ rỗng ở giữa
        val innerR = radius * 0.42f
        val innerTop = Path().apply {
            moveTo(cx, cy - innerR)
            lineTo(cx + innerR * 0.866f, cy - innerR * 0.5f)
            lineTo(cx, cy)
            lineTo(cx - innerR * 0.866f, cy - innerR * 0.5f)
            close()
        }
        drawPath(innerTop, color = Color(0xFFD2EBF7))

        val innerLeft = Path().apply {
            moveTo(cx - innerR * 0.866f, cy - innerR * 0.5f)
            lineTo(cx, cy)
            lineTo(cx, cy + innerR)
            lineTo(cx - innerR * 0.866f, cy + innerR * 0.5f)
            close()
        }
        drawPath(innerLeft, color = Color(0xFF8BB5ED))

        val innerRight = Path().apply {
            moveTo(cx, cy)
            lineTo(cx + innerR * 0.866f, cy - innerR * 0.5f)
            lineTo(cx + innerR * 0.866f, cy + innerR * 0.5f)
            lineTo(cx, cy + innerR)
            close()
        }
        drawPath(innerRight, color = Color(0xFF3864A6))
    }
}

@Preview(showBackground = true)
@Composable
fun AppPreview() {
    MaterialTheme {
        AppNavigation()
    }
}
