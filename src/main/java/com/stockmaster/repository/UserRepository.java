package com.stockmaster.repository;

import com.stockmaster.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Optional;

/**
 * Repository pour la gestion des utilisateurs.
 */
public class UserRepository extends BaseRepository<User, Long> {

    public UserRepository(SessionFactory sessionFactory) {
        super(sessionFactory, User.class);
    }

    public Optional<User> findByUsername(String username) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from User where username = :username and deleted = false", User.class)
                        .setParameter("username", username)
                        .uniqueResultOptional()
        );
    }

    public Optional<User> findByEmail(String email) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from User where email = :email and deleted = false", User.class)
                        .setParameter("email", email)
                        .uniqueResultOptional()
        );
    }

    public List<User> findByRole(String roleName) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "select distinct u from User u join u.roles r where r.name = :roleName and u.deleted = false", User.class)
                        .setParameter("roleName", roleName)
                        .list()
        );
    }

    public List<User> findActiveUsers() {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from User where active = true and deleted = false order by fullName", User.class)
                        .list()
        );
    }

    public void updateLastLogin(Long userId) {
        executeInTransaction(session -> {
            User user = session.get(User.class, userId);
            if (user != null) {
                user.setLastLogin(java.time.LocalDateTime.now());
                user.setFailedLoginAttempts(0);
                user.setLockedUntil(null);
                session.merge(user);
            }
        });
    }

    public void incrementFailedLoginAttempts(String username) {
        executeInTransaction(session -> {
            User user = session.createQuery(
                            "from User where username = :username", User.class)
                    .setParameter("username", username)
                    .uniqueResult();
            if (user != null) {
                user.setFailedLoginAttempts(user.getFailedLoginAttempts() + 1);
                if (user.getFailedLoginAttempts() >= 5) {
                    user.setLockedUntil(java.time.LocalDateTime.now().plusMinutes(15));
                }
                session.merge(user);
            }
        });
    }

    public void unlockUser(Long userId) {
        executeInTransaction(session -> {
            User user = session.get(User.class, userId);
            if (user != null) {
                user.setFailedLoginAttempts(0);
                user.setLockedUntil(null);
                session.merge(user);
            }
        });
    }

    public List<User> search(String query) {
        return executeInTransactionResult(session ->
                session.createQuery(
                                "from User where (username like :q or fullName like :q or email like :q) and deleted = false order by fullName", User.class)
                        .setParameter("q", "%" + query + "%")
                        .list()
        );
    }
}