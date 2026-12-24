package com.kidslearning.alphabettracer.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidslearning.alphabettracer.data.UserPreferences
import com.kidslearning.alphabettracer.model.LearningLanguage
import com.kidslearning.alphabettracer.ui.theme.AccentAmber
import com.kidslearning.alphabettracer.ui.theme.CreamBackground
import com.kidslearning.alphabettracer.ui.theme.SecondaryCoral
import com.kidslearning.alphabettracer.ui.theme.TextDark
import com.kidslearning.alphabettracer.ui.theme.TextMuted

private data class SignUpStrings(
    val welcome: String,
    val signUpTitle: String,
    val loginTitle: String,
    val signUpSubtitle: String,
    val loginSubtitle: String,
    val childNameLabel: String,
    val childAgeLabel: String,
    val usernameLabel: String,
    val passwordLabel: String,
    val signUpButton: String,
    val loginButton: String,
    val haveAccountPrompt: String,
    val needAccountPrompt: String,
    val switchToLogin: String,
    val switchToSignUp: String,
    val errEmptyName: String,
    val errEmptyUser: String,
    val errShortPass: String,
    val errInvalidLogin: String
)

private fun localizedSignUpStrings(language: LearningLanguage): SignUpStrings = when (language) {
    LearningLanguage.ENGLISH -> SignUpStrings(
        welcome = "Welcome!",
        signUpTitle = "Create Account",
        loginTitle = "Login",
        signUpSubtitle = "Enter your child's name, age, and account details",
        loginSubtitle = "Enter your username and password",
        childNameLabel = "Child's Name",
        childAgeLabel = "Child's Age (Years)",
        usernameLabel = "Email or Username",
        passwordLabel = "Password",
        signUpButton = "Sign Up & Start",
        loginButton = "Login",
        haveAccountPrompt = "Already have an account?",
        needAccountPrompt = "Need a new account?",
        switchToLogin = "Login",
        switchToSignUp = "Sign Up",
        errEmptyName = "Please enter the child's name",
        errEmptyUser = "Please enter an email or username",
        errShortPass = "Password must be at least 4 characters",
        errInvalidLogin = "Invalid username or password"
    )
    LearningLanguage.URDU -> SignUpStrings(
        welcome = "خوش آمدید!",
        signUpTitle = "نیا اکاؤنٹ بنائیں",
        loginTitle = "لاگ ان کریں",
        signUpSubtitle = "بچے کا نام، عمر اور اکاؤنٹ کی معلومات درج کریں",
        loginSubtitle = "اپنا یوزرنیم اور پاس ورڈ درج کریں",
        childNameLabel = "بچے کا نام",
        childAgeLabel = "بچے کی عمر (سال)",
        usernameLabel = "ای میل یا یوزرنیم",
        passwordLabel = "پاس ورڈ",
        signUpButton = "شروع کریں",
        loginButton = "لاگ ان کریں",
        haveAccountPrompt = "پہلے سے اکاؤنٹ موجود ہے؟",
        needAccountPrompt = "نیا اکاؤنٹ بنانا ہے؟",
        switchToLogin = "لاگ ان",
        switchToSignUp = "نیا اکاؤنٹ",
        errEmptyName = "براہِ کرم بچے کا نام لکھیں",
        errEmptyUser = "براہِ کرم ای میل یا یوزرنیم لکھیں",
        errShortPass = "پاس ورڈ کم از کم 4 حروف کا ہونا چاہیے",
        errInvalidLogin = "یوزرنیم یا پاس ورڈ درست نہیں ہے"
    )
    LearningLanguage.ARABIC -> SignUpStrings(
        welcome = "أهلاً بك!",
        signUpTitle = "إنشاء حساب جديد",
        loginTitle = "تسجيل الدخول",
        signUpSubtitle = "أدخل اسم الطفل وعمره وبيانات الحساب",
        loginSubtitle = "أدخل اسم المستخدم وكلمة المرور",
        childNameLabel = "اسم الطفل",
        childAgeLabel = "عمر الطفل (سنوات)",
        usernameLabel = "البريد الإلكتروني أو اسم المستخدم",
        passwordLabel = "كلمة المرور",
        signUpButton = "ابدأ الآن",
        loginButton = "تسجيل الدخول",
        haveAccountPrompt = "لديك حساب بالفعل؟",
        needAccountPrompt = "تريد إنشاء حساب جديد؟",
        switchToLogin = "دخول",
        switchToSignUp = "حساب جديد",
        errEmptyName = "يرجى إدخال اسم الطفل",
        errEmptyUser = "يرجى إدخال البريد الإلكتروني أو اسم المستخدم",
        errShortPass = "يجب أن تتكون كلمة المرور من 4 أحرف على الأقل",
        errInvalidLogin = "اسم المستخدم أو كلمة المرور غير صحيحة"
    )
}

@Composable
fun SignUpScreen(
    language: LearningLanguage,
    userPreferences: UserPreferences,
    onBack: () -> Unit,
    onAuthSuccess: () -> Unit
) {
    val strings = remember(language) { localizedSignUpStrings(language) }
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val hasExistingAccount = remember { userPreferences.hasRegisteredAccount() }
    var isLoginMode by remember { mutableStateOf(false) }

    var childName by remember { mutableStateOf("") }
    var selectedAge by remember { mutableIntStateOf(5) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val ageOptions = listOf(3, 4, 5, 6, 7, 8)

    CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(language.cardBackground, CreamBackground)
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = TextDark
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .clip(CircleShape)
                        .background(language.accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.School,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = strings.welcome,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = language.accentColor,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = if (isLoginMode) strings.loginTitle else strings.signUpTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = if (isLoginMode) strings.loginSubtitle else strings.signUpSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )

                        if (!isLoginMode) {
                            OutlinedTextField(
                                value = childName,
                                onValueChange = {
                                    childName = it
                                    errorMessage = null
                                },
                                label = { Text(strings.childNameLabel) },
                                leadingIcon = {
                                    Icon(Icons.Rounded.Person, contentDescription = null)
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth(),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = strings.childAgeLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextDark,
                                    fontWeight = FontWeight.Medium
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    ageOptions.forEach { age ->
                                        val selected = selectedAge == age
                                        FilterChip(
                                            selected = selected,
                                            onClick = { selectedAge = age },
                                            label = {
                                                Text(
                                                    text = if (age == 8) "8+" else "$age",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = AccentAmber,
                                                selectedLabelColor = TextDark
                                            )
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = username,
                            onValueChange = {
                                username = it
                                errorMessage = null
                            },
                            label = { Text(strings.usernameLabel) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Email,
                                imeAction = ImeAction.Next
                            )
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = {
                                password = it
                                errorMessage = null
                            },
                            label = { Text(strings.passwordLabel) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Lock, contentDescription = null)
                            },
                            trailingIcon = {
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(
                                        imageVector = if (passwordVisible) {
                                            Icons.Rounded.VisibilityOff
                                        } else {
                                            Icons.Rounded.Visibility
                                        },
                                        contentDescription = null
                                    )
                                }
                            },
                            visualTransformation = if (passwordVisible) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password,
                                imeAction = ImeAction.Done
                            )
                        )

                        if (errorMessage != null) {
                            Text(
                                text = errorMessage!!,
                                color = SecondaryCoral,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Button(
                            onClick = {
                                if (isLoginMode) {
                                    val ok = userPreferences.login(username, password)
                                    if (ok) {
                                        onAuthSuccess()
                                    } else {
                                        errorMessage = strings.errInvalidLogin
                                    }
                                } else {
                                    when {
                                        childName.isBlank() -> errorMessage = strings.errEmptyName
                                        username.isBlank() -> errorMessage = strings.errEmptyUser
                                        password.length < 4 -> errorMessage = strings.errShortPass
                                        else -> {
                                            val ok = userPreferences.signUp(
                                                name = childName,
                                                age = selectedAge,
                                                username = username,
                                                password = password
                                            )
                                            if (ok) onAuthSuccess()
                                        }
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = language.accentColor)
                        ) {
                            Text(
                                text = if (isLoginMode) strings.loginButton else strings.signUpButton,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (hasExistingAccount) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isLoginMode) strings.needAccountPrompt else strings.haveAccountPrompt,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                                TextButton(
                                    onClick = {
                                        isLoginMode = !isLoginMode
                                        errorMessage = null
                                    }
                                ) {
                                    Text(
                                        text = if (isLoginMode) strings.switchToSignUp else strings.switchToLogin,
                                        fontWeight = FontWeight.Bold,
                                        color = language.accentColor
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
