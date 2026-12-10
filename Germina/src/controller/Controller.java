package controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.BackupIOException;
import model.Cultivo;
import model.Model;
import model.RepositoryException;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;
import view.BaseView;

public class Controller {
    private Model modelo;
    private BaseView vista;

    public Controller(Model modelo, BaseView vista) {
        this.modelo = modelo;
        this.vista = vista;
    }

    public void iniciar() {
        try {
            modelo.cargarDatos();
            int cantidad = modelo.getTodosLosCultivos().size();
            vista.mostrarMensaje("Se han cargado " + cantidad + " cultivos.");

        } catch (RepositoryException e) {
            vista.mostrarError(e.getMessage());
        }
        vista.iniciar();
    }

    public ArrayList<Cultivo> getCultivos() throws RepositoryException {
        return modelo.getCultivosOrdenados();  
    }

    public Cultivo agregarCultivo(Cultivo cultivo) throws RepositoryException {
        return modelo.agregarCultivo(cultivo);
    }

    public ArrayList<String> getBancales() throws RepositoryException {
        return modelo.getBancales();
    }

    public ArrayList<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        return modelo.getCultivosPorBancal(bancal);
    }

    public List<Cultivo> getConflictosRotacion(Cultivo cultivo) throws RepositoryException {
        return modelo.getConflictosRotacion(cultivo);
    }

    public void modificarCultivo(Cultivo cultivo) throws RepositoryException {
        modelo.modificarCultivo(cultivo);
    }

    public void eliminarCultivo(Cultivo cultivo) throws RepositoryException {
        modelo.eliminarCultivo(cultivo);
    }

    public ArrayList<Tarea> getTareasOrdenadas(Cultivo cultivo) {
        return modelo.getTareasOrdenadas(cultivo);
    }

    public String getEstadoTarea(Tarea tarea) {
        return modelo.getEstadoTarea(tarea);
    }

    public String getEstadoCultivo(Cultivo cultivo) {
        return modelo.getEstadoCultivo(cultivo);
    }

    public String getOrigenTarea(Tarea tarea) {
        return modelo.getOrigenTarea(tarea);
    }

    public void agregarTarea(Cultivo cultivo, Tarea tarea) throws RepositoryException {
        modelo.agregarTarea(cultivo, tarea);
    }

    public void completarTarea(Cultivo cultivo, Tarea tarea) throws RepositoryException {
        modelo.completarTarea(cultivo, tarea);
    }

    public void modificarTarea(Cultivo cultivo, Tarea tarea, TipoTarea tipo, LocalDate fecha, String descripcion) throws RepositoryException {
        modelo.modificarTarea(cultivo, tarea, tipo, fecha, descripcion);
    }

    public void eliminarTarea(Cultivo cultivo, Tarea tarea) throws RepositoryException {
        modelo.eliminarTarea(cultivo, tarea);
    }

    public ArrayList<TareaCultivo> getAgendaProximos7Dias() throws RepositoryException {
        return modelo.getAgendaProximos7Dias();
    }

    public ArrayList<TareaCultivo> getTareas(LocalDate desde,LocalDate hasta,String bancal,TipoTarea tipo) throws RepositoryException {
        return modelo.getTareas(desde, hasta, bancal, tipo);
    }

    public void exportarCultivos(String nombreFichero) throws RepositoryException, BackupIOException {
        modelo.exportarCultivos(nombreFichero);
    }

    public ArrayList<Cultivo> importarCultivos(String nombreFichero) throws RepositoryException, BackupIOException {
        return modelo.importarCultivos(nombreFichero);
    }

    public void finalizar() {
        try {
            modelo.guardarDatos();
            vista.mostrarMensaje("Los datos se han guardado correctamente.");
        } catch (RepositoryException e) {
            vista.mostrarError("No se han podido guardar los datos: " + e.getMessage());
        }

        vista.finalizar();
    }

}
