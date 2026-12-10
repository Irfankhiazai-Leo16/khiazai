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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidslearning.alphabettracer.data.UserPreferences
import com.kidslearning.alphabettracer.ui.theme.AccentAmber
import com.kidslearning.alphabettracer.ui.theme.CreamBackground
import com.kidslearning.alphabettracer.ui.theme.PrimaryBlue
import com.kidslearning.alphabettracer.ui.theme.SecondaryCoral
import com.kidslearning.alphabettracer.ui.theme.TextDark
import com.kidslearning.alphabettracer.ui.theme.TextMuted

@Composable
fun SignUpScreen(
    userPreferences: UserPreferences,
    onAuthSuccess: () -> Unit
) {
    val hasExistingAccount = remember { userPreferences.hasRegisteredAccount() }
    var isLoginMode by remember { mutableStateOf(false) }

    var childName by remember { mutableStateOf("") }
    var selectedAge by remember { mutableIntStateOf(5) }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val ageOptions = listOf(3, 4, 5, 6, 7, 8)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFEEF3FF), CreamBackground)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(PrimaryBlue),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.School,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Kids Alphabet Tracer",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = TextDark
            )
            Text(
                text = "خوش آمدید • Welcome • أهلاً بك",
                fontSize = 15.sp,
                color = PrimaryBlue,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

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
                        text = if (isLoginMode) "Login / لاگ ان کریں" else "Sign Up / نیا اکاؤنٹ بنائیں",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextDark
                    )
                    Text(
                        text = if (isLoginMode) {
                            "اپنا یوزرنیم اور پاس ورڈ درج کریں"
                        } else {
                            "بچے کا نام، عمر اور اکاؤنٹ کی معلومات درج کریں"
                        },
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
                            label = { Text("Child's Name / بچے کا نام") },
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
                                text = "Child's Age / بچے کی عمر (سال)",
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
                        label = { Text("Email or Username / ای میل یا یوزرنیم") },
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
                        label = { Text("Password / پاس ورڈ") },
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
                                    contentDescription = "Toggle password visibility"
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
                                    errorMessage = "یوزرنیم یا پاس ورڈ درست نہیں ہے (Invalid credentials)"
                                }
                            } else {
                                when {
                                    childName.isBlank() ->
                                        errorMessage = "براہِ کرم بچے کا نام لکھیں (Please enter child's name)"
                                    username.isBlank() ->
                                        errorMessage = "براہِ کرم ای میل یا یوزرنیم لکھیں (Please enter username)"
                                    password.length < 4 ->
                                        errorMessage = "پاس ورڈ کم از کم 4 حروف کا ہو (Minimum 4 characters)"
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
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text(
                            text = if (isLoginMode) "Login / لاگ ان کریں" else "Sign Up & Start / شروع کریں",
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
                                text = if (isLoginMode) "نیا اکاؤنٹ بنانا ہے؟" else "پہلے سے اکاؤنٹ موجود ہے؟",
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
                                    text = if (isLoginMode) "Sign Up" else "Login",
                                    fontWeight = FontWeight.Bold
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
