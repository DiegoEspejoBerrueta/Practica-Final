
package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Cultivo implements Serializable {
    private static final long serialVersionUID = 1L;

    private UUID id;
    private String especie;
    private Familia familia;
    private String bancal;
    private LocalDate fechaSiembra;
    private int diasHastaCosecha;
    private int riegoCadaDias;
    private boolean cosechado;
    private List<Tarea> tareas;

    public Cultivo() {
        this.id = UUID.randomUUID();
        this.cosechado = false;
        this.tareas = new ArrayList<>();
    }

    public Cultivo(String especie, Familia familia, String bancal, LocalDate fechaSiembra, int diasHastaCosecha, int riegoCadaDias) {
        this.id = UUID.randomUUID();
        this.especie = especie;
        this.familia = familia;
        this.bancal = normalizarBancal(bancal);
        this.fechaSiembra = fechaSiembra;
        this.diasHastaCosecha = diasHastaCosecha;
        this.riegoCadaDias = riegoCadaDias;
        this.cosechado = false;
        this.tareas = new ArrayList<>();
    }

    public static String normalizarBancal(String bancal) {
        if (bancal == null) {
            return null;
        }
        return bancal.trim().toUpperCase();
    }

    public UUID getId() {
        return id;
    }

    public String getEspecie() {
        return especie;
    }

    public Familia getFamilia() {
        return familia;
    }

    public String getBancal() {
        return bancal;
    }

    public LocalDate getFechaSiembra() {
        return fechaSiembra;
    }
    
    public LocalDate getFechaCosecha() {
        return fechaSiembra.plusDays(diasHastaCosecha);
    }

    public int getDiasHastaCosecha() {
        return diasHastaCosecha;
    }

    public int getRiegoCadaDias() {
        return riegoCadaDias;
    }

    public boolean isCosechado() {
        return cosechado;
    }

    public List<Tarea> getTareas() {
        return tareas;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public void setFamilia(Familia familia) {
        this.familia = familia;
    }

    public void setBancal(String bancal) {
        this.bancal = normalizarBancal(bancal);
    }

    public void setFechaSiembra(LocalDate fechaSiembra) {
        this.fechaSiembra = fechaSiembra;
    }

    public void setDiasHastaCosecha(int diasHastaCosecha) {
        this.diasHastaCosecha = diasHastaCosecha;
    }

    public void setRiegoCadaDias(int riegoCadaDias) {
        this.riegoCadaDias = riegoCadaDias;
    }

    public void setCosechado(boolean cosechado) {
        this.cosechado = cosechado;
    }

    public void setTareas(List<Tarea> tareas) {
        this.tareas = tareas;
    }

}
