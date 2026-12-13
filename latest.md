# CI report run 49173481281 sha 84bd9fbf90baad21d3e1bd32d5b292197ff57d35

passed=485 failed=0

## GRADLE LOG EXCERPT (compile errors and failures)
```
> Task :engine:preBuild UP-TO-DATE
> Task :app:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :history:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-core:preBuild UP-TO-DATE
> Task :ui-core:preDebugBuild UP-TO-DATE
> Task :engine:preDebugBuild UP-TO-DATE
> Task :app:preBuild UP-TO-DATE
> Task :app:preDebugBuild UP-TO-DATE
> Task :app:generateDebugBuildConfig
> Task :ui-kit:preBuild UP-TO-DATE
> Task :ui-kit:preDebugBuild UP-TO-DATE
> Task :ui-core:writeDebugAarMetadata
> Task :ui-kit:writeDebugAarMetadata
> Task :app:generateDebugResValues
> Task :engine:generateDebugResValues
> Task :engine:generateDebugResources
> Task :ui-core:generateDebugResValues FROM-CACHE
> Task :ui-core:generateDebugResources FROM-CACHE
> Task :ui-core:packageDebugResources
> Task :engine:packageDebugResources
> Task :ui-kit:generateDebugResValues FROM-CACHE
> Task :app:generateDebugResources
> Task :ui-kit:generateDebugResources FROM-CACHE
> Task :ui-kit:packageDebugResources
> Task :engine:extractDeepLinksDebug
> Task :app:packageDebugResources
> Task :engine:writeDebugAarMetadata
> Task :ui-core:extractDeepLinksDebug FROM-CACHE
> Task :ui-core:processDebugManifest
> Task :ui-kit:extractDeepLinksDebug FROM-CACHE
> Task :engine:processDebugManifest
> Task :engine:compileDebugLibraryResources
> Task :ui-kit:processDebugManifest
> Task :history:processResources NO-SOURCE
> Task :history:processTestResources NO-SOURCE
> Task :ui-core:compileDebugLibraryResources FROM-CACHE
> Task :app:mapDebugSourceSetPaths
> Task :engine:parseDebugLocalResources
> Task :ui-core:parseDebugLocalResources
> Task :engine:generateDebugRFile
> Task :ui-kit:compileDebugLibraryResources FROM-CACHE
> Task :ui-core:generateDebugRFile
> Task :engine:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:parseDebugLocalResources FROM-CACHE
> Task :app:checkDebugAarMetadata
> Task :engine:javaPreCompileDebug
> Task :ui-core:checkKotlinGradlePluginConfigurationErrors SKIPPED
> Task :ui-kit:generateDebugRFile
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
> Task :engine:generateDebugUnitTestStubRFile
> Task :engine:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-kit:preDebugUnitTestBuild UP-TO-DATE
> Task :app:mergeDebugResources
> Task :ui-kit:checkDebugUnitTestAarMetadata
> Task :app:parseDebugLocalResources
> Task :ui-kit:generateDebugUnitTestResValues FROM-CACHE
> Task :app:createDebugCompatibleScreenManifests
> Task :app:extractDeepLinksDebug FROM-CACHE
> Task :ui-kit:mapDebugUnitTestSourceSetPaths
> Task :ui-kit:generateDebugUnitTestResources
> Task :app:processDebugMainManifest
> Task :app:processDebugManifest
> Task :app:processDebugManifestForPackage
> Task :ui-kit:mergeDebugUnitTestResources
> Task :ui-core:javaPreCompileDebug FROM-CACHE
> Task :app:javaPreCompileDebug FROM-CACHE
> Task :app:preDebugUnitTestBuild UP-TO-DATE
> Task :app:javaPreCompileDebugUnitTest FROM-CACHE
> Task :app:mergeDebugShaders
> Task :app:compileDebugShaders NO-SOURCE
> Task :app:generateDebugAssets UP-TO-DATE
> Task :ui-core:mergeDebugShaders
> Task :ui-core:compileDebugShaders NO-SOURCE
> Task :ui-core:generateDebugAssets UP-TO-DATE
> Task :ui-core:packageDebugAssets
> Task :app:mergeDebugAssets
> Task :ui-core:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-core:checkDebugUnitTestAarMetadata
> Task :ui-core:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-core:mapDebugUnitTestSourceSetPaths
> Task :ui-core:generateDebugUnitTestResources FROM-CACHE
> Task :app:processDebugResources
> Task :app:packageDebugUnitTestForUnitTest
> Task :app:generateDebugUnitTestConfig
> Task :ui-kit:processDebugUnitTestManifest
> Task :ui-kit:processDebugUnitTestResources
> Task :ui-core:processDebugUnitTestManifest
> Task :ui-core:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-core:mergeDebugAssets
> Task :ui-core:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-core:mergeDebugUnitTestAssets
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
> Task :ui-core:mergeDebugUnitTestResources
> Task :ui-scaffold:generateDebugRFile
> Task :ui-scaffold:javaPreCompileDebug FROM-CACHE
> Task :ui-scaffold:preDebugUnitTestBuild UP-TO-DATE
> Task :ui-scaffold:writeDebugAarMetadata
> Task :ui-scaffold:checkDebugUnitTestAarMetadata
> Task :ui-scaffold:compileDebugLibraryResources FROM-CACHE
> Task :ui-scaffold:generateDebugUnitTestResValues FROM-CACHE
> Task :ui-scaffold:mapDebugUnitTestSourceSetPaths
> Task :ui-scaffold:generateDebugUnitTestResources FROM-CACHE
> Task :ui-core:processDebugUnitTestResources
> Task :ui-core:packageDebugUnitTestForUnitTest
> Task :ui-core:generateDebugUnitTestConfig
> Task :ui-scaffold:extractDeepLinksDebug FROM-CACHE
> Task :ui-scaffold:processDebugManifest
> Task :ui-scaffold:processDebugUnitTestManifest
> Task :ui-scaffold:javaPreCompileDebugUnitTest FROM-CACHE
> Task :ui-scaffold:mergeDebugShaders
> Task :ui-scaffold:compileDebugShaders NO-SOURCE
> Task :ui-scaffold:generateDebugAssets UP-TO-DATE
> Task :ui-scaffold:mergeDebugAssets
> Task :ui-scaffold:generateDebugUnitTestAssets UP-TO-DATE
> Task :ui-scaffold:packageDebugAssets
> Task :ui-scaffold:mergeDebugUnitTestAssets
> Task :ui-scaffold:mergeDebugUnitTestResources
> Task :ui-scaffold:processDebugUnitTestResources
> Task :ui-scaffold:packageDebugUnitTestForUnitTest
> Task :ui-scaffold:generateDebugUnitTestConfig
> Task :history:compileKotlin
> Task :history:compileJava NO-SOURCE
> Task :history:classes UP-TO-DATE
> Task :history:jar
> Task :history:compileTestKotlin
> Task :history:compileTestJava NO-SOURCE
> Task :history:testClasses UP-TO-DATE
> Task :history:test
> Task :ui-core:compileDebugKotlin
> Task :ui-core:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-core:processDebugJavaRes
> Task :engine:compileDebugKotlin
> Task :ui-core:bundleLibRuntimeToJarDebug
> Task :ui-core:bundleLibCompileToJarDebug
> Task :engine:compileDebugJavaWithJavac NO-SOURCE
> Task :engine:bundleLibCompileToJarDebug
> Task :engine:bundleLibRuntimeToJarDebug
> Task :engine:processDebugJavaRes
> Task :ui-core:compileDebugUnitTestKotlin
> Task :ui-core:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-core:processDebugUnitTestJavaRes
> Task :ui-scaffold:compileDebugKotlin
> Task :ui-scaffold:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-scaffold:bundleLibRuntimeToJarDebug
> Task :ui-scaffold:bundleLibCompileToJarDebug
> Task :engine:compileDebugUnitTestKotlin
> Task :engine:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :engine:processDebugUnitTestJavaRes
> Task :ui-core:testDebugUnitTest
> Task :ui-scaffold:compileDebugUnitTestKotlin
> Task :ui-scaffold:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :engine:testDebugUnitTest
> Task :ui-scaffold:processDebugJavaRes
> Task :ui-scaffold:processDebugUnitTestJavaRes
> Task :ui-scaffold:testDebugUnitTest
> Task :ui-kit:compileDebugKotlin
> Task :ui-kit:compileDebugJavaWithJavac NO-SOURCE
> Task :ui-kit:processDebugJavaRes
> Task :ui-kit:bundleLibCompileToJarDebug
> Task :ui-kit:bundleLibRuntimeToJarDebug
> Task :ui-core:testDebugUnitTest
> Task :ui-kit:compileDebugUnitTestKotlin
> Task :ui-kit:compileDebugUnitTestJavaWithJavac NO-SOURCE
> Task :ui-kit:processDebugUnitTestJavaRes
> Task :ui-kit:testDebugUnitTest
> Task :app:compileDebugKotlin
> Task :ui-core:testDebugUnitTest
> Task :app:compileDebugKotlin
> Task :ui-kit:testDebugUnitTest
> Task :app:compileDebugJavaWithJavac
> Task :app:processDebugJavaRes
> Task :app:bundleDebugClassesToRuntimeJar
> Task :app:bundleDebugClassesToCompileJar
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
