# CI report run 47014121260 sha 6a4c554f5b88f3a8e39a9befcf3940fd27de38c4

passed=132 failed=0

## GRADLE LOG EXCERPT (compile errors and failures)
```
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:preBuild UP-TO-DATE
> Task :engine:preBuild UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :app:generateDebugBuildConfig FROM-CACHE
> Task :app:generateDebugResValues FROM-CACHE
> Task :app:generateDebugResources FROM-CACHE
> Task :engine:generateDebugResValues FROM-CACHE
> Task :ui-kit:generateDebugResValues FROM-CACHE
> Task :engine:generateDebugResources FROM-CACHE
> Task :ui-kit:generateDebugResources FROM-CACHE
> Task :engine:writeDebugAarMetadata
> Task :ui-kit:writeDebugAarMetadata
> Task :engine:packageDebugResources FROM-CACHE
> Task :ui-kit:packageDebugResources FROM-CACHE
> Task :engine:extractDeepLinksDebug FROM-CACHE
> Task :app:packageDebugResources FROM-CACHE
> Task :ui-kit:extractDeepLinksDebug FROM-CACHE
> Task :engine:processDebugManifest FROM-CACHE
> Task :ui-kit:processDebugManifest FROM-CACHE
> Task :engine:compileDebugLibraryResources FROM-CACHE
> Task :ui-kit:compileDebugLibraryResources FROM-CACHE
> Task :app:parseDebugLocalResources FROM-CACHE
> Task :engine:parseDebugLocalResources FROM-CACHE
> Task :ui-kit:parseDebugLocalResources FROM-CACHE
> Task :engine:generateDebugRFile FROM-CACHE
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:generateDebugRFile FROM-CACHE
> Task :ui-kit:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:javaPreCompileDebug FROM-CACHE
> Task :ui-kit:mergeDebugShaders
> Task :ui-kit:compileDebugShaders NO-SOURCE
> Task :ui-kit:generateDebugAssets UP-TO-DATE
> Task :ui-kit:packageDebugAssets
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :app:checkDebugAarMetadata
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :app:mapDebugSourceSetPaths
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :ui-kit:generateDebugUnitTestResources FROM-CACHE
> Task :ui-kit:mergeDebugUnitTestResources FROM-CACHE
> Task :app:mergeDebugResources FROM-CACHE
> Task :engine:compileDebugKotlin FROM-CACHE
> Task :engine:javaPreCompileDebug FROM-CACHE
> Task :app:createDebugCompatibleScreenManifests
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :engine:mergeDebugShaders
> Task :engine:compileDebugShaders NO-SOURCE
> Task :engine:generateDebugAssets UP-TO-DATE
> Task :engine:packageDebugAssets
> Task :app:processDebugMainManifest FROM-CACHE
> Task :app:processDebugManifest FROM-CACHE
> Task :app:processDebugManifestForPackage FROM-CACHE
> Task :engine:bundleLibCompileToJarDebug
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
> Task :ui-kit:compileDebugKotlin FROM-CACHE
> Task :ui-kit:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-kit:processDebugJavaRes
> Task :ui-kit:bundleLibCompileToJarDebug
> Task :ui-kit:bundleLibRuntimeToJarDebug
> Task :ui-kit:processDebugUnitTestResources FROM-CACHE
> Task :app:compileDebugKotlin FROM-CACHE
> Task :ui-kit:compileDebugUnitTestKotlin FROM-CACHE
> Task :ui-kit:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-kit:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-kit:mergeDebugAssets
> Task :ui-kit:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-kit:mergeDebugUnitTestAssets
> Task :ui-kit:packageDebugUnitTestForUnitTest
> Task :ui-kit:generateDebugUnitTestConfig
> Task :ui-kit:processDebugUnitTestJavaRes
> Task :ui-kit:testDebugUnitTest FROM-CACHE
> Task :app:compileDebugJavaWithJavac FROM-CACHE
> Task :app:processDebugJavaRes
> Task :app:bundleDebugClassesToRuntimeJar
> Task :app:bundleDebugClassesToCompileJar
> Task :app:compileDebugUnitTestKotlin FAILED
e: file:///home/runner/work/salty-graphics/salty-graphics/app/src/test/java/com/motionssalt/saltygraphics/FillAndBorderShadowTest.kt:278:18 Unresolved reference 'getOrNull'.
e: file:///home/runner/work/salty-graphics/salty-graphics/app/src/test/java/com/motionssalt/saltygraphics/FillAndBorderShadowTest.kt:279:15 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/salty-graphics/salty-graphics/app/src/test/java/com/motionssalt/saltygraphics/FillAndBorderShadowTest.kt:279:19 Cannot infer type for this parameter. Please specify it explicitly.
e: file:///home/runner/work/salty-graphics/salty-graphics/app/src/test/java/com/motionssalt/saltygraphics/FillAndBorderShadowTest.kt:279:24 Overload resolution ambiguity between candidates:
e: file:///home/runner/work/salty-graphics/salty-graphics/app/src/test/java/com/motionssalt/saltygraphics/FillAndBorderShadowTest.kt:279:57 Overload resolution ambiguity between candidates:
* What went wrong:
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
> Get more help at https://help.gradle.org.
BUILD FAILED in 34s
```
