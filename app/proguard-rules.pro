# Keep line numbers so crash reports (Crashlytics, Play Console) are readable
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

# Firestore turns documents into these classes by matching field names.
# If R8 renames the fields, saving and loading items breaks in the release build.
-keepattributes Signature,*Annotation*,EnclosingMethod,InnerClasses
-keep class com.vishalsharma.whatwewear.data.remote.model.** { *; }

# Firebase, ML Kit, Hilt, Coil, Credential Manager and Compose bring their own rules.
# If the release build reports "Missing class ..." from R8, paste the message to me
# and we add a -dontwarn line here.
