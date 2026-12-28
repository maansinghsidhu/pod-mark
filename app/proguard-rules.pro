# PodMark R8 Full-Mode Keep Rules

# Kotlinx Serialization
-keepattributes *Annotation*, InnerClasses, EnclosingMethod, Signature
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class com.northfield.podmark.**$$serializer { *; }
-keepclassmembers class com.northfield.podmark.** {
    *** Companion;
}
-keepclasseswithmembers class com.northfield.podmark.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# Room & AndroidViewModel
-keep class * extends androidx.room.RoomDatabase {
    <init>();
}
-keep @androidx.room.Entity class *
-keepclassmembers class * extends androidx.lifecycle.AndroidViewModel {
    public <init>(android.app.Application, ...);
}

# Google Play Billing Library v8
-keep class com.android.billingclient.api.** { *; }

# Credential Manager + Google ID + Play Services Auth
-keep class androidx.credentials.** { *; }
-keep class com.google.android.libraries.identity.googleid.** { *; }
-keep class com.google.android.gms.auth.api.** { *; }

# Jetpack Glance Widgets
-keep public class * extends androidx.glance.appwidget.GlanceAppWidget {
    <init>();
}
-keep public class * extends androidx.glance.appwidget.GlanceAppWidgetReceiver {
    <init>();
}

# Firebase AI Logic & Firestore
-keep class com.google.firebase.ai.** { *; }
-keep class com.google.firebase.firestore.** { *; }
