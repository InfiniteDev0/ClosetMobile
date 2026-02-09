package com.closet.core.navigation

/**
 * Single source of truth for all navigation route constants. UI never hardcodes route strings —
 * always reference Routes.
 */
object Routes {
    const val AUTH = "auth"
    const val REDIRECTING_LOADING = "redirecting_loading"
    const val ONBOARDING = "onboarding"
    const val SETTING_UP_CLOSET_LOADING = "setting_up_closet_loading"
    const val WARDROBE = "wardrobe"
    const val LOGGING_OUT_LOADING = "logging_out_loading"
}
