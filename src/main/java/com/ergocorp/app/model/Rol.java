package com.ergocorp.app.model;

public enum Rol {
    ADMIN("Administrador", "bg-danger"),
    VENTAS("Ejecutivo de Ventas", "bg-primary"),
    ALMACENISTA("Almacenista", "bg-warning text-dark"),
    ENSAMBLADOR("Ensamblador", "bg-info text-dark"),
    AUDITOR("Auditor de Calidad", "bg-success");

    private final String etiqueta;
    private final String claseBadge;

    Rol(String etiqueta, String claseBadge) {
        this.etiqueta = etiqueta;
        this.claseBadge = claseBadge;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public String getClaseBadge() {
        return claseBadge;
    }
}
