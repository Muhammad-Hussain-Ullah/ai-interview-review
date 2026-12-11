/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aiinterviewpreparation;

/**
 *
 * @author Muhammad Haris
 */
public class Question {

    int key;
    String question;
    String difficulty;

    public Question(int key, String question, String difficulty) {
        this.key = key;
        this.question = question;
        this.difficulty = difficulty;
    }

    public void displayQuestion() {
        System.out.println("Difficulty: " + difficulty);
        System.out.println("Question: " + question);
    }
}
