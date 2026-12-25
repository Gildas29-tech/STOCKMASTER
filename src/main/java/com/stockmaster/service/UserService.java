package com.stockmaster.service;

import com.stockmaster.model.User;
import com.stockmaster.model.Role;
import com.stockmaster.model.AuditAction;
import com.stockmaster.repository.UserRepository;
import com.stockmaster.repository.RoleRepository;
import com.stockmaster.security.PasswordUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Service pour la gestion des utilisateurs.
 */
public class UserService extends BaseService<User, Long, UserRepository> {

    private static final Logger logger = LoggerFactory.getLogger(UserService.class);

    private final RoleRepository roleRepository;
    private final AuditLogService auditLogService;

    public UserService(UserRepository userRepository, RoleRepository roleRepository, AuditLogService auditLogService) {
        super(userRepository);
        this.roleRepository = roleRepository;
        this.auditLogService = auditLogService;
    }

    public Optional<User> authenticate(String username, String password) {
        Optional<User> userOpt = repository.findByUsername(username);
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            if (!user.isActive()) {
                logger.warn("Tentative de connexion pour un compte inactif : {}", username);
                auditLogService.log(username, AuditAction.LOGIN_FAILED, "Compte inactif");
                return Optional.empty();
            }
            if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(LocalDateTime.now())) {
                logger.warn("Compte verrouillé : {}", username);
                auditLogService.log(username, AuditAction.LOGIN_FAILED, "Compte verrouillé");
                return Optional.empty();
            }
            if (PasswordUtil.checkPassword(password, user.getPasswordHash())) {
                repository.updateLastLogin(user.getId());
                auditLogService.log(user, AuditAction.LOGIN, "Connexion réussie");
                return Optional.of(user);
            } else {
                repository.incrementFailedLoginAttempts(username);
                auditLogService.log(username, AuditAction.LOGIN_FAILED, "Mot de passe incorrect");
            }
        }
        return Optional.empty();
    }

    public User createUser(String username, String email, String password, String fullName, List<String> roleNames) {
        if (repository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Ce nom d'utilisateur existe déjà");
        }
        if (repository.findByEmail(email).isPresent()) {
            throw new IllegalArgumentException("Cet email existe déjà");
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPasswordHash(PasswordUtil.hashPassword(password));
        user.setFullName(fullName);
        user.setActive(true);

        if (roleNames != null) {
            for (String roleName : roleNames) {
                roleRepository.findByName(roleName).ifPresent(user::addRole);
            }
        }

        User saved = save(user);
        auditLogService.log(saved, AuditAction.CREATE, "Utilisateur créé");
        return saved;
    }

    public User updateUser(User user, String email, String fullName, List<String> roleNames) {
        user.setEmail(email);
        user.setFullName(fullName);

        // Mettre à jour les rôles
        user.getRoles().clear();
        if (roleNames != null) {
            for (String roleName : roleNames) {
                roleRepository.findByName(roleName).ifPresent(user::addRole);
            }
        }

        User saved = save(user);
        auditLogService.log(saved, AuditAction.UPDATE, "Utilisateur modifié");
        return saved;
    }

    public void changePassword(User user, String oldPassword, String newPassword) {
        if (!PasswordUtil.checkPassword(oldPassword, user.getPasswordHash())) {
            throw new IllegalArgumentException("Ancien mot de passe incorrect");
        }
        user.setPasswordHash(PasswordUtil.hashPassword(newPassword));
        save(user);
        auditLogService.log(user, AuditAction.UPDATE, "Mot de passe changé");
    }

    public void resetPassword(User user, String newPassword) {
        user.setPasswordHash(PasswordUtil.hashPassword(newPassword));
        user.setFailedLoginAttempts(0);
        user.setLockedUntil(null);
        save(user);
        auditLogService.log(user, AuditAction.UPDATE, "Mot de passe réinitialisé par admin");
    }

    public void deactivateUser(User user) {
        user.setActive(false);
        save(user);
        auditLogService.log(user, AuditAction.UPDATE, "Utilisateur désactivé");
    }

    public void activateUser(User user) {
        user.setActive(true);
        save(user);
        auditLogService.log(user, AuditAction.UPDATE, "Utilisateur activé");
    }

    public List<User> searchUsers(String query) {
        return repository.search(query);
    }

    public List<User> findUsersByRole(String roleName) {
        return repository.findByRole(roleName);
    }

    @Override
    protected Class<User> entityClass() {
        return User.class;
    }
}