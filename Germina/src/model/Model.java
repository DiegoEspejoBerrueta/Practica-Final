package model;

import java.util.ArrayList;

public class Model {

    private IRepository repositorio;
    private IBackupIO exportador;
    private boolean guardarCadaOperacion;

    public Model(IRepository repositorio, IBackupIO exportador, boolean guardarCadaOperacion) {
        this.repositorio = repositorio;
        this.exportador = exportador;
        this.guardarCadaOperacion = guardarCadaOperacion;
    }

    public void cargarDatos() throws RepositoryException {
        repositorio.cargar();
    }

    public void guardarDatos() throws RepositoryException {
        repositorio.guardar();
    }

    private void guardarSiCorresponde() throws RepositoryException {
        if (guardarCadaOperacion) {
            guardarDatos();
        }
    }

    // Metodos CRUD
    public Cultivo agregarCultivo(Cultivo cultivo) throws RepositoryException {
        if (cultivo == null) {
            throw new IllegalArgumentException("El cultivo no puede ser nulo.");
        }
        if (cultivo.getEspecie() == null || cultivo.getEspecie().trim().isEmpty()) {
            throw new IllegalArgumentException("La especie es obligatoria.");
        }
        if (cultivo.getFamilia() == null) {
            throw new IllegalArgumentException("La familia es obligatoria.");
        }
        if (cultivo.getBancal() == null || cultivo.getBancal().trim().isEmpty()) {
            throw new IllegalArgumentException("El bancal es obligatorio.");
        }
        if (cultivo.getFechaSiembra() == null) {
            throw new IllegalArgumentException("La fecha de siembra es obligatoria.");
        }
        if (cultivo.getDiasHastaCosecha() <= 0) {
            throw new IllegalArgumentException("Los días hasta la cosecha deben ser positivos.");
        }
        if (cultivo.getRiegoCadaDias() <= 0) {
            throw new IllegalArgumentException("La frecuencia de riego debe ser positiva.");
        }
        cultivo.setBancal(Cultivo.normalizarBancal(cultivo.getBancal()));
        Cultivo nuevoCultivo = repositorio.agregarCultivo(cultivo);
        guardarSiCorresponde();
        return nuevoCultivo;
    }

    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
            return repositorio.getTodosLosCultivos();
        }

    public void modificarCultivo(Cultivo cultivo) throws RepositoryException {
        if (cultivo == null) {
            throw new IllegalArgumentException("El cultivo no puede ser nulo.");
        }
        if (cultivo.getId() == null) {
            throw new IllegalArgumentException("El cultivo debe tener un identificador.");
        }
        if (cultivo.getEspecie() == null || cultivo.getEspecie().trim().isEmpty()) {
            throw new IllegalArgumentException("La especie es obligatoria.");
        }
        if (cultivo.getFamilia() == null) {
            throw new IllegalArgumentException("La familia es obligatoria.");
        }
        if (cultivo.getBancal() == null || cultivo.getBancal().trim().isEmpty()) {
            throw new IllegalArgumentException("El bancal es obligatorio.");
        }
        if (cultivo.getFechaSiembra() == null) {
            throw new IllegalArgumentException("La fecha de siembra es obligatoria.");
        }
        if (cultivo.getDiasHastaCosecha() <= 0 || cultivo.getRiegoCadaDias() <= 0) {
            throw new IllegalArgumentException("Los días hasta la cosecha y la frecuencia de riego deben ser positivos.");
        }
        cultivo.setBancal(Cultivo.normalizarBancal(cultivo.getBancal()));
        repositorio.modificarCultivo(cultivo);
        guardarSiCorresponde();
    }

    public void eliminarCultivo(Cultivo cultivo) throws RepositoryException {
        if (cultivo == null) {
            throw new IllegalArgumentException("El cultivo no puede ser nulo.");
        }
        if (cultivo.getId() == null) {
            throw new IllegalArgumentException("El cultivo debe tener un identificador.");
        }
        repositorio.eliminarCultivo(cultivo);
        guardarSiCorresponde();
    }

}