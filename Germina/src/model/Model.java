package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Model {
    private IRepository repositorio;
    private IBackupIO exportador;
    private boolean guardarCadaOperacion;

    public Model(IRepository repositorio, IBackupIO exportador, boolean guardarCadaOperacion) {
        this.repositorio = repositorio;
        this.exportador = exportador;
        this.guardarCadaOperacion = guardarCadaOperacion;
    }

    public void cargarDatos() throws RepositoryException {
        repositorio.cargar();
    }

    public void guardarDatos() throws RepositoryException {
        repositorio.guardar();
    }

    private void guardarSiCorresponde() throws RepositoryException {
        if (guardarCadaOperacion) {
            guardarDatos();
        }
    }

    // Metodos CRUD
    public Cultivo agregarCultivo(Cultivo cultivo) throws RepositoryException {
        if (cultivo == null) {
            throw new IllegalArgumentException("El cultivo no puede ser nulo.");
        }
        if (cultivo.getEspecie() == null || cultivo.getEspecie().trim().isEmpty()) {
            throw new IllegalArgumentException("La especie es obligatoria.");
        }
        if (cultivo.getFamilia() == null) {
            throw new IllegalArgumentException("La familia es obligatoria.");
        }
        if (cultivo.getBancal() == null || cultivo.getBancal().trim().isEmpty()) {
            throw new IllegalArgumentException("El bancal es obligatorio.");
        }
        if (cultivo.getFechaSiembra() == null) {
            throw new IllegalArgumentException("La fecha de siembra es obligatoria.");
        }
        if (cultivo.getDiasHastaCosecha() < 1 || cultivo.getDiasHastaCosecha() > 730) {
            throw new IllegalArgumentException("Los días hasta la cosecha deben estar entre 1 y 730.");
        }
        if (cultivo.getRiegoCadaDias() < 1 || cultivo.getRiegoCadaDias() > cultivo.getDiasHastaCosecha()) {
            throw new IllegalArgumentException("La frecuencia de riego debe estar entre 1 y los días hasta la cosecha.");
        }
        cultivo.setBancal(Cultivo.normalizarBancal(cultivo.getBancal()));
        List<Cultivo> conflictos = getConflictosRotacion(cultivo);
        if (!conflictos.isEmpty()) {
            throw new IllegalArgumentException("Hay cultivos de la misma familia en este bancal plantados hace menos de 3 años.");
        }
        generarTareasAutomaticas(cultivo);
        repositorio.agregarCultivo(cultivo);
        guardarSiCorresponde();
        return cultivo;
    }

    public ArrayList<Cultivo> getTodosLosCultivos() throws RepositoryException {
            return repositorio.getTodosLosCultivos();
        }

    public void modificarCultivo(Cultivo cultivo) throws RepositoryException {
        if (cultivo == null) {
            throw new IllegalArgumentException("El cultivo no puede ser nulo.");
        }
        if (cultivo.getId() == null) {
            throw new IllegalArgumentException("El cultivo debe tener un identificador.");
        }
        if (cultivo.getEspecie() == null || cultivo.getEspecie().trim().isEmpty()) {
            throw new IllegalArgumentException("La especie es obligatoria.");
        }
        if (cultivo.getFamilia() == null) {
            throw new IllegalArgumentException("La familia es obligatoria.");
        }
        if (cultivo.getBancal() == null || cultivo.getBancal().trim().isEmpty()) {
            throw new IllegalArgumentException("El bancal es obligatorio.");
        }
        if (cultivo.getFechaSiembra() == null) {
            throw new IllegalArgumentException("La fecha de siembra es obligatoria.");
        }
        if (cultivo.getDiasHastaCosecha() < 1 || cultivo.getDiasHastaCosecha() > 730) {
            throw new IllegalArgumentException("Los días hasta la cosecha deben estar entre 1 y 730.");
        }
        if (cultivo.getRiegoCadaDias() < 1 || cultivo.getRiegoCadaDias() > cultivo.getDiasHastaCosecha()) {
            throw new IllegalArgumentException("La frecuencia de riego debe estar entre 1 y los días hasta la cosecha.");
        }
        Cultivo anterior = buscarCultivoPorId(cultivo);
        if (anterior == null) {
            throw new IllegalArgumentException("No se ha encontrado el cultivo.");
        }
        boolean cambios = hanCambiadoDatos(anterior, cultivo);
        cultivo.setTareas(new ArrayList<>(anterior.getTareas()));
        cultivo.setCosechado(anterior.isCosechado());
        cultivo.setBancal(Cultivo.normalizarBancal(cultivo.getBancal()));
        if (cambios) {
            regenerarTareasAutomaticas(cultivo);
        }
        repositorio.modificarCultivo(cultivo);
        guardarSiCorresponde();
    }

    public void eliminarCultivo(Cultivo cultivo) throws RepositoryException {
        if (cultivo == null) {
            throw new IllegalArgumentException("El cultivo no puede ser nulo.");
        }
        if (cultivo.getId() == null) {
            throw new IllegalArgumentException("El cultivo debe tener un identificador.");
        }
        repositorio.eliminarCultivo(cultivo);
        guardarSiCorresponde();
    }

    private void generarTareasAutomaticas(Cultivo cultivo) {
        if (cultivo.getTareas() == null) {
            cultivo.setTareas(new ArrayList<>());
        }
        LocalDate siembra = cultivo.getFechaSiembra();
        LocalDate cosecha = siembra.plusDays(cultivo.getDiasHastaCosecha());
        int mitadCiclo = cultivo.getDiasHastaCosecha() / 2;
        // Siembra
        cultivo.getTareas().add(new Tarea(TipoTarea.SIEMBRA,siembra,"Siembra de " + cultivo.getEspecie(),true));
        // Riegos
        for (int dia = 1; dia < cultivo.getDiasHastaCosecha(); dia++) {
            if (dia % cultivo.getRiegoCadaDias() == 0) {
                LocalDate fecha = siembra.plusDays(dia);
                cultivo.getTareas().add(new Tarea(TipoTarea.RIEGO,fecha,"Riego de " + cultivo.getEspecie(),true));
            }
        }
        // Abonado
        LocalDate fechaAbonado = siembra.plusDays(mitadCiclo);
        cultivo.getTareas().add(new Tarea(TipoTarea.ABONADO,fechaAbonado,"Abonado de " + cultivo.getEspecie(),true));
        // Cosecha
        cultivo.getTareas().add(new Tarea(TipoTarea.COSECHA,cosecha,"Cosecha de " + cultivo.getEspecie(),true));
    }

    private void regenerarTareasAutomaticas(Cultivo cultivo) {
        ArrayList<Tarea> tareasConservar = new ArrayList<>();
        ArrayList<Tarea> tareasCompletadas = new ArrayList<>();
        for (Tarea tarea : cultivo.getTareas()) {
            if (!tarea.isGenerada()) {
                tareasConservar.add(tarea);
            } else if (tarea.isCompletada()) {
                tareasConservar.add(tarea);
                tareasCompletadas.add(tarea);
            }
        }
        cultivo.setTareas(tareasConservar);
        generarTareasAutomaticas(cultivo);
        for (int i = 0; i < cultivo.getTareas().size(); i++) {
            Tarea nueva = cultivo.getTareas().get(i);
            if (nueva.isGenerada() && !nueva.isCompletada()) {
                for (int j = 0; j < tareasCompletadas.size(); j++) {
                    Tarea completada = tareasCompletadas.get(j);
                    if (nueva.getTipo() == completada.getTipo()
                            && nueva.getFecha().equals(completada.getFecha())) {
                        cultivo.getTareas().remove(i);
                        i--;
                        break;
                    }
                }
            }
        }
    }


    private boolean hanCambiadoDatos(Cultivo anterior, Cultivo nuevo) {
        if (!Objects.equals(anterior.getEspecie(), nuevo.getEspecie())) {
            return true;
        }
        if (!Objects.equals(anterior.getFechaSiembra(), nuevo.getFechaSiembra())) {
            return true;
        }
        if (anterior.getDiasHastaCosecha() != nuevo.getDiasHastaCosecha()) {
            return true;
        }
        if (anterior.getRiegoCadaDias() != nuevo.getRiegoCadaDias()) {
            return true;
        }
        return false;
    }

    private Cultivo buscarCultivoPorId(Cultivo cultivo) throws RepositoryException {
        ArrayList<Cultivo> cultivos = repositorio.getTodosLosCultivos();
        for (Cultivo c : cultivos) {
            if (c.getId().equals(cultivo.getId())) {
                return c;
            }
        }
        return null;
    }

    public void agregarTarea(Cultivo cultivo, Tarea tarea) throws RepositoryException {
        if (cultivo == null || tarea == null) {
            throw new IllegalArgumentException("El cultivo y la tarea son obligatorios.");
        }
        if (tarea.getTipo() == null) {
            throw new IllegalArgumentException("El tipo de tarea es obligatorio.");
        }
        if (tarea.getFecha() == null) {
            throw new IllegalArgumentException("La fecha de la tarea es obligatoria.");
        }
        if (tarea.getDescripcion() == null || tarea.getDescripcion().trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción de la tarea es obligatoria.");
        }
        Cultivo original = buscarCultivoPorId(cultivo);
        if (original == null) {
            throw new IllegalArgumentException("No se ha encontrado el cultivo.");
        }
        tarea.setGenerada(false);
        original.getTareas().add(tarea);
        repositorio.modificarCultivo(original);
        guardarSiCorresponde();
    }

    public void completarTarea(Cultivo cultivo, Tarea tarea) throws RepositoryException {
        if (cultivo == null || tarea == null) {
            throw new IllegalArgumentException("El cultivo y la tarea son obligatorios.");
        }
        Cultivo original = buscarCultivoPorId(cultivo);
        if (original == null) {
            throw new IllegalArgumentException("No se ha encontrado el cultivo.");
        }
        for (Tarea t : original.getTareas()) {
            if (t.getId().equals(tarea.getId())) {
                t.setCompletada(!t.isCompletada());
                boolean cosechaCompletada = false;
                for (Tarea otra : original.getTareas()) {
                    if (otra.getTipo() == TipoTarea.COSECHA && otra.isCompletada()) {
                        cosechaCompletada = true;
                    }
                }
                original.setCosechado(cosechaCompletada);
                repositorio.modificarCultivo(original);
                guardarSiCorresponde();
                return;
            }
        }
        throw new IllegalArgumentException("No se ha encontrado la tarea.");
    }

    public void modificarTarea(Cultivo cultivo, Tarea tarea,TipoTarea tipo, LocalDate fecha, String descripcion) throws RepositoryException {
        if (cultivo == null || tarea == null) {
            throw new IllegalArgumentException("El cultivo y la tarea son obligatorios.");
        }
        if (tipo == null || fecha == null) {
            throw new IllegalArgumentException("El tipo y la fecha son obligatorios.");
        }
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción es obligatoria.");
        }
        Cultivo original = buscarCultivoPorId(cultivo);
        if (original == null) {
            throw new IllegalArgumentException("No se ha encontrado el cultivo.");
        }
        for (Tarea t : original.getTareas()) {
            if (t.getId().equals(tarea.getId())) {
                t.setTipo(tipo);
                t.setFecha(fecha);
                t.setDescripcion(descripcion);
                boolean cosechaCompletada = false;
                for (Tarea otra : original.getTareas()) {
                    if (otra.getTipo() == TipoTarea.COSECHA && otra.isCompletada()) {
                        cosechaCompletada = true;
                    }
                }
                original.setCosechado(cosechaCompletada);
                repositorio.modificarCultivo(original);
                guardarSiCorresponde();
                return;
            }
        }
        throw new IllegalArgumentException("No se ha encontrado la tarea.");
    }

    public void eliminarTarea(Cultivo cultivo, Tarea tarea) throws RepositoryException {
        if (cultivo == null || tarea == null) {
            throw new IllegalArgumentException("El cultivo y la tarea son obligatorios.");
        }
        Cultivo original = buscarCultivoPorId(cultivo);
        if (original == null) {
            throw new IllegalArgumentException("No se ha encontrado el cultivo.");
        }
        for (int i = 0; i < original.getTareas().size(); i++) {
            Tarea t = original.getTareas().get(i);
            if (t.getId().equals(tarea.getId())) {
                original.getTareas().remove(i);
                boolean cosechaCompletada = false;
                for (Tarea otra : original.getTareas()) {
                    if (otra.getTipo() == TipoTarea.COSECHA && otra.isCompletada()) {
                        cosechaCompletada = true;
                    }
                }
                original.setCosechado(cosechaCompletada);
                repositorio.modificarCultivo(original);
                guardarSiCorresponde();
                return;
            }
        }
        throw new IllegalArgumentException("No se ha encontrado la tarea.");
    }

    public ArrayList<TareaCultivo> getTareas(LocalDate desde, LocalDate hasta, String bancal, TipoTarea tipo) throws RepositoryException {
        ArrayList<TareaCultivo> resultado = new ArrayList<>();
        ArrayList<Cultivo> cultivos = repositorio.getTodosLosCultivos();
        for (Cultivo cultivo : cultivos) {
            if (bancal != null && !bancal.trim().isEmpty()) {
            if (!Cultivo.normalizarBancal(cultivo.getBancal()).equals(Cultivo.normalizarBancal(bancal))) {
                continue;
            }
        }
            for (Tarea tarea : cultivo.getTareas()) {
                if (desde != null && tarea.getFecha().isBefore(desde)) {
                    continue;
                }
                if (hasta != null && tarea.getFecha().isAfter(hasta)) {
                    continue;
                }
                if (tipo != null && tarea.getTipo() != tipo) {
                    continue;
                }
                resultado.add(new TareaCultivo(cultivo, tarea));
            }
        }
        return resultado;
    }

    public ArrayList<TareaCultivo> getTareasAtrasadas() throws RepositoryException {
        ArrayList<TareaCultivo> resultado = new ArrayList<>();
        ArrayList<Cultivo> cultivos = repositorio.getTodosLosCultivos();
        LocalDate hoy = LocalDate.now();
        for (Cultivo cultivo : cultivos) {
            for (Tarea tarea : cultivo.getTareas()) {
                if (tarea.isAtrasada(hoy)) {
                    resultado.add(new TareaCultivo(cultivo, tarea));
                }
            }
        }
        return resultado;
    }

    
    public ArrayList<TareaCultivo> getAgendaProximos7Dias() throws RepositoryException {
        ArrayList<TareaCultivo> resultado = new ArrayList<>();
        LocalDate hoy = LocalDate.now();
        LocalDate ultimoDia = hoy.plusDays(6);
        ArrayList<Cultivo> cultivos = repositorio.getTodosLosCultivos();
        for (Cultivo cultivo : cultivos) {
            for (Tarea tarea : cultivo.getTareas()) {
                if (!tarea.isCompletada() && !tarea.getFecha().isBefore(hoy) && !tarea.getFecha().isAfter(ultimoDia)) {
                    resultado.add(new TareaCultivo(cultivo, tarea));
                }
            }
        }
        for (int i = 0; i < resultado.size(); i++) {
            for (int j = i + 1; j < resultado.size(); j++) {
                LocalDate fecha1 = resultado.get(i).getTarea().getFecha();
                LocalDate fecha2 = resultado.get(j).getTarea().getFecha();
                if (fecha1.isAfter(fecha2)) {
                    TareaCultivo auxiliar = resultado.get(i);
                    resultado.set(i, resultado.get(j));
                    resultado.set(j, auxiliar);
                }
            }
        }
        return resultado;
    }
    
    public List<Cultivo> getConflictosRotacion(Cultivo cultivo) throws RepositoryException {
        ArrayList<Cultivo> conflictos = new ArrayList<>();
        if (cultivo == null) {
            throw new IllegalArgumentException("El cultivo no puede ser nulo.");
        }
        if (cultivo.getFamilia() == null || cultivo.getBancal() == null
                || cultivo.getFechaSiembra() == null) {
            throw new IllegalArgumentException("La familia, el bancal y la fecha son obligatorios.");
        }
        if (cultivo.getFamilia() == Familia.OTRAS) {
            return conflictos;
        }
        List<Cultivo> cultivos = repositorio.getTodosLosCultivos();
        LocalDate fechaNueva = cultivo.getFechaSiembra();
        String bancalNuevo = Cultivo.normalizarBancal(cultivo.getBancal());
        for (Cultivo c : cultivos) {
            if (c.getId().equals(cultivo.getId())) {
                continue;
            }
            String bancalAnterior = Cultivo.normalizarBancal(c.getBancal());
            if (c.getFamilia() == cultivo.getFamilia() && bancalAnterior.equals(bancalNuevo)) {
                LocalDate fechaAnterior = c.getFechaSiembra();
                if (fechaAnterior.isAfter(fechaNueva.minusYears(3)) && fechaAnterior.isBefore(fechaNueva.plusYears(3))) {
                    conflictos.add(c);
                }
            }
        }
        return conflictos;
    }

    public void exportarCultivos(String nombreFichero) throws RepositoryException, BackupIOException {
        ArrayList<Cultivo> cultivos = repositorio.getTodosLosCultivos();
        exportador.exportarCultivos(cultivos, nombreFichero);
    }

    public ArrayList<Cultivo> importarCultivos(String nombreFichero) throws RepositoryException, BackupIOException {
        List<Cultivo> importados = exportador.importarCultivos(nombreFichero);
        ArrayList<Cultivo> existentes = repositorio.getTodosLosCultivos();
        ArrayList<Cultivo> resultado = new ArrayList<>();
        for (Cultivo nuevo : importados) {
            if (nuevo == null) {
                continue;
            }
            boolean repetido = false;
            for (Cultivo existente : existentes) {
                if (existente.getId().equals(nuevo.getId())) {
                    repetido = true;
                    break;
                }
            }
            if (!repetido) {
                for (Cultivo añadido : resultado) {
                    if (añadido.getId().equals(nuevo.getId())) {
                        repetido = true;
                        break;
                    }
                }
            }
            if (!repetido) {
                repositorio.agregarCultivo(nuevo);
                resultado.add(nuevo);
            }
        }
        guardarSiCorresponde();
        return resultado;
    }


    public ArrayList<Cultivo> getCultivosOrdenados() throws RepositoryException {
        ArrayList<Cultivo> cultivos = new ArrayList<>(repositorio.getTodosLosCultivos());
        for (int i = 0; i < cultivos.size() - 1; i++) {
            for (int j = 0; j < cultivos.size() - 1 - i; j++) {
                if (cultivos.get(j).getFechaSiembra().isBefore(cultivos.get(j + 1).getFechaSiembra())) {
                    Cultivo auxiliar = cultivos.get(j);
                    cultivos.set(j, cultivos.get(j + 1));
                    cultivos.set(j + 1, auxiliar);
                }
            }
        }

        return cultivos;
    }

    public ArrayList<String> getBancales() throws RepositoryException {
        ArrayList<Cultivo> cultivos = repositorio.getTodosLosCultivos();
        ArrayList<String> bancales = new ArrayList<>();
        for (int i = 0; i < cultivos.size(); i++) {
            String bancal = cultivos.get(i).getBancal();
            if (!bancales.contains(bancal)) {
                bancales.add(bancal);
            }
        }
        return bancales;
    }

    public ArrayList<Cultivo> getCultivosPorBancal(String bancal) throws RepositoryException {
        ArrayList<Cultivo> cultivos = repositorio.getTodosLosCultivos();
        ArrayList<Cultivo> resultado = new ArrayList<>();
        for (int i = 0; i < cultivos.size(); i++) {
            Cultivo cultivo = cultivos.get(i);
            if (cultivo.getBancal().equals(bancal)) {
                resultado.add(cultivo);
            }
        }
        for (int i = 0; i < resultado.size() - 1; i++) {
            for (int j = 0; j < resultado.size() - 1 - i; j++) {
                if (resultado.get(j).getFechaSiembra().isBefore(resultado.get(j + 1).getFechaSiembra())) {
                    Cultivo auxiliar = resultado.get(j);
                    resultado.set(j, resultado.get(j + 1));
                    resultado.set(j + 1, auxiliar);
                }
            }
        }
        return resultado;
    }

    public ArrayList<Tarea> getTareasOrdenadas(Cultivo cultivo) {
        ArrayList<Tarea> tareas = new ArrayList<>(cultivo.getTareas());
        for (int i = 0; i < tareas.size() - 1; i++) {
            for (int j = 0; j < tareas.size() - 1 - i; j++) {
                if (tareas.get(j).getFecha() .isAfter(tareas.get(j + 1).getFecha())) {
                    Tarea auxiliar = tareas.get(j);
                    tareas.set(j, tareas.get(j + 1));
                    tareas.set(j + 1, auxiliar);
                }
            }
        }
        return tareas;
    }

    public String getEstadoTarea(Tarea tarea) {
        if (tarea.isCompletada()) {
            return "Completada";
        }
        if (tarea.isAtrasada(LocalDate.now())) {
            return "Atrasada";
        } else{
            return "Pendiente";
        }   
    }

    public String getEstadoCultivo(Cultivo cultivo) {
        if (cultivo.isCosechado()) {
            return "Cosechado";
        } else {
            return "En cultivo";
        }
    }

    public String getOrigenTarea(Tarea tarea) {
        if (tarea.isGenerada()) {
            return "Automática";
        } else{
            return "Manual";
        }   
    }

}