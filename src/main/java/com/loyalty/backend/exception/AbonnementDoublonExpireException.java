package com.loyalty.backend.exception;

public class AbonnementDoublonExpireException extends RuntimeException {
    private final Integer idAbonnementExpire;

    public AbonnementDoublonExpireException(Integer idAbonnementExpire) {
        super("Un abonnement de ce type existe déjà mais il est expiré.");
        this.idAbonnementExpire = idAbonnementExpire;
    }

    public Integer getIdAbonnementExpire() {
        return idAbonnementExpire;
    }
}