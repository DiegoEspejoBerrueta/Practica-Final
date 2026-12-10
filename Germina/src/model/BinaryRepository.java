package model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

public class BinaryRepository implements IRepository {
    private ArrayList<Cultivo> cultivos;
    private File fichero;

    public BinaryRepository() {
        cultivos = new ArrayList<>();
        String ruta = System.getProperty("user.home");
        fichero = new File(ruta, "germina.bin");
    }

    @Override
    public void cargar() throws RepositoryException {
        if (!fichero.exists()) {
            cultivos = new ArrayList<>();
            return;
        }
        try {
            FileInputStream entrada = new FileInputStream(fichero);
            ObjectInputStream objetoEntrada = new ObjectInputStream(entrada);
            Object objeto = objetoEntrada.readObject();
            if (objeto instanceof ArrayList<?>) {
                ArrayList<?> lista = (ArrayList<?>) objeto;
                cultivos = new ArrayList<>();
                for (Object elemento : lista) {
                    if (elemento instanceof Cultivo) {
                        cultivos.add((Cultivo) elemento);
                    }
                }
            }
            objetoEntrada.close();
            entrada.close();
        } catch (Exception e) {
            throw new RepositoryException("Error al cargar los datos.");
        }
    }

    @Override
    public void guardar() throws RepositoryException {
        try {
            FileOutputStream salida = new FileOutputStream(fichero);
            ObjectOutputStream objetoSalida = new ObjectOutputStream(salida);
            objetoSalida.writeObject(cultivos);
            objetoSalida.close();
            salida.close();
        } catch (Exception e) {
            throw new RepositoryException("Error al guardar los datos.");
        }
    }

    @Override
    public Cultivo agregarCultivo(Cultivo c) throws RepositoryException {
        cultivos.add(c);
        return c;
    }

    @Override
    public void eliminarCultivo(Cultivo c) throws RepositoryException {
        cultivos.remove(c);
    }

    @Override
    public void modificarCultivo(Cultivo c) throws RepositoryException {
        for (int i = 0; i < cultivos.size(); i++) {
            if (cultivos.get(i).getId().equals(c.getId())) {
                cultivos.set(i, c);
                return;
            }
        }
        throw new RepositoryException("No se ha encontrado el cultivo.");
    }

    @Override
    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
        return new ArrayList<>(cultivos);
    }
}