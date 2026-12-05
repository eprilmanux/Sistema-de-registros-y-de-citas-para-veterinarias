/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package servicio;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import modelo.ExcepcionValidacionVet;

/**
 *
 * @author ADMIN
 */
public class ArchivoVeterinaria {
    private final File carpeta;

    public ArchivoVeterinaria() {
        this.carpeta = new File("datos_veterinaria_unidas");
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
    }

    public File archivo(String nombre) {
        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }
        return new File(carpeta, nombre);
    }
    
    public void inicializarSiNoExiste(String nombre, String lineaBase) {
        try {
            File f = archivo(nombre);
            if (f.createNewFile() && lineaBase != null && !lineaBase.isBlank()) {
                Files.writeString(f.toPath(), lineaBase + System.lineSeparator(),
                        StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            }
        } catch (IOException ex) {
            throw new ExcepcionValidacionVet("Error al inicializar " + nombre + ": " + ex.getMessage());
        }
    }
    
    public void agregarLinea(String nombre, String linea) {
        try {
            File f = archivo(nombre);
            f.createNewFile();
            Files.writeString(f.toPath(), linea.trim() + System.lineSeparator(),
                    StandardCharsets.UTF_8, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ex) {
            throw new ExcepcionValidacionVet("Error al guardar en " + nombre + ": " + ex.getMessage());
        }
    }

    public List<String> leerLineas(String nombre) {
        inicializarSiNoExiste(nombre, null);
        try {
            return Files.readAllLines(archivo(nombre).toPath(), StandardCharsets.UTF_8)
                    .stream()
                    .map(String::trim)
                    .filter(l -> !l.isEmpty())
                    .toList();
        } catch (IOException ex) {
            throw new ExcepcionValidacionVet("Error al leer " + nombre + ": " + ex.getMessage());
        }
    }
    
    public List<String> filtrar(String nombre, Predicate<String> condicion) {
        return leerLineas(nombre).stream().filter(condicion).toList();
    }

    // Función de orden superior 2: transformar registros con Function
    public <R> List<R> transformar(String nombre, Function<String, R> mapper) {
        return leerLineas(nombre).stream().map(mapper).toList();
    }

    public Optional<String> buscarPorTexto(String nombre, String textoBuscado) {
        if (textoBuscado == null || textoBuscado.isBlank()) {
            return Optional.empty();
        }
        String clave = textoBuscado.trim().toLowerCase();
        return filtrar(nombre, l -> l.toLowerCase().contains(clave)).stream().findFirst();
    }
}
