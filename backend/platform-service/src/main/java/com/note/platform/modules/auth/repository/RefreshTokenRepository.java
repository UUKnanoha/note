package com.note.platform.modules.auth.repository;

import com.note.platform.modules.auth.domain.RefreshTokenRecord;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

@Repository
public class RefreshTokenRepository {

    private static final RowMapper<RefreshTokenRecord> REFRESH_TOKEN_MAPPER = RefreshTokenRepository::mapRefreshToken;

    private final JdbcTemplate jdbcTemplate;

    public RefreshTokenRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(long userId, String tokenHash, LocalDateTime expiresAt, String ip, String userAgent) {
        jdbcTemplate.update(
                """
                INSERT INTO auth_refresh_token(
                    user_id, token_hash, issued_at, expires_at, revoked_at, revoke_reason, replaced_by_hash, created_ip, user_agent
                )
                VALUES (?, ?, NOW(), ?, NULL, NULL, NULL, ?, ?)
                """,
                userId, tokenHash, expiresAt, ip, userAgent
        );
    }

    public Optional<RefreshTokenRecord> findByHash(String tokenHash) {
        return jdbcTemplate.query(
                """
                SELECT refresh_id, user_id, token_hash, issued_at, expires_at, revoked_at
                FROM auth_refresh_token
                WHERE token_hash = ?
                """,
                REFRESH_TOKEN_MAPPER,
                tokenHash
        ).stream().findFirst();
    }

    public void revokeByHash(String tokenHash, String reason, String replacedByHash) {
        jdbcTemplate.update(
                """
                UPDATE auth_refresh_token
                SET revoked_at = IFNULL(revoked_at, NOW()),
                    revoke_reason = ?,
                    replaced_by_hash = ?
                WHERE token_hash = ?
                """,
                reason, replacedByHash, tokenHash
        );
    }

    public void revokeAllActiveByUser(long userId, String reason) {
        jdbcTemplate.update(
                """
                UPDATE auth_refresh_token
                SET revoked_at = NOW(),
                    revoke_reason = ?
                WHERE user_id = ? AND revoked_at IS NULL
                """,
                reason, userId
        );
    }

    public void purgeExpired() {
        jdbcTemplate.update(
                """
                DELETE FROM auth_refresh_token
                WHERE expires_at < NOW() AND revoked_at IS NOT NULL
                """
        );
    }

    private static RefreshTokenRecord mapRefreshToken(ResultSet rs, int rowNum) throws SQLException {
        return new RefreshTokenRecord(
                rs.getLong("refresh_id"),
                rs.getLong("user_id"),
                rs.getString("token_hash"),
                rs.getTimestamp("issued_at").toLocalDateTime(),
                rs.getTimestamp("expires_at").toLocalDateTime(),
                rs.getTimestamp("revoked_at") == null ? null : rs.getTimestamp("revoked_at").toLocalDateTime()
        );
    }
}
