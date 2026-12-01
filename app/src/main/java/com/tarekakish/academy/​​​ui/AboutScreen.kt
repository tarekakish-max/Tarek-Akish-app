package com.tarekakish.academy.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import com.tarekakish.academy.BuildConfig
import com.tarekakish.academy.R
import com.tarekakish.academy.data.Catalog
import com.tarekakish.academy.util.dial
import com.tarekakish.academy.util.openExternal
import com.tarekakish.academy.util.shareText

@Composable
fun AboutScreen(onOpenPage: (String, String) -> Unit) {
    val context = LocalContext.current

    Column(Modifier.fillMaxSize()) {
        AppTopBar(title = "تواصل وحول المنصة")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.ic_launcher_foreground),
                contentDescription = null,
                modifier = Modifier.size(150.dp)
            )
            Text(
                text = "منصة الأستاذ طارق التعليمية",
                color = AppColors.Gold,
                fontSize = 22.sp,
                lineHeight = 32.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            AppCard(Modifier.fillMaxWidth()) {
                Text(
                    text = "منصة تعليمية مجانية للرياضيات والفيزياء، تقدّم دروساً تفاعلية وأدوات رياضية ذكية " +
                        "وتمارين واختبارات وألعاباً تعليمية من الصف الرابع حتى البكالوريا، مصمّمة لطلاب سوريا " +
                        "ومبنية على المنهاج السوري. صُنعت بعناية من معلّم، لطلابه.",
                    color = AppColors.TextPrimary,
                    fontSize = 14.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Button(
                onClick = { openExternal(context, "https://wa.me/${Catalog.WHATSAPP_NUMBER}") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Gold, contentColor = AppColors.Bg)
            ) {
                Text("تواصل مباشر عبر واتساب", fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 4.dp))
            }
            AboutButton("فتح الموقع في المتصفح") { openExternal(context, Catalog.BASE_URL + "/") }
            AboutButton("اتصال هاتفي") { dial(context, Catalog.PHONE_DIAL) }
            AboutButton("عن الأستاذ") { onOpenPage(Catalog.ABOUT_PAGE, "عن الأستاذ") }
            AboutButton("مشاركة المنصة مع الأصدقاء") {
                shareText(context, "منصة الأستاذ طارق التعليمية — رياضيات وفيزياء للمنهاج السوري، مجاناً:\n${Catalog.BASE_URL}")
            }
            AboutButton("سياسة الخصوصية") { onOpenPage(Catalog.PRIVACY_PAGE, "سياسة الخصوصية") }
            AboutButton("الشروط والأحكام") { onOpenPage(Catalog.TERMS_PAGE, "الشروط والأحكام") }

            Text(
                text = "الإصدار ${BuildConfig.VERSION_NAME}  •  التطبيق مجاني بلا إعلانات",
                color = AppColors.TextDim,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
private fun AboutButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, AppColors.Border),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.TextPrimary)
    ) {
        Text(text, modifier = Modifier.padding(vertical = 4.dp))
    }
}
