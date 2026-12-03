package controller;

import model.Model;
import model.RepositoryException;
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
