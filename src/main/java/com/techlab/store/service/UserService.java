package com.techlab.store.service;


import java.time.LocalDateTime;
import java.time.LocalTime;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.techlab.store.dto.BanRequest;
import com.techlab.store.dto.RegisterRequest;
import com.techlab.store.dto.UserSummary;
import com.techlab.store.entity.User;
import com.techlab.store.enums.Role;
import com.techlab.store.enums.UserStatus;
import com.techlab.store.exceptions.ErrorCode;
import com.techlab.store.exceptions.CustomExceptions.AppError;
import com.techlab.store.exceptions.CustomExceptions.UserHasDeletedException;
import com.techlab.store.exceptions.CustomExceptions.UserNotFoundException;
import com.techlab.store.mapper.UserMapper;
import com.techlab.store.repository.UserRepository;
import com.techlab.store.specification.UserSpecifications;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor // <--- Genera el constructor automáticamente
public class UserService {

    private final PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;
    private final UserMapper userMapper;

    public User create(User user, MultipartFile file){
        log.info("User ingresado: {}", user);
        if (!file.isEmpty()) { handleImageUpload(user, file);}
        return user;
    }


    public String findUsernameByEmail(String email){
        String user = userRepository.findUsernameByEmail(email)
            .orElseThrow(() -> new RuntimeException("Username no encontrado"));
        return user;
    }

    public User create(RegisterRequest request){
        if (userRepository.existsByUsername(request.username())) {
            throw new AppError(ErrorCode.USERNAME_ALREADY_EXISTS);
            //throw new RuntimeException("El nombre de usuario ya está en uso");
        }
        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setImage(request.image());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setStatus(UserStatus.ACTIVE);
        user.setRole(Role.CLIENT); // Por defecto, todos los registros son Clientes

        log.info("✅ El usuario con id {} fue creado con exito...", user.getId());

        return  userRepository.save(user);
    }


    public User updateRole(User update){
        User user = getById(update.getId());
        user.setRole(update.getRole());
        return userRepository.save(user);
    }


    public User unbanUser(Long id){
        User user = getById(id);
        if( user.getStatus().equals(UserStatus.BANNED)
          && user.getBanExpiresAt() == null ){
            throw new RuntimeException("Nose puede deshacer Baneo Permanente");
        }
        user.setStatus(UserStatus.ACTIVE);
        user.setBanExpiresAt(null);
        return userRepository.save(user);
    }

    public User banUser(Long id, BanRequest request) {
        User user = getById(id);

        LocalDateTime currenTime = LocalDateTime.now();

        user.setStatus(UserStatus.BANNED);
        user.setBannedAt(currenTime);
        user.setBanReason(request.banReason());

        if (Boolean.TRUE.equals(request.isPermanent()) ||
            Integer.valueOf(-1).equals(request.banDays()))
        {
            user.setBanExpiresAt(null); // Ban Permanente
        } else {
            user.setBanExpiresAt(currenTime.plusDays(request.banDays()));
        }

        return userRepository.save(user);
    }




    public User getById(Long id){
        User user = userRepository.findById(id)
            .orElseThrow( () -> new UserNotFoundException(id));
        return user;
    }

    public User findByUsername(String name) {
        User user =  userRepository.findByUsername(name)
                .orElseThrow(() -> new UserNotFoundException("user no encontrado"));
        return user;
    }

    private boolean isDeleted(Long id) {
        User user = getById(id);
        return user.getStatus().equals(UserStatus.DELETED);
    }

    @Transactional
    private void deleteById(Long id) {
        User user = getById(id);
        user.setStatus(UserStatus.DELETED);
    }


    @Transactional
    public User updateById(Long id, User dataToEdit) {
        User user = getById(id);
        userMapper.updateFromEntity(dataToEdit, user);
        return user;
    }


    @Transactional
    public String uploadImage(Long id, MultipartFile file) {
        User user =  getById(id);
        if (file.isEmpty()) {
            throw new IllegalArgumentException("El archivo está vacío");
        }
        return handleImageUpload(user, file);
    }


    public void handleRemoveImage(String imageUrl){
        fileStorageService.deleteFile(imageUrl);
    }

    @Transactional
    public String handleImageUpload(User user, MultipartFile file) {
       String finalUrl = fileStorageService.storeFile(file, user.getId());
       // elimina si existe imagen.
       if (!(user.getImage() == null) && !(user.getImage().isEmpty()) ) {
           handleRemoveImage(user.getImage());
       }
       user.setImage(finalUrl);

       log.info("✅ La imagen del usuario con id {} fue actualizada con exito...", user.getId());

       return finalUrl;
    }



    public Page<User> filter(
            String query, // search by keyword
            String type,  // (opcional) type query
            String username,
            String email,
            String clientname,
            Pageable pageable
    ) {
        // Iniciamos con una especificación base: solo usuarios no eliminados
        Specification<User> spec = Specification.allOf(
            UserSpecifications.isNotDeleted(),
            UserSpecifications.searchBy(query, type),
            UserSpecifications.hasUsername(username),
            UserSpecifications.hasEmail(email),
            UserSpecifications.hasClientName(clientname)
        );
        // findAll maneja automáticamente si la spec es null o compuesta
        return userRepository.findAll(spec, pageable);
    }


    @Transactional
    public User updateStatusById(Long id, UserStatus status){
        log.info("🔔 actualizando status de usuario con ID {}...", id);
        User user = getById(id);

        if(isDeleted(id)){ throw new UserHasDeletedException(id) ;}

        if(status.equals(UserStatus.DELETED)){ deleteById(id); }

        user.setStatus(status);
        return user;
    }


    public void changeEmail(String username, String password, String newEmail) {
        // 1. Buscar usuario (Datos)
        User user = findByUsername(username);
        // 2. Validar contraseña antigua (Negocio/Seguridad)
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Contraseña es incorrecta");
        }
        if (userRepository.existsByEmail(newEmail)){
            throw new RuntimeException("el email " + newEmail + " no esta disponible");
        }

        user.setEmail(newEmail);

        log.info("✅ El mail del usuario con id {} fue actualizada con exito...", user.getId());
        userRepository.save(user);
    }



    public void changePassword(String username, String oldPassword, String newPassword) {
        // 1. Buscar usuario (Datos)
        User user = findByUsername(username);
        // 2. Validar contraseña antigua (Negocio/Seguridad)
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BadCredentialsException("Contraseña actual incorrecta");
        }
        // 3. Encriptar y guardar (Datos)
        user.setPassword(passwordEncoder.encode(newPassword));

        log.info("✅ La contrasena del usuario con id {} fue actualizada con exito...", user.getId());
        userRepository.save(user);
    }


    public UserSummary getMeSummary(Authentication authentication) {
        User user = findByUsername(authentication.getName());
        return userMapper.toUserSummary(user);
    }


}
