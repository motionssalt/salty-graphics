# CI report run 49145022453 sha 38a08079dda6b0eda0494b0b7aa1c897799859d8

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
> Task :ui-core:preBuild UP-TO-DATE
> Task :engine:preBuild UP-TO-DATE
> Task :ui-core:preDebugBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :ui-kit:preBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:generateDebugBuildConfig UP-TO-DATE
> Task :ui-kit:writeDebugAarMetadata UP-TO-DATE
> Task :ui-core:writeDebugAarMetadata UP-TO-DATE
> Task :engine:writeDebugAarMetadata UP-TO-DATE
> Task :app:generateDebugResValues UP-TO-DATE
> Task :ui-kit:generateDebugResValues UP-TO-DATE
> Task :engine:generateDebugResValues UP-TO-DATE
> Task :ui-core:generateDebugResValues UP-TO-DATE
> Task :engine:generateDebugResources UP-TO-DATE
> Task :ui-kit:generateDebugResources UP-TO-DATE
> Task :ui-core:generateDebugResources UP-TO-DATE
> Task :ui-core:packageDebugResources UP-TO-DATE
> Task :engine:packageDebugResources UP-TO-DATE
> Task :ui-kit:packageDebugResources UP-TO-DATE
> Task :ui-core:extractDeepLinksDebug UP-TO-DATE
> Task :ui-kit:extractDeepLinksDebug UP-TO-DATE
> Task :engine:extractDeepLinksDebug UP-TO-DATE
> Task :engine:processDebugManifest UP-TO-DATE
> Task :engine:compileDebugLibraryResources UP-TO-DATE
> Task :ui-core:processDebugManifest UP-TO-DATE
> Task :ui-core:compileDebugLibraryResources UP-TO-DATE
> Task :ui-kit:processDebugManifest UP-TO-DATE
> Task :ui-core:parseDebugLocalResources UP-TO-DATE
> Task :ui-kit:compileDebugLibraryResources UP-TO-DATE
> Task :engine:parseDebugLocalResources UP-TO-DATE
> Task :engine:generateDebugRFile UP-TO-DATE
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-core:generateDebugRFile UP-TO-DATE
> Task :ui-core:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:parseDebugLocalResources UP-TO-DATE
> Task :app:checkDebugAarMetadata UP-TO-DATE
> Task :ui-kit:generateDebugRFile UP-TO-DATE
> Task :ui-kit:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:mapDebugSourceSetPaths UP-TO-DATE
> Task :ui-kit:javaPreCompileDebug UP-TO-DATE
> Task :ui-kit:mergeDebugShaders UP-TO-DATE
> Task :app:generateDebugResources UP-TO-DATE
> Task :ui-kit:compileDebugShaders NO-SOURCE
> Task :ui-kit:generateDebugAssets UP-TO-DATE
> Task :ui-kit:packageDebugAssets UP-TO-DATE
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :app:mergeDebugResources UP-TO-DATE
> Task :app:packageDebugResources UP-TO-DATE
> Task :app:parseDebugLocalResources UP-TO-DATE
> Task :app:createDebugCompatibleScreenManifests UP-TO-DATE
> Task :app:extractDeepLinksDebug UP-TO-DATE
> Task :app:processDebugMainManifest UP-TO-DATE
> Task :app:processDebugManifest UP-TO-DATE
> Task :app:processDebugManifestForPackage UP-TO-DATE
> Task :engine:compileDebugKotlin UP-TO-DATE
> Task :app:processDebugResources UP-TO-DATE
> Task :engine:javaPreCompileDebug UP-TO-DATE
> Task :app:javaPreCompileDebug UP-TO-DATE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest UP-TO-DATE
> Task :app:mergeDebugShaders UP-TO-DATE
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :ui-scaffold:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-scaffold:preBuild UP-TO-DATE
> Task :ui-scaffold:preDebugBuild UP-TO-DATE
> Task :engine:bundleLibCompileToJarDebug UP-TO-DATE
> Task :engine:mergeDebugShaders UP-TO-DATE
> Task :engine:compileDebugShaders NO-SOURCE
> Task :engine:generateDebugAssets UP-TO-DATE
> Task :engine:packageDebugAssets UP-TO-DATE
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :engine:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :ui-scaffold:generateDebugResValues FROM-CACHE
> Task :ui-core:compileDebugKotlin UP-TO-DATE
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :engine:processDebugJavaRes UP-TO-DATE
> Task :engine:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:javaPreCompileDebug UP-TO-DATE
> Task :ui-core:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-core:bundleLibCompileToJarDebug UP-TO-DATE
> Task :ui-scaffold:generateDebugResources FROM-CACHE
> Task :ui-core:mergeDebugShaders UP-TO-DATE
> Task :ui-core:compileDebugShaders NO-SOURCE
> Task :ui-core:generateDebugAssets UP-TO-DATE
> Task :ui-core:packageDebugAssets UP-TO-DATE
> Task :app:mergeDebugAssets UP-TO-DATE
> Task :engine:generateDebugUnitTestStubRFile FROM-CACHE
> Task :ui-core:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :app:packageDebugUnitTestForUnitTest UP-TO-DATE
> Task :ui-core:processDebugJavaRes UP-TO-DATE
> Task :app:generateDebugUnitTestConfig UP-TO-DATE
> Task :ui-core:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :ui-scaffold:packageDebugResources FROM-CACHE
> Task :ui-scaffold:parseDebugLocalResources FROM-CACHE
> Task :ui-scaffold:generateDebugRFile FROM-CACHE
> Task :ui-core:checkDebugUnitTestAarMetadata
> Task :ui-core:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-kit:compileDebugKotlin UP-TO-DATE
> Task :ui-core:mapDebugUnitTestSourceSetPaths
> Task :ui-kit:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-kit:bundleLibCompileToJarDebug UP-TO-DATE
> Task :ui-core:generateDebugUnitTestResources FROM-CACHE
> Task :ui-kit:bundleLibRuntimeToJarDebug UP-TO-DATE
> Task :ui-kit:processDebugJavaRes UP-TO-DATE
> Task :app:compileDebugKotlin UP-TO-DATE
> Task :app:compileDebugJavaWithJavac UP-TO-DATE
> Task :app:bundleDebugClassesToRuntimeJar UP-TO-DATE
> Task :app:bundleDebugClassesToCompileJar UP-TO-DATE
> Task :engine:compileDebugUnitTestKotlin FROM-CACHE
> Task :engine:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-scaffold:compileDebugKotlin FROM-CACHE
> Task :engine:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-kit:generateDebugUnitTestResources FROM-CACHE
> Task :engine:processDebugUnitTestJavaRes
> Task :ui-core:mergeDebugUnitTestResources FROM-CACHE
> Task :engine:testDebugUnitTest FROM-CACHE
> Task :ui-scaffold:javaPreCompileDebug FROM-CACHE
> Task :ui-scaffold:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-scaffold:bundleLibRuntimeToJarDebug
> Task :app:compileDebugUnitTestKotlin UP-TO-DATE
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDebugJavaRes UP-TO-DATE
> Task :app:processDebugUnitTestJavaRes UP-TO-DATE
> Task :ui-scaffold:bundleLibCompileToJarDebug
> Task :ui-scaffold:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-scaffold:writeDebugAarMetadata
> Task :ui-kit:mergeDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:checkDebugUnitTestAarMetadata
> Task :ui-scaffold:compileDebugLibraryResources FROM-CACHE
> Task :ui-scaffold:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-scaffold:mapDebugUnitTestSourceSetPaths
> Task :ui-scaffold:generateDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:mergeDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:extractDeepLinksDebug FROM-CACHE
> Task :ui-scaffold:processDebugManifest FROM-CACHE
> Task :ui-core:processDebugUnitTestManifest
> Task :ui-kit:processDebugUnitTestManifest
> Task :ui-core:processDebugUnitTestResources FROM-CACHE
> Task :ui-kit:processDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:processDebugUnitTestManifest
> Task :ui-scaffold:processDebugUnitTestResources FROM-CACHE
> Task :ui-core:compileDebugUnitTestKotlin FROM-CACHE
> Task :ui-core:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-scaffold:compileDebugUnitTestKotlin FROM-CACHE
> Task :ui-kit:compileDebugUnitTestKotlin FROM-CACHE
> Task :ui-scaffold:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:mergeDebugAssets
> Task :ui-core:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-scaffold:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-kit:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-kit:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-scaffold:mergeDebugShaders
> Task :ui-scaffold:compileDebugShaders NO-SOURCE
> Task :ui-scaffold:generateDebugAssets UP-TO-DATE
> Task :ui-core:mergeDebugUnitTestAssets
> Task :ui-kit:mergeDebugAssets
> Task :ui-kit:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-scaffold:mergeDebugAssets
> Task :ui-scaffold:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-core:packageDebugUnitTestForUnitTest
> Task :ui-kit:mergeDebugUnitTestAssets
> Task :ui-scaffold:packageDebugAssets
> Task :ui-core:generateDebugUnitTestConfig
> Task :ui-scaffold:mergeDebugUnitTestAssets
> Task :ui-kit:packageDebugUnitTestForUnitTest
> Task :ui-core:processDebugUnitTestJavaRes
> Task :ui-scaffold:packageDebugUnitTestForUnitTest
> Task :ui-kit:generateDebugUnitTestConfig
> Task :ui-scaffold:generateDebugUnitTestConfig
> Task :ui-core:testDebugUnitTest FROM-CACHE
> Task :ui-scaffold:processDebugJavaRes
> Task :ui-kit:processDebugUnitTestJavaRes
> Task :ui-scaffold:processDebugUnitTestJavaRes
> Task :ui-kit:testDebugUnitTest FROM-CACHE
> Task :ui-scaffold:testDebugUnitTest FROM-CACHE
> Task :app:testDebugUnitTest
ProjectSettingsGoldenTest > settingsLibraryPageHasReviewedLightAndDarkGoldens FAILED
> Task :app:testDebugUnitTest FAILED
* What went wrong:
> There were failing tests. See the report at: file:///home/runner/work/salty-graphics/salty-graphics/app/build/reports/tests/testDebugUnitTest/index.html
> Run with --scan to get full insights.
BUILD FAILED in 8m 6s
```
