-- Schema for platform DB
-- Run in note_platform
USE note_platform;

CREATE TABLE IF NOT EXISTS user_account (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  phone VARCHAR(32) NULL,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,
  login_failed_count INT NOT NULL DEFAULT 0,
  locked_until DATETIME NULL,
  last_failed_login_at DATETIME NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  last_login_at DATETIME NULL,
  UNIQUE KEY uk_user_account_username (username),
  UNIQUE KEY uk_user_account_email (email),
  UNIQUE KEY uk_user_account_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS audit_log (
  log_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  operator_id BIGINT NULL,
  role VARCHAR(20) NOT NULL,
  action VARCHAR(100) NOT NULL,
  target_type VARCHAR(50) NULL,
  target_id VARCHAR(64) NULL,
  ip VARCHAR(64) NULL,
  ua VARCHAR(255) NULL,
  detail_json JSON NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_audit_operator_created (operator_id, created_at),
  KEY idx_audit_action (action),
  KEY idx_audit_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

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

CREATE TABLE IF NOT EXISTS vote_event (
  event_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  creator_user_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description TEXT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status VARCHAR(30) NOT NULL,
  eligibility_mode VARCHAR(30) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_vote_event_creator (creator_user_id),
  KEY idx_vote_event_status (status),
  KEY idx_vote_event_time (start_time, end_time),
  KEY idx_vote_event_created (created_at),
  CONSTRAINT fk_vote_event_creator FOREIGN KEY (creator_user_id) REFERENCES user_account (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS vote_option (
  option_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  option_text VARCHAR(200) NOT NULL,
  sort_no INT NOT NULL,
  UNIQUE KEY uk_vote_option_event_sort (event_id, sort_no),
  KEY idx_vote_option_event (event_id),
  CONSTRAINT fk_vote_option_event FOREIGN KEY (event_id) REFERENCES vote_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS vote_rule (
  rule_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  rule_json JSON NOT NULL,
  UNIQUE KEY uk_vote_rule_event (event_id),
  CONSTRAINT fk_vote_rule_event FOREIGN KEY (event_id) REFERENCES vote_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ballot_cipher (
  ballot_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  token_hash VARCHAR(128) NOT NULL,
  cipher_text TEXT NOT NULL,
  receipt VARCHAR(128) NOT NULL,
  status VARCHAR(30) NOT NULL,
  submit_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_ballot_receipt (receipt),
  UNIQUE KEY uk_ballot_event_token (event_id, token_hash),
  KEY idx_ballot_event_time (event_id, submit_time),
  CONSTRAINT fk_ballot_event FOREIGN KEY (event_id) REFERENCES vote_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ballot_proof (
  proof_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  ballot_id BIGINT NOT NULL,
  proof_type VARCHAR(50) NOT NULL,
  proof_blob TEXT NOT NULL,
  verify_status VARCHAR(30) NOT NULL,
  KEY idx_ballot_proof_ballot (ballot_id),
  CONSTRAINT fk_ballot_proof_ballot FOREIGN KEY (ballot_id) REFERENCES ballot_cipher (ballot_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS tally_result (
  event_id BIGINT PRIMARY KEY,
  result_json JSON NOT NULL,
  tally_hash VARCHAR(128) NOT NULL,
  sign_value TEXT NULL,
  tally_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_tally_time (tally_time),
  CONSTRAINT fk_tally_event FOREIGN KEY (event_id) REFERENCES vote_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS bulletin_board_entry (
  entry_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  entry_type VARCHAR(50) NOT NULL,
  payload_json JSON NOT NULL,
  prev_hash VARCHAR(128) NULL,
  entry_hash VARCHAR(128) NOT NULL,
  server_sign TEXT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_bb_entry_hash (entry_hash),
  KEY idx_bb_event_created (event_id, created_at),
  KEY idx_bb_event_type (event_id, entry_type),
  CONSTRAINT fk_bb_event FOREIGN KEY (event_id) REFERENCES vote_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS trace_request (
  req_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  applicant_user_id BIGINT NOT NULL,
  receipt VARCHAR(128) NULL,
  ballot_id BIGINT NULL,
  reason TEXT NOT NULL,
  status VARCHAR(30) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_trace_event (event_id),
  KEY idx_trace_applicant (applicant_user_id),
  KEY idx_trace_status (status),
  KEY idx_trace_receipt (receipt),
  CONSTRAINT fk_trace_event FOREIGN KEY (event_id) REFERENCES vote_event (event_id),
  CONSTRAINT fk_trace_applicant FOREIGN KEY (applicant_user_id) REFERENCES user_account (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS vote_ip_list (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  ip VARCHAR(64) NOT NULL,
  last_vote_time DATETIME NULL,
  vote_times INT NOT NULL DEFAULT 0,
  risk_score INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_vote_ip_list_ip (ip),
  KEY idx_vote_ip_risk (risk_score),
  KEY idx_vote_ip_last (last_vote_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Schema for TA DB
-- Run in note_ta
USE note_ta;

CREATE TABLE IF NOT EXISTS ta_credential (
  cred_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  attrs_json JSON NOT NULL,
  status VARCHAR(30) NOT NULL,
  issued_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_ta_cred_user (user_id),
  KEY idx_ta_cred_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS attribute_policy (
  policy_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  policy_json JSON NOT NULL,
  UNIQUE KEY uk_attr_policy_event (event_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ta_vote_token (
  token_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  cred_id BIGINT NOT NULL,
  expires_at DATETIME NOT NULL,
  used_flag TINYINT NOT NULL DEFAULT 0,
  KEY idx_ta_token_event (event_id),
  KEY idx_ta_token_cred (cred_id),
  KEY idx_ta_token_used (used_flag),
  KEY idx_ta_token_expire (expires_at),
  CONSTRAINT fk_ta_token_cred FOREIGN KEY (cred_id) REFERENCES ta_credential (cred_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS trace_record (
  record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  req_id BIGINT NOT NULL,
  ta_result_json JSON NOT NULL,
  ta_sign TEXT NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  KEY idx_trace_record_req (req_id),
  KEY idx_trace_record_created (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
