package negocio;

import modelo.Componente;
import java.util.ArrayList;

public class GestorComponentes {
    private ArrayList<Componente> listaComponentes;
    private ArrayList<Componente> listaSolicitudes;

    public GestorComponentes() {
        this.listaComponentes = new ArrayList<>();
        this.listaSolicitudes = new ArrayList<>();
    }

    public void registrarComponente(Componente comp) {
        comp.setGama(clasificarGamaAutomatica(comp));
        listaComponentes.add(comp);
        PersistenciaManager.guardarComponentesCatalogo(listaComponentes);
    }

    public String clasificarGamaAutomatica(Componente comp) {
        if (comp.getFrecuencia() >= 4.2) {
            return "High-End";
        } else if (comp.getFrecuencia() >= 3.2) {
            return "Mid";
        } else {
            return "Entry";
        }
    }

    public void eliminarComponenteDelCatalogo(int indice) {
        if (indice >= 0 && indice < listaComponentes.size()) {
            listaComponentes.remove(indice);
            PersistenciaManager.guardarComponentesCatalogo(listaComponentes);
        }
    }

    public void agregarSolicitud(Componente comp) {
        listaSolicitudes.add(comp);
        PersistenciaManager.guardarComponentesSolicitudes(listaSolicitudes);
    }

    public void removerSolicitud(int indice) {
        if (indice >= 0 && indice < listaSolicitudes.size()) {
            listaSolicitudes.remove(indice);
            PersistenciaManager.guardarComponentesSolicitudes(listaSolicitudes);
        }
    }
    
    public void guardarComponentesCatalogo() {
        PersistenciaManager.guardarComponentesCatalogo(listaComponentes);
    }

    public ArrayList<Componente> getListaComponentes() {
        return listaComponentes;
    }

    public ArrayList<Componente> getListaSolicitudes() {
        return listaSolicitudes;
    }
}