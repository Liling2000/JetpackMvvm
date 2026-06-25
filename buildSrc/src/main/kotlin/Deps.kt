import java.text.SimpleDateFormat
import java.util.*

/**
 * @desc：所有依赖库按照规范写在这里，用到的地方，通过 Deps 引用即可。在添加依赖之前，请检查该文件中是否已存在相
 *       同的依赖，如若已经添加相同依赖，则无需再重复添加，请注意。
 * @date：2021/1/16 19:08
 */
object Deps {

    object Version {
        const val agpVersion = "8.7.2"
        const val kotlinVersion = "2.0.21"
    }

    object FPhoenixCorneaE {
        const val common = "com.github.FPhoenixCorneaE:Common:2.0.9"
        const val coRetrofit = "com.github.FPhoenixCorneaE:CoRetrofit:1.0.5"
        const val commonToolbar = "com.github.FPhoenixCorneaE:CommonToolbar:3.0.2"
        const val loadSir = "com.github.FPhoenixCorneaE:LoadSir:1.3.8"
    }

    object PluginId {
        const val application = "com.android.application"
        const val library = "com.android.library"
        const val kotlin = "org.jetbrains.kotlin.android"
        const val kotlinKapt = "org.jetbrains.kotlin.kapt"
//        const val kotlinKapt = "kapt"
    }

    object DefaultConfig {
        const val applicationId = "com.yj.power"
        const val compileSdk = 35
        const val buildToolsVersion = "35.0.0"
        const val minSdk = 26
        const val targetSdk = 35
        const val versionCode = 1
        const val versionName = "1.0.0"
        const val testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    object BuildType {
        const val Debug = "debug"
        const val Release = "release"
    }

    object AndroidX {
        const val multiDex = "androidx.multidex:multidex:2.0.1"
        const val appcompat = "androidx.appcompat:appcompat:1.5.1"
        const val coreKtx = "androidx.core:core-ktx:1.9.0"
        const val constraintLayout = "androidx.constraintlayout:constraintlayout:2.1.4"
        const val recyclerView = "androidx.recyclerview:recyclerview:1.2.1"
        const val viewpager2 = "androidx.viewpager2:viewpager2:1.0.0"

        /** https://material.io/ */
        const val material = "com.google.android.material:material:1.5.0"

        // activity
        const val activityKtx = "androidx.activity:activity-ktx:1.6.0"

        // fragment
        const val fragmentKtx = "androidx.fragment:fragment-ktx:1.5.2"
    }

    object Lifecycle {
        private const val version = "2.5.1"
        const val runtimeKtx = "androidx.lifecycle:lifecycle-runtime-ktx:$version"
        const val commonJava8 = "androidx.lifecycle:lifecycle-common-java8:$version"
        const val liveDataKtx = "androidx.lifecycle:lifecycle-livedata-ktx:$version"
        const val viewModelKtx = "androidx.lifecycle:lifecycle-viewmodel-ktx:$version"
        const val viewModelSavedState = "androidx.lifecycle:lifecycle-viewmodel-savedstate:$version"
        const val process = "androidx.lifecycle:lifecycle-process:$version"
        const val service = "androidx.lifecycle:lifecycle-service:$version"
        const val compiler = "androidx.lifecycle:lifecycle-compiler:$version"
    }

    object Navigation {
        private const val version = "2.5.2"
        const val runtimeKtx = "androidx.navigation:navigation-runtime-ktx:$version"
        const val commonKtx = "androidx.navigation:navigation-common-ktx:$version"
        const val fragmentKtx = "androidx.navigation:navigation-fragment-ktx:$version"
        const val uiKtx = "androidx.navigation:navigation-ui-ktx:$version"
    }

    object Startup {
        const val runtime = "androidx.startup:startup-runtime:1.1.1"
    }

    object Test {
        const val junit = "junit:junit:4.13.2"
        const val junitExt = "androidx.test.ext:junit:1.1.3"
        const val junitExtKtx = "androidx.test.ext:junit-ktx:1.1.3"
        const val espresso = "androidx.test.espresso:espresso-core:3.4.0"
    }

    /**
     * Kotlin Coroutines Image Loader：
     * https://coil-kt.github.io/coil/
     */
    object Coil {
        private const val version = "2.2.1"
        const val coil = "io.coil-kt:coil:$version"
        const val gif = "io.coil-kt:coil-gif:$version"
        const val svg = "io.coil-kt:coil-svg:$version"
        const val video = "io.coil-kt:coil-video:$version"
    }

    /**
     * CoilTransformations：
     * https://github.com/Commit451/coil-transformations
     */
    object CoilTransformations {
        private const val version = "2.0.2"
        const val transformations =
            "com.github.Commit451.coil-transformations:transformations:$version"
        const val transformationsGpu =
            "com.github.Commit451.coil-transformations:transformations-gpu:$version"
        const val transformationsFaceDetection =
            "com.github.Commit451.coil-transformations:transformations-face-detection:$version"
    }

    /** https://github.com/Tencent/MMKV：基于 mmap 的高性能通用 key-value 组件 */
    const val mmkv = "com.tencent:mmkv-static:1.2.14"

    /** https://github.com/square/leakcanary */
    const val leakcanary = "com.squareup.leakcanary:leakcanary-android:2.9.1"
    /** 网易屏幕适配方案 https://github.com/JessYanCoding/AndroidAutoSize?tab=readme-ov-file */
    const val AndroidAutoSize = "com.github.JessYanCoding:AndroidAutoSize:v1.2.1"
    /** https://github.com/junixapp/XPopup */
    const val XPopup = "com.github.li-xiaojun:XPopup:2.10.0"
    /** https://github.com/gyf-dev/ImmersionBar*/
    const val immersionbar = "com.geyifeng.immersionbar:immersionbar:3.2.2"

    /**https://github.com/alibaba/ARouter/releases**/
    const val arouterapi = "com.alibaba:arouter-api:1.5.2"
    const val aroutercompiler = "com.alibaba:arouter-compiler:1.5.2"

    /**https://github.com/getActivity/XXPermissions**/
    const val DeviceCompat = "com.github.getActivity:DeviceCompat:2.3"
    const val XXPermissions = "com.github.getActivity:XXPermissions:28.0"
    const val rxandroid = "io.reactivex.rxjava3:rxandroid:3.0.0"
    const val rxjava3 = "io.reactivex.rxjava3:rxjava:3.0.10"


    /**
     * 当前时间
     */
    fun getSystemTime(): String {
        val simpleDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA)
        return simpleDateFormat.format(System.currentTimeMillis())
    }
}
