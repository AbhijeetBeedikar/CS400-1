Song.class: Song.java
	javac Song.java


Backend.class: Backend.java BackendInterface.class IterableSortedCollection.class IterableRedBlackTree.class Song.class
	javac Backend.java


IterableRedBlackTree.class: IterableRedBlackTree.java RedBlackTree.class
	javac IterableRedBlackTree.java


RedBlackTree.class: RedBlackTree.java BSTRotation.class RBTNode.class
	javac RedBlackTree.java


RBTNode.class: RBTNode.java BinaryTreeNode.class
	javac RBTNode.java


BinaryTreeNode.class: BinaryTreeNode.java
	javac BinaryTreeNode.java


BSTRotation.class: BSTRotation.java BinarySearchTree.class
	javac BSTRotation.java


BinarySearchTree.class: BinarySearchTree.java BinaryTreeNode.class SortedCollection.class
	javac BinarySearchTree.java


SortedCollection.class: SortedCollection.java
	javac SortedCollection.java

Frontend.class: Frontend.java FrontendInterface.class BackendInterface.class
	javac Frontend.java


IterableSortedCollection.class: IterableSortedCollection.java SortedCollection.class
	javac IterableSortedCollection.java


FrontendInterface.class: FrontendInterface.java
	javac FrontendInterface.java

BackendInterface.class: BackendInterface.java
	javac BackendInterface.java


App.class: App.java Backend.class Frontend.class
	javac App.java


BackendTests.class: BackendTests.java Backend.class TextUITester.class Frontend.class Tree_Placeholder.class
	javac -cp .:../junit5.jar BackendTests.java

Tree_Placeholder.class: Tree_Placeholder.java IterableSortedCollection.class
	javac Tree_Placeholder.java

TextUITester.class: TextUITester.java
	javac TextUITester.java


runApplication: App.class
	java App


runAllTests: BackendTests.class
	java -jar ../junit5.jar -cp . -c BackendTests


clean:
	rm -rf *.class
