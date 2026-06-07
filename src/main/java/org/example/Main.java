package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import org.example.lexico.AnalizadorLexico;
import org.example.lexico.Token;
import org.example.semantico.Traductor;

public class Main {
    public static void main(String[] args) {
        String outputPath = "src/main/resources/output.txt";
        String basePath = System.getProperty("user.dir") + "/compiladores";

        AnalizadorLexico analizadorLexico = new AnalizadorLexico();
        List<Token> todosLosTokens = new ArrayList<>();

        try (
            BufferedReader br = new BufferedReader(
                new InputStreamReader(
                    Main.class.getClassLoader().getResourceAsStream("fuente.txt")
                )
            );
            BufferedWriter bw = new BufferedWriter(
                new FileWriter(basePath + "/src/main/resources/output.txt")
            );
        ) {
            String linea;
            int numLinea = 1;

            while ((linea = br.readLine()) != null) {
                int espacios = 0;
                while (espacios < linea.length() && Character.isWhitespace(linea.charAt(espacios))) {
                    espacios++;
                }

                List<Token> tokens = analizadorLexico.analizarLinea(linea);
                if (tokens == null) {
                    String msg = "Error léxico en línea " + numLinea;
                    System.err.println(msg);
                    bw.write(msg);
                } else {
                    todosLosTokens.addAll(tokens);
                    for (int i = 0; i < espacios; i++) bw.write(" ");
                    for (int i = 0; i < tokens.size(); i++) {
                        bw.write(tokens.get(i).getTipo());
                        if (i < tokens.size() - 1) bw.write(" ");
                    }
                }
                bw.newLine();
                numLinea++;
            }

            System.out.println("Análisis léxico completado. Archivo de salida generado en " + outputPath);

        } catch (IOException e) {
            e.printStackTrace();
        }

        todosLosTokens.add(new Token("EOF", "EOF"));
        Traductor traductor = new Traductor(todosLosTokens);
        String xml = traductor.traducir();

        try (BufferedWriter bwXml = new BufferedWriter(
                new FileWriter(basePath + "/src/main/resources/output.xml"))) {
            bwXml.write(xml);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
