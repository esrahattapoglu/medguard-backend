package com.medguard.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    // YENİ: bozuk/süresi dolmuş token'ları kısaca loglamak için
    private static final Logger log = LoggerFactory.getLogger(JwtAuthFilter.class);

    @Autowired
    private JwtService jwtService;

    @Autowired
    private UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        // 1. Header'dan token al
        String authHeader = request.getHeader("Authorization");

        // Token yoksa veya "Bearer " ile başlamıyorsa geç
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // 2. "Bearer " kısmını at, sadece token'ı al
        String token = authHeader.substring(7);

        // YENİ: süresi dolmuş, bozuk token veya silinmiş kullanıcı burada hata fırlatıyordu.
        // Artık yakalıyoruz: kullanıcı "giriş yapmamış" sayılır, Spring 401 döner,
        // frontend de kullanıcıyı login sayfasına yollar.
        try {
            // 3. Token'dan email çıkar
            String email = jwtService.extractUsername(token);

            // 4. Email var ve henüz authentication yapılmamışsa
            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {

                // 5. Veritabanından kullanıcıyı çek
                UserDetails userDetails = userDetailsService.loadUserByUsername(email);

                // 6. Hesap aktif mi ve token geçerli mi?
                // DEĞİŞTİ: isEnabled() kontrolü eklendi. Onay bekleyen veya reddedilen hesap,
                // elinde eski bir token olsa bile sisteme giremez.
                if (userDetails.isEnabled() && jwtService.isTokenValid(token, userDetails)) {

                    // 7. Spring Security'ye "bu kullanıcı giriş yaptı" de
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource().buildDetails(request)
                    );

                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            log.warn("Invalid or expired token: {}", e.getMessage());
        }

        // 8. Bir sonraki filtreye geç
        filterChain.doFilter(request, response);
    }
}