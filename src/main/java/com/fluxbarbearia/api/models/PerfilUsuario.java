package com.fluxbarbearia.api.models;

/**
 * Perfis de acesso. Os valores são persistidos como string e mapeados para
 * {@code ROLE_<nome>} no Spring Security.
 */
public enum PerfilUsuario {
    CLIENTE,
    BARBEIRO,
    ADMIN
}
