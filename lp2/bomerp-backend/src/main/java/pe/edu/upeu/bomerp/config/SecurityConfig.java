package pe.edu.upeu.bomerp.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationFilter;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.http.HttpMethod;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Value("${bomerp.cors.allowed-origins:http://localhost:4200,http://localhost:5173,http://localhost:5174}")
    private String allowedOrigins;

    @Value("${bomerp.movil.origen:}")
    private String movilOrigen;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaimAsMap("realm_access");
            Object roles = realmAccess == null ? null : realmAccess.get("roles");
            if (!(roles instanceof Collection<?> lista)) {
                return List.<GrantedAuthority>of();
            }
            return lista.stream()
                    .map(rol -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + rol))
                    .toList();
        });
        return converter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
                                                     JwtAuthenticationConverter jwtAuthenticationConverter) throws Exception {
        http
                .cors(cors -> {})
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        .requestMatchers("/.well-known/jwks.json").permitAll()
                        .requestMatchers("/actuator/**", "/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/v1/asistencias/mi").hasRole("ESTUDIANTE")
                        .requestMatchers(HttpMethod.GET, "/api/v1/asistencias/mias").hasRole("ESTUDIANTE")
                        .requestMatchers(HttpMethod.GET, "/api/v1/practicas/mi-actual").hasRole("ESTUDIANTE")
                        .requestMatchers(HttpMethod.GET, "/api/v1/justificaciones/mias").hasRole("ESTUDIANTE")
                        .requestMatchers(HttpMethod.POST, "/api/v1/justificaciones").hasRole("ESTUDIANTE")
                        .requestMatchers(HttpMethod.GET, "/api/v1/justificaciones").hasAnyRole("DOCENTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/justificaciones/*/aceptar", "/api/v1/justificaciones/*/rechazar").hasAnyRole("DOCENTE", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/asistencias/pendientes", "/api/v1/asistencias/reporte").hasAnyRole("DOCENTE", "ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/v1/asistencias/*/aprobar", "/api/v1/asistencias/*/rechazar").hasAnyRole("DOCENTE", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/asistencias/*/foto").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/asistencias").hasAnyRole("DOCENTE", "ADMIN")
                        .requestMatchers("/api/v1/asistencias", "/api/v1/asistencias/**").hasRole("ADMIN")
                        
.requestMatchers(HttpMethod.GET, "/api/v1/carreras/**").authenticated()
.requestMatchers(HttpMethod.POST, "/api/v1/carreras/**").hasRole("ADMIN")
.requestMatchers(HttpMethod.PUT, "/api/v1/carreras/**").hasRole("ADMIN")
.requestMatchers(HttpMethod.DELETE, "/api/v1/carreras/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/v1/estudiantes/sync").hasAnyRole("ESTUDIANTE", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/estudiantes/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/v1/estudiantes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/v1/estudiantes/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/v1/estudiantes/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.POST, "/api/v1/docentes/sync").hasAnyRole("DOCENTE", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/docentes/**").authenticated()
                        .requestMatchers("/api/v1/docentes/**").hasRole("ADMIN")

                        .requestMatchers("/api/v1/estudiante/**").hasRole("ESTUDIANTE")
                        .requestMatchers("/api/v1/docente/**").hasAnyRole("DOCENTE", "ADMIN")
                        .requestMatchers("/api/v1/archivos/**").authenticated()

                        .requestMatchers(HttpMethod.GET, "/api/v1/empresas/**").authenticated()
                        .requestMatchers("/api/v1/empresas/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/practicas/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/v1/convenios/**").authenticated()
                        .requestMatchers("/api/v1/convenios/**").hasAnyRole("ADMIN", "COORDINADOR")
                        .requestMatchers(HttpMethod.GET, "/api/v1/expedientes/**").authenticated()
                        .requestMatchers("/api/v1/expedientes/**").hasAnyRole("DOCENTE", "COORDINADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/evaluaciones/**").authenticated()
                        .requestMatchers("/api/v1/evaluaciones/**").hasAnyRole("DOCENTE", "COORDINADOR", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/v1/convocatorias/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/v1/convocatorias/*/postulaciones").hasRole("ESTUDIANTE")
                        .requestMatchers("/api/v1/convocatorias/**").hasAnyRole("ADMIN", "COORDINADOR", "EMPRESA")
                        .requestMatchers(HttpMethod.GET, "/api/v1/seguimientos/**", "/api/v1/tipos-documento/**").authenticated()
                        .requestMatchers("/api/v1/seguimientos/**", "/api/v1/tipos-documento/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/documentos/pdf/**").authenticated()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter)))
                .addFilterAfter(new OncePerRequestFilter() {
                    @Override
                    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
                            throws ServletException, IOException {
                        var authentication = SecurityContextHolder.getContext().getAuthentication();
                        boolean estudiante = authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ESTUDIANTE"));
                        boolean admin = authentication != null && authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
                        String uri = request.getRequestURI();
                        String base = request.getContextPath() + "/api/v1/asistencias";
                        String baseJust = request.getContextPath() + "/api/v1/justificaciones";
                        String basePract = request.getContextPath() + "/api/v1/practicas";
                        boolean permitidoEstudiante =
                                ("POST".equals(request.getMethod()) && (base + "/mi").equals(uri)) ||
                                ("GET".equals(request.getMethod()) && (base + "/mias").equals(uri)) ||
                                ("GET".equals(request.getMethod()) && uri.matches(base + "/\\d+/foto")) ||
                                ("GET".equals(request.getMethod()) && (basePract + "/mi-actual").equals(uri)) ||
                                ("GET".equals(request.getMethod()) && (baseJust + "/mias").equals(uri)) ||
                                ("POST".equals(request.getMethod()) && baseJust.equals(uri)) ||
                                ("POST".equals(request.getMethod()) && (request.getContextPath() + "/api/v1/estudiantes/sync").equals(uri)) ||
                                uri.startsWith(request.getContextPath() + "/api/v1/estudiante/") ||
                                ("GET".equals(request.getMethod()) && uri.startsWith(request.getContextPath() + "/api/v1/archivos/")) ||
                                uri.startsWith(request.getContextPath() + "/api/v1/documentos/pdf/") ||
                                ("GET".equals(request.getMethod()) && uri.startsWith(request.getContextPath() + "/api/v1/convocatorias")) ||
                                ("POST".equals(request.getMethod()) && uri.matches(request.getContextPath() + "/api/v1/convocatorias/\\d+/postulaciones"));
                        if (estudiante && !admin && uri.startsWith(request.getContextPath() + "/api/") && !permitidoEstudiante) {
                            response.sendError(HttpServletResponse.SC_FORBIDDEN);
                            return;
                        }
                        chain.doFilter(request, response);
                    }
                }, BearerTokenAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        java.util.List<String> origins = new java.util.ArrayList<>();
        if (allowedOrigins != null && !allowedOrigins.isBlank()) {
            for (String o : allowedOrigins.split(",")) {
                if (!o.trim().isEmpty()) origins.add(o.trim());
            }
        }
        if (movilOrigen != null && !movilOrigen.isBlank() && !origins.contains(movilOrigen.trim())) {
            origins.add(movilOrigen.trim());
        }
        if (origins.isEmpty()) {
            origins.add("http://localhost:4200");
        }
        config.setAllowedOriginPatterns(java.util.List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Trace-Id", "X-Trace-ID"));
        config.setExposedHeaders(List.of("X-Trace-Id", "X-Trace-ID"));

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}

