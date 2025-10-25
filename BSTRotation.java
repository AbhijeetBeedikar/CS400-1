//////////////////////////////////FILE HEADER/////////////////////////
// Name: Abhijeet Beedikar
// Class: CS 400
// Instructor: Gary Dahl
////////////////////////////////CITATIONS///////////////////////////
// People: None
//
// Sources:
// Things to include in tester methods: https://canvas.wisc.edu/courses/447802/assignments/2620587#overview
///////////////////////////////////////////////////////////////////

/**
 * Class that contains the rotation method for a Binary Search Tree
 * @param <T> Datatype that must be of type Comparable
 */
public class BSTRotation<T extends Comparable<T>> extends BinarySearchTree<T>{
    /**
     * Performs the rotation operation on the provided nodes within this tree.
     * When the provided child is a left child of the provided parent, this
     * method will perform a right rotation. When the provided child is a right
     * child of the provided parent, this method will perform a left rotation.
     * When the provided nodes are not related in one of these ways, this
     * method will either throw a NullPointerException: when either reference is
     * null, or otherwise will throw an IllegalArgumentException.
     *
     * @param child is the node being rotated from child to parent position
     * @param parent is the node being rotated from parent to child position
     * @throws NullPointerException when either passed argument is null
     * @throws IllegalArgumentException when the provided child and parent
     *     nodes are not initially (pre-rotation) related that way
     */
    protected void rotate(BinaryTreeNode<T> child, BinaryTreeNode<T> parent)
            throws NullPointerException, IllegalArgumentException {
        if (child == null || parent == null) throw new NullPointerException();
        if (child.parent() == null || !child.parent().equals(parent)) throw new IllegalArgumentException();

        //right rotation
        if (parent.childLeft() != null && parent.childLeft().equals(child)){
            BinaryTreeNode<T> rightChild = child.childRight();
            BinaryTreeNode<T> grandparent = child.parent().parent();

            //correctly shifting the right child of the child node being rotated
            parent.setChildLeft(rightChild);
            if (rightChild != null) rightChild.setParent(parent);

            //correctly switching the positions of the child and parent nodes
            child.setChildRight(parent);
            parent.setParent(child);
            //rotation between parent and child where parent is not the root
            if (grandparent != null) {
                if (parent.equals(grandparent.childLeft())) {
                    grandparent.setChildLeft(child);
                } else {
                    grandparent.setChildRight(child);
                }
            }
            child.setParent(grandparent);

        }

        //left rotation
        else if (parent.childRight() != null && parent.childRight().equals(child)){
            BinaryTreeNode<T> leftChild = child.childLeft();
            BinaryTreeNode<T> grandparent = child.parent().parent();


            //correctly shifting the left child of the child node being rotated
            parent.setChildRight(leftChild);
            if (leftChild != null) leftChild.setParent(parent);


            //correctly switching the positions of the child and parent nodes
            child.setChildLeft(parent);
            parent.setParent(child);


            //rotation between parent and child where parent is not the root
            if (grandparent != null) {
                if (parent.equals(grandparent.childRight())) {
                    grandparent.setChildRight(child);
                } else {
                    grandparent.setChildLeft(child);
                }
            }
            child.setParent(grandparent);
        }
    }
}
