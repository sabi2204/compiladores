package org.example.sintactico;

import org.example.lexico.Token;
import java.util.List;

public class AnalizadorSintactico {
    private List<Token> tokens;
    private int pos;
    private boolean hayErrores;

    public AnalizadorSintactico(List<Token> tokens) {
        this.tokens = tokens;
        this.pos = 0;
        this.hayErrores = false;
    }

    private Token tokenActual() {
        if (pos < tokens.size()) return tokens.get(pos);
        return new Token("EOF", "EOF");
    }

    private boolean match(String tipo) {
        return tokenActual().getTipo().equals(tipo);
    }

    private void consumir(String tipo) {
        if (match(tipo)) {
            pos++;
        } else {
            error("Se esperaba '" + tipo + "' pero se encontró '" + tokenActual().getTipo() + "'");
        }
    }

    private void error(String mensaje) {
        hayErrores = true;
        System.out.println("Error sintáctico: " + mensaje);
    }

    private void panicMode(String... sincronizadores) {
        while (!match("EOF")) {
            for (String s : sincronizadores) {
                if (match(s)) return;
            }
            pos++;
        }
    }

    public void analizar() {
        json();
        if (!hayErrores) {
            System.out.println("El archivo es sintácticamente correcto.");
        }
    }

    // json => elemento EOF
    private void json() {
        element();
        consumir("EOF");
    }

    // elemento => objeto | arreglo
    private void element() {
        if (match("L_LLAVE")) {
            object();
        } else if (match("L_CORCHETE")) {
            array();
        } else {
            error("Se esperaba '{' o '[' pero se encontró '" + tokenActual().getTipo() + "'");
            panicMode("R_LLAVE", "R_CORCHETE", "COMA", "EOF");
        }
    }

    // arreglo => [ lista-elementos ] | [ ]
    private void array() {
        consumir("L_CORCHETE");
        if (!match("R_CORCHETE")) {
            elementList();
        }
        consumir("R_CORCHETE");
    }

    // lista-elementos => elemento lista-elementos'
    private void elementList() {
        element();
        elementListPrima();
    }

    // lista-elementos' => , elemento lista-elementos' | ε
    private void elementListPrima() {
        if (match("COMA")) {
            consumir("COMA");
            element();
            elementListPrima();
        }
    }

    // objeto => { lista-atributos } | { }
    private void object() {
        consumir("L_LLAVE");
        if (!match("R_LLAVE")) {
            attributesList();
        }
        consumir("R_LLAVE");
    }

    // lista-atributos => atributo lista-atributos'
    private void attributesList() {
        attribute();
        attributesListPrima();
    }

    // lista-atributos' => , atributo lista-atributos' | ε
    private void attributesListPrima() {
        if (match("COMA")) {
            consumir("COMA");
            attribute();
            attributesListPrima();
        }
    }

    // atributo => STRING : valor-atributo
    private void attribute() {
        try {
            consumir("STRING");
            consumir("DOS_PUNTOS");
            attributeValue();
        } catch (Exception e) {
            error("Error en atributo: " + e.getMessage());
            panicMode("COMA", "R_LLAVE", "EOF");
        }
    }

    // valor-atributo => elemento | STRING | NUMBER | true | false | null
    private void attributeValue() {
        if (match("L_LLAVE") || match("L_CORCHETE")) {
            element();
        } else if (match("STRING")) {
            consumir("STRING");
        } else if (match("NUMBER")) {
            consumir("NUMBER");
        } else if (match("PR_TRUE")) {
            consumir("PR_TRUE");
        } else if (match("PR_FALSE")) {
            consumir("PR_FALSE");
        } else if (match("PR_NULL")) {
            consumir("PR_NULL");
        } else {
            error("Valor no válido: '" + tokenActual().getTipo() + "'");
            panicMode("COMA", "R_LLAVE", "R_CORCHETE", "EOF");
        }
    }
}
