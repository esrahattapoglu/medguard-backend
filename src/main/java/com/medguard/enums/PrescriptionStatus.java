package com.medguard.enums;

// YENİ DOSYA: reçetenin durumu
// ACTIVE    = hasta hâlâ kullanıyor
// COMPLETED = süresi doldu (bitti)
// CANCELLED = doktor iptal etti (silinmez, iz kalır)
public enum PrescriptionStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED
}