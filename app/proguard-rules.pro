# JawabBaazi Release ProGuard / R8 Rules
-keepattributes Signature, InnerClasses, EnclosingMethod, *Annotation*

# Room Database, DAOs, and Entities
-keep class * extends androidx.room.RoomDatabase { *; }
-keep @androidx.room.Entity class * { *; }
-keep @androidx.room.Dao interface * { *; }
-keep class com.example.data.local.** { *; }

# Keep enum values used by Room TypeConverters and Navigation arguments
-keepclassmembers enum com.example.data.local.** {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# Kotlin Coroutines
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-dontwarn kotlinx.coroutines.**

# DataStore Preferences
-keep class androidx.datastore.preferences.** { *; }
