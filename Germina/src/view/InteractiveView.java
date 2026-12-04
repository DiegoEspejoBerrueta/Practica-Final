package view;

import java.util.Scanner;
import java.util.ArrayList;
import model.Cultivo;
import model.RepositoryException;
import model.Tarea;

public class InteractiveView extends BaseView {
    private Scanner teclado;
    private boolean ascii;

    public InteractiveView(boolean ascii) {
        this.teclado = new Scanner(System.in);
        this.ascii = ascii;
    }

    @Override
    public void iniciar() {
        String opcion = "";
        System.out.println();
        System.out.println("================================");
        System.out.println("      BIENVENIDO A GERMINA      ");
        System.out.println("================================");
        while (!opcion.equals("q")) {
            System.out.println();
            System.out.println("MENÚ PRINCIPAL");
            System.out.println("1. Gestión de cultivos");
            System.out.println("2. Agenda");
            System.out.println("3. Calendario");
            System.out.println("4. Exportar cultivos");
            System.out.println("5. Importar cultivos");
            System.out.println("q. Salir");
            System.out.print("Selecciona una opción: ");
            opcion = teclado.nextLine();
            switch (opcion) {
                case "1":
                    menuListadosCultivos();
                    break;
                case "2":
                    mostrarMensaje("Agenda");
                    break;
                case "3":
                    mostrarMensaje("Calendario");
                    break;
                case "4":
                    mostrarMensaje("Exportar cultivos");
                    break;
                case "5":
                    mostrarMensaje("Importar cultivos");
                    break;
                case "q":
                    controlador.finalizar();
                    break;
                default:
                    mostrarError("Opción no válida.");
                    break;
            }
        }
    }

    private void mostrarCultivos() {
        try {
            ArrayList<Cultivo> cultivos = controlador.getCultivos();
            if (cultivos.isEmpty()) {
                mostrarMensaje("No hay cultivos registrados.");
                return;
            }
            System.out.println();
            System.out.println("LISTADO DE CULTIVOS");
            System.out.println("-------------------");
            for (int i = 0; i < cultivos.size(); i++) {
                Cultivo c = cultivos.get(i);
                System.out.println((i + 1) + ". " + c.getEspecie() + " | Familia: " + c.getFamilia() + " | Bancal: " + c.getBancal() + " | Siembra: " + c.getFechaSiembra());
            }
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    private void mostrarCultivosPorBancal() {
        try {
            ArrayList<String> bancales = controlador.getBancales();
            if (bancales.isEmpty()) {
                mostrarMensaje("No hay bancales registrados.");
                return;
            }
            System.out.println();
            System.out.println("BANCALES DISPONIBLES");
            for (int i = 0; i < bancales.size(); i++) {
                System.out.println((i + 1) + ". " + bancales.get(i));
            }
            System.out.print("Selecciona un bancal: ");
            String opcion = teclado.nextLine();
            int seleccion;
            try {
                seleccion = Integer.parseInt(opcion);
            } catch (NumberFormatException e) {
                mostrarError("Debes introducir un número válido.");
                return;
            }
            if (seleccion < 1 || seleccion > bancales.size()) {
                mostrarError("El bancal seleccionado no existe.");
                return;
            }
            String bancalElegido = bancales.get(seleccion - 1);
            ArrayList<Cultivo> cultivos = controlador.getCultivosPorBancal(bancalElegido);
            System.out.println();
            System.out.println("CULTIVOS DEL BANCAL " + bancalElegido);
            System.out.println("--------------------------------");
            for (int i = 0; i < cultivos.size(); i++) {
                Cultivo c = cultivos.get(i);
                System.out.println((i + 1) + ". " + c.getEspecie() + " | Familia: " + c.getFamilia() + " | Siembra: " + c.getFechaSiembra());
            }
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    private void menuListadosCultivos() {
        System.out.println();
        System.out.println("LISTADO DE CULTIVOS");
        System.out.println("1. Listar todos");
        System.out.println("2. Listar por bancal");
        System.out.println("0. Volver");
        System.out.print("Selecciona una opción: ");
        String opcion = teclado.nextLine();
        switch (opcion) {
            case "1":
                mostrarCultivos();
                break;
            case "2":
                mostrarCultivosPorBancal();
                break;
            case "0":
                break;
            default:
                mostrarError("Opción no válida.");
                break;
        }
    }

    private void mostrarDetalleCultivo(Cultivo cultivo) {
        System.out.println();
        System.out.println("DETALLE DEL CULTIVO");
        System.out.println("-----------------------------");

        System.out.println("Especie: " + cultivo.getEspecie());
        System.out.println("Familia: " + cultivo.getFamilia());
        System.out.println("Bancal: " + cultivo.getBancal());
        System.out.println("Fecha de siembra: " + cultivo.getFechaSiembra());
        System.out.println("Días hasta cosecha: " + cultivo.getDiasHastaCosecha());
        System.out.println("Riego cada: " + cultivo.getRiegoCadaDias() + " días");
        System.out.println("Estado: " + controlador.getEstadoCultivo(cultivo));
        System.out.println();
        System.out.println("TAREAS");
        System.out.println("-----------------------------");

        ArrayList<Tarea> tareas = controlador.getTareasOrdenadas(cultivo);
        if (tareas.isEmpty()) {
            System.out.println("Este cultivo no tiene tareas.");
        }
        for (int i = 0; i < tareas.size(); i++) {
            Tarea tarea = tareas.get(i);
            String estado = controlador.getEstadoTarea(tarea);
            String origen = controlador.getOrigenTarea(tarea);
            System.out.println((i + 1) + ". " + tarea.getTipo() + " | " + tarea.getFecha() + " | " + tarea.getDescripcion() + " | " + estado + " | " + origen);
        }
        menuGestionTareas(cultivo);
    }

    private void menuGestionTareas(Cultivo cultivo) {
        String opcion;
        do {
            System.out.println();
            System.out.println("GESTIÓN DE TAREAS");
            System.out.println("-----------------------------");
            System.out.println("1. Añadir tarea manual");
            System.out.println("2. Seleccionar una tarea");
            System.out.println("0. Volver");
            System.out.print("Elige una opción: ");
            opcion = teclado.nextLine();
            switch (opcion) {
                case "1":
                    System.out.println("Añadir tarea manual");
                    break;
                case "2":
                    System.out.println("Seleccionar una tarea");
                    break;
                case "0":
                    System.out.println("Volviendo al detalle del cultivo...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (!opcion.equals("0"));
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        System.out.println(mensaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        System.out.println("ERROR: " + mensaje);
    }

    @Override
    public void finalizar() {
        System.out.println("Cerrando Germina...");
    }
}