package view;

import java.util.Scanner;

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
                    mostrarMensaje("Gestión de cultivos");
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