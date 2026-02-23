package com.note.platform.modules.auth.repository;

import com.note.platform.modules.auth.domain.UserAccount;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class UserAccountRepository {

    private static final RowMapper<UserAccount> USER_MAPPER = UserAccountRepository::mapUserAccount;

    private final JdbcTemplate jdbcTemplate;

    public UserAccountRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public boolean existsByUsername(String username) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM user_account WHERE username = ?",
                Integer.class,
                username
        );
        return count != null && count > 0;
    }

    public boolean existsByEmail(String email) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM user_account WHERE email = ?",
                Integer.class,
                email
        );
        return count != null && count > 0;
    }

    public boolean existsByPhone(String phone) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(1) FROM user_account WHERE phone = ?",
                Integer.class,
                phone
        );
        return count != null && count > 0;
    }

    public long create(String username, String email, String phone, String passwordHash, String role, String status) {
        jdbcTemplate.update(
                """
                INSERT INTO user_account(
                    username, email, phone, password_hash, role, status,
                    login_failed_count, locked_until, last_failed_login_at, created_at, last_login_at
                )
                VALUES (?, ?, ?, ?, ?, ?, 0, NULL, NULL, NOW(), NULL)
                """,
                username, email, phone, passwordHash, role, status
        );

        Long id = jdbcTemplate.queryForObject("SELECT id FROM user_account WHERE username = ?", Long.class, username);
        if (id == null) {
            throw new IllegalStateException("Failed to create account");
        }
        return id;
    }

    public Optional<UserAccount> findByLoginId(String loginId) {
        return jdbcTemplate.query(
                """
                SELECT
                    id, username, email, phone, password_hash, role, status,
                    login_failed_count, locked_until, last_failed_login_at, created_at, last_login_at
                FROM user_account
                WHERE username = ? OR email = ? OR phone = ?
                """,
                USER_MAPPER,
                loginId, loginId, loginId
        ).stream().findFirst();
    }

    public Optional<UserAccount> findById(long id) {
        return jdbcTemplate.query(
                """
                SELECT
                    id, username, email, phone, password_hash, role, status,
                    login_failed_count, locked_until, last_failed_login_at, created_at, last_login_at
                FROM user_account
                WHERE id = ?
                """,
                USER_MAPPER,
                id
        ).stream().findFirst();
    }

    public void updateLastLoginAt(long id) {
        jdbcTemplate.update(
                """
                UPDATE user_account
                SET last_login_at = NOW(),
                    login_failed_count = 0,
                    locked_until = NULL,
                    last_failed_login_at = NULL
                WHERE id = ?
                """,
                id
        );
    }

    public void recordLoginFailure(long id, int maxFailures, int lockMinutes) {
        jdbcTemplate.update(
                """
                UPDATE user_account
                SET login_failed_count = login_failed_count + 1,
                    last_failed_login_at = NOW(),
                    locked_until = CASE
                        WHEN login_failed_count + 1 >= ? THEN DATE_ADD(NOW(), INTERVAL ? MINUTE)
                        ELSE locked_until
                    END
                WHERE id = ?
                """,
                maxFailures, lockMinutes, id
        );
    }

    private static UserAccount mapUserAccount(ResultSet rs, int rowNum) throws SQLException {
        return new UserAccount(
                rs.getLong("id"),
                rs.getString("username"),
                rs.getString("email"),
                rs.getString("phone"),
                rs.getString("password_hash"),
                rs.getString("role"),
                rs.getString("status"),
                rs.getInt("login_failed_count"),
                rs.getTimestamp("locked_until") == null ? null : rs.getTimestamp("locked_until").toLocalDateTime(),
                rs.getTimestamp("last_failed_login_at") == null ? null : rs.getTimestamp("last_failed_login_at").toLocalDateTime(),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("last_login_at") == null ? null : rs.getTimestamp("last_login_at").toLocalDateTime()
        );
    }
}
