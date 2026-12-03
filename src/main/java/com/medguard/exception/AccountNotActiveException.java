package com.medguard.exception;

import org.springframework.http.HttpStatus;

// Şifresi doğru ama hesabı henüz aktif olmayan (onay bekleyen veya reddedilen) kullanıcı için 403.
public class AccountNotActiveException extends MedGuardException {

    public AccountNotActiveException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}