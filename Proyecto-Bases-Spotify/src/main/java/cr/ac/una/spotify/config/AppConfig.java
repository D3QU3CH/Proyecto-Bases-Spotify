package cr.ac.una.spotify.config;

import cr.ac.una.spotify.domain.Usuario;
import cr.ac.una.spotify.domain.UsuarioFree;
import cr.ac.una.spotify.repository.UsuarioFreeRepository;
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
                // 🔥 PERMITIR ACCESO A RECURSOS ESTÁTICOS Y ENDPOINTS DE BÚSQUEDA
                .requestMatchers("/auth/**", "/css/**", "/js/**", "/images/**").permitAll()
                .requestMatchers("/cliente/playlists/buscar-canciones").permitAll() // ✅ Permitir búsqueda sin autenticación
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
            // 🔥 DESHABILITAR CSRF PARA ENDPOINTS DE BÚSQUEDA (opcional, pero ayuda)
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/cliente/playlists/buscar-canciones")
            );

        return http.build();
    }

    // 🔥 CONFIGURACIÓN CORS PARA PERMITIR CONEXIONES DESDE EL FRONTEND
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
            PasswordEncoder encoder) {
        return args -> {

            // Admin
            if (repo.findByCorreo("admin@spotify.com").isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNombre("Admin Spotify");
                admin.setCorreo("admin@spotify.com");
                admin.setContrasena(encoder.encode("admin1234"));
                admin.setTipoUsuario("ADMIN");
                admin.setFecha_registro(LocalDate.now());
                admin.setFecha_nacimiento(LocalDate.of(1990, 1, 1));
                repo.save(admin);
                System.out.println("✅ Admin creado:   admin@spotify.com / admin1234");
            }

            // Cliente Free de prueba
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

                System.out.println("✅ Cliente creado: cliente@spotify.com / cliente1234");
            }
            
            // Cliente Premium de prueba
            if (repo.findByCorreo("premium@spotify.com").isEmpty()) {
                Usuario premium = new Usuario();
                premium.setNombre("Usuario Premium");
                premium.setCorreo("premium@spotify.com");
                premium.setContrasena(encoder.encode("premium1234"));
                premium.setTipoUsuario("PREMIUM");
                premium.setFecha_registro(LocalDate.now());
                premium.setFecha_nacimiento(LocalDate.of(1995, 5, 20));
                repo.save(premium);
                System.out.println("✅ Premium creado: premium@spotify.com / premium1234");
            }
        };
    }
}