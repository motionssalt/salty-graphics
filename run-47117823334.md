# CI report run 47117823334 sha 31b63457d58f1a809cd97b87aa40fa14121b57a8

passed=458 failed=1

## FAIL com.motionssalt.saltygraphics.TransparentMediaRenderTest.shadowTakesTheShapeOfTheSubject
```
java.lang.AssertionError: test point must lie in the shadow only (dx=28 dy=5)
java.lang.AssertionError: test point must lie in the shadow only (dx=28 dy=5)
	at org.junit.Assert.fail(Assert.java:89)
	at org.junit.Assert.assertTrue(Assert.java:42)
	at com.motionssalt.saltygraphics.TransparentMediaRenderTest.shadowTakesTheShapeOfTheSubject(TransparentMediaRenderTest.kt:70)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke0(Native Method)
	at java.base/jdk.internal.reflect.NativeMethodAccessorImpl.invoke(NativeMethodAccessorImpl.java:77)
	at java.base/jdk.internal.reflect.DelegatingMethodAccessorImpl.invoke(DelegatingMethodAccessorImpl.java:43)
	at java.base/java.lang.reflect.Method.invoke(Method.java:569)
	at org.junit.runners.model.FrameworkMethod$1.runReflectiveCall(FrameworkMethod.java:59)
	at org.junit.internal.runners.model.ReflectiveCallable.run(ReflectiveCallable.java:12)
	at org.junit.runners.model.FrameworkMethod.invokeExplosively(FrameworkMethod.java:56)
	at org.junit.internal.runners.statements.InvokeMethod.evaluate(InvokeMethod.java:17)
	at org.junit.runners.ParentRunner$3.evaluate(ParentRunner.java:306)
	at org.robolectric.RobolectricTestRunner$HelperTestRunner$1.evaluate(RobolectricTestRunner.java:502)
	at org.robolectric.internal.SandboxTestRunner$2.lambda$evaluate$2(SandboxTestRunner.java:285)
	at org.robolectric.internal.bytecode.Sandbox.lambda$runOnMainThread$0(Sandbox.java:104)
	at java.base/java.util.concurrent.FutureTask.run(FutureTask.java:264)
	at java.base/java.util.concurrent.ThreadPoolExecutor.runWorker(ThreadPoolExecutor.java:1136)
	at java.base/java.util.concurrent.ThreadPoolExecutor$Worker.run(ThreadPoolExecutor.java:635)
	at java.base/java.lang.Thread.run(Thread.java:840)

```

## GRADLE LOG EXCERPT (compile errors and failures)
```
> Task :ui-kit:preBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :engine:preBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:generateDebugBuildConfig FROM-CACHE
> Task :app:generateDebugResValues FROM-CACHE
> Task :app:generateDebugResources FROM-CACHE
> Task :engine:generateDebugResValues FROM-CACHE
> Task :app:packageDebugResources FROM-CACHE
> Task :ui-kit:writeDebugAarMetadata
> Task :engine:generateDebugResources FROM-CACHE
> Task :engine:writeDebugAarMetadata
> Task :ui-kit:generateDebugResValues FROM-CACHE
> Task :ui-kit:generateDebugResources FROM-CACHE
> Task :ui-kit:packageDebugResources FROM-CACHE
> Task :ui-kit:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:processDebugManifest FROM-CACHE
> Task :ui-kit:compileDebugLibraryResources FROM-CACHE
> Task :ui-kit:parseDebugLocalResources FROM-CACHE
> Task :app:parseDebugLocalResources FROM-CACHE
> Task :engine:packageDebugResources FROM-CACHE
> Task :engine:extractDeepLinksDebug FROM-CACHE
> Task :app:createDebugCompatibleScreenManifests
> Task :ui-kit:generateDebugRFile FROM-CACHE
> Task :ui-kit:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:javaPreCompileDebug FROM-CACHE
> Task :engine:processDebugManifest FROM-CACHE
> Task :engine:compileDebugLibraryResources FROM-CACHE
> Task :engine:parseDebugLocalResources FROM-CACHE
> Task :engine:generateDebugRFile FROM-CACHE
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:mergeDebugShaders
> Task :ui-kit:compileDebugShaders NO-SOURCE
> Task :ui-kit:generateDebugAssets UP-TO-DATE
> Task :ui-kit:packageDebugAssets
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :app:checkDebugAarMetadata
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :app:mapDebugSourceSetPaths
> Task :ui-kit:generateDebugUnitTestResources FROM-CACHE
> Task :engine:compileDebugKotlin FROM-CACHE
> Task :engine:javaPreCompileDebug FROM-CACHE
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :app:mergeDebugResources FROM-CACHE
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:mergeDebugUnitTestResources FROM-CACHE
> Task :engine:mergeDebugShaders
> Task :engine:compileDebugShaders NO-SOURCE
> Task :engine:generateDebugAssets UP-TO-DATE
> Task :engine:packageDebugAssets
> Task :engine:bundleLibCompileToJarDebug
> Task :app:processDebugMainManifest FROM-CACHE
> Task :app:processDebugManifest FROM-CACHE
> Task :app:processDebugManifestForPackage FROM-CACHE
> Task :engine:bundleLibRuntimeToJarDebug
> Task :engine:processDebugJavaRes
> Task :engine:preDebugUnitTestBuild UP-TO-DATE
> Task :engine:generateDebugUnitTestStubRFile FROM-CACHE
> Task :app:processDebugResources FROM-CACHE
> Task :app:javaPreCompileDebug FROM-CACHE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest FROM-CACHE
> Task :app:mergeDebugShaders
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :engine:compileDebugUnitTestKotlin FROM-CACHE
> Task :engine:javaPreCompileDebugUnitTest FROM-CACHE
> Task :engine:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :engine:processDebugUnitTestJavaRes
> Task :app:mergeDebugAssets
> Task :ui-kit:processDebugUnitTestManifest
> Task :engine:testDebugUnitTest FROM-CACHE
> Task :app:packageDebugUnitTestForUnitTest
> Task :app:generateDebugUnitTestConfig
> Task :ui-kit:processDebugUnitTestResources FROM-CACHE
> Task :ui-kit:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-kit:mergeDebugAssets
> Task :ui-kit:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-kit:mergeDebugUnitTestAssets
> Task :ui-kit:packageDebugUnitTestForUnitTest
> Task :ui-kit:generateDebugUnitTestConfig
> Task :ui-kit:compileDebugKotlin
> Task :ui-kit:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-kit:processDebugJavaRes
> Task :ui-kit:bundleLibRuntimeToJarDebug
> Task :ui-kit:bundleLibCompileToJarDebug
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
TransparentMediaRenderTest > shadowTakesTheShapeOfTheSubject FAILED
> Task :app:testDebugUnitTest FAILED
* What went wrong:
> There were failing tests. See the report at: file:///home/runner/work/salty-graphics/salty-graphics/app/build/reports/tests/testDebugUnitTest/index.html
> Run with --scan to get full insights.
BUILD FAILED in 13m 43s
```
