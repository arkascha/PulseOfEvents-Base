package org.rustygnome.pulse.base.spring

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.module.kotlin.KotlinModule
import okhttp3.OkHttpClient
import org.rustygnome.pulse.base.core.config.PlaceholderResolver
import org.rustygnome.pulse.base.core.config.PulseConfigParser
import org.rustygnome.pulse.base.core.network.GitHubPulseClient
import org.rustygnome.pulse.base.core.network.WebSocketPulseEventSource
import org.rustygnome.pulse.base.core.plugin.FileSystemPulseStorage
import org.rustygnome.pulse.base.core.plugin.PulsePackageBuilder
import org.rustygnome.pulse.base.core.plugin.PulsePluginManager
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.nio.file.Paths

@Configuration
@EnableConfigurationProperties(PulseBaseProperties::class)
class PulseBaseAutoConfiguration {
    @Bean
    @ConditionalOnMissingBean
    fun pulseObjectMapper(): ObjectMapper = ObjectMapper().registerModule(KotlinModule.Builder().build())

    @Bean
    @ConditionalOnMissingBean
    fun pulseConfigParser(objectMapper: ObjectMapper): PulseConfigParser = PulseConfigParser(objectMapper)

    @Bean
    @ConditionalOnMissingBean
    fun placeholderResolver(): PlaceholderResolver = PlaceholderResolver()

    @Bean
    @ConditionalOnMissingBean
    fun okHttpClient(): OkHttpClient = OkHttpClient()

    @Bean
    @ConditionalOnMissingBean
    fun pulseStorage(properties: PulseBaseProperties): FileSystemPulseStorage =
        FileSystemPulseStorage(Paths.get(properties.storageRoot))

    @Bean
    @ConditionalOnMissingBean
    fun pulsePluginManager(
        storage: FileSystemPulseStorage,
        parser: PulseConfigParser
    ): PulsePluginManager = PulsePluginManager(storage, parser)

    @Bean
    @ConditionalOnMissingBean
    fun pulsePackageBuilder(parser: PulseConfigParser): PulsePackageBuilder = PulsePackageBuilder(parser)

    @Bean
    @ConditionalOnMissingBean
    fun gitHubPulseClient(properties: PulseBaseProperties, okHttpClient: OkHttpClient): GitHubPulseClient =
        GitHubPulseClient(
            owner = properties.github.owner,
            repository = properties.github.repository,
            userAgent = properties.github.userAgent,
            httpClient = okHttpClient
        )

    @Bean
    @ConditionalOnMissingBean
    fun webSocketPulseEventSource(okHttpClient: OkHttpClient): WebSocketPulseEventSource =
        WebSocketPulseEventSource(okHttpClient)
}
