package sn.sunusante.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Exécute un script SQL (fichiers de {@code database/}) via JDBC. Gère les commentaires {@code --}
 * et la directive {@code DELIMITER} utilisée pour les triggers, comme le client mysql et phpMyAdmin.
 */
public final class ScriptSql {

    private ScriptSql() {
    }

    public static List<String> decouper(String script) {
        List<String> instructions = new ArrayList<>();
        String delimiteur = ";";
        StringBuilder courante = new StringBuilder();
        for (String brute : script.replace("﻿", "").split("\\R")) {
            String ligne = sansCommentaireFinal(brute);
            String nette = ligne.strip();
            if (nette.isEmpty() || nette.startsWith("--")) {
                continue;
            }
            if (nette.toUpperCase().startsWith("DELIMITER ")) {
                delimiteur = nette.substring("DELIMITER ".length()).strip();
                continue;
            }
            courante.append(ligne).append('\n');
            if (nette.endsWith(delimiteur)) {
                String instr = courante.toString().strip();
                instr = instr.substring(0, instr.length() - delimiteur.length()).strip();
                if (!instr.isEmpty()) {
                    instructions.add(instr);
                }
                courante.setLength(0);
            }
        }
        if (!courante.toString().isBlank()) {
            instructions.add(courante.toString().strip());
        }
        return instructions;
    }

    /** Retire un commentaire « -- … » de fin de ligne, sauf s'il est dans une chaîne entre apostrophes. */
    static String sansCommentaireFinal(String ligne) {
        boolean dansChaine = false;
        for (int i = 0; i < ligne.length(); i++) {
            char c = ligne.charAt(i);
            if (c == '\'') {
                dansChaine = !dansChaine; // '' (apostrophe doublée) bascule deux fois : correct
            } else if (!dansChaine && c == '-' && i + 1 < ligne.length() && ligne.charAt(i + 1) == '-'
                    && (i + 2 == ligne.length() || Character.isWhitespace(ligne.charAt(i + 2)))) {
                return ligne.substring(0, i);
            }
        }
        return ligne;
    }

    public static void executer(Connection c, String script) throws SQLException {
        try (Statement st = c.createStatement()) {
            for (String instruction : decouper(script)) {
                st.execute(instruction);
            }
        }
    }
}
