# CI report run 49146211984 sha 159ff4a01446758b68aa7b8c08eef653abf8f968

passed=476 failed=1

## FAIL com.motionssalt.saltygraphics.ProjectSettingsGoldenTest.settingsLibraryPageHasReviewedLightAndDarkGoldens
```
java.lang.AssertionError: Changed reviewed golden: settings_light.png
java.lang.AssertionError: Changed reviewed golden: settings_light.png
	at org.junit.Assert.fail(Assert.java:89)
	at org.junit.Assert.assertTrue(Assert.java:42)
	at com.motionssalt.saltygraphics.ProjectSettingsGoldenTest.settingsLibraryPageHasReviewedLightAndDarkGoldens(ProjectSettingsGoldenTest.kt:71)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at org.junit.runners.model.FrameworkMethod$1.runReflectiveCall(FrameworkMethod.java:59)
	at org.junit.internal.runners.model.ReflectiveCallable.run(ReflectiveCallable.java:12)
	at org.junit.runners.model.FrameworkMethod.invokeExplosively(FrameworkMethod.java:56)
	at org.junit.internal.runners.statements.InvokeMethod.evaluate(InvokeMethod.java:17)
	at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:272)
	at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1$evaluate$1.invoke(AndroidComposeTestRule.android.kt:271)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$AndroidComposeUiTestImpl.withDisposableContent(ComposeUiTest.android.kt:505)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1$1.invoke(ComposeUiTest.android.kt:333)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withComposeIdlingResource(ComposeUiTest.android.kt:385)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withComposeIdlingResource(ComposeUiTest.android.kt:219)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1$1.invoke(ComposeUiTest.android.kt:332)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withWindowRecomposer(ComposeUiTest.android.kt:359)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withWindowRecomposer(ComposeUiTest.android.kt:219)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1$1.invoke(ComposeUiTest.android.kt:331)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.withTestCoroutines(ComposeUiTest.android.kt:372)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.access$withTestCoroutines(ComposeUiTest.android.kt:219)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1$1.invoke(ComposeUiTest.android.kt:330)
	at androidx.compose.ui.test.IdlingStrategy.withStrategy(IdlingStrategy.android.kt:52)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1$1.invoke(ComposeUiTest.android.kt:329)
	at androidx.compose.ui.test.IdlingResourceRegistry.withRegistry(IdlingResourceRegistry.jvm.kt:155)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment$runTest$1.invoke(ComposeUiTest.android.kt:328)
	at androidx.compose.ui.test.ComposeRootRegistry.withRegistry(ComposeRootRegistry.android.kt:146)
	at androidx.compose.ui.test.AndroidComposeUiTestEnvironment.runTest(ComposeUiTest.android.kt:327)
	at androidx.compose.ui.test.junit4.AndroidComposeTestRule$apply$1.evaluate(AndroidComposeTestRule.android.kt:271)
	at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
	at org.robolectric.RobolectricTestRunner$HelperTestRunner$1.evaluate(RobolectricTestRunner.java:502)
	at org.robolectric.internal.SandboxTestRunner$2.lambda$evaluate$2(SandboxTestRunner.java:285)
	at org.robolectric.internal.bytecode.Sandbox.lambda$runOnMainThread$0(Sandbox.java:104)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1136)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:635)
	at java.base/java.lang.Thread.run(Thread.java:840)
	Suppressed: org.robolectric.android.internal.AndroidTestEnvironment$UnExecutedRunnablesException: Main looper has queued unexecuted runnables. This might be the cause of the test failure. You might need a shadowOf(Looper.getMainLooper()).idle() call.

```

## GRADLE LOG EXCERPT (compile errors and failures)
```
> Task :engine:preBuild UP-TO-DATE
> Task :ui-core:preBuild UP-TO-DATE
> Task :ui-kit:preBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:preBuild UP-TO-DATE
> Task :ui-core:preDebugBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :app:generateDebugBuildConfig FROM-CACHE
> Task :app:generateDebugResValues FROM-CACHE
> Task :engine:generateDebugResValues FROM-CACHE
> Task :engine:generateDebugResources FROM-CACHE
> Task :engine:writeDebugAarMetadata
> Task :ui-kit:writeDebugAarMetadata
> Task :ui-core:writeDebugAarMetadata
> Task :ui-core:generateDebugResValues FROM-CACHE
> Task :ui-kit:generateDebugResValues FROM-CACHE
> Task :engine:packageDebugResources FROM-CACHE
> Task :engine:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:generateDebugResources FROM-CACHE
> Task :app:generateDebugResources FROM-CACHE
> Task :ui-core:generateDebugResources FROM-CACHE
> Task :ui-core:packageDebugResources FROM-CACHE
> Task :ui-kit:packageDebugResources FROM-CACHE
> Task :engine:processDebugManifest FROM-CACHE
> Task :ui-kit:extractDeepLinksDebug FROM-CACHE
> Task :ui-core:extractDeepLinksDebug FROM-CACHE
> Task :engine:compileDebugLibraryResources FROM-CACHE
> Task :ui-core:processDebugManifest FROM-CACHE
> Task :ui-kit:processDebugManifest FROM-CACHE
> Task :ui-core:compileDebugLibraryResources FROM-CACHE
> Task :ui-kit:compileDebugLibraryResources FROM-CACHE
> Task :ui-kit:parseDebugLocalResources FROM-CACHE
> Task :ui-core:parseDebugLocalResources FROM-CACHE
> Task :engine:parseDebugLocalResources FROM-CACHE
> Task :ui-kit:generateDebugRFile FROM-CACHE
> Task :ui-kit:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-core:generateDebugRFile FROM-CACHE
> Task :ui-core:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:javaPreCompileDebug FROM-CACHE
> Task :engine:generateDebugRFile FROM-CACHE
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:checkDebugAarMetadata
> Task :app:mapDebugSourceSetPaths
> Task :ui-kit:mergeDebugShaders
> Task :ui-kit:compileDebugShaders NO-SOURCE
> Task :ui-kit:generateDebugAssets UP-TO-DATE
> Task :ui-kit:packageDebugAssets
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :app:mergeDebugResources FROM-CACHE
> Task :app:packageDebugResources FROM-CACHE
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :engine:compileDebugKotlin FROM-CACHE
> Task :app:parseDebugLocalResources FROM-CACHE
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :engine:javaPreCompileDebug FROM-CACHE
> Task :ui-core:compileDebugKotlin FROM-CACHE
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :app:createDebugCompatibleScreenManifests
> Task :ui-core:javaPreCompileDebug FROM-CACHE
> Task :ui-core:compileDebugJavaWithJavac NO-SOURCE
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :engine:mergeDebugShaders
> Task :engine:compileDebugShaders NO-SOURCE
> Task :engine:generateDebugAssets UP-TO-DATE
> Task :engine:packageDebugAssets
> Task :ui-core:mergeDebugShaders
> Task :app:processDebugMainManifest FROM-CACHE
> Task :engine:bundleLibCompileToJarDebug
> Task :ui-core:compileDebugShaders NO-SOURCE
> Task :ui-core:generateDebugAssets UP-TO-DATE
> Task :app:processDebugManifest FROM-CACHE
> Task :ui-core:bundleLibCompileToJarDebug
> Task :ui-kit:generateDebugUnitTestResources FROM-CACHE
> Task :app:processDebugManifestForPackage FROM-CACHE
> Task :ui-core:packageDebugAssets
> Task :engine:bundleLibRuntimeToJarDebug
> Task :engine:processDebugJavaRes
> Task :ui-core:processDebugJavaRes
> Task :engine:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:bundleLibRuntimeToJarDebug
> Task :ui-core:preDebugUnitTestBuild UP-TO-DATE
> Task :engine:generateDebugUnitTestStubRFile FROM-CACHE
> Task :ui-core:checkDebugUnitTestAarMetadata
> Task :ui-core:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-core:mapDebugUnitTestSourceSetPaths
> Task :ui-core:generateDebugUnitTestResources FROM-CACHE
> Task :app:processDebugResources FROM-CACHE
> Task :app:javaPreCompileDebug FROM-CACHE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest FROM-CACHE
> Task :engine:compileDebugUnitTestKotlin FROM-CACHE
> Task :engine:javaPreCompileDebugUnitTest FROM-CACHE
> Task :engine:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:mergeDebugShaders
> Task :ui-core:mergeDebugUnitTestResources FROM-CACHE
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :engine:processDebugUnitTestJavaRes
> Task :ui-kit:compileDebugKotlin FROM-CACHE
> Task :ui-kit:compileDebugJavaWithJavac NO-SOURCE
> Task :app:mergeDebugAssets
> Task :engine:testDebugUnitTest FROM-CACHE
> Task :ui-kit:bundleLibCompileToJarDebug
> Task :ui-scaffold:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-scaffold:preBuild UP-TO-DATE
> Task :ui-scaffold:preDebugBuild UP-TO-DATE
> Task :ui-scaffold:generateDebugResValues FROM-CACHE
> Task :ui-kit:processDebugJavaRes
> Task :ui-kit:bundleLibRuntimeToJarDebug
> Task :ui-scaffold:generateDebugResources FROM-CACHE
> Task :ui-scaffold:packageDebugResources FROM-CACHE
> Task :ui-scaffold:parseDebugLocalResources FROM-CACHE
> Task :ui-scaffold:generateDebugRFile FROM-CACHE
> Task :ui-kit:mergeDebugUnitTestResources FROM-CACHE
> Task :ui-core:processDebugUnitTestManifest
> Task :app:packageDebugUnitTestForUnitTest
> Task :ui-scaffold:compileDebugKotlin FROM-CACHE
> Task :ui-scaffold:javaPreCompileDebug FROM-CACHE
> Task :ui-scaffold:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-core:processDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:bundleLibRuntimeToJarDebug
> Task :ui-kit:processDebugUnitTestManifest
> Task :ui-scaffold:bundleLibCompileToJarDebug
> Task :ui-scaffold:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-scaffold:writeDebugAarMetadata
> Task :ui-kit:processDebugUnitTestResources FROM-CACHE
> Task :app:compileDebugKotlin FROM-CACHE
> Task :ui-core:compileDebugUnitTestKotlin FROM-CACHE
> Task :ui-core:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-scaffold:checkDebugUnitTestAarMetadata
> Task :ui-core:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-scaffold:compileDebugLibraryResources FROM-CACHE
> Task :ui-scaffold:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-core:mergeDebugAssets
> Task :ui-core:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-scaffold:mapDebugUnitTestSourceSetPaths
> Task :ui-scaffold:generateDebugUnitTestResources FROM-CACHE
> Task :ui-core:mergeDebugUnitTestAssets
> Task :ui-core:packageDebugUnitTestForUnitTest
> Task :ui-kit:compileDebugUnitTestKotlin FROM-CACHE
> Task :ui-core:generateDebugUnitTestConfig
> Task :ui-kit:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:processDebugUnitTestJavaRes
> Task :ui-kit:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-kit:mergeDebugAssets
> Task :ui-kit:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-scaffold:mergeDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:mergeDebugUnitTestAssets
> Task :ui-scaffold:processDebugManifest FROM-CACHE
> Task :ui-kit:packageDebugUnitTestForUnitTest
> Task :ui-kit:generateDebugUnitTestConfig
> Task :ui-kit:processDebugUnitTestJavaRes
> Task :ui-core:testDebugUnitTest FROM-CACHE
> Task :ui-kit:testDebugUnitTest FROM-CACHE
> Task :ui-scaffold:processDebugUnitTestManifest
> Task :ui-scaffold:processDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:compileDebugUnitTestKotlin FROM-CACHE
> Task :ui-scaffold:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-scaffold:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-scaffold:mergeDebugShaders
> Task :ui-scaffold:compileDebugShaders NO-SOURCE
> Task :ui-scaffold:generateDebugAssets UP-TO-DATE
> Task :ui-scaffold:mergeDebugAssets
> Task :ui-scaffold:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-scaffold:packageDebugAssets
> Task :ui-scaffold:mergeDebugUnitTestAssets
> Task :ui-scaffold:packageDebugUnitTestForUnitTest
> Task :ui-scaffold:generateDebugUnitTestConfig
> Task :ui-scaffold:processDebugJavaRes
> Task :ui-scaffold:processDebugUnitTestJavaRes
> Task :ui-scaffold:testDebugUnitTest FROM-CACHE
> Task :app:compileDebugJavaWithJavac FROM-CACHE
> Task :app:generateDebugUnitTestConfig
> Task :app:bundleDebugClassesToCompileJar
> Task :app:processDebugJavaRes
> Task :app:bundleDebugClassesToRuntimeJar
> Task :app:compileDebugUnitTestKotlin FROM-CACHE
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDebugUnitTestJavaRes
> Task :app:testDebugUnitTest
> Task :app:testDebugUnitTest
ProjectSettingsGoldenTest > settingsLibraryPageHasReviewedLightAndDarkGoldens FAILED
> Task :app:testDebugUnitTest FAILED
* What went wrong:
> There were failing tests. See the report at: file:///home/runner/work/salty-graphics/salty-graphics/app/build/reports/tests/testDebugUnitTest/index.html
> Run with --scan to get full insights.
BUILD FAILED in 9m 19s
```
