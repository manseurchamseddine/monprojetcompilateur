/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package projetcompilation;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author e
 */
import java.io.*;
import java.util.*;

class TOKEN {

    public String lexeme;
    public TYPETOKEN token;

    public TOKEN(String lexeme, TYPETOKEN token) {
        this.lexeme = lexeme;
        this.token = token;
    }

    public enum TYPETOKEN {
        FOR, IF, ELSE, ELIF, WHILE, BREAK, CONTINUE, CLASS,
        TYPE,
        IDENTIFIER, NUMBER, CHAINE, TRUE, FALSE,
        EQUALS, ASSIGN, PLUS, MINUS, MULT, DIV, MOD,
        PLUSEQ, MINUSEQ, MULTEQ, DIVEQ, MODEQ,
        EQEQ, NEQ, LT, GT, LTE, GTE,
        LPAREN, RPAREN, LBRACE, RBRACE,
        SEMICOLON, COMMA, DOT, COLON,
        INDENT, DEDENT, NEWLINE,
        EOF
    }
}

public class Monlexeur {

    int i = 0;
    int compteur;
    String code;
    int espace;
    String mot;

    private List<TOKEN> tokens;
    private int p = 0;
    private boolean error = false;

    public Monlexeur(String code) {
        this.code = code;
        compteur = 0;
        espace = 0;
        mot = "";
    }

    // ---------- LEXER ----------

    public void eviteespace() {
        while (i < code.length() && (code.charAt(i) == ' ' || code.charAt(i) == '\t')) i++;
    }

    public boolean c_un_chiffre(char n) { return n >= '0' && n <= '9'; }

    public String incrementerNBR() {
        String mot1 = "";
        while (i < code.length() && c_un_chiffre(code.charAt(i))) {
            mot1 += code.charAt(i);
            i++;
        }
        return mot1;
    }

    public boolean c_un_caractere(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || c == '_';
    }

    public String avancer() {
        String mot1 = "";
        while (i < code.length() && (c_un_caractere(code.charAt(i)) || c_un_chiffre(code.charAt(i)))) {
            mot1 += code.charAt(i);
            i++;
        }
        return mot1;
    }

    public List<TOKEN> analyser() {
        List<TOKEN> tokens = new ArrayList<>();
        while (true) {
            if (i >= code.length()) break;
            eviteespace();
            if (i >= code.length()) break;

            char c = code.charAt(i);

            if (c_un_caractere(c)) {
                StringBuilder sb = new StringBuilder();
                sb.append(c); i++;
                sb.append(avancer());
                mot = sb.toString();
                tokens.add(reconnaitreMotCleOuIdentifiant(mot));
                continue;
            } 
            else if ("=+-*/%!><():,{};\n\"'.".indexOf(c) >= 0) {

                if (c == '\n') {
                    i++;
                    tokens.add(new TOKEN("\n", TOKEN.TYPETOKEN.NEWLINE));
                    continue;
                }

                if (c == '"' || c == '\'') {
                    char quote = c; i++;
                    StringBuilder sb = new StringBuilder();
                    while (i < code.length() && code.charAt(i) != quote) {
                        sb.append(code.charAt(i)); i++;
                    }
                    if (i < code.length()) i++;
                    tokens.add(new TOKEN(quote + sb.toString() + quote, TOKEN.TYPETOKEN.CHAINE));
                    continue;
                }

                String motOp = "" + c; 
                i++;

                if (c == '{') tokens.add(new TOKEN("{", TOKEN.TYPETOKEN.LBRACE));
                else if (c == '}') tokens.add(new TOKEN("}", TOKEN.TYPETOKEN.RBRACE));
                else {
                    if (i < code.length() && "=+-*/%><!".indexOf(c) >= 0 && code.charAt(i) == '=') {
                        motOp += "="; i++;
                    }
                    tokens.add(reconnaitreOperateur(motOp));
                }
                continue;
            } 
            else if (c_un_chiffre(c)) {
                StringBuilder sb = new StringBuilder(); sb.append(c); i++;
                sb.append(incrementerNBR());
                tokens.add(new TOKEN(sb.toString(), TOKEN.TYPETOKEN.NUMBER));
                continue;
            }

            i++;
        }
        tokens.add(new TOKEN("EOF", TOKEN.TYPETOKEN.EOF));
        return tokens;
    }

    private TOKEN reconnaitreMotCleOuIdentifiant(String mot) {
        if (mot.equals("for")) return new TOKEN(mot, TOKEN.TYPETOKEN.FOR);
        if (mot.equals("if")) return new TOKEN(mot, TOKEN.TYPETOKEN.IF);
        if (mot.equals("else")) return new TOKEN(mot, TOKEN.TYPETOKEN.ELSE);
        if (mot.equals("elif")) return new TOKEN(mot, TOKEN.TYPETOKEN.ELIF);
        if (mot.equals("true")) return new TOKEN(mot, TOKEN.TYPETOKEN.TRUE);
        if (mot.equals("false")) return new TOKEN(mot, TOKEN.TYPETOKEN.FALSE);
        if (mot.equals("int") || mot.equals("float") || mot.equals("double") 
            || mot.equals("char") || mot.equals("boolean") || mot.equals("String"))
            return new TOKEN(mot, TOKEN.TYPETOKEN.TYPE);

        return new TOKEN(mot, TOKEN.TYPETOKEN.IDENTIFIER);
    }

    private TOKEN reconnaitreOperateur(String mot) {
        if (mot.equals("=")) return new TOKEN(mot, TOKEN.TYPETOKEN.EQUALS);
        if (mot.equals("+")) return new TOKEN(mot, TOKEN.TYPETOKEN.PLUS);
        if (mot.equals("-")) return new TOKEN(mot, TOKEN.TYPETOKEN.MINUS);
        if (mot.equals("*")) return new TOKEN(mot, TOKEN.TYPETOKEN.MULT);
        if (mot.equals("/")) return new TOKEN(mot, TOKEN.TYPETOKEN.DIV);
        if (mot.equals("%")) return new TOKEN(mot, TOKEN.TYPETOKEN.MOD);
        if (mot.equals("(")) return new TOKEN(mot, TOKEN.TYPETOKEN.LPAREN);
        if (mot.equals(")")) return new TOKEN(mot, TOKEN.TYPETOKEN.RPAREN);
        if (mot.equals(":")) return new TOKEN(mot, TOKEN.TYPETOKEN.COLON);
        if (mot.equals(",")) return new TOKEN(mot, TOKEN.TYPETOKEN.COMMA);
        if (mot.equals(".")) return new TOKEN(mot, TOKEN.TYPETOKEN.DOT);
        if (mot.equals(";")) return new TOKEN(mot, TOKEN.TYPETOKEN.SEMICOLON);
        return null;
    }

    // ---------- PARSER ----------

    private void skipNewlines() {
        while(p < tokens.size() && tokens.get(p).token == TOKEN.TYPETOKEN.NEWLINE) p++;
    }

    private boolean peek(TOKEN.TYPETOKEN t){
        return p < tokens.size() && tokens.get(p).token == t;
    }

    private boolean accept(TOKEN.TYPETOKEN t){
        if (peek(t)) { p++; return true; }
        return false;
    }

    private void expect(TOKEN.TYPETOKEN t, String msg){
        if (!accept(t)) error(msg);
    }

    private void error(String msg){
        if (!error) System.err.println(msg + " (position " + p + ")");
        error = true;
    }

    private boolean isType(TOKEN.TYPETOKEN t){
        return t == TOKEN.TYPETOKEN.TYPE;
    }

    public void PROGRAM(List<TOKEN> tokensParam) {
        this.tokens = tokensParam != null ? tokensParam : analyser();
        p = 0; 
        error = false;
        skipNewlines();
        STATEMENT_LIST();
        if (!error && p < tokens.size() && tokens.get(p).token == TOKEN.TYPETOKEN.EOF)
            System.out.println("Programme accepte");
        else
            System.err.println("Programme NON accepte (position " + p + ")");
    }

    public void STATEMENT_LIST() {
        skipNewlines();
        while(!error && p < tokens.size() &&
              (peek(TOKEN.TYPETOKEN.FOR) || peek(TOKEN.TYPETOKEN.IDENTIFIER) 
               || isType(tokens.get(p).token))) {
            STATEMENT();
            skipNewlines();
        }
    }

    public void STATEMENT() {
        if (peek(TOKEN.TYPETOKEN.FOR)) { 
            FOR_EACH(); 
        } else {
            SIMPLE_STMT();
        }
    }

    public void SIMPLE_STMT() {
        if (isType(tokens.get(p).token)) { VAR_DECL(); expect(TOKEN.TYPETOKEN.SEMICOLON,"';' attendu"); return; }
        if (peek(TOKEN.TYPETOKEN.IDENTIFIER)) { ASSIGN(); expect(TOKEN.TYPETOKEN.SEMICOLON,"';' attendu"); return; }
        EXPR(); expect(TOKEN.TYPETOKEN.SEMICOLON,"';' attendu");
    }

    public void VAR_DECL() {
        TYPE();
        expect(TOKEN.TYPETOKEN.IDENTIFIER,"Identifiant attendu");
        if (accept(TOKEN.TYPETOKEN.EQUALS)) EXPR();
    }

    public void ASSIGN() {
        expect(TOKEN.TYPETOKEN.IDENTIFIER,"Identifiant attendu");
        expect(TOKEN.TYPETOKEN.EQUALS,"'=' attendu");
        EXPR();
    }

    public void EXPR() { ADD_EXPR(); }
    public void ADD_EXPR() { TERM(); while (accept(TOKEN.TYPETOKEN.PLUS) || accept(TOKEN.TYPETOKEN.MINUS)) TERM(); }
    public void TERM() { FACTOR(); while (accept(TOKEN.TYPETOKEN.MULT) || accept(TOKEN.TYPETOKEN.DIV)) FACTOR(); }

    public void FACTOR() {
        if (accept(TOKEN.TYPETOKEN.NUMBER) || accept(TOKEN.TYPETOKEN.TRUE) || accept(TOKEN.TYPETOKEN.FALSE)
            || accept(TOKEN.TYPETOKEN.CHAINE)) return;

        if (accept(TOKEN.TYPETOKEN.LPAREN)) {
            EXPR();
            expect(TOKEN.TYPETOKEN.RPAREN,"')' attendu");
            return;
        }

        if (accept(TOKEN.TYPETOKEN.IDENTIFIER)) return;

        error("Facteur invalide");
    }

    public void TYPE() {
        if (isType(tokens.get(p).token)) p++;
        else error("Type attendu");
    }

    
    public void FOR_EACH() {
        expect(TOKEN.TYPETOKEN.FOR,"for attendu");
        expect(TOKEN.TYPETOKEN.LPAREN,"'(' attendu");
        TYPE();
        expect(TOKEN.TYPETOKEN.IDENTIFIER,"Identifiant attendu");
        expect(TOKEN.TYPETOKEN.COLON,"':' attendu");
        EXPR();
        expect(TOKEN.TYPETOKEN.RPAREN,"')' attendu");

        if (accept(TOKEN.TYPETOKEN.LBRACE)) {
            STATEMENT_LIST();
            expect(TOKEN.TYPETOKEN.RBRACE,"'}' attendu");
        } else {
            SIMPLE_STMT();
        }
    }

    

    public static void main(String[] args) {
        String cheminFichier = "C:\\Users\\e\\OneDrive\\Bureau\\moncode.txt";
        if(args.length > 0) cheminFichier = args[0];

        StringBuilder code = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(cheminFichier))) {
            String ligne;
            while((ligne = br.readLine()) != null) code.append(ligne).append("\n");
        } catch(IOException e){
            e.printStackTrace();
            return;
        }

        Monlexeur lexer = new Monlexeur(code.toString());
        List<TOKEN> toks = lexer.analyser();

        System.out.println("MES TOKEN");
        for(TOKEN t : toks)
            System.out.println("Lexeme : " + t.lexeme + "   |   Type : " + t.token);

        lexer.PROGRAM(toks);
    }
}

create Main.java
