package com.oem.collagekmpapp

object AppStrings {

    fun codeForLanguage(language: String): String = when {
        language.contains("Hindi", true) || language.contains("हिंदी", true) -> "hi"
        language.contains("Spanish", true) || language.contains("Español", true) -> "es"
        language.contains("French", true) || language.contains("Français", true) -> "fr"
        language.contains("German", true) || language.contains("Deutsch", true) -> "de"
        language.contains("Arabic", true) || language.contains("العربية", true) -> "ar"
        language.contains("Portuguese", true) || language.contains("Português", true) -> "pt"
        language.contains("Italian", true) || language.contains("Italiano", true) -> "it"
        language.contains("Japanese", true) || language.contains("日本語", true) -> "ja"
        else -> "en"
    }

    private val englishStrings: Map<String, String> = mapOf(
        // App & Dynamic Shortcuts
        "app_name" to "Collage Studio",
        "shortcut_grid_collage_short" to "New Grid Collage",
        "shortcut_grid_collage_long" to "Start a new Grid Collage",
        "shortcut_freestyle_short" to "Freestyle Canvas",
        "shortcut_freestyle_long" to "Create a Freestyle Canvas collage",
        "shortcut_resume_draft_short" to "Resume Last Draft",
        "shortcut_resume_draft_long" to "View My Creations & Drafts",

        // Navigation Tabs
        "tab_home" to "Home",
        "tab_creations" to "Creations",
        "tab_settings" to "Settings",

        // Home Cards & Sections
        "card_choose_gallery_title" to "Choose from Gallery",
        "card_choose_gallery_subtitle" to "Select multiple photos to start",
        "card_grid_collage_title" to "Grid Collage",
        "card_grid_collage_subtitle" to "Up to 50 photos",
        "card_freestyle_title" to "Freestyle Collage",
        "card_freestyle_subtitle" to "Unleash creativity with freeform layout",
        "card_edit_photo_title" to "Edit Photo",
        "card_edit_photo_subtitle" to "Crop, filter, blur, draw & more",
        "card_remove_bg_title" to "Remove Background",
        "card_remove_bg_subtitle" to "Erase or restore parts of your photo",
        "card_creations_title" to "My Creations",
        "card_creations_subtitle" to "View & share your saved collages",
        "section_templates_title" to "Themed Templates",
        "section_templates_subtitle" to "Christmas, New Year, Birthday, Love & Story presets",

        // Settings Screen
        "settings_title" to "Settings",
        "section_export_storage" to "Export & Storage",
        "setting_resolution" to "Resolution",
        "setting_save_path" to "Save Path",
        "setting_export_format" to "Export Format",
        "setting_add_watermark" to "Add Watermark",
        "setting_add_watermark_sub" to "Watermark exported creations",
        "section_preferences" to "Preferences & Appearance",
        "setting_select_language" to "Select Language",
        "setting_app_theme" to "App Theme",
        "setting_clear_cache" to "Clear Temp Cache",
        "section_support_legal" to "Support & Legal",
        "setting_feedback" to "Feedback",
        "setting_terms" to "Terms of Use",
        "setting_privacy" to "Privacy Policy",
        "setting_reset_default" to "Reset to Default",

        // Onboarding Screen
        "onboarding_skip" to "Skip",
        "onboarding_continue" to "Continue",
        "onboarding_get_started" to "Get Started",
        "onboarding_title_1" to "Stunning Grid & Template Collages",
        "onboarding_body_1" to "100+ customizable grids and smart templates. Drag any edge to resize every box.",
        "onboarding_title_2" to "Freeform Freestyle Canvas",
        "onboarding_body_2" to "Layer photos, stickers and text anywhere, and doodle with freehand drawing.",
        "onboarding_title_3" to "AI Cutout & Pro Photo Edits",
        "onboarding_body_3" to "Remove backgrounds in a tap, polish with filters and lens blur, and export in up to 4K.",
        "onboarding_chip_1a" to "100+ Grids",
        "onboarding_chip_1b" to "Smart Templates",
        "onboarding_chip_2a" to "Layer Photos",
        "onboarding_chip_2b" to "Stickers",
        "onboarding_chip_2c" to "Text",
        "onboarding_chip_2d" to "Freehand Draw",
        "onboarding_chip_3a" to "BG Removal",
        "onboarding_chip_3b" to "Filters",
        "onboarding_chip_3c" to "Lens Blur",
        "onboarding_chip_3d" to "4K Export",

        // Export & Share
        "export_title" to "Export & Share",
        "export_settings" to "Export Settings",
        "export_quality_presets" to "Quality Presets",
        "export_format_toggle" to "Format Toggle",
        "export_fast_share" to "Fast Share",
        "btn_save_to_gallery" to "Save to Gallery",
        "btn_saving" to "Exporting High-Res Image...",
        "btn_open_in_gallery" to "Open in Gallery",
        "saved_success" to "Saved to Gallery!",
        "copy_link" to "Copy Link",
        "copy" to "Copy",
        "link_copied" to "Link copied to clipboard!",
        "export_failed" to "Export failed",
        "add_watermark" to "Add Watermark",
        "add_watermark_sub" to "Small label in the corner",

        // App Review & Force Update Dialogs
        "review_title" to "Enjoying Collage Studio?",
        "review_message" to "Your rating helps us bring you fresh collage layouts, new filters, and faster exports!",
        "btn_rate_on_play_store" to "Rate on Google Play",
        "btn_maybe_later" to "Maybe Later",
        "update_required" to "REQUIRED UPDATE",
        "new_version_available" to "NEW UPDATE AVAILABLE",
        "btn_update_now" to "Update Now",
        "btn_exit_app" to "Exit App",

        // Feedback Screen
        "feedback_title" to "Feedback & Support",
        "feedback_category" to "Category",
        "feedback_description" to "Description",
        "feedback_placeholder" to "Tell us what happened or how we can improve Collage Studio...",
        "feedback_attach_screenshot" to "Attach Screenshot (Optional)",
        "btn_submit_feedback" to "Submit Feedback",
        "feedback_submitted" to "Thank you! Your feedback has been submitted.",

        // Common Actions & Messages
        "cancel" to "Cancel",
        "done" to "Done",
        "dismiss" to "Dismiss",
        "home" to "Home",
        "back" to "Back",
        "delete" to "Delete",
        "share" to "Share",
        "apply" to "Apply",
        "reset" to "Reset",
        "loading" to "Loading...",
        "select_photos" to "Select Photos"
    )

    private val translations: Map<String, Map<String, String>> = mapOf(
        "en" to englishStrings,
        "hi" to englishStrings,
        "es" to englishStrings,
        "fr" to englishStrings,
        "de" to englishStrings,
        "ar" to englishStrings,
        "pt" to englishStrings,
        "it" to englishStrings,
        "ja" to englishStrings
    )

    fun get(key: String, languageName: String = AppSettings.language): String {
        val code = codeForLanguage(languageName)
        val langMap = translations[code] ?: translations["en"]!!
        return langMap[key] ?: translations["en"]?.get(key) ?: key
    }
}