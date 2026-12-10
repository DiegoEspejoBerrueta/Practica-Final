package view;

import java.util.Scanner;
import java.time.LocalDate;
import java.util.ArrayList;
import model.Cultivo;
import model.BackupIOException;
import model.RepositoryException;
import model.Tarea;
import model.TareaCultivo;
import model.TipoTarea;
import java.util.List;
import model.Familia;
import java.time.YearMonth;
import java.time.DayOfWeek;
import es.usal.progiii.calendar.ConsoleCalendar;
import es.usal.progiii.calendar.EventStyle;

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
                    mostrarAgenda();
                    break;
                case "3":
                    menuCalendario();
                    break;
                case "4":
                    exportarCultivos();
                    break;
                case "5":
                    importarCultivos();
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
            seleccionarCultivo(cultivos);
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
            seleccionarCultivo(cultivos);
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        }
    }

    private void menuListadosCultivos() {
        String opcion;
        do {
            System.out.println();
            System.out.println("GESTIÓN DE CULTIVOS");
            System.out.println("-------------------");
            System.out.println("1. Listar todos");
            System.out.println("2. Listar por bancal");
            System.out.println("3. Añadir cultivo");
            System.out.println("0. Volver");
            System.out.print("Selecciona una opción: ");
            opcion = teclado.nextLine();
            switch (opcion) {
                case "1":
                    mostrarCultivos();
                    break;
                case "2":
                    mostrarCultivosPorBancal();
                    break;
                case "3":
                    anadirCultivo();
                    break;
                case "0":
                    break;
                default:
                    mostrarError("Opción no válida.");
                    break;
            }
        } while (!opcion.equals("0"));
    }

    private void anadirCultivo() {
        try {
            System.out.println();
            System.out.println("AÑADIR CULTIVO");
            System.out.println("--------------");
            System.out.print("Introduce la especie: ");
            String especie = teclado.nextLine();
            Familia familia = seleccionarFamilia();
            if (familia == null) {
                return;
            }
            System.out.print("Introduce el bancal: ");
            String bancal = teclado.nextLine();
            System.out.print("Introduce la fecha de siembra (AAAA-MM-DD): ");
            LocalDate fechaSiembra = LocalDate.parse(teclado.nextLine());
            System.out.print("Introduce los días hasta la cosecha: ");
            int diasHastaCosecha = Integer.parseInt(teclado.nextLine());
            System.out.print("Introduce la frecuencia de riego en días: ");
            int riegoCadaDias = Integer.parseInt(teclado.nextLine());
            Cultivo cultivo = new Cultivo(
                especie,
                familia,
                bancal,
                fechaSiembra,
                diasHastaCosecha,
                riegoCadaDias
            );
            List<Cultivo> conflictos = controlador.getConflictosRotacion(cultivo);
            if (!conflictos.isEmpty()) {
                System.out.println();
                System.out.println("AVISO: Se han encontrado posibles conflictos de rotación.");
                for (int i = 0; i < conflictos.size(); i++) {
                    Cultivo c = conflictos.get(i);
                    System.out.println(
                        "- " + c.getEspecie()
                        + " | Bancal: " + c.getBancal()
                        + " | Familia: " + c.getFamilia()
                        + " | Siembra: " + c.getFechaSiembra()
                    );
                }
                System.out.print("¿Quieres continuar con el alta? (s/n): ");
                String confirmacion = teclado.nextLine();
                if (!confirmacion.equalsIgnoreCase("s")) {
                    System.out.println("Se ha cancelado el alta del cultivo.");
                    return;
                }
            }
            controlador.agregarCultivo(cultivo);
            System.out.println("El cultivo se ha añadido correctamente.");
        } catch (Exception e) {
            mostrarError("No se ha podido añadir el cultivo: " + e.getMessage());
        }
    }

    private Familia seleccionarFamilia() {
        System.out.println();
        System.out.println("Selecciona la familia del cultivo:");
        System.out.println("1. SOLANACEAS");
        System.out.println("2. CUCURBITACEAS");
        System.out.println("3. LEGUMINOSAS");
        System.out.println("4. BRASICACEAS");
        System.out.println("5. ALIACEAS");
        System.out.println("6. APIACEAS");
        System.out.println("7. ASTERACEAS");
        System.out.println("8. AMARANTACEAS");
        System.out.println("9. OTRAS");
        System.out.println("0. Cancelar");
        System.out.print("Elige una opción: ");
        String opcion = teclado.nextLine();
        switch (opcion) {
            case "1":
                return Familia.SOLANACEAS;
            case "2":
                return Familia.CUCURBITACEAS;
            case "3":
                return Familia.LEGUMINOSAS;
            case "4":
                return Familia.BRASICACEAS;
            case "5":
                return Familia.ALIACEAS;
            case "6":
                return Familia.APIACEAS;
            case "7":
                return Familia.ASTERACEAS;
            case "8":
                return Familia.AMARANTACEAS;
            case "9":
                return Familia.OTRAS;
            case "0":
                return null;
            default:
                mostrarError("La familia seleccionada no es válida.");
                return null;
        }
    }

    private void seleccionarCultivo(ArrayList<Cultivo> cultivos) {
        System.out.println();
        System.out.println("0. Volver");
        System.out.print("Selecciona un cultivo para ver su detalle: ");
        try {
            int seleccion = Integer.parseInt(teclado.nextLine());
            if (seleccion == 0) {
                return;
            }
            if (seleccion < 1 || seleccion > cultivos.size()) {
                mostrarError("El número seleccionado no es válido.");
                return;
            }
            Cultivo cultivo = cultivos.get(seleccion - 1);
            mostrarDetalleCultivo(cultivo);
        } catch (NumberFormatException e) {
            mostrarError("Debes introducir un número válido.");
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
        System.out.println("Fecha prevista de cosecha: " + cultivo.getFechaCosecha());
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
        menuGestionCultivo(cultivo);
    }
    
    private void menuGestionCultivo(Cultivo cultivo) {
        String opcion;
        do {
            System.out.println();
            System.out.println("GESTIÓN DEL CULTIVO");
            System.out.println("-------------------");
            System.out.println("1. Gestionar tareas");
            System.out.println("2. Modificar cultivo");
            System.out.println("3. Eliminar cultivo");
            System.out.println("0. Volver");
            System.out.print("Elige una opción: ");
            opcion = teclado.nextLine();
            switch (opcion) {
                case "1":
                    menuGestionTareas(cultivo);
                    break;
                case "2":
                    modificarCultivo(cultivo);
                    break;
                case "3":
                    eliminarCultivo(cultivo);
                    opcion = "0";
                    break;
                case "0":
                    System.out.println("Volviendo al listado de cultivos...");
                    break;
                default:
                    mostrarError("Opción no válida.");
                    break;
            }
        } while (!opcion.equals("0"));
    }

    private void modificarCultivo(Cultivo cultivo) {
        try {
            System.out.println();
            System.out.println("MODIFICAR CULTIVO");
            System.out.println("-----------------");
            System.out.print("Nueva especie: ");
            String especie = teclado.nextLine();
            Familia familia = seleccionarFamilia();
            if (familia == null) {
                return;
            }
            System.out.print("Nuevo bancal: ");
            String bancal = teclado.nextLine();
            System.out.print("Nueva fecha de siembra (AAAA-MM-DD): ");
            LocalDate fechaSiembra = LocalDate.parse(teclado.nextLine());
            System.out.print("Nuevos días hasta la cosecha: ");
            int diasHastaCosecha = Integer.parseInt(teclado.nextLine());
            System.out.print("Nueva frecuencia de riego en días: ");
            int riegoCadaDias = Integer.parseInt(teclado.nextLine());
            Cultivo modificado = new Cultivo(
                especie,
                familia,
                bancal,
                fechaSiembra,
                diasHastaCosecha,
                riegoCadaDias
            );
            modificado.setId(cultivo.getId());
            List<Cultivo> conflictos = controlador.getConflictosRotacion(modificado);
            if (!conflictos.isEmpty()) {
                System.out.println();
                System.out.println("AVISO: Se han encontrado posibles conflictos de rotación.");
                for (int i = 0; i < conflictos.size(); i++) {
                    Cultivo c = conflictos.get(i);
                    System.out.println("- " + c.getEspecie() + " | Bancal: " + c.getBancal() + " | Familia: " + c.getFamilia() + " | Siembra: " + c.getFechaSiembra());
                }
                System.out.print("¿Quieres continuar con la modificación? (s/n): ");
                String confirmacion = teclado.nextLine();
                if (!confirmacion.equalsIgnoreCase("s")) {
                    System.out.println("Se ha cancelado la modificación.");
                    return;
                }
            }
            controlador.modificarCultivo(modificado);
            System.out.println("El cultivo se ha modificado correctamente.");
        } catch (Exception e) {
            mostrarError("No se ha podido modificar el cultivo: " + e.getMessage());
        }
    }

    private void eliminarCultivo(Cultivo cultivo) {
        System.out.println();
        System.out.println("ELIMINAR CULTIVO");
        System.out.println("----------------");
        System.out.println("Vas a eliminar el cultivo: " + cultivo.getEspecie());
        System.out.print("¿Seguro que quieres continuar? (s/n): ");
        String confirmacion = teclado.nextLine();
        if (confirmacion.equalsIgnoreCase("s")) {
            try {
                controlador.eliminarCultivo(cultivo);
                System.out.println("El cultivo se ha eliminado correctamente.");
            } catch (Exception e) {
                mostrarError("No se ha podido eliminar el cultivo: " + e.getMessage());
            }
        } else {
            System.out.println("Se ha cancelado la eliminación.");
        }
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

    private void mostrarAgenda() {
        try {
            ArrayList<TareaCultivo> tareas = controlador.getAgendaProximos7Dias();
            System.out.println();
            System.out.println("AGENDA - PRÓXIMOS 7 DÍAS");
            System.out.println("=========================");
            if (tareas.isEmpty()) {
                System.out.println("No hay tareas pendientes en la agenda.");
                return;
            }
            for (int i = 0; i < tareas.size(); i++) {
                TareaCultivo elemento = tareas.get(i);
                Cultivo cultivo = elemento.getCultivo();
                Tarea tarea = elemento.getTarea();
                System.out.println((i + 1) + ". " + tarea.getFecha() + " | " + tarea.getTipo() + " | Cultivo: " + cultivo.getEspecie() + " | Bancal: " + cultivo.getBancal() + " | " + controlador.getEstadoTarea(tarea));
            }
            System.out.println();
            System.out.println("0. Volver");
            System.out.print("Selecciona una tarea para gestionarla: ");
            int seleccion = Integer.parseInt(teclado.nextLine());
            if (seleccion == 0) {
                return;
            }
            if (seleccion < 1 || seleccion > tareas.size()) {
                mostrarError("La tarea seleccionada no existe.");
                return;
            }
            TareaCultivo elemento = tareas.get(seleccion - 1);
            menuOpcionesTarea(elemento.getCultivo(), elemento.getTarea());
        } catch (Exception e) {
            mostrarError("No se ha podido mostrar la agenda: " + e.getMessage());
        }
    }


    private void menuCalendario() {
        int vista = 1; 
        LocalDate fechaReferencia = LocalDate.now();
        String bancalFiltro = null;
        TipoTarea tipoFiltro = null;
        boolean salir = false;
        while (!salir) {
            try {
                dibujarCalendario(
                    vista,
                    fechaReferencia,
                    bancalFiltro,
                    tipoFiltro
                );
                System.out.println();
                System.out.println("--- CALENDARIO ---");
                System.out.println("1. Vista mensual");
                System.out.println("2. Vista semanal");
                System.out.println("3. Anterior");
                System.out.println("4. Siguiente");
                System.out.println("5. Ir a una fecha");
                System.out.println("6. Volver a hoy");
                System.out.println("7. Filtrar por bancal");
                System.out.println("8. Filtrar por tipo de tarea");
                System.out.println("9. Quitar filtros");
                System.out.println("0. Volver al menú principal");
                System.out.print("Opción: ");
                String opcion = teclado.nextLine();
                switch (opcion) {
                    case "1":
                        vista = 1;
                        break;
                    case "2":
                        vista = 2;
                        break;
                    case "3":
                        if (vista == 1) {
                            fechaReferencia = fechaReferencia.minusMonths(1);
                        } else {
                            fechaReferencia = fechaReferencia.minusWeeks(1);
                        }
                        break;
                    case "4":
                        if (vista == 1) {
                            fechaReferencia = fechaReferencia.plusMonths(1);
                        } else {
                            fechaReferencia = fechaReferencia.plusWeeks(1);
                        }
                        break;
                    case "5":
                        System.out.print("Introduce una fecha (AAAA-MM-DD): ");
                        fechaReferencia = LocalDate.parse(teclado.nextLine());
                        break;
                    case "6":
                        fechaReferencia = LocalDate.now();
                        break;
                    case "7":
                        bancalFiltro = seleccionarBancalCalendario(bancalFiltro);
                        break;
                    case "8":
                        tipoFiltro = seleccionarTipoCalendario(tipoFiltro);
                        break;
                    case "9":
                        bancalFiltro = null;
                        tipoFiltro = null;
                        System.out.println("Se han eliminado los filtros.");
                        break;
                    case "0":
                        salir = true;
                        break;
                    default:
                        mostrarError("Opción no válida.");
                        break;
                }
            } catch (Exception e) {
                mostrarError("No se ha podido mostrar el calendario: " + e.getMessage());
            }
        }
    }

    private void dibujarCalendario(
            int vista,
            LocalDate fechaReferencia,
            String bancalFiltro,
            TipoTarea tipoFiltro) throws RepositoryException {

        LocalDate desde;
        LocalDate hasta;
        if (vista == 1) {
            YearMonth mes = YearMonth.from(fechaReferencia);
            desde = mes.atDay(1);
            hasta = mes.atEndOfMonth();
        } else {
            desde = fechaReferencia.with(DayOfWeek.MONDAY);
            hasta = desde.plusDays(6);
        }
        ArrayList<TareaCultivo> tareas = controlador.getTareas(desde,hasta,bancalFiltro,tipoFiltro);
        ConsoleCalendar calendario = new ConsoleCalendar();
        calendario.setModoAscii(ascii);
        calendario.setHoy(LocalDate.now());
        String subtitulo = "Bancal: ";
        if (bancalFiltro == null) {
            subtitulo += "todos";
        } else {
            subtitulo += bancalFiltro;
        }
        subtitulo += " | Tipo: ";
        if (tipoFiltro == null) {
            subtitulo += "todos";
        } else {
            subtitulo += tipoFiltro;
        }
        calendario.setSubtitulo(subtitulo);
        for (int i = 0; i < tareas.size(); i++) {
            TareaCultivo elemento = tareas.get(i);
            Cultivo cultivo = elemento.getCultivo();
            Tarea tarea = elemento.getTarea();
            String texto = tarea.getTipo() + " - " + cultivo.getEspecie() + " (" + cultivo.getBancal() + ")" + " - " + tarea.getDescripcion();
            String estado = controlador.getEstadoTarea(tarea);
            if (estado.equalsIgnoreCase("Completada")) {
                calendario.agregarEvento(
                    tarea.getFecha(),
                    texto,
                    EventStyle.COMPLETADO
                );
            } else if (estado.equalsIgnoreCase("Atrasada")) {
                calendario.agregarEvento(tarea.getFecha(), texto,EventStyle.ATRASADO);
            } else {
                calendario.agregarEvento(tarea.getFecha(),texto,EventStyle.NORMAL);
            }
        }
        if (vista == 1) {
            calendario.imprimirMes(YearMonth.from(fechaReferencia));
        } else {
            calendario.imprimirSemana(fechaReferencia);
        }
    }

    private String seleccionarBancalCalendario(String bancalActual) throws RepositoryException {
        ArrayList<String> bancales = controlador.getBancales();
        if (bancales.isEmpty()) {
            System.out.println("No hay bancales registrados.");
            return bancalActual;
        }
        System.out.println();
        System.out.println("FILTRAR POR BANCAL");
        for (int i = 0; i < bancales.size(); i++) {
            System.out.println((i + 1) + ". " + bancales.get(i));
        }
        System.out.println("0. Quitar filtro de bancal");
        System.out.print("Selecciona un bancal: ");
        String opcion = teclado.nextLine();
        if (opcion.equals("0")) {
            return null;
        }
        int seleccion = Integer.parseInt(opcion);
        if (seleccion < 1 || seleccion > bancales.size()) {
            mostrarError("El bancal seleccionado no existe.");
            return bancalActual;
        }
        return bancales.get(seleccion - 1);
    }

    private TipoTarea seleccionarTipoCalendario(TipoTarea tipoActual) {
        System.out.println();
        System.out.println("FILTRAR POR TIPO DE TAREA");
        System.out.println("1. SIEMBRA");
        System.out.println("2. RIEGO");
        System.out.println("3. ABONADO");
        System.out.println("4. TRATAMIENTO");
        System.out.println("5. COSECHA");
        System.out.println("6. OTRA");
        System.out.println("0. Quitar filtro de tipo");
        System.out.print("Selecciona un tipo: ");
        String opcion = teclado.nextLine();
        switch (opcion) {
            case "1":
                return TipoTarea.SIEMBRA;
            case "2":
                return TipoTarea.RIEGO;
            case "3":
                return TipoTarea.ABONADO;
            case "4":
                return TipoTarea.TRATAMIENTO;
            case "5":
                return TipoTarea.COSECHA;
            case "6":
                return TipoTarea.OTRA;
            case "0":
                return null;
            default:
                mostrarError("El tipo seleccionado no es válido.");
                return tipoActual;
        }
    }

    private void exportarCultivos() {
        System.out.println();
        System.out.println("EXPORTAR CULTIVOS");
        System.out.println("-----------------");
        System.out.print("Introduce el nombre del archivo: ");
        String nombreFichero = teclado.nextLine().trim();
        if (nombreFichero.isEmpty()) {
            mostrarError("Debes introducir un nombre de archivo.");
            return;
        }
        if (!nombreFichero.toLowerCase().endsWith(".json")) {
            nombreFichero = nombreFichero + ".json";
        }
        try {
            controlador.exportarCultivos(nombreFichero);
            mostrarMensaje("Los cultivos se han exportado correctamente.");
            mostrarMensaje("Archivo: " + nombreFichero);
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        } catch (BackupIOException e) {
            mostrarError(e.getMessage());
        }
    }

    private void importarCultivos() {
        System.out.println();
        System.out.println("IMPORTAR CULTIVOS");
        System.out.println("-----------------");
        System.out.print("Introduce el nombre del archivo: ");
        String nombreFichero = teclado.nextLine().trim();
        if (nombreFichero.isEmpty()) {
            mostrarError("Debes introducir un nombre de archivo.");
            return;
        }
        if (!nombreFichero.toLowerCase().endsWith(".json")) {
            nombreFichero = nombreFichero + ".json";
        }
        System.out.print("¿Quieres importar los cultivos de este archivo? (s/n): ");
        String confirmacion = teclado.nextLine();
        if (!confirmacion.equalsIgnoreCase("s")) {
            mostrarMensaje("Se ha cancelado la importación.");
            return;
        }
        try {
            ArrayList<Cultivo> importados = controlador.importarCultivos(nombreFichero);
            mostrarMensaje("La importación ha finalizado.");
            mostrarMensaje("Se han añadido " + importados.size() + " cultivos nuevos.");
        } catch (RepositoryException e) {
            mostrarError(e.getMessage());
        } catch (BackupIOException e) {
            mostrarError(e.getMessage());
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