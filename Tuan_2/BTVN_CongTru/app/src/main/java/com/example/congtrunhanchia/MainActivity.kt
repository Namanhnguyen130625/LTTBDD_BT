package com.example.congtrunhanchia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.math.BigDecimal

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                ManHinhTinhToan()
            }
        }
    }
}

@Composable
fun ManHinhTinhToan() {
    // Chỉ lưu nội dung nhập và phép toán đang chọn.
    var soThuNhat by remember { mutableStateOf("") }
    var soThuHai by remember { mutableStateOf("") }
    var phepToan by remember { mutableStateOf("") }

    val a = soThuNhat.toDoubleOrNull()
    val b = soThuHai.toDoubleOrNull()
    var ketQua = ""
    var thongBao = ""

    // Compose chạy lại phần tính này khi một trạng thái thay đổi.
    if (phepToan.isNotEmpty()) {
        if (a == null || b == null || !a.isFinite() || !b.isFinite()) {
            thongBao = "Vui lòng nhập hai số hợp lệ"
        } else if (phepToan == "/" && b == 0.0) {
            thongBao = "Không thể chia cho 0"
        } else {
            val giaTri = when (phepToan) {
                "+" -> a + b
                "-" -> a - b
                "*" -> a * b
                else -> a / b
            }

            if (giaTri.isFinite()) {
                // Bỏ phần thập phân dư: 8.0 được hiển thị thành 8.
                ketQua = BigDecimal.valueOf(giaTri).stripTrailingZeros().toPlainString()
            } else {
                thongBao = "Số quá lớn để tính toán"
            }
        }
    }

    val cacPhepToan = listOf(
        "+" to Color(0xFFE53935),
        "-" to Color(0xFFFFC107),
        "*" to Color(0xFF673AB7),
        "/" to Color.Black
    )

    Scaffold(containerColor = Color.White) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Thực hành 03",
                fontSize = 20.sp,
                modifier = Modifier.padding(bottom = 32.dp)
            )

            // Bàn phím mặc định cho phép nhập cả dấu âm và dấu chấm.
            OutlinedTextField(
                value = soThuNhat,
                onValueChange = { soThuNhat = it },
                label = { Text("Số thứ nhất") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                cacPhepToan.forEach { (kyHieu, mau) ->
                    Button(
                        onClick = { phepToan = kyHieu },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = mau,
                            contentColor = if (kyHieu == "-") Color.Black else Color.White
                        ),
                        border = if (phepToan == kyHieu) {
                            // Viền xám để vẫn nhìn rõ trên nút màu đen.
                            BorderStroke(3.dp, if (kyHieu == "/") Color.Gray else Color.Black)
                        } else null
                    ) {
                        Text(text = kyHieu, fontSize = 22.sp)
                    }
                }
            }

            OutlinedTextField(
                value = soThuHai,
                onValueChange = { soThuHai = it },
                label = { Text("Số thứ hai") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = if (ketQua.isEmpty()) "Kết quả:" else "Kết quả: $ketQua",
                modifier = Modifier.fillMaxWidth()
            )

            if (thongBao.isNotEmpty()) {
                Text(
                    text = thongBao,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
