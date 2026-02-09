package com.closet.core.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.closet.R

val OutfitFamily = FontFamily(Font(R.font.outfit_extralight, weight = FontWeight.Light))

val AgrandirFamily = FontFamily(Font(R.font.agrandir_regular, weight = FontWeight.Normal))

val TeachersFamily = FontFamily(Font(R.font.teachers_variablefont_wght, weight = FontWeight.Normal))

val Typography =
        Typography(
                bodyLarge =
                        TextStyle(
                                fontFamily = OutfitFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                letterSpacing = 0.5.sp
                        ),
                bodyMedium =
                        TextStyle(
                                fontFamily = OutfitFamily,
                                fontWeight = FontWeight.Normal,
                                fontSize = 14.sp,
                                lineHeight = 20.sp
                        ),
                titleLarge =
                        TextStyle(
                                fontFamily = TeachersFamily,
                                fontWeight = FontWeight.Light,
                                fontSize = 28.sp,
                                letterSpacing = 0.5.sp
                        ),
                headlineLarge =
                        TextStyle(
                                fontFamily = TeachersFamily,
                                fontWeight = FontWeight.Light,
                                fontSize = 36.sp,
                                letterSpacing = 0.75.sp
                        )
        )
