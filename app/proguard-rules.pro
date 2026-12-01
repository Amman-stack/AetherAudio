# Aether Audio ProGuard / R8 Rules

# Keep Room entities & DAOs
-keep class com.aetheraudio.player.model.** { *; }
-keep class com.aetheraudio.player.data.local.** { *; }

# Keep Media3 / ExoPlayer classes referenced via reflection
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Keep Kotlin Coroutines & DataStore
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
