import 'package:flutter/material.dart';

class Student {
  final String name;
  final String? email;
  final String? phone;

  const Student(this.name, this.email, this.phone);
}

const List<Student> students = [
  Student('Nguyễn Văn An', 'an@sv.edu.vn', '0901 234 567'),
  Student('Trần Thị Bình', null, '0912 888 999'),
  Student('Lê Minh Chi', 'chi@sv.edu.vn', null),
  Student('Phạm Quốc Dũng', null, null),
  Student('Võ Thanh Em', 'em@sv.edu.vn', '0933 111 222'),
];

void main() {
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  @override
  Widget build(BuildContext context) {
    // Đếm số sinh viên có email là null.
    int missingEmailCount = 0;
    for (final student in students) {
      if (student.email == null) {
        missingEmailCount++;
      }
    }

    return MaterialApp(
      debugShowCheckedModeBanner: false,
      home: Scaffold(
        backgroundColor: Colors.grey[100],
        appBar: AppBar(
          backgroundColor: Colors.blue,
          foregroundColor: Colors.white,
          title: const Text('Danh sách sinh viên'),
        ),
        body: Container(
          padding: const EdgeInsets.all(12),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.stretch,
            children: [
              // Mỗi lần lặp tạo một ô sinh viên.
              for (final student in students)
                Container(
                  margin: const EdgeInsets.only(bottom: 8),
                  padding: const EdgeInsets.all(12),
                  decoration: BoxDecoration(
                    color: Colors.white,
                    borderRadius: BorderRadius.circular(8),
                  ),
                  child: Column(
                    crossAxisAlignment: CrossAxisAlignment.start,
                    children: [
                      Text(
                        student.name,
                        style: const TextStyle(
                          fontSize: 16,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                      const SizedBox(height: 4),
                      Text('Email: ${student.email ?? 'Chưa cập nhật'}'),
                      Text('SĐT: ${student.phone ?? 'Chưa cập nhật'}'),
                    ],
                  ),
                ),
              Container(
                padding: const EdgeInsets.all(12),
                child: Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text('Tổng: ${students.length} sinh viên'),
                    Text('Thiếu email: $missingEmailCount'),
                  ],
                ),
              ),
            ],
          ),
        ),
      ),
    );
  }
}
