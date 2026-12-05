# LinkGuard release rules

# Keep the OTA provider / scanner contracts reachable via reflection-free lookups.
-keep class com.f0uri.linkguard.data.** { *; }

# Kotlin metadata is required for Compose reflection-free tooling.
-keepclassmembers class **$WhenMappings { *; }
-dontwarn org.jetbrains.annotations.**
