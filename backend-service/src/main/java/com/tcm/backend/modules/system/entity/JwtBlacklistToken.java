package com.tcm.backend.modules.system.entity;

import com.tcm.backend.common.model.BaseEntity;
import java.time.LocalDateTime;

public class JwtBlacklistToken extends BaseEntity {

    private String jti;
    private LocalDateTime expireAt;

    public String getJti() {
        return jti;
    }

    public void setJti(String jti) {
        this.jti = jti;
    }

    public LocalDateTime getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(LocalDateTime expireAt) {
        this.expireAt = expireAt;
    }
}
