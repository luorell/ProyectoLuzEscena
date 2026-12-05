package cl.luzescena.modelo;

import java.util.Objects;

/** Entidad que solicita servicios. Código único con formato ENT-0001. */
public class Organizador {
    private final String codigo;
    private String nombre;
    private String correo;

    public Organizador(String codigo, String nombre, String correo) {
        this.codigo = Validador.codigoOrganizador(codigo);
        this.nombre = Validador.texto(nombre, "nombre del organizador");
        this.correo = Validador.correo(correo);
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.texto(nombre, "nombre del organizador");
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = Validador.correo(correo);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Organizador otro && codigo.equals(otro.codigo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(codigo);
    }

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
