package com.example.tonghop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.tonghop.ui.theme.TongHopTheme
import java.util.Locale

// 1. Tạo class Student gồm name và score (nullable)
data class Student(val name: String, val score: Double?)

val students = listOf(
    Student("Nguyễn Văn An", 9.0),
    Student("Trần Thị Bình", 7.2),
    Student("Lê Minh Chi", null),
    Student("Phạm Quốc Dũng", 4.5),
    Student("Võ Thanh Em", 5.8)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TongHopTheme(darkTheme = false, dynamicColor = false) {
                BangDiemScreen()
            }
        }
    }
}

// Dùng lại hàm xếp loại và chọn màu chữ từ Bài 2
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
        Color.Gray
    }
}

@Composable
fun BangDiemScreen() {
    // 3. Dùng for + if để tính toán thống kê lớp
    var tongDiem = 0.0
    var soCoDiem = 0
    var soGioi = 0
    var soChuaCoDiem = 0
    var diemCaoNhat: Double? = null

    for (student in students) {
        val diem = student.score
        if (diem == null) {
            soChuaCoDiem++
        } else {
            tongDiem += diem
            soCoDiem++

            if (xepLoai(diem) == "Giỏi") {
                soGioi++
            }

            if (diemCaoNhat == null || diem > diemCaoNhat) {
                diemCaoNhat = diem
            }
        }
    }

    val diemTrungBinh = if (soCoDiem > 0) {
        String.format(Locale.US, "%.2f", tongDiem / soCoDiem)
    } else {
        "0.00"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color(0xFFF2F3F7),
        topBar = {
            Text(
                text = "Bảng điểm lớp",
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Khung thống kê tổng hợp
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF2B4375), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                Text(
                    text = "Điểm trung bình lớp",
                    color = Color(0xFFB8C7E0),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = diemTrungBinh,
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color(0xFF415A8F))
                )
                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Giỏi", color = Color(0xFFB8C7E0), fontSize = 12.sp)
                        Text(
                            text = "$soGioi",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Chưa có điểm", color = Color(0xFFB8C7E0), fontSize = 12.sp)
                        Text(
                            text = "$soChuaCoDiem",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cao nhất", color = Color(0xFFB8C7E0), fontSize = 12.sp)
                        Text(
                            text = if (diemCaoNhat != null) "$diemCaoNhat" else "—",
                            color = Color.White,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "DANH SÁCH · ${students.size} SINH VIÊN",
                color = Color.Gray,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 2. Dùng for hiển thị tên, điểm, xếp loại
            for (student in students) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.White, RoundedCornerShape(10.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = student.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1F2937)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        if (student.score == null) {
                            Text(
                                text = "Chưa có điểm",
                                fontSize = 13.sp,
                                color = Color.Gray
                            )
                        } else {
                            val loai = xepLoai(student.score)
                            Text(
                                text = loai,
                                fontSize = 13.sp,
                                color = mauChuXepLoai(loai),
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Text(
                        text = if (student.score == null) "—" else "${student.score}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (student.score == null) Color.Gray else Color(0xFF1F2937)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun BangDiemScreenPreview() {
    TongHopTheme(darkTheme = false, dynamicColor = false) {
        BangDiemScreen()
    }
}
