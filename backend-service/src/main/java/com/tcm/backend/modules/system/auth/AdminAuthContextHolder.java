package com.tcm.backend.modules.system.auth;

public final class AdminAuthContextHolder {

    private static final ThreadLocal<AdminAuthContext> HOLDER = new ThreadLocal<AdminAuthContext>();

    private AdminAuthContextHolder() {
    }

    public static void set(AdminAuthContext context) {
        HOLDER.set(context);
    }

    public static AdminAuthContext get() {
        return HOLDER.get();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
