package com.stockmaster.service;

import com.stockmaster.model.Role;
import com.stockmaster.model.Permission;
import com.stockmaster.repository.RoleRepository;
import com.stockmaster.repository.PermissionRepository;
import com.stockmaster.service.AuditLogService;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service pour la gestion des rôles.
 */
public class RoleService extends BaseService<Role, Long, RoleRepository> {

    private final PermissionRepository permissionRepository;
    private final AuditLogService auditLogService;

    public RoleService(RoleRepository roleRepository, PermissionRepository permissionRepository, AuditLogService auditLogService) {
        super(roleRepository);
        this.permissionRepository = permissionRepository;
        this.auditLogService = auditLogService;
    }

    public Role createRole(String name, String description, List<String> permissionNames) {
        if (repository.findByName(name).isPresent()) {
            throw new IllegalArgumentException("Ce rôle existe déjà");
        }

        Role role = new Role();
        role.setName(name);
        role.setDescription(description);

        if (permissionNames != null) {
            for (String permName : permissionNames) {
                permissionRepository.findByName(permName).ifPresent(role::addPermission);
            }
        }

        Role saved = save(role);
        auditLogService.log(saved, AuditLogService.getActionForCreate(), "Rôle créé");
        return saved;
    }

    public Role updateRole(Role role, String description, List<String> permissionNames) {
        role.setDescription(description);
        role.getPermissions().clear();

        if (permissionNames != null) {
            for (String permName : permissionNames) {
                permissionRepository.findByName(permName).ifPresent(role::addPermission);
            }
        }

        Role saved = save(role);
        auditLogService.log(saved, AuditLogService.getActionForUpdate(), "Rôle modifié");
        return saved;
    }

    public void assignPermissions(Role role, List<String> permissionNames) {
        role.getPermissions().clear();
        if (permissionNames != null) {
            for (String permName : permissionNames) {
                permissionRepository.findByName(permName).ifPresent(role::addPermission);
            }
        }
        save(role);
    }

    public List<Permission> getAllPermissions() {
        return permissionRepository.findAllOrdered();
    }

    public List<Permission> getPermissionsByResource(String resource) {
        return permissionRepository.findByResource(resource);
    }

    public List<Role> findAllWithPermissions() {
        return repository.findAllWithPermissions();
    }

    @Override
    protected Class<Role> entityClass() {
        return Role.class;
    }
}