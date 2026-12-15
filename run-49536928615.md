# CI report run 49536928615 sha 55e2efe369e14656f536de6f9308c729eb77e39f

passed=535 failed=0

## GRADLE LOG EXCERPT (compile errors and failures)
```
> Task :ui-core:preBuild UP-TO-DATE
> Task :history:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :engine:preBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :ui-core:preDebugBuild UP-TO-DATE
> Task :engine:writeDebugAarMetadata
> Task :ui-core:writeDebugAarMetadata
> Task :ui-kit:preBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :ui-kit:writeDebugAarMetadata
> Task :engine:generateDebugResValues FROM-CACHE
> Task :ui-core:generateDebugResValues FROM-CACHE
> Task :app:generateDebugBuildConfig
> Task :ui-core:generateDebugResources FROM-CACHE
> Task :engine:generateDebugResources FROM-CACHE
> Task :ui-core:packageDebugResources FROM-CACHE
> Task :ui-kit:generateDebugResValues FROM-CACHE
> Task :ui-kit:generateDebugResources FROM-CACHE
> Task :engine:packageDebugResources
> Task :ui-kit:packageDebugResources
> Task :ui-core:extractDeepLinksDebug FROM-CACHE
> Task :engine:extractDeepLinksDebug FROM-CACHE
> Task :ui-core:processDebugManifest FROM-CACHE
> Task :ui-kit:extractDeepLinksDebug FROM-CACHE
> Task :engine:processDebugManifest
> Task :engine:compileDebugLibraryResources FROM-CACHE
> Task :ui-kit:processDebugManifest
> Task :ui-core:compileDebugLibraryResources FROM-CACHE
> Task :engine:parseDebugLocalResources FROM-CACHE
> Task :ui-core:parseDebugLocalResources FROM-CACHE
> Task :ui-core:generateDebugRFile FROM-CACHE
> Task :ui-kit:compileDebugLibraryResources FROM-CACHE
> Task :ui-kit:parseDebugLocalResources FROM-CACHE
> Task :ui-kit:generateDebugRFile
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :engine:javaPreCompileDebug FROM-CACHE
> Task :ui-core:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :engine:generateDebugRFile
> Task :ui-kit:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:javaPreCompileDebug FROM-CACHE
> Task :engine:mergeDebugShaders
> Task :engine:compileDebugShaders NO-SOURCE
> Task :engine:generateDebugAssets UP-TO-DATE
> Task :engine:packageDebugAssets
> Task :ui-kit:mergeDebugShaders
> Task :ui-kit:compileDebugShaders NO-SOURCE
> Task :ui-kit:generateDebugAssets UP-TO-DATE
> Task :ui-kit:packageDebugAssets
> Task :engine:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:compileDebugKotlin FROM-CACHE
> Task :ui-core:javaPreCompileDebug FROM-CACHE
> Task :ui-core:compileDebugJavaWithJavac NO-SOURCE
> Task :engine:generateDebugUnitTestStubRFile
> Task :ui-core:mergeDebugShaders
> Task :ui-core:compileDebugShaders NO-SOURCE
> Task :ui-core:generateDebugAssets UP-TO-DATE
> Task :ui-core:packageDebugAssets
> Task :ui-core:bundleLibCompileToJarDebug
> Task :ui-core:bundleLibRuntimeToJarDebug
> Task :engine:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:processDebugJavaRes
> Task :ui-core:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:checkDebugUnitTestAarMetadata
> Task :history:processResources NO-SOURCE
> Task :history:processTestResources NO-SOURCE
> Task :ui-core:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-core:mapDebugUnitTestSourceSetPaths
> Task :ui-core:generateDebugUnitTestResources FROM-CACHE
> Task :ui-core:mergeDebugUnitTestResources FROM-CACHE
> Task :ui-core:processDebugUnitTestManifest
> Task :ui-core:processDebugUnitTestResources FROM-CACHE
> Task :ui-core:compileDebugUnitTestKotlin FROM-CACHE
> Task :ui-core:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-core:mergeDebugAssets
> Task :ui-core:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-core:mergeDebugUnitTestAssets
> Task :ui-core:packageDebugUnitTestForUnitTest
> Task :ui-core:generateDebugUnitTestConfig
> Task :ui-core:processDebugUnitTestJavaRes
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :app:checkDebugAarMetadata
> Task :app:generateDebugResValues FROM-CACHE
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :app:mapDebugSourceSetPaths
> Task :ui-kit:generateDebugUnitTestResources FROM-CACHE
> Task :app:generateDebugResources
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:mergeDebugUnitTestResources
> Task :app:packageDebugResources
> Task :app:mergeDebugResources
> Task :app:parseDebugLocalResources
> Task :app:createDebugCompatibleScreenManifests
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:processDebugUnitTestManifest
> Task :app:processDebugMainManifest
> Task :app:processDebugManifest
> Task :app:processDebugManifestForPackage
> Task :ui-kit:processDebugUnitTestResources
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
> Task :ui-kit:packageDebugUnitTestForUnitTest
> Task :ui-kit:generateDebugUnitTestConfig
> Task :ui-scaffold:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-scaffold:preBuild UP-TO-DATE
> Task :ui-scaffold:preDebugBuild UP-TO-DATE
> Task :ui-scaffold:generateDebugResValues FROM-CACHE
> Task :ui-scaffold:generateDebugResources FROM-CACHE
> Task :ui-scaffold:packageDebugResources
> Task :ui-scaffold:parseDebugLocalResources FROM-CACHE
> Task :ui-scaffold:generateDebugRFile
> Task :app:processDebugResources
> Task :app:packageDebugUnitTestForUnitTest
> Task :app:generateDebugUnitTestConfig
> Task :ui-scaffold:javaPreCompileDebug FROM-CACHE
> Task :ui-scaffold:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-scaffold:writeDebugAarMetadata
> Task :ui-scaffold:checkDebugUnitTestAarMetadata
> Task :ui-scaffold:compileDebugLibraryResources FROM-CACHE
> Task :ui-scaffold:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-scaffold:mapDebugUnitTestSourceSetPaths
> Task :ui-scaffold:generateDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:mergeDebugUnitTestResources
> Task :ui-scaffold:extractDeepLinksDebug FROM-CACHE
> Task :ui-scaffold:processDebugManifest
> Task :ui-scaffold:processDebugUnitTestManifest
> Task :ui-scaffold:processDebugUnitTestResources
> Task :ui-scaffold:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-scaffold:mergeDebugShaders
> Task :ui-scaffold:compileDebugShaders NO-SOURCE
> Task :ui-scaffold:generateDebugAssets UP-TO-DATE
> Task :ui-scaffold:mergeDebugAssets
> Task :ui-scaffold:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-scaffold:packageDebugAssets
> Task :ui-scaffold:mergeDebugUnitTestAssets
> Task :ui-scaffold:packageDebugUnitTestForUnitTest
> Task :ui-scaffold:generateDebugUnitTestConfig
> Task :history:compileKotlin
> Task :history:compileJava NO-SOURCE
> Task :history:classes UP-TO-DATE
> Task :history:jar
> Task :ui-core:testDebugUnitTest
> Task :history:compileTestKotlin
> Task :history:compileTestJava NO-SOURCE
> Task :history:testClasses UP-TO-DATE
> Task :history:test
> Task :ui-scaffold:compileDebugKotlin
> Task :ui-scaffold:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-scaffold:bundleLibRuntimeToJarDebug
> Task :ui-scaffold:bundleLibCompileToJarDebug
> Task :ui-scaffold:processDebugJavaRes
> Task :ui-scaffold:compileDebugUnitTestKotlin
> Task :ui-scaffold:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-scaffold:processDebugUnitTestJavaRes
> Task :ui-scaffold:testDebugUnitTest
> Task :engine:compileDebugKotlin
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-core:testDebugUnitTest
> Task :engine:bundleLibCompileToJarDebug
> Task :engine:bundleLibRuntimeToJarDebug
> Task :engine:processDebugJavaRes
> Task :ui-scaffold:testDebugUnitTest
> Task :engine:compileDebugUnitTestKotlin
> Task :engine:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :engine:processDebugUnitTestJavaRes
> Task :engine:testDebugUnitTest
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:compileDebugKotlin
> Task :ui-kit:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-kit:bundleLibCompileToJarDebug
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:bundleLibRuntimeToJarDebug
> Task :ui-kit:processDebugJavaRes
> Task :ui-scaffold:testDebugUnitTest
> Task :ui-kit:compileDebugUnitTestKotlin
> Task :ui-kit:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-kit:processDebugUnitTestJavaRes
> Task :ui-kit:testDebugUnitTest
> Task :app:compileDebugKotlin
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:testDebugUnitTest
> Task :app:compileDebugJavaWithJavac
> Task :app:processDebugJavaRes
> Task :app:bundleDebugClassesToCompileJar
> Task :app:bundleDebugClassesToRuntimeJar
> Task :ui-kit:testDebugUnitTest
> Task :app:compileDebugUnitTestKotlin
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDebugUnitTestJavaRes
> Task :app:testDebugUnitTest
> Task :ui-kit:testDebugUnitTest
> Task :app:testDebugUnitTest
> Task :ui-kit:testDebugUnitTest
> Task :app:testDebugUnitTest
```
