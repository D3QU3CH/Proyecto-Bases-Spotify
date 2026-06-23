package cr.ac.una.spotify.config;

import cr.ac.una.spotify.domain.Suscripcion;
import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.domain.UsuarioPremium;
import cr.ac.una.spotify.repository.SuscripcionRepository;
import cr.ac.una.spotify.repository.UsuarioFreeRepository;
import cr.ac.una.spotify.repository.UsuarioPremiumRepository;
import cr.ac.una.spotify.repository.UsuarioRepository;
import java.time.LocalDate;
import java.util.List;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
@EnableWebSecurity
public class AppConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(UsuarioRepository repo) {
        return correo -> {
            Usuario u = repo.findByCorreo(correo)
                    .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado: " + correo));

            String rol = "ROLE_" + u.getTipoUsuario().toUpperCase();

            return new User(u.getCorreo(), u.getContrasena(),
                    List.of(new SimpleGrantedAuthority(rol)));
        };
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/cliente/playlists/buscar-canciones").permitAll()
                .requestMatchers("/cliente/audio").permitAll()
                .requestMatchers("/cliente/playlists/**").hasAnyRole("FREE", "PREMIUM")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/cliente/**").hasAnyRole("FREE", "PREMIUM")
                .anyRequest().authenticated()
                )
                .formLogin(form -> form
                .loginPage("/auth/login")
                .defaultSuccessUrl("/auth/", true)
                .failureUrl("/auth/login?error")
                .permitAll()
                )
                .logout(logout -> logout
                .logoutUrl("/auth/logout")
                .logoutSuccessUrl("/auth/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
                )
                .exceptionHandling(ex -> ex
                .accessDeniedPage("/auth/login")
                )
                .csrf(csrf -> csrf
                .ignoringRequestMatchers("/cliente/playlists/buscar-canciones")
                .ignoringRequestMatchers("/cliente/audio")
                .ignoringRequestMatchers("/cliente/reproduccion/**")
                .ignoringRequestMatchers("/cliente/saltar")
                );

        return http.build();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:5001")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }

    @Bean
    public CommandLineRunner initDatos(UsuarioRepository repo,
            UsuarioFreeRepository freeRepo,
            UsuarioPremiumRepository premiumRepo,
            SuscripcionRepository suscripcionRepo,
            PasswordEncoder encoder) {
        return args -> {

            // 1. ADMIN
            if (repo.findByCorreo("admin@spotify.com").isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNombre("Admin Spotify");
                admin.setCorreo("admin@spotify.com");
                admin.setContrasena(encoder.encode("admin1234"));
                admin.setTipoUsuario("ADMIN");
                admin.setFecha_registro(LocalDate.now());
                admin.setFecha_nacimiento(LocalDate.of(1990, 1, 1));
                repo.save(admin);
            }

            // 2. FREE
            if (repo.findByCorreo("cliente@spotify.com").isEmpty()) {
                Usuario cliente = new Usuario();
                cliente.setNombre("Cliente Prueba");
                cliente.setCorreo("cliente@spotify.com");
                cliente.setContrasena(encoder.encode("cliente1234"));
                cliente.setTipoUsuario("FREE");
                cliente.setFecha_registro(LocalDate.now());
                cliente.setFecha_nacimiento(LocalDate.of(2000, 6, 15));
                repo.save(cliente);

                UsuarioFree free = new UsuarioFree();
                free.setUsuario(cliente);
                free.setCantidadDeSaltos(6);
                freeRepo.save(free);
            }

            // 3. PREMIUM
            if (repo.findByCorreo("premium@spotify.com").isEmpty()) {
                Usuario premium = new Usuario();
                premium.setNombre("Usuario Premium");
                premium.setCorreo("premium@spotify.com");
                premium.setContrasena(encoder.encode("premium1234"));
                premium.setTipoUsuario("PREMIUM");
                premium.setFecha_registro(LocalDate.now());
                premium.setFecha_nacimiento(LocalDate.of(1995, 5, 20));
                repo.save(premium);

                Suscripcion suscripcion = suscripcionRepo.findById(1).orElse(null);
                UsuarioPremium up = new UsuarioPremium();
                up.setUsuario(premium);
                up.setSuscripcion(suscripcion);
                up.setFechaInicio(LocalDate.now());
                up.setFechaFin(LocalDate.now().plusMonths(suscripcion.getDuracionMeses()));
                premiumRepo.save(up);
            }

            // 4. FREE
            if (repo.findByCorreo("ana.gomez@spotify.com").isEmpty()) {
                Usuario u = new Usuario();
                u.setNombre("Ana Gómez");
                u.setCorreo("ana.gomez@spotify.com");
                u.setContrasena(encoder.encode("ana1234"));
                u.setTipoUsuario("FREE");
                u.setFecha_registro(LocalDate.now());
                u.setFecha_nacimiento(LocalDate.of(2001, 3, 22));
                repo.save(u);

                UsuarioFree uf = new UsuarioFree();
                uf.setUsuario(u);
                uf.setCantidadDeSaltos(6);
                freeRepo.save(uf);
            }

            // 5. PREMIUM
            if (repo.findByCorreo("carlos.mora@spotify.com").isEmpty()) {
                Usuario u = new Usuario();
                u.setNombre("Carlos Mora");
                u.setCorreo("carlos.mora@spotify.com");
                u.setContrasena(encoder.encode("carlos1234"));
                u.setTipoUsuario("PREMIUM");
                u.setFecha_registro(LocalDate.now());
                u.setFecha_nacimiento(LocalDate.of(1993, 7, 10));
                repo.save(u);

                Suscripcion suscripcion = suscripcionRepo.findById(2).orElse(null);
                UsuarioPremium up = new UsuarioPremium();
                up.setUsuario(u);
                up.setSuscripcion(suscripcion);
                up.setFechaInicio(LocalDate.now());
                up.setFechaFin(LocalDate.now().plusMonths(suscripcion.getDuracionMeses()));
                premiumRepo.save(up);
            }

            // 6. FREE
            if (repo.findByCorreo("lucia.vargas@spotify.com").isEmpty()) {
                Usuario u = new Usuario();
                u.setNombre("Lucía Vargas");
                u.setCorreo("lucia.vargas@spotify.com");
                u.setContrasena(encoder.encode("lucia1234"));
                u.setTipoUsuario("FREE");
                u.setFecha_registro(LocalDate.now());
                u.setFecha_nacimiento(LocalDate.of(1999, 11, 5));
                repo.save(u);

                UsuarioFree uf = new UsuarioFree();
                uf.setUsuario(u);
                uf.setCantidadDeSaltos(6);
                freeRepo.save(uf);
            }

            // 7. PREMIUM
            if (repo.findByCorreo("diego.ramirez@spotify.com").isEmpty()) {
                Usuario u = new Usuario();
                u.setNombre("Diego Ramírez");
                u.setCorreo("diego.ramirez@spotify.com");
                u.setContrasena(encoder.encode("diego1234"));
                u.setTipoUsuario("PREMIUM");
                u.setFecha_registro(LocalDate.now());
                u.setFecha_nacimiento(LocalDate.of(1988, 4, 18));
                repo.save(u);

                Suscripcion suscripcion = suscripcionRepo.findById(1).orElse(null);
                UsuarioPremium up = new UsuarioPremium();
                up.setUsuario(u);
                up.setSuscripcion(suscripcion);
                up.setFechaInicio(LocalDate.now());
                up.setFechaFin(LocalDate.now().plusMonths(suscripcion.getDuracionMeses()));
                premiumRepo.save(up);
            }
        };
    }
}
