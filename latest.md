# CI report run 49139298938 sha fb6a91322cd5681dd1087a243c2caf0a4f085d35

passed=465 failed=1

## FAIL com.motionssalt.saltygraphics.BorderEditorMutationTest.testBorderShadowEditorModifiesDocumentAndStrokeSettings
```
java.lang.AssertionError: Failed to inject touch input.
Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + EditableText contains 'Effects' (ignoreCase: false))

java.lang.AssertionError: Failed to inject touch input.
Reason: Expected exactly '1' node but could not find any node that satisfies: (Text + EditableText contains 'Effects' (ignoreCase: false))

	at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow(SemanticsNodeInteraction.kt:178)
	at androidx.compose.ui.test.SemanticsNodeInteraction.fetchOneOrThrow$default(SemanticsNodeInteraction.kt:150)
	at androidx.compose.ui.test.SemanticsNodeInteraction.fetchSemanticsNode(SemanticsNodeInteraction.kt:84)
	at androidx.compose.ui.test.ActionsKt.performTouchInput(Actions.kt:394)
	at androidx.compose.ui.test.Actions_androidKt.performClickImpl(Actions.android.kt:20)
	at androidx.compose.ui.test.ActionsKt.performClick(Actions.kt:54)
	at com.motionssalt.saltygraphics.BorderEditorMutationTest.testBorderShadowEditorModifiesDocumentAndStrokeSettings$lambda$1(FillAndBorderShadowTest.kt:493)
	at com.motionssalt.saltygraphics.FillEditorFixture.withEditorFixture(FillAndBorderShadowTest.kt:270)
	at com.motionssalt.saltygraphics.BorderEditorMutationTest.testBorderShadowEditorModifiesDocumentAndStrokeSettings(FillAndBorderShadowTest.kt:486)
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
> Task :ui-kit:preBuild UP-TO-DATE
> Task :ui-core:preBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :engine:preBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :ui-core:preDebugBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :app:generateDebugBuildConfig FROM-CACHE
> Task :app:generateDebugResValues FROM-CACHE
> Task :app:generateDebugResources FROM-CACHE
> Task :ui-kit:writeDebugAarMetadata
> Task :app:packageDebugResources FROM-CACHE
> Task :engine:writeDebugAarMetadata
> Task :ui-core:writeDebugAarMetadata
> Task :ui-kit:generateDebugResValues FROM-CACHE
> Task :ui-core:generateDebugResValues FROM-CACHE
> Task :engine:generateDebugResValues FROM-CACHE
> Task :ui-core:generateDebugResources FROM-CACHE
> Task :ui-kit:generateDebugResources FROM-CACHE
> Task :engine:generateDebugResources FROM-CACHE
> Task :ui-kit:packageDebugResources FROM-CACHE
> Task :ui-kit:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:processDebugManifest FROM-CACHE
> Task :ui-kit:compileDebugLibraryResources FROM-CACHE
> Task :ui-core:packageDebugResources
> Task :ui-core:extractDeepLinksDebug FROM-CACHE
> Task :ui-core:processDebugManifest
> Task :ui-core:compileDebugLibraryResources FROM-CACHE
> Task :app:parseDebugLocalResources FROM-CACHE
> Task :engine:packageDebugResources FROM-CACHE
> Task :ui-core:parseDebugLocalResources FROM-CACHE
> Task :ui-kit:parseDebugLocalResources FROM-CACHE
> Task :engine:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:generateDebugRFile FROM-CACHE
> Task :ui-kit:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :engine:processDebugManifest FROM-CACHE
> Task :ui-kit:javaPreCompileDebug FROM-CACHE
> Task :ui-core:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :engine:compileDebugLibraryResources FROM-CACHE
> Task :engine:parseDebugLocalResources FROM-CACHE
> Task :ui-core:javaPreCompileDebug FROM-CACHE
> Task :engine:generateDebugRFile FROM-CACHE
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-core:mergeDebugShaders
> Task :ui-core:compileDebugShaders NO-SOURCE
> Task :ui-core:generateDebugAssets UP-TO-DATE
> Task :ui-core:packageDebugAssets
> Task :ui-kit:mergeDebugShaders
> Task :ui-kit:compileDebugShaders NO-SOURCE
> Task :ui-kit:generateDebugAssets UP-TO-DATE
> Task :ui-kit:packageDebugAssets
> Task :ui-core:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:generateDebugRFile
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :app:checkDebugAarMetadata
> Task :ui-core:checkDebugUnitTestAarMetadata
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :app:mapDebugSourceSetPaths
> Task :ui-kit:generateDebugUnitTestResources FROM-CACHE
> Task :app:mergeDebugResources FROM-CACHE
> Task :engine:compileDebugKotlin FROM-CACHE
> Task :engine:javaPreCompileDebug FROM-CACHE
> Task :app:createDebugCompatibleScreenManifests
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-kit:mergeDebugUnitTestResources FROM-CACHE
> Task :engine:bundleLibCompileToJarDebug
> Task :engine:mergeDebugShaders
> Task :engine:compileDebugShaders NO-SOURCE
> Task :engine:generateDebugAssets UP-TO-DATE
> Task :engine:packageDebugAssets
> Task :engine:bundleLibRuntimeToJarDebug
> Task :engine:processDebugJavaRes
> Task :engine:preDebugUnitTestBuild UP-TO-DATE
> Task :engine:generateDebugUnitTestStubRFile FROM-CACHE
> Task :ui-kit:processDebugUnitTestManifest
> Task :app:processDebugMainManifest
> Task :app:processDebugManifest FROM-CACHE
> Task :app:processDebugManifestForPackage FROM-CACHE
> Task :engine:compileDebugUnitTestKotlin FROM-CACHE
> Task :engine:javaPreCompileDebugUnitTest FROM-CACHE
> Task :engine:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :engine:processDebugUnitTestJavaRes
> Task :engine:testDebugUnitTest FROM-CACHE
> Task :app:javaPreCompileDebug FROM-CACHE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest FROM-CACHE
> Task :app:mergeDebugShaders
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :app:mergeDebugAssets
> Task :ui-kit:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-kit:mergeDebugAssets
> Task :ui-kit:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-kit:mergeDebugUnitTestAssets
> Task :ui-core:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-core:mapDebugUnitTestSourceSetPaths
> Task :ui-core:generateDebugUnitTestResources FROM-CACHE
> Task :ui-kit:processDebugUnitTestResources
> Task :ui-kit:packageDebugUnitTestForUnitTest
> Task :ui-kit:generateDebugUnitTestConfig
> Task :app:processDebugResources
> Task :app:packageDebugUnitTestForUnitTest
> Task :app:generateDebugUnitTestConfig
> Task :ui-core:processDebugUnitTestManifest
> Task :ui-core:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:mergeDebugAssets
> Task :ui-core:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-core:mergeDebugUnitTestAssets
> Task :ui-core:mergeDebugUnitTestResources
> Task :ui-core:processDebugUnitTestResources
> Task :ui-core:packageDebugUnitTestForUnitTest
> Task :ui-core:generateDebugUnitTestConfig
> Task :ui-core:compileDebugKotlin
> Task :ui-core:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-core:processDebugJavaRes
> Task :ui-core:bundleLibCompileToJarDebug
> Task :ui-core:bundleLibRuntimeToJarDebug
> Task :ui-core:compileDebugUnitTestKotlin
> Task :ui-core:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-core:processDebugUnitTestJavaRes
> Task :ui-kit:compileDebugKotlin
> Task :ui-kit:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-kit:processDebugJavaRes
> Task :ui-kit:bundleLibCompileToJarDebug
> Task :ui-kit:bundleLibRuntimeToJarDebug
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:compileDebugUnitTestKotlin
> Task :ui-kit:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-kit:processDebugUnitTestJavaRes
> Task :app:compileDebugKotlin
> Task :app:compileDebugJavaWithJavac
> Task :app:processDebugJavaRes
> Task :app:bundleDebugClassesToRuntimeJar
> Task :app:bundleDebugClassesToCompileJar
> Task :ui-kit:testDebugUnitTest
> Task :app:compileDebugUnitTestKotlin
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDebugUnitTestJavaRes
> Task :app:testDebugUnitTest
BorderEditorMutationTest > testBorderShadowEditorModifiesDocumentAndStrokeSettings FAILED
> Task :app:testDebugUnitTest FAILED
* What went wrong:
> There were failing tests. See the report at: file:///home/runner/work/salty-graphics/salty-graphics/app/build/reports/tests/testDebugUnitTest/index.html
> Run with --scan to get full insights.
BUILD FAILED in 14m 36s
```
