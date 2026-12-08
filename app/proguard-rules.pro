# Add project specific ProGuard rules here.
# Keep Room entity and DAO signatures intact if minification is enabled later.
-keep class * extends androidx.room.RoomDatabase
-dontwarn androidx.room.paging.**
