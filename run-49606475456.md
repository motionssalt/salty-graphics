# CI report run 49606475456 sha ad662354ad46ce2f9bc0f861ee17d2235df9a7f1

passed=541 failed=0

## GRADLE LOG EXCERPT (compile errors and failures)
```
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :history:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-core:preBuild UP-TO-DATE
> Task :engine:preBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :ui-core:preDebugBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:generateDebugBuildConfig FROM-CACHE
> Task :ui-kit:preBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :ui-core:writeDebugAarMetadata
> Task :ui-kit:writeDebugAarMetadata
> Task :engine:writeDebugAarMetadata
> Task :app:generateDebugResValues FROM-CACHE
> Task :engine:generateDebugResValues FROM-CACHE
> Task :ui-core:generateDebugResValues FROM-CACHE
> Task :ui-kit:generateDebugResValues FROM-CACHE
> Task :engine:generateDebugResources FROM-CACHE
> Task :ui-core:generateDebugResources FROM-CACHE
> Task :ui-core:packageDebugResources FROM-CACHE
> Task :engine:packageDebugResources FROM-CACHE
> Task :engine:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:generateDebugResources FROM-CACHE
> Task :engine:processDebugManifest FROM-CACHE
> Task :ui-kit:packageDebugResources FROM-CACHE
> Task :ui-core:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:extractDeepLinksDebug FROM-CACHE
> Task :ui-core:processDebugManifest FROM-CACHE
> Task :engine:compileDebugLibraryResources FROM-CACHE
> Task :ui-kit:processDebugManifest FROM-CACHE
> Task :ui-core:compileDebugLibraryResources FROM-CACHE
> Task :history:compileKotlin FROM-CACHE
> Task :history:compileJava NO-SOURCE
> Task :history:processResources NO-SOURCE
> Task :history:classes UP-TO-DATE
> Task :history:jar
> Task :engine:parseDebugLocalResources FROM-CACHE
> Task :ui-core:parseDebugLocalResources FROM-CACHE
> Task :ui-core:generateDebugRFile FROM-CACHE
> Task :engine:generateDebugRFile FROM-CACHE
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:compileDebugLibraryResources FROM-CACHE
> Task :ui-kit:parseDebugLocalResources FROM-CACHE
> Task :ui-kit:generateDebugRFile FROM-CACHE
> Task :ui-core:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :app:checkDebugAarMetadata
> Task :history:compileTestKotlin FROM-CACHE
> Task :history:compileTestJava NO-SOURCE
> Task :history:processTestResources NO-SOURCE
> Task :history:testClasses UP-TO-DATE
> Task :history:test FROM-CACHE
> Task :ui-kit:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:javaPreCompileDebug FROM-CACHE
> Task :app:mapDebugSourceSetPaths
> Task :app:generateDebugResources FROM-CACHE
> Task :ui-kit:mergeDebugShaders
> Task :ui-kit:compileDebugShaders NO-SOURCE
> Task :ui-kit:generateDebugAssets UP-TO-DATE
> Task :ui-kit:packageDebugAssets
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :engine:compileDebugKotlin FROM-CACHE
> Task :engine:javaPreCompileDebug FROM-CACHE
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :app:mergeDebugResources FROM-CACHE
> Task :app:packageDebugResources FROM-CACHE
> Task :app:parseDebugLocalResources FROM-CACHE
> Task :app:createDebugCompatibleScreenManifests
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :engine:bundleLibCompileToJarDebug
> Task :engine:mergeDebugShaders
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :engine:compileDebugShaders NO-SOURCE
> Task :engine:generateDebugAssets UP-TO-DATE
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :engine:packageDebugAssets
> Task :app:processDebugMainManifest FROM-CACHE
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :app:processDebugManifest FROM-CACHE
> Task :app:processDebugManifestForPackage FROM-CACHE
> Task :engine:processDebugJavaRes
> Task :engine:preDebugUnitTestBuild UP-TO-DATE
> Task :engine:bundleLibRuntimeToJarDebug
> Task :ui-kit:generateDebugUnitTestResources FROM-CACHE
> Task :engine:generateDebugUnitTestStubRFile FROM-CACHE
> Task :ui-kit:mergeDebugUnitTestResources FROM-CACHE
> Task :engine:compileDebugUnitTestKotlin FROM-CACHE
> Task :engine:javaPreCompileDebugUnitTest FROM-CACHE
> Task :app:processDebugResources FROM-CACHE
> Task :engine:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:javaPreCompileDebug FROM-CACHE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest FROM-CACHE
> Task :engine:processDebugUnitTestJavaRes
> Task :app:mergeDebugShaders
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :ui-scaffold:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-scaffold:preBuild UP-TO-DATE
> Task :ui-scaffold:preDebugBuild UP-TO-DATE
> Task :ui-scaffold:generateDebugResValues FROM-CACHE
> Task :ui-scaffold:generateDebugResources FROM-CACHE
> Task :ui-scaffold:packageDebugResources FROM-CACHE
> Task :ui-core:javaPreCompileDebug FROM-CACHE
> Task :ui-core:mergeDebugShaders
> Task :ui-core:compileDebugShaders NO-SOURCE
> Task :ui-core:generateDebugAssets UP-TO-DATE
> Task :ui-core:packageDebugAssets
> Task :engine:testDebugUnitTest FROM-CACHE
> Task :ui-core:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:checkDebugUnitTestAarMetadata
> Task :ui-core:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-core:mapDebugUnitTestSourceSetPaths
> Task :ui-core:generateDebugUnitTestResources FROM-CACHE
> Task :app:mergeDebugAssets
> Task :ui-kit:processDebugUnitTestManifest
> Task :ui-core:mergeDebugUnitTestResources FROM-CACHE
> Task :ui-kit:processDebugUnitTestResources FROM-CACHE
> Task :ui-kit:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:processDebugUnitTestManifest
> Task :ui-kit:mergeDebugAssets
> Task :ui-kit:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-kit:mergeDebugUnitTestAssets
> Task :app:packageDebugUnitTestForUnitTest
> Task :ui-core:processDebugUnitTestResources FROM-CACHE
> Task :ui-kit:packageDebugUnitTestForUnitTest
> Task :app:generateDebugUnitTestConfig
> Task :ui-core:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-kit:generateDebugUnitTestConfig
> Task :ui-scaffold:parseDebugLocalResources FROM-CACHE
> Task :ui-core:mergeDebugAssets
> Task :ui-core:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-core:mergeDebugUnitTestAssets
> Task :ui-scaffold:generateDebugRFile FROM-CACHE
> Task :ui-core:packageDebugUnitTestForUnitTest
> Task :ui-scaffold:javaPreCompileDebug FROM-CACHE
> Task :ui-scaffold:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-scaffold:writeDebugAarMetadata
> Task :ui-core:generateDebugUnitTestConfig
> Task :ui-scaffold:compileDebugLibraryResources FROM-CACHE
> Task :ui-scaffold:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-scaffold:checkDebugUnitTestAarMetadata
> Task :ui-scaffold:mapDebugUnitTestSourceSetPaths
> Task :ui-scaffold:generateDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:mergeDebugUnitTestResources FROM-CACHE
> Task :ui-scaffold:extractDeepLinksDebug FROM-CACHE
> Task :ui-scaffold:processDebugManifest FROM-CACHE
> Task :ui-scaffold:processDebugUnitTestManifest
> Task :ui-scaffold:processDebugUnitTestResources FROM-CACHE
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
> Task :ui-core:compileDebugKotlin
> Task :ui-core:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-core:bundleLibRuntimeToJarDebug
> Task :ui-core:processDebugJavaRes
> Task :ui-core:bundleLibCompileToJarDebug
> Task :ui-core:compileDebugUnitTestKotlin
> Task :ui-core:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-core:processDebugUnitTestJavaRes
> Task :ui-scaffold:compileDebugKotlin
> Task :ui-scaffold:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-scaffold:bundleLibRuntimeToJarDebug
> Task :ui-scaffold:bundleLibCompileToJarDebug
> Task :ui-scaffold:processDebugJavaRes
> Task :ui-core:testDebugUnitTest
> Task :ui-scaffold:compileDebugUnitTestKotlin
> Task :ui-scaffold:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-scaffold:processDebugUnitTestJavaRes
> Task :ui-scaffold:testDebugUnitTest
> Task :ui-kit:compileDebugKotlin
> Task :ui-kit:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-kit:bundleLibCompileToJarDebug
> Task :ui-kit:bundleLibRuntimeToJarDebug
> Task :ui-kit:processDebugJavaRes
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:compileDebugUnitTestKotlin
> Task :ui-kit:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-kit:processDebugUnitTestJavaRes
> Task :ui-scaffold:testDebugUnitTest
> Task :app:compileDebugKotlin
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:testDebugUnitTest
> Task :app:compileDebugKotlin
> Task :ui-kit:testDebugUnitTest
> Task :ui-scaffold:testDebugUnitTest
> Task :app:compileDebugJavaWithJavac
> Task :app:bundleDebugClassesToRuntimeJar
> Task :app:bundleDebugClassesToCompileJar
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:testDebugUnitTest
> Task :app:processDebugJavaRes
> Task :app:compileDebugUnitTestKotlin
> Task :ui-core:testDebugUnitTest
> Task :app:compileDebugUnitTestKotlin
> Task :app:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :app:processDebugUnitTestJavaRes
> Task :ui-kit:testDebugUnitTest
> Task :ui-core:testDebugUnitTest
> Task :app:testDebugUnitTest
> Task :ui-kit:testDebugUnitTest
> Task :ui-core:testDebugUnitTest
> Task :app:testDebugUnitTest
> Task :ui-kit:testDebugUnitTest
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:testDebugUnitTest
> Task :app:testDebugUnitTest
```
