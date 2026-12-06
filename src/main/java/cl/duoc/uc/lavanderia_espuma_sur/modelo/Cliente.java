package cl.duoc.uc.lavanderia_espuma_sur.modelo;

import cl.duoc.uc.lavanderia_espuma_sur.util.Validador;

import java.util.Objects;

public class Cliente {
    private final String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        this.rut = Validador.validarRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = Validador.validarNombreCompleto(nombreCompleto);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.validarTelefono(telefono);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Cliente)) {
            return false;
        }
        return rut.equals(((Cliente) o).rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}