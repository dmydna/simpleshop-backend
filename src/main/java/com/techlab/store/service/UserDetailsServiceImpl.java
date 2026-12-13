package com.techlab.store.service;

import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.techlab.store.entity.User;
import com.techlab.store.repository.UserRepository;
import com.techlab.store.enums.UserStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("⚠️ Usuario no encontrado: " + username));

        log.info("🔔 Verificando usuario con id {} antes de logear...", user.getId());

        // Usuario eliminado -> DisabledException
        if (UserStatus.DELETED.equals(user.getStatus())) {
            throw new DisabledException("⚠️ Usuario eliminado: " + username);
        }

        // Usuario baneado -> LockedException
        if (UserStatus.BANNED.equals(user.getStatus())) {
            if (user.getBanExpiresAt() == null) {
                throw new LockedException("⚠️ Usuario baneado permanentemente: " + username);
            }

            if (user.getBanExpiresAt().isBefore(LocalDateTime.now())) {
                unbanUser(user);
            } else {
                throw new LockedException("⚠️ Usuario baneado temporalmente hasta: " + user.getBanExpiresAt());
            }
        }

        return org.springframework.security.core.userdetails.User.builder()
                .username(user.getUsername())
                .password(user.getPassword())
                .authorities(user.getRole().name()) // Asegúrate de incluir "ROLE_" si usas hasRole(...)
                .build();
    }

    // HACK: no puedo usar userService (por problemas de dependencia circular)
    public User unbanUser(User user) {
        if (user.getStatus().equals(UserStatus.BANNED)
                && user.getBanExpiresAt() != null) {
            throw new RuntimeException("Nose pude deshacer Baneo Permanente");
        }
        user.setStatus(UserStatus.ACTIVE);
        user.setBanExpiresAt(null);
        log.info("🔔 El usuario con id {}, fue desbaneado con exito.", user.getId());
        return userRepository.save(user);
    }

}
