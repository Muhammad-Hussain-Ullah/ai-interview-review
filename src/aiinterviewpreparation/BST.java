/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package aiinterviewpreparation;

/**
 *
 * @author Muhammad Haris
 */

public class BST {

    Node root;

    public BST() {
        this.root = null;
    }

    public void add(Question data) {
        root = myAdd(root, data);
    }

    public Node myAdd(Node root, Question data) {

        if (root == null) {

            Node newNode = new Node(data);
            root = newNode;

        } else {

            if (data.key < root.data.key) {

                root.left = myAdd(root.left, data);

            } else if (data.key > root.data.key) {

                root.right = myAdd(root.right, data);

            }

        }

        return root;
    }

    public void inOrderTT(Node root) {

        if (root == null)
            return;

        inOrderTT(root.left);

        root.data.displayQuestion();

        System.out.println();

        inOrderTT(root.right);
    }
    public void collectInOrder(Node root, java.util.List<Question> out) {
    if (root == null) return;
    collectInOrder(root.left, out);
    out.add(root.data);
    collectInOrder(root.right, out);
}
}