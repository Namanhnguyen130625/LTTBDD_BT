package com.example.dfn

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dfn.ui.theme.DFNTheme

// Đối tượng đóng gói dữ liệu truyền giữa các màn hình
data class ResetPasswordData(
    val email: String,
    val otp: String,
    val password: String
)

// Định nghĩa các màn hình kèm dữ liệu truyền theo từng bước
sealed class DataFlowScreen {
    data class ForgetPassword(
        val initialEmail: String = "",
        val resultFromConfirm: ResetPasswordData? = null
    ) : DataFlowScreen()

    data class VerifyCode(
        val email: String,
        val initialOtp: String = ""
    ) : DataFlowScreen()

    data class CreateNewPassword(
        val email: String,
        val otp: String,
        val initialPassword: String = ""
    ) : DataFlowScreen()

    data class Confirm(
        val data: ResetPasswordData
    ) : DataFlowScreen()
}

private val BrandBlue = Color(0xFF2196F3)
private val FieldBg = Color(0xFFF7F8FA)
private val FieldBorder = Color(0xFFE5E7EB)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DFNTheme(darkTheme = false, dynamicColor = false) {
                SmartTasksDataFlowApp()
            }
        }
    }
}

@Composable
fun SmartTasksDataFlowApp() {
    var currentScreen by remember {
        mutableStateOf<DataFlowScreen>(DataFlowScreen.ForgetPassword())
    }

    // Hỗ trợ nút Back vật lý của điện thoại theo đúng luồng màn hình
    BackHandler(enabled = currentScreen !is DataFlowScreen.ForgetPassword) {
        currentScreen = when (val screen = currentScreen) {
            is DataFlowScreen.VerifyCode -> DataFlowScreen.ForgetPassword(initialEmail = screen.email)
            is DataFlowScreen.CreateNewPassword -> DataFlowScreen.VerifyCode(
                email = screen.email,
                initialOtp = screen.otp
            )
            is DataFlowScreen.Confirm -> DataFlowScreen.CreateNewPassword(
                email = screen.data.email,
                otp = screen.data.otp,
                initialPassword = screen.data.password
            )
            is DataFlowScreen.ForgetPassword -> screen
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
            when (val screen = currentScreen) {
                is DataFlowScreen.ForgetPassword -> {
                    ForgetPasswordScreen(
                        initialEmail = screen.initialEmail,
                        submittedResult = screen.resultFromConfirm,
                        onNext = { email ->
                            // Màn 1 -> Màn 2: truyền email
                            currentScreen = DataFlowScreen.VerifyCode(email = email)
                        }
                    )
                }

                is DataFlowScreen.VerifyCode -> {
                    VerifyCodeScreen(
                        email = screen.email,
                        initialOtp = screen.initialOtp,
                        onBack = {
                            currentScreen = DataFlowScreen.ForgetPassword(initialEmail = screen.email)
                        },
                        onNext = { otp ->
                            // Màn 2 -> Màn 3: truyền email + otp
                            currentScreen = DataFlowScreen.CreateNewPassword(
                                email = screen.email,
                                otp = otp
                            )
                        }
                    )
                }

                is DataFlowScreen.CreateNewPassword -> {
                    CreateNewPasswordScreen(
                        initialPassword = screen.initialPassword,
                        onBack = {
                            currentScreen = DataFlowScreen.VerifyCode(
                                email = screen.email,
                                initialOtp = screen.otp
                            )
                        },
                        onNext = { password ->
                            // Màn 3 -> Màn 4: truyền đóng gói email + otp + password
                            currentScreen = DataFlowScreen.Confirm(
                                data = ResetPasswordData(
                                    email = screen.email,
                                    otp = screen.otp,
                                    password = password
                                )
                            )
                        }
                    )
                }

                is DataFlowScreen.Confirm -> {
                    ConfirmScreen(
                        data = screen.data,
                        onBack = {
                            currentScreen = DataFlowScreen.CreateNewPassword(
                                email = screen.data.email,
                                otp = screen.data.otp,
                                initialPassword = screen.data.password
                            )
                        },
                        onSubmit = { finalData ->
                            // Màn 4 -> quay về Màn 1 và trả dữ liệu đã xác nhận từ Màn 4
                            currentScreen = DataFlowScreen.ForgetPassword(
                                initialEmail = "",
                                resultFromConfirm = finalData
                            )
                        }
                    )
                }
            }
        }
    }
}

// =========================================================================
// MÀN HÌNH 1: FORGET PASSWORD
// =========================================================================
@Composable
fun ForgetPasswordScreen(
    initialEmail: String,
    submittedResult: ResetPasswordData?,
    onNext: (String) -> Unit
) {
    var email by remember(initialEmail) { mutableStateOf(initialEmail) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UthSmartTasksHeader(onBack = null)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Forget Password?",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter your Email, we will send you a verification\ncode.",
            fontSize = 13.sp,
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            placeholder = {
                Text("Your Email", color = Color(0xFF9CA3AF), fontSize = 14.sp)
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_email),
                    contentDescription = "Email",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedBorderColor = BrandBlue,
                unfocusedBorderColor = FieldBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = errorMessage,
                color = Color(0xFFD32F2F),
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryActionButton(
            text = "Next",
            onClick = {
                val trimmed = email.trim()
                if (trimmed.isEmpty()) {
                    errorMessage = "Vui lòng nhập Email"
                } else {
                    onNext(trimmed)
                }
            }
        )

        // Hiển thị dữ liệu nhận về từ Màn hình 4 sau khi nhấn Submit
        if (submittedResult != null) {
            Spacer(modifier = Modifier.height(32.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFDCE8FA), RoundedCornerShape(20.dp))
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Dữ liệu nhận từ màn hình Confirm:",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1E3A8A)
                )
                Text(
                    text = "Email: ${submittedResult.email}",
                    fontSize = 14.sp,
                    color = Color(0xFF1F2937),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "OTP: ${submittedResult.otp}",
                    fontSize = 14.sp,
                    color = Color(0xFF1F2937),
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Pass: ${submittedResult.password}",
                    fontSize = 14.sp,
                    color = Color(0xFF1F2937),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// =========================================================================
// MÀN HÌNH 2: VERIFY CODE (OTP)
// =========================================================================
@Composable
fun VerifyCodeScreen(
    email: String,
    initialOtp: String,
    onBack: () -> Unit,
    onNext: (String) -> Unit
) {
    val otpLength = 5
    val digits = remember(initialOtp) {
        mutableStateListOf<String>().apply {
            for (i in 0 until otpLength) {
                add(initialOtp.getOrNull(i)?.toString() ?: "")
            }
        }
    }
    val focusRequesters = remember { List(otpLength) { FocusRequester() } }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UthSmartTasksHeader(onBack = onBack)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Verify Code",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Enter the code\nwe just sent you on your registered Email\n($email)",
            fontSize = 13.sp,
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // 5 ô nhập mã OTP giống giao diện mẫu
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
        ) {
            for (index in 0 until otpLength) {
                OutlinedTextField(
                    value = digits[index],
                    onValueChange = { value ->
                        errorMessage = ""
                        val filtered = value.filter { it.isDigit() }
                        if (filtered.isEmpty()) {
                            digits[index] = ""
                        } else if (filtered.length == 1) {
                            digits[index] = filtered
                            if (index < otpLength - 1) {
                                focusRequesters[index + 1].requestFocus()
                            }
                        } else {
                            // Trường hợp dán nhiều số cùng lúc
                            for (offset in filtered.indices) {
                                if (index + offset < otpLength) {
                                    digits[index + offset] = filtered[offset].toString()
                                }
                            }
                            val target = minOf(index + filtered.length, otpLength - 1)
                            focusRequesters[target].requestFocus()
                        }
                    },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.Center,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = FieldBg,
                        unfocusedContainerColor = FieldBg,
                        focusedBorderColor = BrandBlue,
                        unfocusedBorderColor = FieldBorder
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                        .focusRequester(focusRequesters[index])
                )
            }
        }

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = Color(0xFFD32F2F),
                fontSize = 12.sp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryActionButton(
            text = "Next",
            onClick = {
                val otpCode = digits.joinToString("")
                if (otpCode.length < otpLength) {
                    errorMessage = "Vui lòng nhập đủ $otpLength chữ số OTP"
                } else {
                    onNext(otpCode)
                }
            }
        )
    }
}

// =========================================================================
// MÀN HÌNH 3: CREATE NEW PASSWORD
// =========================================================================
@Composable
fun CreateNewPasswordScreen(
    initialPassword: String,
    onBack: () -> Unit,
    onNext: (String) -> Unit
) {
    var password by remember(initialPassword) { mutableStateOf(initialPassword) }
    var confirmPassword by remember(initialPassword) { mutableStateOf(initialPassword) }
    var errorMessage by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UthSmartTasksHeader(onBack = onBack)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Create new password",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your new password must be different from\npreviously used password",
            fontSize = 13.sp,
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center,
            lineHeight = 19.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            placeholder = {
                Text("Password", color = Color(0xFF9CA3AF), fontSize = 14.sp)
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lock),
                    contentDescription = "Password",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedBorderColor = BrandBlue,
                unfocusedBorderColor = FieldBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = {
                confirmPassword = it
                errorMessage = ""
            },
            placeholder = {
                Text("Confirm Password", color = Color(0xFF9CA3AF), fontSize = 14.sp)
            },
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lock),
                    contentDescription = "Confirm Password",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedBorderColor = BrandBlue,
                unfocusedBorderColor = FieldBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = Color(0xFFD32F2F),
                fontSize = 12.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryActionButton(
            text = "Next",
            onClick = {
                if (password.isEmpty() || confirmPassword.isEmpty()) {
                    errorMessage = "Vui lòng nhập đầy đủ mật khẩu"
                } else if (password != confirmPassword) {
                    errorMessage = "Mật khẩu xác nhận không khớp"
                } else {
                    onNext(password)
                }
            }
        )
    }
}

// =========================================================================
// MÀN HÌNH 4: CONFIRM
// =========================================================================
@Composable
fun ConfirmScreen(
    data: ResetPasswordData,
    onBack: () -> Unit,
    onSubmit: (ResetPasswordData) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        UthSmartTasksHeader(onBack = onBack)

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Confirm",
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1F2937)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We are here to help you!",
            fontSize = 13.sp,
            color = Color(0xFF6B7280),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Hiển thị Email đã truyền sang
        OutlinedTextField(
            value = data.email,
            onValueChange = {},
            readOnly = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_person),
                    contentDescription = "Email",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedBorderColor = FieldBorder,
                unfocusedBorderColor = FieldBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Hiển thị OTP đã truyền sang
        OutlinedTextField(
            value = data.otp,
            onValueChange = {},
            readOnly = true,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_email),
                    contentDescription = "OTP",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedBorderColor = FieldBorder,
                unfocusedBorderColor = FieldBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Hiển thị Password ẩn dấu chấm giống hình mẫu
        OutlinedTextField(
            value = data.password,
            onValueChange = {},
            readOnly = true,
            visualTransformation = PasswordVisualTransformation(),
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_lock),
                    contentDescription = "Password",
                    tint = Color(0xFF9CA3AF),
                    modifier = Modifier.size(20.dp)
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = FieldBg,
                unfocusedContainerColor = FieldBg,
                focusedBorderColor = FieldBorder,
                unfocusedBorderColor = FieldBorder
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        PrimaryActionButton(
            text = "Submit",
            onClick = { onSubmit(data) }
        )
    }
}

// =========================================================================
// THÀNH PHẦN DÙNG CHUNG (HEADER UTH SMARTTASKS & NÚT BẤM)
// =========================================================================
@Composable
fun UthSmartTasksHeader(onBack: (() -> Unit)?) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF38A5FF))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_back),
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    Text(
        text = "UTH",
        fontSize = 32.sp,
        fontWeight = FontWeight.ExtraBold,
        fontFamily = FontFamily.Serif,
        color = Color(0xFF0E747B)
    )
    Text(
        text = "UNIVERSITY\nOF TRANSPORT\nHOCHIMINH CITY",
        fontSize = 8.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFD32F2F),
        textAlign = TextAlign.Center,
        lineHeight = 10.sp
    )

    Spacer(modifier = Modifier.height(10.dp))

    Text(
        text = "SmartTasks",
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold,
        color = BrandBlue
    )
}

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(24.dp),
        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue)
    ) {
        Text(
            text = text,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SmartTasksPreview() {
    DFNTheme(darkTheme = false, dynamicColor = false) {
        SmartTasksDataFlowApp()
    }
}
