import java.util.HashMap;
import java.util.Map;

public class TablaSimbolos {
    private final Map<String, Integer> simbolos = new HashMap<>();
    private int siguienteVariable = 16;

    public TablaSimbolos() {
        for (int i = 0; i <= 15; i++) {
            simbolos.put("R" + i, i);
        }
        simbolos.put("SP", 0);
        simbolos.put("LCL", 1);
        simbolos.put("ARG", 2);
        simbolos.put("THIS", 3);
        simbolos.put("THAT", 4);
        simbolos.put("SCREEN", 16384);
        simbolos.put("KBD", 24576);
    }

    public void agregarEtiqueta(String nombre, int direccion) {
        simbolos.put(nombre, direccion);
    }

    public int obtenerDireccion(String nombre) {
        Integer direccion = simbolos.get(nombre);
        if (direccion == null) {
            direccion = siguienteVariable++;
            simbolos.put(nombre, direccion);
        }
        return direccion;
    }
}
