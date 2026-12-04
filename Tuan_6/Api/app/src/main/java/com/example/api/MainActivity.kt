package com.example.api

import android.os.Bundle
import android.graphics.BitmapFactory
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.api.ui.theme.ApiTheme
import java.text.NumberFormat
import java.util.Locale
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.CancellationException

private fun parseProduct(jsonText: String): Product {
    val json = JSONObject(jsonText)

    return Product(
        imageRes = R.drawable.product_shoe,
        name = json.getString("name"),
        price = json.getDouble("price"),
        description = json.getString("des"),
        imageUrl = json.optString("imgURL").trim()
    )
}

data class Product(
    @param:DrawableRes val imageRes: Int,
    val name: String,
    val price: Double,
    val description: String,
    val imageUrl: String = ""
)

private val sampleProduct = Product(
    imageRes = R.drawable.product_shoe,
    name = "Giày Nike Nam Nữ Chính Hãng - Nike Air Force 1 '07 LV8 - Màu Trắng",
    price = 4_000_000.0,
    description = "Giày thể thao với thiết kế hiện đại, phần thân thoáng khí và lớp đệm êm ái, mang lại cảm giác thoải mái khi di chuyển. Đế giày bền chắc, hỗ trợ bước chân ổn định, phù hợp để đi học, đi làm hoặc phối cùng trang phục hằng ngày."
)

private suspend fun fetchProduct(): Product {
    return withContext(Dispatchers.IO) {
        val url = URL(
            "https://mock.apidog.com/m1/890655-872447-default/v2/product"
        )

        val connection = url.openConnection() as HttpURLConnection

        try {
            connection.requestMethod = "GET"
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000

            val statusCode = connection.responseCode

            if (statusCode !in 200..299) {
                error("Lỗi HTTP: $statusCode")
            }

            val jsonText = connection.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { reader ->
                    reader.readText()
                }

            // Dùng lại hàm đọc JSON đã làm ở bước 3.
            parseProduct(jsonText)
        } finally {
            connection.disconnect()
        }
    }
}

@Composable
private fun ProductApiScreen(onBack: () -> Unit) {
    var product by remember {
        mutableStateOf<Product?>(null)
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        try {
            product = fetchProduct()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorMessage = e.message ?: "Không thể lấy dữ liệu"
        } finally {
            isLoading = false
        }
    }

    val loadedProduct = product

    when {
        isLoading -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .safeDrawingPadding(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        errorMessage != null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White)
                    .safeDrawingPadding()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Lỗi: $errorMessage",
                    color = Color.Red
                )
            }
        }

        loadedProduct != null -> {
            ProductDetailScreen(
                product = loadedProduct,
                onBack = onBack
            )
        }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        setContent {
            ApiTheme {
                ProductApiScreen(
                    onBack = {
                        onBackPressedDispatcher.onBackPressed()
                    }
                )
            }
        }
    }
}

@Composable
fun ProductDetailScreen(product: Product, onBack: () -> Unit, modifier: Modifier = Modifier) {
    val cyan = Color(0xFF00BCEB)
    val price = NumberFormat.getIntegerInstance(Locale.forLanguageTag("vi-VN")).format(product.price) + "₫"
    Column(
        modifier = modifier.fillMaxSize().background(Color.White).safeDrawingPadding()
            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)
            .padding(top = 8.dp, bottom = 24.dp)
    ) {
        Box(Modifier.fillMaxWidth().height(56.dp)) {
            Text(
                "Product detail", color = cyan, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart).size(48.dp)) {
                Box(
                    Modifier.size(36.dp).background(cyan, RoundedCornerShape(11.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(painterResource(R.drawable.ic_back), "Quay lại", tint = Color.White, modifier = Modifier.size(24.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        ProductImage(product)
        Spacer(Modifier.height(20.dp))
        Text(product.name, color = Color(0xFF171717), fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text("Giá: $price", color = Color(0xFFD71920), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Text(
            product.description, color = Color(0xFF555555), fontSize = 14.sp, lineHeight = 21.sp,
            modifier = Modifier.fillMaxWidth().background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp)).padding(12.dp)
        )
    }
}

// Download and decode on the IO dispatcher, never on the UI thread.
private suspend fun downloadProductImage(imageUrl: String): ImageBitmap =
    withContext(Dispatchers.IO) {
        val url = URL(imageUrl)
        require(url.protocol == "https") { "Ảnh cần sử dụng URL HTTPS" }
        val connection = url.openConnection() as HttpURLConnection
        try {
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            if (connection.responseCode !in 200..299) {
                error("Không tải được ảnh: HTTP ${connection.responseCode}")
            }
            val bytes = connection.inputStream.use { it.readBytes() }
            // Limit decoded size for large source images to reduce bitmap memory use.
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
            var sampleSize = 1
            while (maxOf(options.outWidth, options.outHeight) / sampleSize > 1200) {
                sampleSize *= 2
            }
            options.inJustDecodeBounds = false
            options.inSampleSize = sampleSize
            val bitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)
                ?: error("Dữ liệu tải về không phải ảnh hợp lệ")
            bitmap.asImageBitmap()
        } finally {
            connection.disconnect()
        }
    }

@Composable
private fun ProductImage(product: Product) {
    var bitmap by remember(product.imageUrl) { mutableStateOf<ImageBitmap?>(null) }
    var loading by remember(product.imageUrl) { mutableStateOf(false) }
    var failed by remember(product.imageUrl) { mutableStateOf(false) }

    LaunchedEffect(product.imageUrl) {
        if (product.imageUrl.isBlank()) return@LaunchedEffect
        loading = true
        try {
            bitmap = downloadProductImage(product.imageUrl)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            failed = true
        } finally {
            loading = false
        }
    }

    Box(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f)
            .clip(RoundedCornerShape(18.dp)).background(Color(0xFFF5F5F5)),
        contentAlignment = Alignment.Center
    ) {
        val loadedBitmap = bitmap
        if (loadedBitmap != null) {
            Image(
                bitmap = loadedBitmap,
                contentDescription = product.name,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Image(
                painter = painterResource(product.imageRes),
                contentDescription = "Ảnh minh họa sản phẩm",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(40.dp), color = Color.White
            )
        }
        if (failed) {
            Text(
                "Không tải được ảnh, đang dùng ảnh minh họa",
                color = Color.DarkGray,
                fontSize = 12.sp,
                modifier = Modifier.align(Alignment.BottomCenter)
                    .background(Color.White.copy(alpha = 0.92f)).padding(8.dp)
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun ProductDetailPreview() {
    ApiTheme { ProductDetailScreen(sampleProduct, onBack = {}) }
}
