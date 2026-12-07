# FocusPulse R8 / ProGuard Configuration

# Preserve stack trace line numbers for Play Console diagnostics
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Room Database & Entities
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keep @androidx.room.Dao interface *
-keepclassmembers class * extends androidx.room.RoomDatabase {
    <init>();
}

# Keep Kotlin Metadata & Coroutines
-keepattributes RuntimeVisibleAnnotations,AnnotationDefault
-keepclassmembers class kotlinx.coroutines.android.AndroidExceptionPreHandler {
    <init>();
}
-keepclassmembers class kotlinx.coroutines.android.AndroidDispatcherFactory {
    <init>();
}

# Keep Lifecycle ViewModels and SavedStateHandle constructors
-keepclassmembers class * extends androidx.lifecycle.ViewModel {
    <init>(...);
}

# Keep Foreground Service & Notification BroadcastReceivers
-keep class com.example.service.** { *; }

# Keep DataStore Preferences
-keep class androidx.datastore.preferences.** { *; }
