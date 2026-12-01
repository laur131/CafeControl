package com.cafecontrol.modelo;

public class Usuario {

    private int id;
    private String nombre;
    private String nombreUsuario;
    private String contrasenaHash;
    private String salt;
    private Rol rol;
    private boolean activo;
    private boolean debeCambiarContrasena;

    public Usuario(int id, String nombre, String nombreUsuario,
                   String contrasenaHash, String salt, Rol rol,
                   boolean activo, boolean debeCambiarContrasena) {

        this.id = id;
        this.nombre = nombre;
        this.nombreUsuario = nombreUsuario;
        this.contrasenaHash = contrasenaHash;
        this.salt = salt;
        this.rol = rol;
        this.activo = activo;
        this.debeCambiarContrasena = debeCambiarContrasena;
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public String getContrasenaHash() {
        return contrasenaHash;
    }

    public String getSalt() {
        return salt;
    }

    public Rol getRol() {
        return rol;
    }

    public boolean isActivo() {
        return activo;
    }

    public boolean debeCambiarContrasena() {
        return debeCambiarContrasena;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public void setDebeCambiarContrasena(boolean debeCambiarContrasena) {
        this.debeCambiarContrasena = debeCambiarContrasena;
    }
}
