# The app has no reflection-based JSON models beyond kotlinx.serialization, whose own
# consumer rules cover the generated serializers. These keep lines cover the rest.

-keepattributes *Annotation*, InnerClasses, Signature
-dontwarn kotlinx.serialization.**
-dontwarn org.jetbrains.annotations.**

# DataStore / Preferences keeps its own consumer rules; Compose does too.
# Keep the catalog model names readable in crash reports for the user's own diagnosis.
-keepnames class com.personal.samsungirremote.data.** { *; }
-keepnames class com.personal.samsungirremote.ir.** { *; }
