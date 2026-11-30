package ma.enset.orders.gateway_service;
import org.springframework.context.annotation.*;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.config.Customizer;
@Configuration public class SecurityConfig {
 @Bean SecurityWebFilterChain chain(ServerHttpSecurity http){return http.csrf(ServerHttpSecurity.CsrfSpec::disable).authorizeExchange(a->a.pathMatchers("/actuator/health").permitAll().anyExchange().authenticated()).oauth2ResourceServer(o->o.jwt(Customizer.withDefaults())).build();}
}