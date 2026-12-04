package com.example.thuvien

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.thuvien.ui.theme.ThuVIenTheme

// 1. Model Sách và Sinh viên (OOP)
data class Book(
    val id: String,
    val title: String,
    val info: String
)

data class Student(
    val id: String,
    val name: String,
    val borrowedBookIds: List<String> = emptyList()
)

enum class LibraryTab {
    QUAN_LY,
    DS_SACH,
    SINH_VIEN
}

private val PrimaryBlue = Color(0xFF154A9C)
private val CheckboxMaroon = Color(0xFF9E283B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ThuVIenTheme(darkTheme = false, dynamicColor = false) {
                LibraryApp()
            }
        }
    }
}

@Composable
fun LibraryApp() {
    // Danh sách sách khởi tạo sẵn
    val books = remember {
        mutableStateListOf(
            Book("S01", "Sách 01", "Lập trình Kotlin cơ bản"),
            Book("S02", "Sách 02", "Cấu trúc dữ liệu & Giải thuật"),
            Book("S03", "Sách 03", "Lập trình Thiết bị Di động"),
            Book("S04", "Sách 04", "Hệ quản trị Cơ sở dữ liệu")
        )
    }

    // Danh sách sinh viên khởi tạo sẵn
    val students = remember {
        mutableStateListOf(
            Student("SV01", "Nguyen Van A", listOf("S01", "S02")),
            Student("SV02", "Nguyen Thi B", listOf("S01")),
            Student("SV03", "Nguyen Van C", emptyList())
        )
    }

    var currentTab by remember { mutableStateOf(LibraryTab.QUAN_LY) }
    var selectedStudentIndex by remember { mutableIntStateOf(0) }
    var studentNameInput by remember { mutableStateOf(students[0].name) }

    var showSelectStudentDialog by remember { mutableStateOf(false) }
    var showBorrowBookDialog by remember { mutableStateOf(false) }
    var selectedBookDetail by remember { mutableStateOf<Book?>(null) }

    val currentStudent = students[selectedStudentIndex]

    fun selectStudent(index: Int) {
        selectedStudentIndex = index
        studentNameInput = students[index].name
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            BottomNavBar(
                currentTab = currentTab,
                onTabSelected = { currentTab = it }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // Tiêu đề chung giống giao diện mẫu
            Text(
                text = "Hệ thống\nQuản lý Thư viện",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            when (currentTab) {
                LibraryTab.QUAN_LY -> {
                    QuanLySection(
                        studentNameInput = studentNameInput,
                        onStudentNameChange = { studentNameInput = it },
                        onChangeStudentClick = {
                            val trimmed = studentNameInput.trim()
                            if (trimmed.isEmpty() || trimmed.equals(currentStudent.name, ignoreCase = true)) {
                                // Nhấn "Thay đổi" để chọn sinh viên từ danh sách
                                showSelectStudentDialog = true
                            } else {
                                val foundIndex = students.indexOfFirst {
                                    it.name.equals(trimmed, ignoreCase = true)
                                }
                                if (foundIndex >= 0) {
                                    selectStudent(foundIndex)
                                } else {
                                    // Nếu nhập tên mới chưa có trong danh sách thì thêm mới và chọn luôn
                                    val newId = "SV%02d".format(students.size + 1)
                                    students.add(Student(newId, trimmed))
                                    selectStudent(students.lastIndex)
                                }
                            }
                        },
                        borrowedBooks = books.filter { it.id in currentStudent.borrowedBookIds },
                        onUnborrowBook = { book ->
                            students[selectedStudentIndex] = currentStudent.copy(
                                borrowedBookIds = currentStudent.borrowedBookIds - book.id
                            )
                        },
                        onBookClick = { book -> selectedBookDetail = book },
                        onAddBookClick = { showBorrowBookDialog = true }
                    )
                }

                LibraryTab.DS_SACH -> {
                    DanhSachSachSection(
                        books = books,
                        students = students,
                        onAddNewBook = { title, info ->
                            val newId = "S%02d".format(books.size + 1)
                            books.add(Book(newId, title, info))
                        },
                        onBookClick = { book -> selectedBookDetail = book }
                    )
                }

                LibraryTab.SINH_VIEN -> {
                    DanhSachSinhVienSection(
                        students = students,
                        books = books,
                        selectedStudentId = currentStudent.id,
                        onSelectStudent = { index ->
                            selectStudent(index)
                            currentTab = LibraryTab.QUAN_LY
                        },
                        onAddNewStudent = { name ->
                            val newId = "SV%02d".format(students.size + 1)
                            students.add(Student(newId, name))
                        }
                    )
                }
            }
        }
    }

    // Hộp thoại đổi sinh viên
    if (showSelectStudentDialog) {
        AlertDialog(
            onDismissRequest = { showSelectStudentDialog = false },
            title = { Text("Chọn sinh viên", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    students.forEachIndexed { index, sv ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectStudent(index)
                                    showSelectStudentDialog = false
                                },
                            shape = RoundedCornerShape(8.dp),
                            color = if (index == selectedStudentIndex) Color(0xFFE8EEF9) else Color(0xFFF5F5F5)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(sv.name, fontWeight = FontWeight.Medium)
                                Text(
                                    text = "${sv.borrowedBookIds.size} sách",
                                    color = Color.Gray,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSelectStudentDialog = false }) {
                    Text("Đóng")
                }
            }
        )
    }

    // Hộp thoại mượn thêm sách cho sinh viên hiện tại
    if (showBorrowBookDialog) {
        val availableBooks = books.filter { it.id !in currentStudent.borrowedBookIds }
        val selectedIds = remember(currentStudent.id, availableBooks.size) {
            mutableStateListOf<String>()
        }

        AlertDialog(
            onDismissRequest = { showBorrowBookDialog = false },
            title = { Text("Chọn sách muốn mượn", fontWeight = FontWeight.Bold) },
            text = {
                if (availableBooks.isEmpty()) {
                    Text("Sinh viên ${currentStudent.name} đã mượn hết sách trong thư viện.")
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        availableBooks.forEach { book ->
                            val isChecked = book.id in selectedIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                                    .clickable {
                                        if (isChecked) selectedIds.remove(book.id)
                                        else selectedIds.add(book.id)
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checked ->
                                        if (checked) selectedIds.add(book.id)
                                        else selectedIds.remove(book.id)
                                    },
                                    colors = CheckboxDefaults.colors(checkedColor = CheckboxMaroon)
                                )
                                Column {
                                    Text(book.title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                    Text(book.info, fontSize = 12.sp, color = Color.Gray)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (availableBooks.isNotEmpty()) {
                    Button(
                        onClick = {
                            if (selectedIds.isNotEmpty()) {
                                students[selectedStudentIndex] = currentStudent.copy(
                                    borrowedBookIds = currentStudent.borrowedBookIds + selectedIds
                                )
                            }
                            showBorrowBookDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Mượn")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { showBorrowBookDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    // Hộp thoại hiển thị thông tin chi tiết sách
    selectedBookDetail?.let { book ->
        val borrowers = students.filter { book.id in it.borrowedBookIds }.map { it.name }
        AlertDialog(
            onDismissRequest = { selectedBookDetail = null },
            title = { Text("Thông tin sách", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Mã sách: ${book.id}")
                    Text("Tên sách: ${book.title}", fontWeight = FontWeight.SemiBold)
                    Text("Nội dung: ${book.info}")
                    Text(
                        text = if (borrowers.isEmpty()) {
                            "Trạng thái: Chưa có sinh viên mượn"
                        } else {
                            "Đang mượn bởi: ${borrowers.joinToString(", ")}"
                        },
                        color = PrimaryBlue
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedBookDetail = null }) {
                    Text("Đóng")
                }
            }
        )
    }
}

@Composable
fun QuanLySection(
    studentNameInput: String,
    onStudentNameChange: (String) -> Unit,
    onChangeStudentClick: () -> Unit,
    borrowedBooks: List<Book>,
    onUnborrowBook: (Book) -> Unit,
    onBookClick: (Book) -> Unit,
    onAddBookClick: () -> Unit
) {
    Text(
        text = "Sinh viên",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black
    )

    Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedTextField(
            value = studentNameInput,
            onValueChange = onStudentNameChange,
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(10.dp))

        Button(
            onClick = onChangeStudentClick,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 15.dp)
        ) {
            Text(
                text = "Thay đổi",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }
    }

    Spacer(modifier = Modifier.height(22.dp))

    Text(
        text = "Danh sách sách",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold,
        color = Color.Black
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Khung xám chứa danh sách sách đã mượn giống hình mẫu
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 180.dp)
            .background(Color(0xFFDFDFDF), RoundedCornerShape(12.dp))
            .padding(16.dp),
        contentAlignment = if (borrowedBooks.isEmpty()) Alignment.Center else Alignment.TopStart
    ) {
        if (borrowedBooks.isEmpty()) {
            Text(
                text = "Bạn chưa mượn quyển sách nào\nNhấn 'Thêm' để bắt đầu hành trình đọc sách!",
                fontSize = 13.sp,
                color = Color(0xFF4A4A4A),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                borrowedBooks.forEach { book ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onBookClick(book) },
                        shape = RoundedCornerShape(24.dp),
                        color = Color.White,
                        shadowElevation = 2.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = true,
                                onCheckedChange = { checked ->
                                    if (!checked) onUnborrowBook(book)
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = CheckboxMaroon,
                                    checkmarkColor = Color.White
                                )
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = book.title,
                                    fontSize = 14.sp,
                                    color = Color(0xFF1F2937),
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(24.dp))

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Button(
            onClick = onAddBookClick,
            modifier = Modifier
                .width(170.dp)
                .height(46.dp),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text(
                text = "Thêm",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun DanhSachSachSection(
    books: List<Book>,
    students: List<Student>,
    onAddNewBook: (String, String) -> Unit,
    onBookClick: (Book) -> Unit
) {
    var newTitle by remember { mutableStateOf("") }
    var newInfo by remember { mutableStateOf("") }

    Text(
        text = "Thêm sách mới",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))

    OutlinedTextField(
        value = newTitle,
        onValueChange = { newTitle = it },
        label = { Text("Tên sách (VD: Sách 05)") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(8.dp))

    OutlinedTextField(
        value = newInfo,
        onValueChange = { newInfo = it },
        label = { Text("Thông tin / Mô tả sách") },
        singleLine = true,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth()
    )
    Spacer(modifier = Modifier.height(10.dp))

    Button(
        onClick = {
            if (newTitle.trim().isNotEmpty()) {
                onAddNewBook(
                    newTitle.trim(),
                    newInfo.trim().ifEmpty { "Tài liệu tham khảo" }
                )
                newTitle = ""
                newInfo = ""
            }
        },
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Thêm vào thư viện", fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
        text = "Danh sách sách (${books.size})",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        books.forEach { book ->
            val borrowerCount = students.count { book.id in it.borrowedBookIds }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onBookClick(book) },
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF4F6FA)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${book.title} (${book.id})",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = book.info,
                            fontSize = 13.sp,
                            color = Color(0xFF4B5563)
                        )
                    }
                    Text(
                        text = if (borrowerCount > 0) "Đang mượn: $borrowerCount" else "Còn trống",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (borrowerCount > 0) CheckboxMaroon else Color(0xFF2E7D32)
                    )
                }
            }
        }
    }
}

@Composable
fun DanhSachSinhVienSection(
    students: List<Student>,
    books: List<Book>,
    selectedStudentId: String,
    onSelectStudent: (Int) -> Unit,
    onAddNewStudent: (String) -> Unit
) {
    var newStudentName by remember { mutableStateOf("") }

    Text(
        text = "Thêm sinh viên",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))

    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = newStudentName,
            onValueChange = { newStudentName = it },
            placeholder = { Text("Nhập họ tên sinh viên") },
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Button(
            onClick = {
                if (newStudentName.trim().isNotEmpty()) {
                    onAddNewStudent(newStudentName.trim())
                    newStudentName = ""
                }
            },
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 15.dp)
        ) {
            Text("Thêm", fontWeight = FontWeight.Bold)
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    Text(
        text = "Danh sách sinh viên (${students.size})",
        fontSize = 15.sp,
        fontWeight = FontWeight.Bold
    )
    Spacer(modifier = Modifier.height(8.dp))

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        students.forEachIndexed { index, student ->
            val borrowedTitles = books
                .filter { it.id in student.borrowedBookIds }
                .joinToString(", ") { it.title }

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelectStudent(index) },
                shape = RoundedCornerShape(12.dp),
                color = if (student.id == selectedStudentId) Color(0xFFE8EEF9) else Color(0xFFF4F6FA)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = student.name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Text(
                            text = student.id,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (borrowedTitles.isEmpty()) {
                            "Chưa mượn sách nào"
                        } else {
                            "Đang mượn: $borrowedTitles"
                        },
                        fontSize = 13.sp,
                        color = Color(0xFF4B5563)
                    )
                }
            }
        }
    }
}

@Composable
fun BottomNavBar(
    currentTab: LibraryTab,
    onTabSelected: (LibraryTab) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFE5E7EB))
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(
                label = "Quản lý",
                iconRes = R.drawable.ic_home,
                selected = currentTab == LibraryTab.QUAN_LY,
                onClick = { onTabSelected(LibraryTab.QUAN_LY) }
            )
            BottomNavItem(
                label = "DS Sách",
                iconRes = R.drawable.ic_book,
                selected = currentTab == LibraryTab.DS_SACH,
                onClick = { onTabSelected(LibraryTab.DS_SACH) }
            )
            BottomNavItem(
                label = "Sinh viên",
                iconRes = R.drawable.ic_person,
                selected = currentTab == LibraryTab.SINH_VIEN,
                onClick = { onTabSelected(LibraryTab.SINH_VIEN) }
            )
        }
    }
}

@Composable
fun BottomNavItem(
    label: String,
    iconRes: Int,
    selected: Boolean,
    onClick: () -> Unit
) {
    val itemColor = if (selected) PrimaryBlue else Color(0xFFB0B0B0)
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = label,
            tint = itemColor,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 12.sp,
            color = itemColor,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LibraryAppPreview() {
    ThuVIenTheme(darkTheme = false, dynamicColor = false) {
        LibraryApp()
    }
}
