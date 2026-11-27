-keep class com.monora.audio.** { *; }
-keepclassmembers class com.monora.audio.MonoraEngine {
    native <methods>;
}
-keep class androidx.glance.** { *; }

-dontwarn java.beans.**
-dontwarn javax.script.**
-dontwarn org.mozilla.javascript.engine.**
