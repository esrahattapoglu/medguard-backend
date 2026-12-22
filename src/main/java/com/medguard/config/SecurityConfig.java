package com.medguard.config;

import com.medguard.security.JwtAuthFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthFilter jwtAuthFilter;

    @Autowired
    private UserDetailsService userDetailsService;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());
        return provider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity httpSecurity) throws Exception {
        return httpSecurity
                .cors(Customizer.withDefaults())
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> {
                    // YENİ: Spring'in kendi hata sayfası (/error) herkese açık.
                    // Yoksa "yetkin yok" (403) cevabı bu sayfaya yönlenirken token kayboluyor
                    // ve kullanıcı yanlışlıkla "giriş yapmamışsın" (401) alıp dışarı atılıyordu.
                    auth.requestMatchers("/error").permitAll();

                    auth.requestMatchers("/auth/register").permitAll();
                    auth.requestMatchers("/auth/login").permitAll();

                    // YENİ: admin işlemleri (doktor onayı vb.) sadece ADMIN
                    auth.requestMatchers("/admin/**").hasAuthority("ADMIN");

                    auth.requestMatchers(org.springframework.http.HttpMethod.POST, "/drugs").hasAuthority("ADMIN");
                    auth.requestMatchers(org.springframework.http.HttpMethod.PATCH, "/drugs/**").hasAuthority("ADMIN");
                    auth.requestMatchers(org.springframework.http.HttpMethod.DELETE, "/drugs/**").hasAuthority("ADMIN");

                    auth.requestMatchers(org.springframework.http.HttpMethod.POST, "/active-ingredients").hasAuthority("ADMIN");
                    auth.requestMatchers(org.springframework.http.HttpMethod.DELETE, "/active-ingredients/**").hasAuthority("ADMIN");

                    auth.requestMatchers(org.springframework.http.HttpMethod.POST, "/diseases").hasAuthority("ADMIN");
                    auth.requestMatchers(org.springframework.http.HttpMethod.DELETE, "/diseases/**").hasAuthority("ADMIN");

                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/prescriptions/my").hasAnyAuthority("PATIENT", "DOCTOR", "ADMIN");
                    auth.requestMatchers("/prescriptions/**").hasAnyAuthority("ADMIN", "DOCTOR");
                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/patients/me").hasAnyAuthority("PATIENT", "DOCTOR", "ADMIN");
                    // YENİ: hastanın kendi profilini düzenlemesi sadece PATIENT
                    // (GET /patients/me bir üstteki kuralla giriş yapan herkese açık kalıyor)
                    auth.requestMatchers("/patients/me/**").hasAuthority("PATIENT");
                    // YENİ: hasta silmek sadece ADMIN
                    auth.requestMatchers(org.springframework.http.HttpMethod.DELETE, "/patients/**").hasAuthority("ADMIN");
                    auth.requestMatchers("/patients/**").hasAnyAuthority("ADMIN", "DOCTOR");
                    auth.requestMatchers("/appointments/**").hasAnyAuthority("ADMIN", "DOCTOR");
                    // YENİ: doktor profili oluşturmak sadece ADMIN (kayıt zaten otomatik oluşturuyor)
                    auth.requestMatchers(org.springframework.http.HttpMethod.POST, "/doctors").hasAuthority("ADMIN");
                    auth.requestMatchers("/doctors/**").hasAnyAuthority("ADMIN", "DOCTOR");
                    auth.requestMatchers("/reports/**").hasAnyAuthority("ADMIN", "DOCTOR");

                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/drugs").authenticated();
                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/drugs/**").authenticated();
                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/active-ingredients").authenticated();
                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/diseases").authenticated();

                    auth.requestMatchers(org.springframework.http.HttpMethod.POST, "/herbals").hasAuthority("ADMIN");
                    auth.requestMatchers(org.springframework.http.HttpMethod.DELETE, "/herbals/**").hasAuthority("ADMIN");
                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/herbals").authenticated();
                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/herbals/**").authenticated();

                    auth.requestMatchers(org.springframework.http.HttpMethod.POST, "/cyp450").hasAuthority("ADMIN");
                    auth.requestMatchers(org.springframework.http.HttpMethod.DELETE, "/cyp450/**").hasAuthority("ADMIN");
                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/cyp450").authenticated();
                    auth.requestMatchers(org.springframework.http.HttpMethod.GET, "/cyp450/**").authenticated();

                    auth.anyRequest().authenticated();
                })
                // YENİ: giriş yapmamış (veya token'ı süresi dolmuş) kullanıcıya 403 yerine 401 dön.
                // Böylece frontend "oturum bitti" diye anlayıp login sayfasına yollar.
                // Giriş yapmış ama yetkisi olmayan kullanıcı yine 403 alır.
                .exceptionHandling(exceptions -> exceptions
                        .authenticationEntryPoint(new HttpStatusEntryPoint(org.springframework.http.HttpStatus.UNAUTHORIZED)))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }
}