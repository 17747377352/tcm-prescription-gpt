package com.tcm.backend.modules.system.vo;

import java.time.LocalDateTime;

public class AdminLoginVO {

    private String tokenType;
    private String accessToken;
    private LocalDateTime expireAt;
    private AdminCurrentUserVO userInfo;

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }

    public LocalDateTime getExpireAt() {
        return expireAt;
    }

    public void setExpireAt(LocalDateTime expireAt) {
        this.expireAt = expireAt;
    }

    public AdminCurrentUserVO getUserInfo() {
        return userInfo;
    }

    public void setUserInfo(AdminCurrentUserVO userInfo) {
        this.userInfo = userInfo;
    }
}
