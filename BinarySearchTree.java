///////////////////////////////FILE HEADER//////////////////
// Name: Abhijeet Beedikar
// Title: P101 BinarySearchTree
// Instructor: Gary Dahl
// Course: CS 400
///////////////////////////////// CITATIONS /////////////////
// None
/////////////////////////////////////////////////////////////

/**
 * Represents a Binary Search Tree including certain methods associated with it
 * @param <T> Datatype of the data being stored in the binary search tree
 */
public class BinarySearchTree<T extends Comparable<T>> implements SortedCollection<T> {
    protected BinaryTreeNode<T> root;

    /**
     * Inserts a new data value into the sorted collection.
     *
     * @param data the new value being inserted
     * @throws NullPointerException if data argument is null, we do not allow null values to be stored
     *                              within a SortedCollection
     */
    public void insert(T data) throws NullPointerException {
        if (data == null) {
            throw new NullPointerException();
        } else if (root == null) {
            root = new BinaryTreeNode<>(data);
        } else {
            insertHelper(new BinaryTreeNode<>(data), root);
        }
    }

    /**
     * Performs the naive binary search tree insert algorithm to recursively insert the provided
     * newNode (which has already been initialized with a data value) into the provided tree/subtree.
     * When the provided subtree is null, this method does nothing.
     */
    protected void insertHelper(BinaryTreeNode<T> newNode, BinaryTreeNode<T> subtree) {
        if (newNode.getData().compareTo(subtree.getData()) <= 0) {
            if (subtree.childLeft() != null) {
                // moves to the next node in the hierarchy
                insertHelper(newNode, subtree.childLeft());
            } else {
                // replaces the null space with the new node
                newNode.setParent(subtree);
                subtree.setChildLeft(newNode);
            }
        } else {
            if (subtree.childRight() != null) {
                // moves to the next node in the hierarchy
                insertHelper(newNode, subtree.childRight());
            } else {
                // replaces the null space with the new node
                newNode.setParent(subtree);
                subtree.setChildRight(newNode);
            }
        }
    }

    /**
     * Check whether data is stored in the tree.
     *
     * @param data the value to check for in the collection
     * @return true if the collection contains data one or more times, and false otherwise
     */
    public boolean contains(Comparable<T> data) {
        if (data == null)
            return false;
        return containsHelper(data, root);
    }

    /**
     * Recursive helper method for contains method
     *
     * @param data    the value to check for in the collection
     * @param subtree current node in focus during the search process a node
     * @return true if node is found, false otherwise
     */
    private boolean containsHelper(Comparable<T> data, BinaryTreeNode<T> subtree) {
        if (subtree == null)
            return false;
        if (subtree.getData().equals(data))
            return true;
        else if (data.compareTo(subtree.getData()) <= 0)
            return containsHelper(data, subtree.childLeft());
        else
            return containsHelper(data, subtree.childRight());
    }

    /**
     * Counts the number of values in the collection, with each duplicate value being counted
     * separately within the value returned.
     *
     * @return the number of values in the collection, including duplicates
     */
    public int size() {
        if (root == null)
            return 0;
        return root.toInOrderString().split(",").length;
    }

    /**
     * Checks if the collection is empty.
     *
     * @return true if the collection contains 0 values, false otherwise
     */
    public boolean isEmpty() {
        return (root == null);
    }

    /**
     * Removes all values and duplicates from the collection.
     */
    public void clear() {
        root = null;
    }

}
