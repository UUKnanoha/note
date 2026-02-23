package com.note.platform.modules.auth.security;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "security.otp")
public class OtpProperties {

    private long codeExpireMinutes;
    private boolean devReturnCode;
    private String mailFrom;
    private String subject;

    public long getCodeExpireMinutes() {
        return codeExpireMinutes;
    }

    public void setCodeExpireMinutes(long codeExpireMinutes) {
        this.codeExpireMinutes = codeExpireMinutes;
    }

    public boolean isDevReturnCode() {
        return devReturnCode;
    }

    public void setDevReturnCode(boolean devReturnCode) {
        this.devReturnCode = devReturnCode;
    }

    public String getMailFrom() {
        return mailFrom;
    }

    public void setMailFrom(String mailFrom) {
        this.mailFrom = mailFrom;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }
}
