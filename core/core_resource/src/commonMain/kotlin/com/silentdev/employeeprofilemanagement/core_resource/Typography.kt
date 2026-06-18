package com.silentdev.employeeprofilemanagement.core_resource

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.Res
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.outfit_bold
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.outfit_extra_bold
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.outfit_medium
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.outfit_regular
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.outfit_semi_bold
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.roboto_bold
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.roboto_light
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.roboto_medium
import com.silentdev.employeeprofilemanagement.core_resource.generated.resources.roboto_regular
import org.jetbrains.compose.resources.Font

/** Display / headings — Outfit (project font from ui/fonts). */
@Composable
fun outfitFamily() = FontFamily(
    Font(Res.font.outfit_regular, FontWeight.Normal),
    Font(Res.font.outfit_medium, FontWeight.Medium),
    Font(Res.font.outfit_semi_bold, FontWeight.SemiBold),
    Font(Res.font.outfit_bold, FontWeight.Bold),
    Font(Res.font.outfit_extra_bold, FontWeight.ExtraBold),
)

/** Body / UI — Roboto (project font from ui/fonts). */
@Composable
fun robotoFamily() = FontFamily(
    Font(Res.font.roboto_light, FontWeight.Light),
    Font(Res.font.roboto_regular, FontWeight.Normal),
    Font(Res.font.roboto_medium, FontWeight.Medium),
    Font(Res.font.roboto_bold, FontWeight.Bold),
)

@Composable
fun rememberAppTypography(): Typography {
    val display = outfitFamily()
    val body = robotoFamily()
    val base = Typography()
    return base.copy(
        displayLarge = base.displayLarge.copy(fontFamily = display, fontWeight = FontWeight.Bold),
        displayMedium = base.displayMedium.copy(fontFamily = display, fontWeight = FontWeight.Bold),
        displaySmall = base.displaySmall.copy(fontFamily = display, fontWeight = FontWeight.Bold),
        headlineLarge = base.headlineLarge.copy(fontFamily = display, fontWeight = FontWeight.Bold),
        headlineMedium = base.headlineMedium.copy(fontFamily = display, fontWeight = FontWeight.Bold, fontSize = 26.sp),
        headlineSmall = base.headlineSmall.copy(fontFamily = display, fontWeight = FontWeight.SemiBold),
        titleLarge = base.titleLarge.copy(fontFamily = display, fontWeight = FontWeight.SemiBold, fontSize = 20.sp),
        titleMedium = base.titleMedium.copy(fontFamily = body, fontWeight = FontWeight.SemiBold),
        titleSmall = base.titleSmall.copy(fontFamily = body, fontWeight = FontWeight.SemiBold),
        bodyLarge = base.bodyLarge.copy(fontFamily = body, fontSize = 16.sp),
        bodyMedium = base.bodyMedium.copy(fontFamily = body, fontSize = 14.sp),
        bodySmall = base.bodySmall.copy(fontFamily = body),
        labelLarge = base.labelLarge.copy(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 14.sp),
        labelMedium = base.labelMedium.copy(fontFamily = body, fontWeight = FontWeight.Medium),
        labelSmall = base.labelSmall.copy(fontFamily = body, fontWeight = FontWeight.Medium),
    )
}
