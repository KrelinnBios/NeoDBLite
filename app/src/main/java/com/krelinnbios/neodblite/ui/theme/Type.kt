package com.krelinnbios.neodblite.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.unit.sp

private val defaultTypography = Typography()

// 统一全应用最小字号底线（不低于 12sp），避免中文在手机屏幕上过小看不清。
val NeoDBTypography = defaultTypography.copy(
    bodySmall = defaultTypography.bodySmall.copy(fontSize = 13.sp, lineHeight = 18.sp),
    labelMedium = defaultTypography.labelMedium.copy(fontSize = 13.sp, lineHeight = 18.sp),
    labelSmall = defaultTypography.labelSmall.copy(fontSize = 12.sp, lineHeight = 16.sp)
)
