# VideoStar ProGuard / R8 Rules
-keepattributes Signature
-keepattributes *Annotation*
-keep class com.videostar.app.data.model.** { *; }

# Keep Media3 ExoPlayer classes
-keep class androidx.media3.** { *; }

# Keep Firebase Firestore model deserialization
-keepclassmembers class * {
    @com.google.firebase.firestore.PropertyName <fields>;
    @com.google.firebase.firestore.PropertyName <methods>;
}
