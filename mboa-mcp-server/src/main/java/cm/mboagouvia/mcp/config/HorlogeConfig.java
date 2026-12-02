package cm.mboagouvia.mcp.config;

import java.time.Clock;
import java.time.ZoneId;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Horloge à l'heure du Cameroun, injectable : en test, on fige la date pour vérifier les échéances. */
@Configuration
public class HorlogeConfig {

    @Bean
    Clock horloge() {
        return Clock.system(ZoneId.of("Africa/Douala"));
    }
}
