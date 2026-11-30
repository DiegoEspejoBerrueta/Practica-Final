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

    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
        return repositorio.getTodosLosCultivos();
    }


}