package com.diconium.mobile.tools.kebabkrafter.plugin

import com.android.build.api.variant.AndroidComponentsExtension
import com.android.build.api.variant.SourceDirectories
import com.diconium.mobile.tools.kebabkrafter.plugin.client.GenerateKtorClientTask
import org.gradle.api.Project
import org.gradle.api.Task
import org.gradle.api.file.SourceDirectorySet
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.provider.Property
import org.gradle.api.tasks.SourceSet
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.api.tasks.TaskProvider
import org.jetbrains.kotlin.gradle.plugin.KotlinSourceSetContainer

internal fun <T : Task> Project.registerJvm(
    task: TaskProvider<T>,
    disableSettingGradleSrcDirs: Boolean?,
    configureTask: T.() -> Unit = {},
) {
    pluginManager.withPlugin("org.jetbrains.kotlin.jvm") {
        // JVM projects or KMP `desktopApp` and `server` modules can use whatever type
        task.configure { it.configureTask() }

        if (disableSettingGradleSrcDirs == true) {
            return@withPlugin
        }

        extensions.configure<SourceSetContainer>("sourceSets") { container ->
            container.named("main").configure { sourceSet ->
                sourceSet.java.srcDirs(task)
                sourceSet.kotlin.srcDirs(task)
            }
        }
    }
}

internal fun Project.registerKmp(task: TaskProvider<GenerateKtorClientTask>, disableSettingGradleSrcDirs: Boolean) {
    pluginManager.withPlugin("org.jetbrains.kotlin.multiplatform") {
        // Ktor Binary type is not optional for KMP `webApp`, `iosApp` amd `shared` modules
        task.configure { it.useKtorBinaryType.set(true) }

        if (disableSettingGradleSrcDirs) {
            return@withPlugin
        }

        extensions.configure<KotlinSourceSetContainer>("kotlin") { kotlin ->
            kotlin.sourceSets.named("commonMain").configure { it.kotlin.srcDir(task) }
        }
    }
}

internal fun Project.registerAndroid(
    task: TaskProvider<GenerateKtorClientTask>,
    parcelable: Property<Boolean>,
    optInKtorBinaryType: Property<Boolean>,
    disableSettingGradleSrcDirs: Boolean,
) {
    fun SourceDirectories.Flat.registerVariant() {
        this.addGeneratedSourceDirectory(task, GenerateKtorClientTask::outputFolder)
    }

    fun register() {
        task.configure { it.parcelable.set(parcelable) }
        task.configure { it.useKtorBinaryType.set(optInKtorBinaryType) }

        if (disableSettingGradleSrcDirs) {
            return
        }

        extensions.getByType(AndroidComponentsExtension::class.java).onVariants { variant ->
            variant.sources.kotlin?.apply { registerVariant() }
                ?: run { variant.sources.java?.registerVariant() }
        }
    }

    pluginManager.withPlugin("com.android.application") { register() }
    pluginManager.withPlugin("com.android.library") { register() }
}

// just to make the usage above a bit cleaner.
private val SourceSet.kotlin: SourceDirectorySet
    get() = (this as ExtensionAware).extensions.getByName("kotlin")
        as SourceDirectorySet
