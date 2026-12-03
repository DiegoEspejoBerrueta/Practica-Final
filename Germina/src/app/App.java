package app;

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
            System.out.println("Uso: java -jar germina.jar [--save each|exit] [--ascii]");
            return;
        }
    }
}