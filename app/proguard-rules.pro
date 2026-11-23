# Gson keeps app DTOs (R8 full mode strips them otherwise)
-keep class app.miteve.data.api.dto.** { *; }
