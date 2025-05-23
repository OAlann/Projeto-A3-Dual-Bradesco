package com.bradesco.safeid.util;

public class ScoreCalculator {

    // Método simples para calcular o score final (pode ser aprimorado com ML)
    public static double calculateFinalScore(double... scores) {
        if (scores == null || scores.length == 0) {
            return 0.0;
        }
        double sum = 0;
        for (double score : scores) {
            sum += score;
        }
        // Retorna a média dos scores.
        // Em um cenário real, um modelo de ML seria treinado para combinar esses scores
        // de forma mais sofisticada, atribuindo pesos diferentes ou identificando padrões.
        return sum / scores.length;
    }
}
