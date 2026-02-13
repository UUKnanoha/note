-- Identity domain
CREATE TABLE IF NOT EXISTS user_account (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,
  created_at DATETIME NOT NULL,
  last_login_at DATETIME NULL
);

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
  created_at DATETIME NOT NULL
);

-- Voting domain
CREATE TABLE IF NOT EXISTS vote_event (
  event_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  creator_user_id BIGINT NOT NULL,
  title VARCHAR(200) NOT NULL,
  description TEXT NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NOT NULL,
  status VARCHAR(30) NOT NULL,
  eligibility_mode VARCHAR(30) NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS vote_option (
  option_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  option_text VARCHAR(200) NOT NULL,
  sort_no INT NOT NULL
);

CREATE TABLE IF NOT EXISTS vote_rule (
  rule_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  rule_json JSON NOT NULL
);

CREATE TABLE IF NOT EXISTS ballot_cipher (
  ballot_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  token_hash VARCHAR(128) NOT NULL,
  cipher_text TEXT NOT NULL,
  receipt VARCHAR(128) NOT NULL,
  status VARCHAR(30) NOT NULL,
  submit_time DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS ballot_proof (
  proof_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  ballot_id BIGINT NOT NULL,
  proof_type VARCHAR(50) NOT NULL,
  proof_blob TEXT NOT NULL,
  verify_status VARCHAR(30) NOT NULL
);

CREATE TABLE IF NOT EXISTS tally_result (
  event_id BIGINT PRIMARY KEY,
  result_json JSON NOT NULL,
  tally_hash VARCHAR(128) NOT NULL,
  sign_value TEXT NULL,
  tally_time DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS bulletin_board_entry (
  entry_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  entry_type VARCHAR(50) NOT NULL,
  payload_json JSON NOT NULL,
  prev_hash VARCHAR(128) NULL,
  entry_hash VARCHAR(128) NOT NULL,
  server_sign TEXT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS trace_request (
  req_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  applicant_user_id BIGINT NOT NULL,
  receipt VARCHAR(128) NULL,
  ballot_id BIGINT NULL,
  reason TEXT NOT NULL,
  status VARCHAR(30) NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS vote_ip_list (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  ip VARCHAR(64) NOT NULL,
  last_vote_time DATETIME NULL,
  vote_times INT NOT NULL DEFAULT 0,
  risk_score INT NOT NULL DEFAULT 0,
  UNIQUE KEY uk_vote_ip_list_ip (ip)
);

-- TA domain
CREATE TABLE IF NOT EXISTS ta_credential (
  cred_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  user_id BIGINT NOT NULL,
  attrs_json JSON NOT NULL,
  status VARCHAR(30) NOT NULL,
  issued_at DATETIME NOT NULL
);

CREATE TABLE IF NOT EXISTS attribute_policy (
  policy_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  policy_json JSON NOT NULL
);

CREATE TABLE IF NOT EXISTS ta_vote_token (
  token_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  event_id BIGINT NOT NULL,
  cred_id BIGINT NOT NULL,
  expires_at DATETIME NOT NULL,
  used_flag TINYINT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS trace_record (
  record_id BIGINT PRIMARY KEY AUTO_INCREMENT,
  req_id BIGINT NOT NULL,
  ta_result_json JSON NOT NULL,
  ta_sign TEXT NOT NULL,
  created_at DATETIME NOT NULL
);
