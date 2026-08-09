# --- Razorpay (per Razorpay integration docs) ---
-keepattributes *Annotation*
-dontwarn com.razorpay.**
-keep class com.razorpay.** { *; }
-optimizations !method/inlining/*
-keepclasseswithmembers class * {
  public void onPayment*(...);
}
-keepclassmembers class * {
    @android.webkit.JavascriptInterface <methods>;
}
-keepattributes JavascriptInterface

# --- kotlinx.serialization ---
-keepattributes InnerClasses
-if @kotlinx.serialization.Serializable class **
-keepclassmembers class <1> {
    static <1>$Companion Companion;
}
-if @kotlinx.serialization.Serializable class ** {
    static **$* *;
}
-keepclassmembers class <2>$<3> {
    kotlinx.serialization.KSerializer serializer(...);
}
-if @kotlinx.serialization.Serializable class ** {
    public static ** INSTANCE;
}
-keepclassmembers class <1> {
    public static <1> INSTANCE;
    kotlinx.serialization.KSerializer serializer(...);
}
-keep,includedescriptorclasses class org.occasi.project.**$$serializer { *; }

# --- Ktor / OkHttp / coroutines ---
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn org.slf4j.**
-dontwarn io.ktor.**
-keepclassmembers class kotlinx.coroutines.** { volatile <fields>; }

# --- Koin: DI resolves classes reflectively by type ---
-keep class org.occasi.project.di.** { *; }

# --- SQLDelight ---
-keep class app.cash.sqldelight.** { *; }

# --- Google Sign-In / Firebase (rules mostly bundled with the AARs) ---
-dontwarn com.google.android.gms.**
