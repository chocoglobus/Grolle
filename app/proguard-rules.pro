-keep class com.grolle.vpn.core.VpnProfile { *; }
-keep class com.grolle.vpn.core.VpnServer { *; }
-keep class com.google.crypto.tink.** { *; }
-dontwarn com.google.crypto.tink.**
-dontwarn com.google.errorprone.annotations.**
-dontwarn okhttp3.**
-dontwarn okio.**


