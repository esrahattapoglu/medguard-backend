package com.medguard.enums;

// Hesabın durumu.
// ACTIVE: giriş yapabilir. PENDING: admin onayı bekliyor. REJECTED: başvurusu reddedildi.
public enum AccountStatus {
    ACTIVE,
    PENDING,
    REJECTED
}