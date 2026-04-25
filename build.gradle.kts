// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.jetbrains.kotlin.jvm) apply false
}

allprojects {
    /**
     * Aggregates and executes all unit tests across all modules in the project.
     *
     * For Android modules, it targets 'testDebugUnitTest'.
     * For JVM-only modules, it targets the standard 'test' task.
     */
    tasks.register("allUnitTests") {
        group = "verification"
        description = "Runs unit tests for all modules in the project."

        dependsOn(
            subprojects.map { proj ->
                proj.tasks.matching { task ->
                    task.name == "test" || task.name == "testDebugUnitTest"
                }
            }
        )
    }
}


