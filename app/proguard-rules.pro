# ===================================
# WanLearning-Plus ProGuard Rules
# ===================================

# ---------- Kotlin ----------
-dontwarn kotlin.**
-keep class kotlin.Metadata { *; }
-keepclassmembers class **$WhenMapping {
    <fields>;
}
-keepclassmembers class kotlin.Metadata {
    public <methods>;
}

# ---------- Kotlinx Serialization ----------
-keepattributes *Annotation*, InnerClasses
-dontnote kotlinx.serialization.AnnotationsKt
-keepclassmembers class kotlinx.serialization.json.** {
    *** Companion;
}
-keepclasseswithmembers class kotlinx.serialization.json.** {
    kotlinx.serialization.KSerializer serializer(...);
}
# 保留所有 @Serializable 类的序列化生成代码
-keep,includedescriptorclasses class com.wanlearning.plus.**$$serializer { *; }
-keepclassmembers class com.wanlearning.plus.** {
    *** Companion;
}
-keepclasseswithmembers class com.wanlearning.plus.** {
    kotlinx.serialization.KSerializer serializer(...);
}

# ---------- Retrofit + OkHttp ----------
-dontwarn okhttp3.**
-dontwarn okio.**
-dontwarn javax.annotation.**
-keep class retrofit2.** { *; }
-keepattributes Signature
-keepattributes Exceptions
-keepclasseswithmembers class * {
    @retrofit2.http.* <methods>;
}

# ---------- Room ----------
-keep class * extends androidx.room.RoomDatabase
-keep @androidx.room.Entity class *
-dontwarn androidx.room.**
-keep class * extends androidx.room.RoomDatabase {
    <init>(...);
}
-keepclassmembers class * {
    @androidx.room.Dao *;
}

# ---------- Hilt / Dagger ----------
-dontwarn dagger.**
-keep class dagger.** { *; }
-keep class javax.inject.** { *; }
-keep class * extends dagger.hilt.android.lifecycle.HiltViewModel
-keepclasseswithmembers class * {
    @dagger.hilt.android.* <methods>;
}
-keep class * extends dagger.hilt.android.internal.managers.ViewComponentManager$FragmentContextWrapper { *; }

# ---------- Data Classes (用于 JSON 解析) ----------
-keep class com.wanlearning.plus.core.model.** { *; }
-keep class com.wanlearning.plus.core.database.entity.** { *; }

# ---------- Compose ----------
-dontwarn androidx.compose.**
-keep class androidx.compose.** { *; }

# ---------- Navigation ----------
-keep class * extends androidx.navigation.Navigator

# ---------- WebView ----------
-keepclassmembers class * extends android.webkit.WebViewClient {
    public void *(...);
}
-keepclassmembers class * extends android.webkit.WebChromeClient {
    public void *(...);
}

# ---------- Enum ----------
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# ---------- Coroutines ----------
-keepnames class kotlinx.coroutines.internal.MainDispatcherFactory {}
-keepnames class kotlinx.coroutines.CoroutineExceptionHandler {}
-keepclassmembers class kotlinx.coroutines.** {
    volatile <fields>;
}
