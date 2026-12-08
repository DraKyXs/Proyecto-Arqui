public class Instruccion {
    private String textoLimpio;

    public Instruccion(String lineaCruda) {
        int idxComentario = lineaCruda.indexOf("//");
        if (idxComentario != -1) {
            lineaCruda = lineaCruda.substring(0, idxComentario);
        }
        this.textoLimpio = lineaCruda.trim();
    }

    public boolean esVacia() {
        return textoLimpio.isEmpty();
    }

    public boolean esEtiqueta() {
        return textoLimpio.startsWith("(") && textoLimpio.endsWith(")");
    }

    public String obtenerNombreEtiqueta() {
        return textoLimpio.substring(1, textoLimpio.length() - 1).trim();
    }

    public boolean esStop() {
        return textoLimpio.equalsIgnoreCase("STOP");
    }

    private boolean esNumero(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (!Character.isDigit(texto.charAt(i))) {
                return false;
            }
        }
        return !texto.isEmpty();
    }

    private String convertirA16Bits(int numero) {
        String bin = Integer.toBinaryString(numero);
        while (bin.length() < 16) {
            bin = "0" + bin;
        }
        return bin;
    }

    public String aBinario(TablaSimbolos tabla, boolean enSubprogramaCpu1) {
        if (esStop()) {
            return "1110101010000111";
        }
        if (textoLimpio.startsWith("@")) {
            String valor = textoLimpio.substring(1).trim();
            int direccion;
            if (esNumero(valor)) {
                direccion = Integer.parseInt(valor);
            } else {
                direccion = tabla.obtenerDireccion(valor);
            }
            if (direccion < 0 || direccion > 32767) {
                throw new IllegalArgumentException("Direccion fuera de rango: " + valor);
            }
            return convertirA16Bits(direccion);
        }

        String dest = "";
        String salto = "";
        String computo = textoLimpio;
        int igual = computo.indexOf('=');
        if (igual >= 0) {
            dest = computo.substring(0, igual).trim();
            computo = computo.substring(igual + 1).trim();
        }
        int puntoComa = computo.indexOf(';');
        if (puntoComa >= 0) {
            salto = computo.substring(puntoComa + 1).trim();
            computo = computo.substring(0, puntoComa).trim();
        }

        String bitsComp = compBits(computo);
        String bitsDest = destBits(dest);
        String bitsSalto = jumpBits(salto);
        return "111" + bitsComp + bitsDest + bitsSalto;
    }

    private String compBits(String comp) {
        switch (comp) {
            case "0": return "0101010";
            case "1": return "0111111";
            case "-1": return "0111010";
            case "D": return "0001100";
            case "A": return "0110000";
            case "M": return "1110000";
            case "!D": return "0001101";
            case "!A": return "0110001";
            case "!M": return "1110001";
            case "-D": return "0001111";
            case "-A": return "0110011";
            case "-M": return "1110011";
            case "D+1": return "0011111";
            case "A+1": return "0110111";
            case "M+1": return "1110111";
            case "D-1": return "0001110";
            case "A-1": return "0110010";
            case "M-1": return "1110010";
            case "D+A": case "A+D": return "0000010";
            case "D+M": case "M+D": return "1000010";
            case "D-A": return "0010011";
            case "D-M": return "1010011";
            case "A-D": return "0000111";
            case "M-D": return "1000111";
            case "D&A": case "A&D": return "0000000";
            case "D&M": case "M&D": return "1000000";
            case "D|A": case "A|D": return "0010101";
            case "D|M": case "M|D": return "1010101";
            default: throw new IllegalArgumentException("Computacion no valida: " + comp);
        }
    }

    private String destBits(String dest) {
        int bits = 0;
        if (dest.contains("A")) bits |= 4;
        if (dest.contains("D")) bits |= 2;
        if (dest.contains("M")) bits |= 1;
        if (!dest.matches("[ADM]*")) throw new IllegalArgumentException("Destino no valido: " + dest);
        return String.format("%3s", Integer.toBinaryString(bits)).replace(' ', '0');
    }

    private String jumpBits(String jump) {
        switch (jump) {
            case "": return "000";
            case "JGT": return "001";
            case "JEQ": return "010";
            case "JGE": return "011";
            case "JLT": return "100";
            case "JNE": return "101";
            case "JLE": return "110";
            case "JMP": return "111";
            default: throw new IllegalArgumentException("Salto no valido: " + jump);
        }
    }
}
