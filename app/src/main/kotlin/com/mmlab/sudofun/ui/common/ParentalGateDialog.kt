package com.mmlab.sudofun.ui.common // مكوّنات الواجهة المشتركة

import androidx.compose.foundation.layout.Column // عمود
import androidx.compose.foundation.layout.Spacer // فاصل
import androidx.compose.foundation.layout.height // الارتفاع
import androidx.compose.foundation.text.KeyboardOptions // خيارات لوحة المفاتيح
import androidx.compose.material3.AlertDialog // الحوار
import androidx.compose.material3.OutlinedTextField // حقل النص
import androidx.compose.material3.Text // نص
import androidx.compose.runtime.Composable // دالة واجهة
import androidx.compose.runtime.getValue // قراءة
import androidx.compose.runtime.mutableStateOf // حالة
import androidx.compose.runtime.saveable.rememberSaveable // تذكر ينجو من التدوير
import androidx.compose.runtime.setValue // كتابة
import androidx.compose.ui.Modifier // المعدِّل
import androidx.compose.ui.res.stringResource // النصوص
import androidx.compose.ui.text.input.KeyboardType // نوع لوحة المفاتيح
import androidx.compose.ui.unit.dp // الوحدات
import com.mmlab.sudofun.R // الموارد
import com.mmlab.sudofun.designsystem.component.InkTextButton // زر نصي
import com.mmlab.sudofun.designsystem.component.PillButton // زر رئيسي
import com.mmlab.sudofun.designsystem.theme.Sudo // السمة
import kotlin.random.Random // العشوائية

/**
 * بوابة الوالدين: سؤال ضرب بسيط يصعب على الأطفال الصغار قبل الشراء أو مغادرة التطبيق.
 * الأرقام لاتينية دائمًا.
 */
@Composable
fun ParentalGateDialog(onPass: () -> Unit, onDismiss: () -> Unit) { // الحوار
    val a by rememberSaveable { mutableStateOf(Random.nextInt(6, 10)) } // العدد الأول
    val b by rememberSaveable { mutableStateOf(Random.nextInt(4, 10)) } // العدد الثاني
    var answer by rememberSaveable { mutableStateOf("") } // الإجابة
    var wrong by rememberSaveable { mutableStateOf(false) } // خطأ؟
    AlertDialog( // الحوار
        onDismissRequest = onDismiss, // الإغلاق
        title = { Text(stringResource(R.string.gate_title)) }, // "اسأل شخصًا بالغًا"
        text = { // المحتوى
            Column { // عمود
                Text(stringResource(R.string.gate_question, a, b)) // السؤال
                Spacer(Modifier.height(12.dp)) // فاصل
                OutlinedTextField( // الحقل
                    value = answer, onValueChange = { v -> answer = v.filter { it.isDigit() }.take(3); wrong = false }, // أرقام فقط
                    singleLine = true, isError = wrong, label = { Text(stringResource(R.string.gate_answer)) }, // التسمية
                    supportingText = if (wrong) { { Text(stringResource(R.string.gate_wrong), color = Sudo.colors.error) } } else null, // رسالة الخطأ
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), // لوحة أرقام لاتينية
                )
            }
        },
        confirmButton = { PillButton(stringResource(R.string.action_continue), onClick = { if (answer.toIntOrNull() == a * b) onPass() else { wrong = true; answer = "" } }) }, // التحقق
        dismissButton = { InkTextButton(stringResource(R.string.action_cancel), onClick = onDismiss) }, // الإلغاء
    )
}
