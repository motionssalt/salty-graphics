# CI report run 49141761068 sha 816c78c8e2dfbd4b357400c51119d16f9dd45a27

passed=121 failed=2

## FAIL com.motionssalt.saltygraphics.uikit.InlineWidgetsGestureTest.inlineConfirmDoesNothingUntilConfirmIsTapped
```
java.lang.IllegalArgumentException: Path is not a file: /tmp/robodeps/android-all-instrumented-15-robolectric-12650502-i7.jar
java.lang.IllegalArgumentException: Path is not a file: /tmp/robodeps/android-all-instrumented-15-robolectric-12650502-i7.jar
	at org.robolectric.internal.dependency.LocalDependencyResolver.validateFile(LocalDependencyResolver.java:50)
	at org.robolectric.internal.dependency.LocalDependencyResolver.getLocalArtifactUrl(LocalDependencyResolver.java:27)
	at org.robolectric.plugins.LegacyDependencyResolver.getLocalArtifactUrl(LegacyDependencyResolver.java:95)
	at org.robolectric.plugins.DefaultSdkProvider$DefaultSdk.getJarPath(DefaultSdkProvider.java:143)
	at org.robolectric.android.internal.AndroidTestEnvironment.loadAppPackage_measured(AndroidTestEnvironment.java:400)
	at org.robolectric.android.internal.AndroidTestEnvironment.lambda$loadAppPackage$3(AndroidTestEnvironment.java:393)
	at org.robolectric.util.PerfStatsCollector.measure(PerfStatsCollector.java:51)
	at org.robolectric.android.internal.AndroidTestEnvironment.loadAppPackage(AndroidTestEnvironment.java:393)
	at org.robolectric.android.internal.AndroidTestEnvironment.installAndCreateApplication(AndroidTestEnvironment.java:286)
	at org.robolectric.android.internal.AndroidTestEnvironment.lambda$createApplicationSupplier$0(AndroidTestEnvironment.java:262)
	at org.robolectric.util.PerfStatsCollector.measure(PerfStatsCollector.java:51)
	at org.robolectric.android.internal.AndroidTestEnvironment.lambda$createApplicationSupplier$1(AndroidTestEnvironment.java:259)
	at com.google.common.base.Suppliers$NonSerializableMemoizingSupplier.get(Suppliers.java:200)
	at org.robolectric.RuntimeEnvironment.lambda$getApplication$0(RuntimeEnvironment.java:71)
	at org.robolectric.shadows.ShadowInstrumentation.runOnMainSyncNoIdle(ShadowInstrumentation.java:1190)
	at org.robolectric.RuntimeEnvironment.getApplication(RuntimeEnvironment.java:71)
	at org.robolectric.android.internal.AndroidTestEnvironment.setUpApplicationState(AndroidTestEnvironment.java:230)
	at org.robolectric.RobolectricTestRunner.beforeTest(RobolectricTestRunner.java:284)
	at org.robolectric.internal.SandboxTestRunner$2.lambda$evaluate$2(SandboxTestRunner.java:279)
	at org.robolectric.internal.bytecode.Sandbox.lambda$runOnMainThread$0(Sandbox.java:104)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1136)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:635)
	at java.base/java.lang.Thread.run(Thread.java:840)

```

## FAIL com.motionssalt.saltygraphics.uikit.InlineWidgetsGestureTest.inlineMenuSelectsTappedItemAndIgnoresDisabledOne
```
java.lang.IllegalArgumentException: Path is not a file: /tmp/robodeps/android-all-instrumented-15-robolectric-12650502-i7.jar
java.lang.IllegalArgumentException: Path is not a file: /tmp/robodeps/android-all-instrumented-15-robolectric-12650502-i7.jar
	at org.robolectric.internal.dependency.LocalDependencyResolver.validateFile(LocalDependencyResolver.java:50)
	at org.robolectric.internal.dependency.LocalDependencyResolver.getLocalArtifactUrl(LocalDependencyResolver.java:27)
	at org.robolectric.plugins.LegacyDependencyResolver.getLocalArtifactUrl(LegacyDependencyResolver.java:95)
	at org.robolectric.plugins.DefaultSdkProvider$DefaultSdk.getJarPath(DefaultSdkProvider.java:143)
	at org.robolectric.android.internal.AndroidTestEnvironment.loadAppPackage_measured(AndroidTestEnvironment.java:400)
	at org.robolectric.android.internal.AndroidTestEnvironment.lambda$loadAppPackage$3(AndroidTestEnvironment.java:393)
	at org.robolectric.util.PerfStatsCollector.measure(PerfStatsCollector.java:51)
	at org.robolectric.android.internal.AndroidTestEnvironment.loadAppPackage(AndroidTestEnvironment.java:393)
	at org.robolectric.android.internal.AndroidTestEnvironment.installAndCreateApplication(AndroidTestEnvironment.java:286)
	at org.robolectric.android.internal.AndroidTestEnvironment.lambda$createApplicationSupplier$0(AndroidTestEnvironment.java:262)
	at org.robolectric.util.PerfStatsCollector.measure(PerfStatsCollector.java:51)
	at org.robolectric.android.internal.AndroidTestEnvironment.lambda$createApplicationSupplier$1(AndroidTestEnvironment.java:259)
	at com.google.common.base.Suppliers$NonSerializableMemoizingSupplier.get(Suppliers.java:200)
	at org.robolectric.RuntimeEnvironment.lambda$getApplication$0(RuntimeEnvironment.java:71)
	at org.robolectric.shadows.ShadowInstrumentation.runOnMainSyncNoIdle(ShadowInstrumentation.java:1190)
	at org.robolectric.RuntimeEnvironment.getApplication(RuntimeEnvironment.java:71)
	at org.robolectric.android.internal.AndroidTestEnvironment.setUpApplicationState(AndroidTestEnvironment.java:230)
	at org.robolectric.RobolectricTestRunner.beforeTest(RobolectricTestRunner.java:284)
	at org.robolectric.internal.SandboxTestRunner$2.lambda$evaluate$2(SandboxTestRunner.java:279)
	at org.robolectric.internal.bytecode.Sandbox.lambda$runOnMainThread$0(Sandbox.java:104)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1136)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:635)
	at java.base/java.lang.Thread.run(Thread.java:840)

```

## GRADLE LOG EXCERPT (compile errors and failures)
```
> Task :engine:preBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:preBuild UP-TO-DATE
> Task :ui-core:preBuild UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :ui-core:preDebugBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :app:generateDebugBuildConfig FROM-CACHE
> Task :app:generateDebugResValues FROM-CACHE
> Task :app:generateDebugResources FROM-CACHE
> Task :engine:generateDebugResValues FROM-CACHE
> Task :engine:generateDebugResources FROM-CACHE
> Task :ui-core:writeDebugAarMetadata
> Task :ui-kit:writeDebugAarMetadata
> Task :engine:writeDebugAarMetadata
> Task :engine:packageDebugResources FROM-CACHE
> Task :ui-core:generateDebugResValues FROM-CACHE
> Task :engine:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:generateDebugResValues FROM-CACHE
> Task :ui-core:generateDebugResources FROM-CACHE
> Task :ui-kit:generateDebugResources FROM-CACHE
> Task :app:packageDebugResources FROM-CACHE
> Task :engine:processDebugManifest FROM-CACHE
> Task :engine:compileDebugLibraryResources FROM-CACHE
> Task :ui-core:packageDebugResources FROM-CACHE
> Task :ui-kit:packageDebugResources FROM-CACHE
> Task :ui-core:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:processDebugManifest FROM-CACHE
> Task :ui-core:processDebugManifest FROM-CACHE
> Task :ui-kit:compileDebugLibraryResources FROM-CACHE
> Task :ui-core:compileDebugLibraryResources FROM-CACHE
> Task :engine:parseDebugLocalResources FROM-CACHE
> Task :ui-core:parseDebugLocalResources FROM-CACHE
> Task :ui-kit:parseDebugLocalResources FROM-CACHE
> Task :engine:generateDebugRFile FROM-CACHE
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:generateDebugRFile FROM-CACHE
> Task :ui-core:generateDebugRFile FROM-CACHE
> Task :ui-core:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:javaPreCompileDebug FROM-CACHE
> Task :ui-kit:mergeDebugShaders
> Task :app:checkDebugAarMetadata
> Task :ui-kit:compileDebugShaders NO-SOURCE
> Task :ui-kit:generateDebugAssets UP-TO-DATE
> Task :ui-kit:packageDebugAssets
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :app:mapDebugSourceSetPaths
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :app:mergeDebugResources FROM-CACHE
> Task :app:parseDebugLocalResources FROM-CACHE
> Task :engine:compileDebugKotlin FROM-CACHE
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :engine:javaPreCompileDebug FROM-CACHE
> Task :app:createDebugCompatibleScreenManifests
> Task :ui-kit:generateDebugUnitTestResources FROM-CACHE
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:mergeDebugUnitTestResources FROM-CACHE
> Task :app:processDebugMainManifest FROM-CACHE
> Task :app:processDebugManifest FROM-CACHE
> Task :engine:mergeDebugShaders
> Task :engine:compileDebugShaders NO-SOURCE
> Task :engine:generateDebugAssets UP-TO-DATE
> Task :app:processDebugManifestForPackage FROM-CACHE
> Task :engine:packageDebugAssets
> Task :engine:bundleLibRuntimeToJarDebug
> Task :engine:bundleLibCompileToJarDebug
> Task :engine:processDebugJavaRes
> Task :engine:preDebugUnitTestBuild UP-TO-DATE
> Task :engine:generateDebugUnitTestStubRFile FROM-CACHE
> Task :app:processDebugResources FROM-CACHE
> Task :app:javaPreCompileDebug FROM-CACHE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest FROM-CACHE
> Task :app:mergeDebugShaders
> Task :ui-core:javaPreCompileDebug FROM-CACHE
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :ui-core:mergeDebugShaders
> Task :ui-core:compileDebugShaders NO-SOURCE
> Task :ui-core:generateDebugAssets UP-TO-DATE
> Task :ui-core:packageDebugAssets
> Task :engine:compileDebugUnitTestKotlin FROM-CACHE
> Task :engine:javaPreCompileDebugUnitTest FROM-CACHE
> Task :engine:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :engine:processDebugUnitTestJavaRes
> Task :app:mergeDebugAssets
> Task :engine:testDebugUnitTest FROM-CACHE
> Task :ui-core:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-kit:processDebugUnitTestManifest
> Task :ui-kit:processDebugUnitTestResources FROM-CACHE
> Task :ui-core:checkDebugUnitTestAarMetadata
> Task :ui-core:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-kit:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:mapDebugUnitTestSourceSetPaths
> Task :ui-core:generateDebugUnitTestResources FROM-CACHE
> Task :ui-kit:mergeDebugAssets
> Task :ui-kit:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-kit:mergeDebugUnitTestAssets
> Task :app:packageDebugUnitTestForUnitTest
> Task :ui-kit:packageDebugUnitTestForUnitTest
> Task :app:generateDebugUnitTestConfig
> Task :ui-scaffold:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-scaffold:preBuild UP-TO-DATE
> Task :ui-scaffold:preDebugBuild UP-TO-DATE
> Task :ui-kit:generateDebugUnitTestConfig
> Task :ui-scaffold:generateDebugResValues FROM-CACHE
> Task :ui-scaffold:generateDebugResources FROM-CACHE
> Task :ui-scaffold:packageDebugResources
> Task :ui-scaffold:parseDebugLocalResources FROM-CACHE
> Task :ui-scaffold:javaPreCompileDebug FROM-CACHE
> Task :ui-scaffold:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-scaffold:writeDebugAarMetadata
> Task :ui-scaffold:generateDebugRFile
> Task :ui-core:processDebugUnitTestManifest
> Task :ui-core:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:mergeDebugAssets
> Task :ui-core:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-core:mergeDebugUnitTestAssets
> Task :ui-core:mergeDebugUnitTestResources
> Task :ui-core:processDebugUnitTestResources
> Task :ui-core:packageDebugUnitTestForUnitTest
> Task :ui-core:generateDebugUnitTestConfig
> Task :ui-scaffold:checkDebugUnitTestAarMetadata
> Task :ui-scaffold:compileDebugLibraryResources FROM-CACHE
> Task :ui-scaffold:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-scaffold:mapDebugUnitTestSourceSetPaths
> Task :ui-scaffold:generateDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:extractDeepLinksDebug FROM-CACHE
> Task :ui-scaffold:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-scaffold:processDebugManifest
> Task :ui-scaffold:mergeDebugShaders
> Task :ui-scaffold:processDebugUnitTestManifest
> Task :ui-scaffold:compileDebugShaders NO-SOURCE
> Task :ui-scaffold:generateDebugAssets UP-TO-DATE
> Task :ui-scaffold:mergeDebugUnitTestResources
> Task :ui-scaffold:mergeDebugAssets
> Task :ui-scaffold:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-scaffold:packageDebugAssets
> Task :ui-scaffold:mergeDebugUnitTestAssets
> Task :ui-scaffold:processDebugUnitTestResources
> Task :ui-scaffold:packageDebugUnitTestForUnitTest
> Task :ui-scaffold:generateDebugUnitTestConfig
> Task :ui-core:compileDebugKotlin
> Task :ui-core:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-core:processDebugJavaRes
> Task :ui-core:bundleLibCompileToJarDebug
> Task :ui-core:bundleLibRuntimeToJarDebug
> Task :ui-core:compileDebugUnitTestKotlin
> Task :ui-core:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-core:processDebugUnitTestJavaRes
> Task :ui-core:testDebugUnitTest
> Task :ui-scaffold:compileDebugKotlin
> Task :ui-scaffold:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-scaffold:bundleLibRuntimeToJarDebug
> Task :ui-scaffold:bundleLibCompileToJarDebug
> Task :ui-scaffold:processDebugJavaRes
> Task :ui-scaffold:compileDebugUnitTestKotlin FAILED
e: file:///home/runner/work/salty-graphics/salty-graphics/libs/ui-scaffold/src/test/java/com/motionssalt/saltyui/scaffold/ScaffoldGestureTest.kt:12:33 Unresolved reference 'assertDoesNotExist'.
e: file:///home/runner/work/salty-graphics/salty-graphics/libs/ui-scaffold/src/test/java/com/motionssalt/saltyui/scaffold/ScaffoldGestureTest.kt:19:33 Unresolved reference 'onAllNodes'.
> Task :ui-core:testDebugUnitTest
InlineWidgetsGestureTest > inlineConfirmDoesNothingUntilConfirmIsTapped FAILED
InlineWidgetsGestureTest > inlineMenuSelectsTappedItemAndIgnoresDisabledOne FAILED
> Task :ui-core:testDebugUnitTest FAILED
> Task :ui-kit:compileDebugKotlin
* What went wrong:
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
> Get more help at https://help.gradle.org.
* What went wrong:
> There were failing tests. See the report at: file:///home/runner/work/salty-graphics/salty-graphics/libs/ui-core/build/reports/tests/testDebugUnitTest/index.html
> Run with --scan to get full insights.
BUILD FAILED in 1m 4s
```
