package com.example.ifelse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ifelse.ui.theme.IfElseTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            IfElseTheme(darkTheme = false, dynamicColor = false) {
                XepLoaiScreen()
            }
        }
    }
}

// 2. Hàm nhận vào điểm và trả về xếp loại bằng if / else
fun xepLoai(diem: Double): String {
    return if (diem < 0.0 || diem > 10.0) {
        "Không hợp lệ"
    } else if (diem >= 8.0) {
        "Giỏi"
    } else if (diem >= 6.5) {
        "Khá"
    } else if (diem >= 5.0) {
        "Trung bình"
    } else {
        "Yếu"
    }
}

// 3. Chọn màu chữ của xếp loại bằng if / else
fun mauChuXepLoai(loai: String): Color {
    return if (loai == "Giỏi") {
        Color(0xFF2E7D32)
    } else if (loai == "Khá") {
        Color(0xFF1565C0)
    } else if (loai == "Trung bình") {
        Color(0xFFB45309)
    } else if (loai == "Yếu") {
        Color(0xFFC62828)
    } else {
        Color(0xFF616161)
    }
}

// Chọn màu nền nhãn xếp loại bằng if / else
fun mauNenXepLoai(loai: String): Color {
    return if (loai == "Giỏi") {
        Color(0xFFE8F5E9)
    } else if (loai == "Khá") {
        Color(0xFFE3F2FD)
    } else if (loai == "Trung bình") {
        Color(0xFFFFF3E0)
    } else if (loai == "Yếu") {
        Color(0xFFFFEBEE)
    } else {
        Color(0xFFEEEEEE)
    }
}

fun dinhDangDiem(diem: Double): String {
    return if (diem % 1.0 == 0.0) {
        diem.toInt().toString()
    } else {
        diem.toString()
    }
}

@Composable
fun XepLoaiScreen() {
    // 1. Khai báo biến điểm có giá trị 8.5
    val diem = 8.5
    val ketQua = xepLoai(diem)

    // 4. Các điểm kiểm tra thêm: 9, 7, 5.5, 3 và 11
    val diemKiemTra = listOf(9.0, 7.0, 5.5, 3.0, 11.0)

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF2F3F7),
        topBar = {
            Text(
                text = "Xếp loại học lực",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF283E6B))
                    .statusBarsPadding()
                    .padding(16.dp)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // Khung hiển thị điểm chính và xếp loại
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Điểm trung bình",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dinhDangDiem(diem),
                    fontSize = 44.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1F2937)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(mauNenXepLoai(ketQua), RoundedCornerShape(8.dp))
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ketQua,
                        color = mauChuXepLoai(ketQua),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "KIỂM TRA THÊM",
                color = Color.Gray,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Danh sách kiểm tra thêm
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White, RoundedCornerShape(12.dp))
            ) {
                for (i in diemKiemTra.indices) {
                    val mucDiem = diemKiemTra[i]
                    val loai = xepLoai(mucDiem)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Điểm ${dinhDangDiem(mucDiem)}",
                            fontSize = 15.sp,
                            color = Color(0xFF1F2937)
                        )
                        Box(
                            modifier = Modifier
                                .background(mauNenXepLoai(loai), RoundedCornerShape(6.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = loai,
                                color = mauChuXepLoai(loai),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    if (i < diemKiemTra.size - 1) {
                        Spacer(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(1.dp)
                                .background(Color(0xFFF0F0F0))
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun XepLoaiScreenPreview() {
    IfElseTheme(darkTheme = false, dynamicColor = false) {
        XepLoaiScreen()
    }
}
