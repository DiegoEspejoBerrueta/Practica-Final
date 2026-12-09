package app;

import controller.Controller;
import model.BinaryRepository;
import model.JSONBackupIO;
import model.Model;
import view.InteractiveView;

public class App {
    public static void main(String[] args) {
        boolean guardarCadaOperacion = false;
        boolean ascii = false;
        boolean argumentosCorrectos = true;
        for (int i = 0; i < args.length; i++) {
            if (args[i].equals("--save")) {
                if (i + 1 < args.length) {
                    if (args[i + 1].equals("each")) {
                        guardarCadaOperacion = true;
                    } else if (args[i + 1].equals("exit")) {
                        guardarCadaOperacion = false;
                    } else {
                        argumentosCorrectos = false;
                    }
                    i++;
                } else {
                    argumentosCorrectos = false;
                }
            } else if (args[i].equals("--ascii")) {
                ascii = true;
            } else {
                argumentosCorrectos = false;
            }
        }
        if (!argumentosCorrectos) {
            System.out.println(
                "Uso: java -jar germina.jar [--save each|exit] [--ascii]"
            );
            return;
        }
        BinaryRepository repositorio = new BinaryRepository();
        JSONBackupIO exportador = new JSONBackupIO();
        Model modelo = new Model(
            repositorio,
            exportador,
            guardarCadaOperacion
        );
        InteractiveView vista = new InteractiveView(ascii);
        Controller controlador = new Controller(modelo, vista);
        vista.setControlador(controlador);
        controlador.iniciar();
    }
}
