
public class RedBlackTree<T extends Comparable<T>> extends BSTRotation<T>{
    //Node = RBT Node
    protected RBTNode<T> root = (RBTNode<T>) super.root;

    //Get color by typing: ((RBTNode<T>)this.root).is(Color)
    @Override
    public void insert(T data) throws NullPointerException {

	if (data == null) {
            throw new NullPointerException();
        }
	RBTNode<T> newNode = new RBTNode<T>(data);
	if (this.root == null) {
            //if the node being added to the tree is the root node, set it to black
            this.root = newNode;
	    ensureRedProperty(newNode);
        } else {
            if (!newNode.isRed()) newNode.flipColor();
            insertHelper(newNode, this.root);
	    ensureRedProperty(newNode);
        }

        //INSTRUCTIONS: 1) Use insertHelper method to initially insert a node then perform rotations accordingly
        // 2) Make sure the inserted node is of type red
        // 3) call ensureRedProperty() for every newly isnerted Node (except the root node whcih must be black) in order to check whether the tree after adding red node needs further rotations to conform to all tree norms
        // 4) if (root.isRed()) root.setBlack
    }
    /**
     * Checks if a new red node in the RedBlackTree causes a red property violation
     * by having a red parent. If this is not the case, the method terminates without
     * making any changes to the tree. If a red property violation is detected, then
     * the method repairs this violation and any additional red property violations
     * that are generated as a result of the applied repair operation.
     * @param newNode a newly inserted red node, or a node turned red by previous repair
     */
    protected void ensureRedProperty(RBTNode<T> newNode) {
	if (newNode.parent() == null && newNode.isRed()) newNode.flipColor();
	
        //Case 1: black parent (do nothing)

        //Case 2: red parent
        else if (newNode.parent().isRed()) {//newNode's parent cant be null as long as it is not the first node being added. Since this method is not called when there is only 1 node being added, we do not check for NullPointerException

            //newNode.parent().parent() cannot be null because that would mean that newNode.parent() is the root node, which means that it cannot be red

            //Case 2.3: Left uncle is black
            if (newNode.parent().isRightChild() && (newNode.parent().parent().childLeft() == null || !newNode.parent().parent().childLeft().isRed())) {
                if (!newNode.isRightChild()) { //Special SubCase: The New node, parent and grandparent are not aligned in a single line
                    rotate(newNode,newNode.parent());
                    newNode.flipColor();
                    newNode.parent().flipColor();
                    rotate(newNode,newNode.parent());
                    if (newNode.parent() == null) this.root = newNode;
                } else {
                    newNode.parent().flipColor();
                    newNode.parent().parent().flipColor();
                    rotate(newNode.parent(),newNode.parent().parent());
                    if (newNode.parent().parent() == null) this.root = newNode.parent();

                }
            }

            //Case 2.4: Right uncle is black
            else if (!newNode.parent().isRightChild() && (newNode.parent().parent().childRight() == null || !newNode.parent().parent().childRight().isRed())) {
                if (newNode.isRightChild()) { //Special SubCase: The New node, parent and grandparent are not aligned in a single line
                    rotate(newNode,newNode.parent());
                    newNode.flipColor();
                    newNode.parent().flipColor();
                    rotate(newNode,newNode.parent());
                    if (newNode.parent() == null) this.root = newNode;
                } else {
                    newNode.parent().flipColor();
                    newNode.parent().parent().flipColor();
                    rotate(newNode.parent(),newNode.parent().parent());
                    if (newNode.parent().parent() == null) this.root = newNode.parent();
                }

            }
            //Case 2.1: Left uncle is red
            else if (newNode.parent().isRightChild() && newNode.parent().parent().childLeft().isRed()) {
                newNode.parent().parent().childLeft().flipColor(); //color of left uncle changes to black
                newNode.parent().parent().flipColor(); //color changes to red (since parent of a red parent has to be black)
                newNode.parent().flipColor(); //color of parent changes to black

                //base case
                if (newNode.parent().parent() == this.root) this.root.flipColor(); //color of grandparent always becomes red when solving this case, flipping it thus changes the root back to black

                //recursive case
                else if (newNode.parent().parent().parent().isRed()) ensureRedProperty(newNode.parent().parent());
            }

            //Case 2.2: Right uncle is red
            else if (!newNode.parent().isRightChild() && newNode.parent().parent().childRight().isRed()) {

                    newNode.parent().parent().childRight().flipColor(); //color of right uncle changes to black
                    newNode.parent().parent().flipColor(); //color changes to red (since parent of a red parent has to be black)
                    newNode.parent().flipColor(); //color of parent changes to black

                    //base case
                    if (newNode.parent().parent() == this.root) this.root.flipColor(); //color of grandparent always becomes red when solving this case, flipping it thus changes the root back to black

                    // recursive case
                    else if (newNode.parent().parent().parent().isRed()) ensureRedProperty(newNode.parent().parent());
            }

        }
    }
}
