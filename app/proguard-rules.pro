# Add project specific ProGuard rules here.

# ── Room ─────────────────────────────────────────────────────────────────────
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-keepclassmembers @androidx.room.Entity class * { *; }
-keepclassmembers @androidx.room.Dao class * { *; }

# ── Apache POI ────────────────────────────────────────────────────────────────
-keep class org.apache.poi.** { *; }
-keep class org.apache.xmlbeans.** { *; }
-keep class org.openxmlformats.** { *; }
-keep class com.microsoft.schemas.** { *; }

-dontwarn org.apache.poi.**
-dontwarn org.apache.xmlbeans.**
-dontwarn javax.xml.**
-dontwarn org.openxmlformats.**
-dontwarn com.microsoft.schemas.**
-dontwarn com.graphbuilder.**
-dontwarn com.github.virtuald.**

# POI uses some AWT classes that don't exist on Android
-dontwarn java.awt.**
-dontwarn javax.xml.stream.**
-dontwarn com.sun.rowset.**

# Missing XML classes referenced by POI OOXML
-dontwarn org.etsi.uri.**
-dontwarn org.openxmlformats.schemas.xades132.**
-dontwarn org.openxmlformats.schemas.xades141.**

# iText7 uses SLF4J but we don't provide an implementation
-dontwarn org.slf4j.**


