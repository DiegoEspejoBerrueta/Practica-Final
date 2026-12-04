package view;

import java.util.Scanner;
import java.time.LocalDate;
import java.util.ArrayList;
import model.Cultivo;
import model.RepositoryException;
import model.Tarea;
import model.TipoTarea;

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
            System.out.println("-----------------------");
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
        System.out.println("-------------------");
        System.out.println("Especie: " + cultivo.getEspecie());
        System.out.println("Familia: " + cultivo.getFamilia());
        System.out.println("Bancal: " + cultivo.getBancal());
        System.out.println("Fecha de siembra: " + cultivo.getFechaSiembra());
        System.out.println("Días hasta cosecha: " + cultivo.getDiasHastaCosecha());
        System.out.println("Riego cada: " + cultivo.getRiegoCadaDias() + " días");
        System.out.println("Estado: " + controlador.getEstadoCultivo(cultivo));
        System.out.println();
        System.out.println("TAREAS");
        System.out.println("------");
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
                    anadirTareaManual(cultivo);
                    break;
                case "2":
                    seleccionarTarea(cultivo);
                    break;
                case "0":
                    System.out.println("Volviendo al detalle del cultivo...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (!opcion.equals("0"));
    }

    private void anadirTareaManual(Cultivo cultivo) {
        System.out.println();
        System.out.println("AÑADIR TAREA MANUAL");
        System.out.println("-------------------");
        try {
            System.out.println("Tipos de tarea:");
            System.out.println("1. RIEGO");
            System.out.println("2. ABONADO");
            System.out.println("3. TRATAMIENTO");
            System.out.println("4. OTRA");
            System.out.print("Elige el tipo: ");

            String opcion = teclado.nextLine();
            TipoTarea tipo;

            switch (opcion) {
                case "1":
                    tipo = TipoTarea.RIEGO;
                    break;
                case "2":
                    tipo = TipoTarea.ABONADO;
                    break;
                case "3":
                    tipo = TipoTarea.TRATAMIENTO;
                    break;
                case "4":
                    tipo = TipoTarea.OTRA;
                    break;
                default:
                    System.out.println("Tipo de tarea no válido.");
                    return;
            }

            System.out.print("Introduce la fecha (AAAA-MM-DD): ");
            LocalDate fecha = LocalDate.parse(teclado.nextLine());
            System.out.print("Introduce una descripción: ");
            String descripcion = teclado.nextLine();
            Tarea tarea = new Tarea(tipo, fecha, descripcion, false);
            controlador.agregarTarea(cultivo, tarea);
            System.out.println("La tarea se ha añadido correctamente.");
        } catch (Exception e) {
            System.out.println("No se ha podido añadir la tarea: " + e.getMessage());
        }
    }

    private void seleccionarTarea(Cultivo cultivo) {
        try {
            ArrayList<Tarea> tareas = controlador.getTareasOrdenadas(cultivo);
            if (tareas.isEmpty()) {
                System.out.println("Este cultivo no tiene tareas.");
                return;
            }
            System.out.println();
            System.out.println("SELECCIONAR TAREA");
            System.out.println("------------------");
            for (int i = 0; i < tareas.size(); i++) {
                Tarea tarea = tareas.get(i);
                System.out.println((i + 1) + ". " + tarea.getTipo() + " | " + tarea.getFecha() + " | " + tarea.getDescripcion() + " | " + controlador.getEstadoTarea(tarea));
            }
            System.out.println("0. Volver");
            System.out.print("Elige una tarea: ");
            int seleccion = Integer.parseInt(teclado.nextLine());
            if (seleccion == 0) {
                return;
            }
            if (seleccion < 1 || seleccion > tareas.size()) {
                System.out.println("Número de tarea no válido.");
                return;
            }
            Tarea tareaElegida = tareas.get(seleccion - 1);
            menuOpcionesTarea(cultivo, tareaElegida);
        } catch (Exception e) {
            System.out.println("No se ha podido seleccionar la tarea: " + e.getMessage());
        }
    }

    private void menuOpcionesTarea(Cultivo cultivo, Tarea tarea) {
        String opcion;
        do {
            System.out.println();
            System.out.println("GESTIÓN DE LA TAREA");
            System.out.println("--------------------");
            System.out.println("Tarea: " + tarea.getTipo());
            System.out.println("Fecha: " + tarea.getFecha());
            System.out.println("Estado: " + controlador.getEstadoTarea(tarea));
            System.out.println();
            System.out.println("1. Cambiar estado");
            System.out.println("2. Modificar tarea");
            System.out.println("3. Eliminar tarea");
            System.out.println("0. Volver");
            System.out.print("Elige una opción: ");
            opcion = teclado.nextLine();
            switch (opcion) {
                case "1":
                    try {
                        controlador.completarTarea(cultivo, tarea);
                        System.out.println("El estado de la tarea se ha cambiado correctamente.");
                    } catch (Exception e) {
                        System.out.println("No se ha podido cambiar el estado: " + e.getMessage());
                    }
                    break;
                case "2":
                    modificarTarea(cultivo, tarea);
                    break;
                case "3":
                    eliminarTarea(cultivo, tarea);
                    opcion = "0";
                    break;
                case "0":
                    System.out.println("Volviendo al listado de tareas...");
                    break;
                default:
                    System.out.println("Opción no válida.");
            }
        } while (!opcion.equals("0"));
    }

    private void modificarTarea(Cultivo cultivo, Tarea tarea) {
        try {
            System.out.println();
            System.out.println("MODIFICAR TAREA");
            System.out.println("----------------");
            System.out.println("Tipos disponibles:");
            System.out.println("1. SIEMBRA");
            System.out.println("2. RIEGO");
            System.out.println("3. ABONADO");
            System.out.println("4. TRATAMIENTO");
            System.out.println("5. COSECHA");
            System.out.println("6. OTRA");
            System.out.print("Elige el nuevo tipo: ");
            String opcion = teclado.nextLine();
            TipoTarea tipo;
            switch (opcion) {
                case "1":
                    tipo = TipoTarea.SIEMBRA;
                    break;
                case "2":
                    tipo = TipoTarea.RIEGO;
                    break;
                case "3":
                    tipo = TipoTarea.ABONADO;
                    break;
                case "4":
                    tipo = TipoTarea.TRATAMIENTO;
                    break;
                case "5":
                    tipo = TipoTarea.COSECHA;
                    break;
                case "6":
                    tipo = TipoTarea.OTRA;
                    break;
                default:
                    System.out.println("Tipo de tarea no válido.");
                    return;
            }

            System.out.print("Introduce la nueva fecha (AAAA-MM-DD): ");
            LocalDate fecha = LocalDate.parse(teclado.nextLine());
            System.out.print("Introduce la nueva descripción: ");
            String descripcion = teclado.nextLine();
            controlador.modificarTarea(cultivo, tarea, tipo, fecha, descripcion);
            System.out.println("La tarea se ha modificado correctamente.");
        } catch (Exception e) {
            System.out.println("No se ha podido modificar la tarea: " + e.getMessage());
        }
    }

    private void eliminarTarea(Cultivo cultivo, Tarea tarea) {
        System.out.print("¿Seguro que quieres eliminar esta tarea? (s/n): ");
        String confirmacion = teclado.nextLine();
        if (confirmacion.equalsIgnoreCase("s")) {
            try {
                controlador.eliminarTarea(cultivo, tarea);
                System.out.println("La tarea se ha eliminado correctamente.");
            } catch (Exception e) {
                System.out.println("No se ha podido eliminar la tarea: " + e.getMessage());
            }
        } else {
            System.out.println("Se ha cancelado la eliminación.");
        }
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