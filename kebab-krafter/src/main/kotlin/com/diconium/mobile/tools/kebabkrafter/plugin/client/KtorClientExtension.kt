package com.diconium.mobile.tools.kebabkrafter.plugin.client

import org.gradle.api.Action
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.provider.ListProperty
import org.gradle.api.provider.Property
import org.gradle.api.tasks.Console
import org.gradle.api.tasks.Input
import org.gradle.api.tasks.Nested
import org.gradle.api.tasks.Optional

abstract class KtorClientExtension {

    /**
     * True to enable logging; false otherwise
     * defaults to: false
     */
    @get:Console
    abstract val log: Property<Boolean>

    @get:Nested
    @get:Input
    abstract val services: NamedDomainObjectContainer<KtorClientServiceExtension>

    @get:Input
    @get:Optional
    internal abstract val disableSettingGradleSrcDirsFor: ListProperty<String>

    /**
     * Invoke this function to create and configure a KtorClient
     */
    fun create(
        name: String,
        /**
         * Disables settings the generated files on `sourceSet.kotlin.srcDirs()`. Defaults to `false`.
         *
         * This is useful on complex setups where the generated code location and usage differs from defaults.
         * Examples, if files are being generated not for the `main` or `commonMain` containers,
         * or if the generated files are inside an existing source set.
         *
         * Reminder this removes the gradle task dependency and auto-generation.
         * If you set it to true, you have to manage task execution yourself.
         * For example by setting it to be finalized by or dependent on other task:
         * ```
         * afterEvaluate {
         *     tasks.named("assemble") {
         *         dependsOn(tasks.named("generateOddClientKtorClient"))
         *     }
         * }
         * ```
         */
        disableLinkingGradleSrcDirs: Boolean = false,
        block: Action<KtorClientServiceExtension>,
    ) {
        if (disableLinkingGradleSrcDirs) {
            disableSettingGradleSrcDirsFor.add(name)
        }
        services.create(name, block)
    }
}
