# CI report run 49534922993 sha a6e188f001317301ee17128e2a8aa0566471fef5

passed=0 failed=0

## GRADLE LOG EXCERPT (compile errors and failures)
```
> Task :ui-core:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-core:preBuild UP-TO-DATE
> Task :ui-core:preDebugBuild UP-TO-DATE
> Task :ui-core:generateDebugResValues
> Task :ui-core:generateDebugResources
> Task :ui-core:packageDebugResources
> Task :ui-core:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:javaPreCompileDebug
> Task :ui-core:writeDebugAarMetadata
> Task :ui-core:parseDebugLocalResources
> Task :ui-core:compileDebugLibraryResources
> Task :ui-core:generateDebugRFile
> Task :ui-core:checkDebugUnitTestAarMetadata
> Task :ui-core:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-core:mapDebugUnitTestSourceSetPaths
> Task :ui-core:generateDebugUnitTestResources
> Task :ui-core:extractDeepLinksDebug
> Task :ui-core:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:mergeDebugShaders
> Task :ui-core:compileDebugShaders NO-SOURCE
> Task :ui-core:generateDebugAssets UP-TO-DATE
> Task :ui-core:processDebugManifest
> Task :ui-core:mergeDebugAssets
> Task :ui-core:mergeDebugUnitTestResources
> Task :ui-core:processDebugUnitTestManifest
> Task :ui-core:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-core:packageDebugAssets
> Task :ui-core:mergeDebugUnitTestAssets
> Task :ui-core:processDebugUnitTestResources
> Task :ui-core:packageDebugUnitTestForUnitTest
> Task :ui-core:generateDebugUnitTestConfig
> Task :ui-core:compileDebugKotlin
> Task :ui-core:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-core:bundleLibRuntimeToJarDebug
> Task :ui-core:bundleLibCompileToJarDebug
> Task :ui-core:processDebugJavaRes
> Task :ui-core:compileDebugUnitTestKotlin FAILED
e: file:///home/runner/work/salty-graphics/salty-graphics/libs/ui-core/src/test/java/com/motionssalt/saltygraphics/uikit/timeline/TimelineComponentsTest.kt:294:13 Unresolved reference 'pinch'.
* What went wrong:
> A failure occurred while executing org.jetbrains.kotlin.compilerRunner.GradleCompilerRunnerWithWorkers$GradleKotlinCompilerWorkAction
> Run with --info or --debug option to get more log output.
> Run with --scan to get full insights.
> Get more help at https://help.gradle.org.
BUILD FAILED in 2m 15s
```
