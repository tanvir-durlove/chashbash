# Chashbash R8/ProGuard rules. Release builds are minified + resource-shrunk.
# Add keep rules here in the same PR that introduces reflection,
# serialization, or Firebase data models.

# Keep Compose runtime metadata needed at runtime.
-keep class androidx.compose.runtime.** { *; }

# Domain models may be serialized for local save / Firebase later;
# keep their names stable until explicit @Keep/serialization is added.
-keep class com.tanvir.chashbash.domain.** { *; }
