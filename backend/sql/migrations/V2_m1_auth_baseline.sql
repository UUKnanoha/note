USE note_platform;

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE user_account ADD COLUMN email VARCHAR(150) NOT NULL DEFAULT ''''',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = 'note_platform' AND table_name = 'user_account' AND column_name = 'email'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE user_account ADD COLUMN phone VARCHAR(32) NULL',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = 'note_platform' AND table_name = 'user_account' AND column_name = 'phone'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE user_account ADD COLUMN login_failed_count INT NOT NULL DEFAULT 0',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = 'note_platform' AND table_name = 'user_account' AND column_name = 'login_failed_count'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE user_account ADD COLUMN locked_until DATETIME NULL',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = 'note_platform' AND table_name = 'user_account' AND column_name = 'locked_until'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE user_account ADD COLUMN last_failed_login_at DATETIME NULL',
    'SELECT 1'
  )
  FROM information_schema.columns
  WHERE table_schema = 'note_platform' AND table_name = 'user_account' AND column_name = 'last_failed_login_at'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE user_account
SET email = CONCAT(username, '@local.invalid')
WHERE email IS NULL OR email = '';

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE user_account ADD UNIQUE KEY uk_user_account_email (email)',
    'SELECT 1'
  )
  FROM information_schema.statistics
  WHERE table_schema = 'note_platform' AND table_name = 'user_account' AND index_name = 'uk_user_account_email'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = (
  SELECT IF(
    COUNT(*) = 0,
    'ALTER TABLE user_account ADD UNIQUE KEY uk_user_account_phone (phone)',
    'SELECT 1'
  )
  FROM information_schema.statistics
  WHERE table_schema = 'note_platform' AND table_name = 'user_account' AND index_name = 'uk_user_account_phone'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS auth_refresh_token (
  refresh_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  token_hash CHAR(64) NOT NULL,
  issued_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  expires_at DATETIME NOT NULL,
  revoked_at DATETIME NULL,
  revoke_reason VARCHAR(100) NULL,
  replaced_by_hash CHAR(64) NULL,
  created_ip VARCHAR(64) NULL,
  user_agent VARCHAR(255) NULL,
  UNIQUE KEY uk_refresh_token_hash (token_hash),
  KEY idx_refresh_user (user_id),
  KEY idx_refresh_expire (expires_at),
  KEY idx_refresh_revoked (revoked_at),
  CONSTRAINT fk_refresh_user FOREIGN KEY (user_id) REFERENCES user_account (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
