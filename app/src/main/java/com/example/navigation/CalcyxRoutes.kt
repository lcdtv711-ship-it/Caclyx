package com.example.navigation

object CalcyxRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val STANDARD = "standard"
    const val SCIENTIFIC = "scientific"
    const val GRAPHING = "graphing"
    const val SMART_TOOLS = "smart_tools"
    const val SMART_TOOL_DETAIL = "smart_tool_detail/{toolId}"
    const val UNIT_CONVERTER = "unit_converter"
    const val CURRENCY_CONVERTER = "currency_converter"
    const val HISTORY = "history"
    const val MULTI_CALCULATE = "multi_calculate"
    const val FORMULA_VAULT = "formula_vault"
    const val TIMELINE = "timeline"
    const val WHAT_IF = "what_if"
    const val CAMERA_SCANNER = "camera_scanner"
    const val VOICE_CALCULATOR = "voice_calculator"
    const val THEME_STUDIO = "theme_studio"
    const val SETTINGS = "settings"
    const val ABOUT = "about"

    fun smartToolDetail(toolId: String) = "smart_tool_detail/$toolId"
}
