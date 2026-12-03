package com.medguard.entity;

import com.medguard.enums.AccountStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users", schema = "medguard")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
@EqualsAndHashCode(of = "id")
public class User implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @NotBlank
    @NotEmpty
    @Email
    @Size(max = 100)
    @Column(unique = true)
    private String email;

    @NotNull
    @NotBlank
    @NotEmpty
    @Size(max = 255)
    private String password;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_role",
            schema = "medguard",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    @ToString.Exclude
    private Set<Role> roles = new HashSet<>();

    // YENİ: hesabın durumu. Yeni hesaplar varsayılan olarak ACTIVE.
    // Bu sütun eklenmeden önce oluşan hesaplarda değer boş (null) gelir; onlar da ACTIVE sayılır.
    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    // DEĞİŞTİ: sadece aktif hesaplar (veya durumu boş olan eski hesaplar) kullanılabilir
    @Override public boolean isEnabled() { return status == null || status == AccountStatus.ACTIVE; }
    @Override public boolean isCredentialsNonExpired() { return true; }
}