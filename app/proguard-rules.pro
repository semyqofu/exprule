-keep class com.semyqofu.exprule.data.model.** { *; }
-keep enum com.semyqofu.exprule.ui.theme.ThemeMode { *; }
-keep enum com.semyqofu.exprule.ui.theme.ThemePalette { *; }
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers,allowobfuscation class * {
    @com.google.gson.annotations.SerializedName <fields>;
}
-keepclassmembers class * extends com.google.gson.reflect.TypeToken { *; }
-keep class * extends com.google.gson.TypeAdapter { *; }
