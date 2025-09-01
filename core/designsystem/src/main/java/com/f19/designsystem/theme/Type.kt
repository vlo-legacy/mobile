import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight

import com.f19.designsystem.R

val fzPoppins = FontFamily(
    Font(R.font.fz_poppins_thin, FontWeight.Thin),
    Font(R.font.fz_poppins_thin_italic, FontWeight.Thin, FontStyle.Italic),

    Font(R.font.fz_poppins_extra_light, FontWeight.ExtraLight),
    Font(R.font.fz_poppins_extra_light_italic, FontWeight.ExtraLight, FontStyle.Italic),

    Font(R.font.fz_poppins_light, FontWeight.Light),
    Font(R.font.fz_poppins_light_italic, FontWeight.Light, FontStyle.Italic),

    Font(R.font.fz_poppins_regular, FontWeight.Normal),
    Font(R.font.fz_poppins_italic, FontWeight.Normal, FontStyle.Italic),

    Font(R.font.fz_poppins_medium, FontWeight.Medium),
    Font(R.font.fz_poppins_medium_italic, FontWeight.Medium, FontStyle.Italic),

    Font(R.font.fz_poppins_semi_bold, FontWeight.SemiBold),
    Font(R.font.fz_poppins_semi_bold_italic, FontWeight.SemiBold, FontStyle.Italic),

    Font(R.font.fz_poppins_bold, FontWeight.Bold),
    Font(R.font.fz_poppins_bold_italic, FontWeight.Bold, FontStyle.Italic),

    Font(R.font.fz_poppins_extra_bold, FontWeight.ExtraBold),
    Font(R.font.fz_poppins_extra_bold_italic, FontWeight.ExtraBold, FontStyle.Italic),

    Font(R.font.fz_poppins_black, FontWeight.Black),
    Font(R.font.fz_poppins_black_italic, FontWeight.Black, FontStyle.Italic)
)

val sfPro = FontFamily(
    Font(R.font.sf_pro_display_thin, FontWeight.Thin),
    Font(R.font.sf_pro_display_thin_italic, FontWeight.Thin, FontStyle.Italic),
    
    Font(R.font.sf_pro_display_ultralight, FontWeight.ExtraLight),
    Font(R.font.sf_pro_display_ultralight_italic, FontWeight.ExtraLight, FontStyle.Italic),
    
    Font(R.font.sf_pro_display_light, FontWeight.Light),
    Font(R.font.sf_pro_display_light_italic, FontWeight.Light, FontStyle.Italic),
    
    Font(R.font.sf_pro_display_regular, FontWeight.Normal),
    Font(R.font.sf_pro_display_regular_italic, FontWeight.Normal, FontStyle.Italic),
    
    Font(R.font.sf_pro_display_medium, FontWeight.Medium),
    Font(R.font.sf_pro_display_medium_italic, FontWeight.Medium, FontStyle.Italic),
    
    Font(R.font.sf_pro_display_semibold, FontWeight.SemiBold),
    Font(R.font.sf_pro_display_semibold_italic, FontWeight.SemiBold, FontStyle.Italic),
    
    Font(R.font.sf_pro_display_bold, FontWeight.Bold),
    Font(R.font.sf_pro_display_bold_italic, FontWeight.Bold, FontStyle.Italic),
    
    Font(R.font.sf_pro_display_heavy, FontWeight.ExtraBold),
    Font(R.font.sf_pro_display_heavy_italic, FontWeight.ExtraBold, FontStyle.Italic),
    
    Font(R.font.sf_pro_display_black, FontWeight.Black),
    Font(R.font.sf_pro_display_back_italic, FontWeight.Black, FontStyle.Italic)
)

val baseline = Typography()

val AppTypography = Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = fzPoppins),
    displayMedium = baseline.displayMedium.copy(fontFamily = fzPoppins),
    displaySmall = baseline.displaySmall.copy(fontFamily = fzPoppins),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = fzPoppins),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = fzPoppins),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = fzPoppins),
    titleLarge = baseline.titleLarge.copy(fontFamily = fzPoppins),
    titleMedium = baseline.titleMedium.copy(fontFamily = fzPoppins),
    titleSmall = baseline.titleSmall.copy(fontFamily = fzPoppins),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = fzPoppins),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = fzPoppins),
    bodySmall = baseline.bodySmall.copy(fontFamily = fzPoppins),
    labelLarge = baseline.labelLarge.copy(fontFamily = fzPoppins),
    labelMedium = baseline.labelMedium.copy(fontFamily = fzPoppins),
    labelSmall = baseline.labelSmall.copy(fontFamily = fzPoppins),
)

