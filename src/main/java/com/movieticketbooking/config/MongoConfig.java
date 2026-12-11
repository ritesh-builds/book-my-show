ndpackage com.movieticketbooking.config;

import org.springframework.boot.autoconfigure.mongo.MongoClientSettingsBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Configures short MongoDB socket and server-selection timeouts so unreachable
 * local/cloud databases degrade cleanly instead of blocking requests for 30 seconds.
 */
@Configuration
public class MongoConfig {

    @Bean
    public MongoClientSettingsBuilderCustomizer mongoTimeoutCustomizer() {
        return builder -> builder
                .applyToClusterSettings(cluster ->
                        cluster.serverSelectionTimeout(1200, TimeUnit.MILLISECONDS))
                .applyToSocketSettings(socket -> socket
                        .connectTimeout(1200, TimeUnit.MILLISECONDS)
                        .readTimeout(2000, TimeUnit.MILLISECONDS));
    }
}
