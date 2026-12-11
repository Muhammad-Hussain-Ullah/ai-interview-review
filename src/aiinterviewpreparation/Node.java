/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aiinterviewpreparation;

/**
 *
 * @author Muhammad Haris
 */

public class Node {

    Question data;
    Node left;
    Node right;

    public Node(Question data) {
        this.data = data;
        this.left = null;
        this.right = null;
    }
}