package model;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.util.ArrayList;

public class JSONBackupIO implements IBackupIO {
    private Gson gson;
    
    public JSONBackupIO() {
        gson = new GsonBuilder().setPrettyPrinting().registerTypeAdapter(
            java.time.LocalDate.class,
            new LocalDateAdapter()
        ).create();
    }

    @Override
    public void exportarCultivos(List<Cultivo> cultivos, String nombreFichero) throws BackupIOException {
        String ruta = System.getProperty("user.home");
        File fichero = new File(ruta, nombreFichero);
        try {
            FileWriter escritor = new FileWriter(fichero);
            gson.toJson(cultivos, escritor);
            escritor.close();
        } catch (IOException e) {
            throw new BackupIOException("Error al exportar los cultivos.");
        }
    }

    @Override
    public List<Cultivo> importarCultivos(String nombreFichero) throws BackupIOException {
        String ruta = System.getProperty("user.home");
        File fichero = new File(ruta, nombreFichero);
        try {
            FileReader lector = new FileReader(fichero);
            Type tipoLista = new TypeToken<List<Cultivo>>() {}.getType();
            List<Cultivo> cultivos = gson.fromJson(lector, tipoLista);
            lector.close();
            if (cultivos == null) {
                return new ArrayList<>();
            }
            return cultivos;
        } catch (Exception e) {
            throw new BackupIOException("Error al importar los cultivos.");
        }
    }

    @Override
    public String getDescripcion() {
        return "Copia de seguridad en formato JSON";
    }

}