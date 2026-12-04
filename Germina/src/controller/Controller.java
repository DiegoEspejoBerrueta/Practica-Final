package controller;

import java.util.ArrayList;

import model.Cultivo;
import model.Model;
import model.RepositoryException;
import model.Tarea;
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

    public ArrayList<String> getBancales() throws RepositoryException {
        return modelo.getBancales();
    }

    public ArrayList<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        return modelo.getCultivosPorBancal(bancal);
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
