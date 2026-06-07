package org.example.traductor;

import org.example.lexico.Token;
import java.util.List;

public class Traductor {
    private List<Token> tokens;
    private int pos;
    private boolean hayErrores;
    private StringBuilder sb;

    public Traductor(List<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
        this.hayErrores = false;
        this.sb = new StringBuilder();
    }

    private Token tokenActual() {
        if (pos < tokens.size()) return tokens.get(pos);
        return new Token("EOF", "EOF");
    }

    private boolean match(String tipo) {
        return tokenActual().getTipo().equals(tipo);
    }

    private String consumir(String tipo) {
        if (match(tipo)) {
            String lexema = tokenActual().getLexema();
            pos++;
            return lexema;
        } else {
            error("Se esperaba '" + tipo + "' pero se encontró '" + tokenActual().getTipo() + "'");
            return "";
        }
    }

    private void error(String mensaje) {
        hayErrores = true;
        System.err.println("Error sintáctico: " + mensaje);
    }

    private void panicMode(String... sincronizadores) {
        while (!match("EOF")) {
            for (String s : sincronizadores) {
                if (match(s)) return;
            }
            pos++;
        }
    }

    private String indent(int nivel) {
        StringBuilder ind = new StringBuilder();
        for (int i = 0; i < nivel; i++) ind.append("\t");
        return ind.toString();
    }

    public String traducir() {
        json();
        if (!hayErrores) {
            System.out.println("Traducción a XML completada correctamente.");
        }
        return sb.toString();
    }

    // json => elemento EOF
    private void json() {
        elementoRaiz();
        consumir("EOF");
    }

    // objeto raíz: sus atributos se escriben directo sin etiqueta envolvente
    private void elementoRaiz() {
        if (match("L_LLAVE")) {
            consumir("L_LLAVE");
            if (!match("R_LLAVE")) {
                listaAtributos(0);
            }
            consumir("R_LLAVE");
        } else if (match("L_CORCHETE")) {
            consumir("L_CORCHETE");
            if (!match("R_CORCHETE")) {
                listaElementos(0);
            }
            consumir("R_CORCHETE");
        } else {
            error("Se esperaba '{' o '[' pero se encontró '" + tokenActual().getTipo() + "'");
            panicMode("EOF");
        }
    }

    // lista-atributos => atributo lista-atributos'
    private void listaAtributos(int nivel) {
        atributo(nivel);
        listaAtributosPrima(nivel);
    }

    // lista-atributos' => , atributo lista-atributos' | ε
    private void listaAtributosPrima(int nivel) {
        if (match("COMA")) {
            consumir("COMA");
            atributo(nivel);
            listaAtributosPrima(nivel);
        }
    }

    // atributo => STRING : valor-atributo
    private void atributo(int nivel) {
        try {
            String lexema = consumir("STRING");
            String nombre = lexema.substring(1, lexema.length() - 1);
            consumir("DOS_PUNTOS");
            valorAtributo(nombre, nivel);
        } catch (Exception e) {
            error("Error en atributo: " + e.getMessage());
            panicMode("COMA", "R_LLAVE", "EOF");
        }
    }

    // valor-atributo => elemento | STRING | NUMBER | true | false | null
    private void valorAtributo(String tag, int nivel) {
        if (match("L_LLAVE")) {
            sb.append(indent(nivel)).append("<").append(tag).append(">\n");
            consumir("L_LLAVE");
            if (!match("R_LLAVE")) {
                listaAtributos(nivel + 1);
            }
            consumir("R_LLAVE");
            sb.append(indent(nivel)).append("</").append(tag).append(">\n");
        } else if (match("L_CORCHETE")) {
            consumir("L_CORCHETE");
            if (match("R_CORCHETE")) {
                sb.append(indent(nivel)).append("<").append(tag).append("></").append(tag).append(">\n");
                consumir("R_CORCHETE");
            } else {
                sb.append(indent(nivel)).append("<").append(tag).append(">\n");
                listaElementos(nivel + 1);
                consumir("R_CORCHETE");
                sb.append(indent(nivel)).append("</").append(tag).append(">\n");
            }
        } else if (match("STRING")) {
            String valor = consumir("STRING");
            sb.append(indent(nivel)).append("<").append(tag).append(">").append(valor).append("</").append(tag).append(">\n");
        } else if (match("NUMBER")) {
            String valor = consumir("NUMBER");
            sb.append(indent(nivel)).append("<").append(tag).append(">").append(valor).append("</").append(tag).append(">\n");
        } else if (match("PR_TRUE")) {
            consumir("PR_TRUE");
            sb.append(indent(nivel)).append("<").append(tag).append(">true</").append(tag).append(">\n");
        } else if (match("PR_FALSE")) {
            consumir("PR_FALSE");
            sb.append(indent(nivel)).append("<").append(tag).append(">false</").append(tag).append(">\n");
        } else if (match("PR_NULL")) {
            consumir("PR_NULL");
            sb.append(indent(nivel)).append("<").append(tag).append(">null</").append(tag).append(">\n");
        } else {
            error("Valor no válido: '" + tokenActual().getTipo() + "'");
            panicMode("COMA", "R_LLAVE", "R_CORCHETE", "EOF");
        }
    }

    // lista-elementos => elemento lista-elementos'
    private void listaElementos(int nivel) {
        elemento(nivel);
        listaElementosPrima(nivel);
    }

    // lista-elementos' => , elemento lista-elementos' | ε
    private void listaElementosPrima(int nivel) {
        if (match("COMA")) {
            consumir("COMA");
            elemento(nivel);
            listaElementosPrima(nivel);
        }
    }

    // elemento dentro de un array se envuelve en <item>
    private void elemento(int nivel) {
        if (match("L_LLAVE")) {
            sb.append(indent(nivel)).append("<item>\n");
            consumir("L_LLAVE");
            if (!match("R_LLAVE")) {
                listaAtributos(nivel + 1);
            }
            consumir("R_LLAVE");
            sb.append(indent(nivel)).append("</item>\n");
        } else if (match("L_CORCHETE")) {
            sb.append(indent(nivel)).append("<item>\n");
            consumir("L_CORCHETE");
            if (!match("R_CORCHETE")) {
                listaElementos(nivel + 1);
            }
            consumir("R_CORCHETE");
            sb.append(indent(nivel)).append("</item>\n");
        } else {
            error("Se esperaba '{' o '[' pero se encontró '" + tokenActual().getTipo() + "'");
            panicMode("R_LLAVE", "R_CORCHETE", "COMA", "EOF");
        }
    }
}
