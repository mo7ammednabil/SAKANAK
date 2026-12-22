# Add project specific ProGuard rules here.

# Keep model & data classes for JSON serialization (Gson / Retrofit)
-keep class com.example.sakanak.domain.model.** { *; }
-keep class com.example.sakanak.data.** { *; }

# Gson rules
-keepattributes Signature
-keepattributes *Annotation*
-keepclassmembers class * {
    @com.google.gson.annotations.SerializedName <fields>;
}