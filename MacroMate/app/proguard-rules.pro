# Add project specific ProGuard rules here.
# You can control the set of applied configuration files using the
# proguardFiles setting in build.gradle.kts.

# Keep Room entities
-keep class com.macromate.app.data.db.entity.** { *; }

# Keep domain models
-keep class com.macromate.app.domain.model.** { *; }