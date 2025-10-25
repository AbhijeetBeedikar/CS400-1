import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class BackendTests {
    // Note: In backendTest1() and backendTest2(), direct comparison with manually created Lists is
    // done to ensure that the List of Songs returned are in increasing order of energy levels. This
    // is not the case with backendTest3() as the order of Songs returned does not matter in this case
    @Test
    public void backendTest1() {
        // -------getRange() TEST-------
        Backend test = new Backend(new Tree_Placeholder());

        // Edge Case: getRange must retrieve names of those Songs that match the low and high energy
        // levels inclusive
        List<String> compare = test.getRange(75, 87);
        List<String> expected = new ArrayList<String>();
        expected.add("Cake By The Ocean");
        expected.add("BO$$");
        assertEquals(false, !expected.equals(compare), "getRange() Edge Case Failed");


        // null case
        List<String> expected3 = new ArrayList<String>();
        expected3.add("Cake By The Ocean");
        expected3.add("BO$$");
        expected3.add("A L I E N S");
        assertEquals(false, !expected3.equals(test.getRange(null, null)), "getRange() Null Case Failed");

        // out of bounds cases
        assertEquals(false, !test.getRange(100, null).isEmpty(), "getRange() Out of Bounds Case Failed");
        assertEquals(false, !test.getRange(null, 0).isEmpty(), "getRange() Out of Bounds Case Failed");

        // Normal functioning
        List<String> compare2 = test.getRange(85, 100);
        List<String> expected2 = new ArrayList<String>();
        expected2.add("BO$$");
        expected2.add("A L I E N S");
        assertEquals(false, !expected2.equals(compare2), "getRange() Normal Functioning Case Failed");
    }

    @Test
    public void backendTest2() {
        // -------filterSongs() TEST-------
        Backend test = new Backend(new Tree_Placeholder());

        test.getRange(85, 100);
        // Edge Case: Method should return only the Songs that have a greater energy level, not equal
        List<String> a = test.filterSongs(77);
        assertEquals(false, !a.contains("BO$$") || a.contains("Cake By The Ocean") || a.contains("A L I E N S"), "filterSongs() Edge Case Failed");

        // Normal functioning (assuming a set energy range exists)
        List<String> b = test.filterSongs(76);
        assertEquals(false, !b.contains("BO$$") || b.contains("Cake By The Ocean") || b.contains("A L I E N S"), "filterSongs() Normal Functioning Case Failed");

        // checks if threshold remains
        List<String> compare = test.getRange(null, null);
        List<String> expected = new ArrayList<String>();
        expected.add("Cake By The Ocean");
        expected.add("BO$$");
        assertEquals(false, !expected.equals(compare), "filterSongs() threshold does not remain permanently");

        // Normal functioning (assuming a set energy range does not exist)
        List<String> c = test.filterSongs(30);
        assertEquals(false, !c.contains("BO$$") || !c.contains("Cake By The Ocean") || !c.contains("A L I E N S"), "filterSongs() Normal Functioning Case Failed");

        // Out of bounds case
        assertEquals(false, !test.filterSongs(90).isEmpty(), "filterSongs() Out of Bounds Case Failed");

        // null case
        List<String> expected1 = new ArrayList<String>();
        expected1.add("Cake By The Ocean");
        expected1.add("BO$$");
        expected1.add("A L I E N S");
        assertEquals(false, !expected1.equals(test.filterSongs(null)), "filterSongs() Null Case Failed");

        // to check if threshold value remains changed
        assertEquals(false, !expected1.equals(test.getRange(null, null)), "getRange() does not implement threshold filter");
    }

    @Test
    public void backendTest3() {
        // -------readData() TEST-------
        Backend test = new Backend(new Tree_Placeholder());
        try {
            test.readData("songs.csv");
            // verifying correct energy level and complex title
            test.filterSongs(null);
            assertEquals(false, !test.getRange(44, 44).get(0).equals("Kills You Slowly"), "readData() did not correctly read energy level and Song title");

            // verifying correct danceability level
            test.getRange(null, null);
            List<String> expected = new ArrayList<String>();
            expected.add("Cake By The Ocean");
            expected.add("BO$$");
            List<String> expected1 = new ArrayList<String>();
            expected1.add("Kills You Slowly");
            expected1.add("Cake By The Ocean");
            expected1.add("BO$$");
            assertEquals(false, !expected1.equals(test.filterSongs(69)) || !expected.equals(test.filterSongs(70)), "readData() did not correctly read danceability");

        } catch (IOException e) {
            e.printStackTrace();
        }


        // -------fiveMost() TEST-------
        // Cannot be tested in depth due to lack of ability to access the years from tester class

        // ensuring that a maximum of 5 values are returns
        assertEquals(false, test.fiveMost().size() > 5, "fiveMost() returns more than 5 values");
    }

    /**
     * Tests the show most recent operation.
     */
    @Test
    public void test1Integration() {
        //commands to be tested
        TextUITester tester = new TextUITester("load IntegrationTest.csv\nshow most recent\nquit");

        //setting up frontend environment
        IterableSortedCollection<Song> tree = new IterableRedBlackTree<Song>();
        BackendInterface backend = new Backend(tree);
        Frontend frontend = new Frontend(new Scanner(System.in), backend);
        frontend.runCommandLoop();

        //test
        String output = tester.checkOutput();
        assertTrue(output.contains("[Team, All of Me, ,\"Kills \",You, Slowly\",, Happy - From \"Despicable Me 2\", She Looks So Perfect]") && output.contains("Show most recent displayed successfully"));
    }

    /**
     * Tests the energy operation (both energy MIN to MAX and energy MAX).
     * 
     * Fails because the Frontend show MAX method does not work correctly for any valid MAX value
     * Error: Cannot invoke "java.util.List.get(int)" because "<local3>" is null
     */
    @Test
    public void test2Integration() {
        // -------energy MIN to MAX-------
        //commands to be tested
        TextUITester tester = new TextUITester("load IntegrationTest.csv\nenergy 95 to 100\nshow 10\nquit");

        //setting up frontend environment
        IterableSortedCollection<Song> tree = new IterableRedBlackTree<Song>();
        BackendInterface backend = new Backend(tree);
        Frontend frontend = new Frontend(new Scanner(System.in), backend);
        frontend.runCommandLoop();

        //test
        String output = tester.checkOutput();
        assertTrue(output.contains("Show MAX_COUNT displayed successfully") && output.contains("[She Looks So Perfect, How Ya Doin'? (feat. Missy Elliott), Written in the Stars (feat. Eric Turner), All The Right Moves, Rock N Roll, Pom Poms, Hello]"));

        //-------energy MAX-------
        //commands to be tested
        TextUITester tester1 = new TextUITester("load IntegrationTest.csv\ndanceability 23\nenergy 39\nshow 10\nquit");

        //setting up frontend environment
        IterableSortedCollection<Song> tree1 = new IterableRedBlackTree<Song>();
        BackendInterface backend1 = new Backend(tree1);
        Frontend frontend1 = new Frontend(new Scanner(System.in), backend1);
        frontend1.runCommandLoop();

        String output1 = tester1.checkOutput();
        assertTrue(output.contains("Show MAX_COUNT displayed successfully") && output1.contains("[Not About Angels, Say Something, Clown, All of Me, Someone Like You, Foolish Games]"));

    }

    /**
     * Tests the danceability operation
     * 
     * Fails because the Frontend show MAX method does not work correctly for any valid MAX value
     * Error: Cannot invoke "java.util.List.get(int)" because "<local3>" is null
     */
    @Test
    public void test3Integration() {
        //-------plain danceability filter-------
        //commands to be tested
        TextUITester tester = new TextUITester("load IntegrationTest.csv\ndanceability 85\nshow 10\nquit");

        //setting up frontend environment
        IterableSortedCollection<Song> tree = new IterableRedBlackTree<Song>();
        BackendInterface backend = new Backend(tree);
        Frontend frontend = new Frontend(new Scanner(System.in), backend);
        frontend.runCommandLoop();

        //test
        String output = tester.checkOutput();
        assertTrue(output.contains("Show MAX_COUNT displayed successfully") && output.contains("[Treasure, Fancy, Come Get It Bae]"));

        //-------danceability filter added after energy filter-------
        //commands to be tested
        TextUITester tester1 = new TextUITester("load IntegrationTest.csv\nenergy 95 to 100\ndanceability 60\nshow 5\nquit");
        IterableSortedCollection<Song> tree1 = new IterableRedBlackTree<Song>();
        BackendInterface backend1 = new Backend(tree1);
        Frontend frontend1 = new Frontend(new Scanner(System.in), backend1);
        frontend1.runCommandLoop();

        String output1 = tester1.checkOutput();
        System.out.println(output1);
        assertTrue(output.contains("Show MAX_COUNT displayed successfully") && output1.contains("[Written in the Stars (feat. Eric Turner), Pom Poms, Hello]"));
    }

    /**
     * Tests whether the app runs commands that are not supposed to run
     */
    @Test
    public void test4Integration() {
        //-------energy MAX to MIN error case-------
        //commands to be tested
        TextUITester tester = new TextUITester("load IntegrationTest.csv\nenergy 90 to 10\nshow most recent\nquit");

        //setting up frontend environment
        IterableSortedCollection<Song> tree = new IterableRedBlackTree<Song>();
        BackendInterface backend = new Backend(tree);
        Frontend frontend = new Frontend(new Scanner(System.in), backend);
        frontend.runCommandLoop();

        //test
        String output = tester.checkOutput();
        assertTrue(output.contains("[]") && output.contains("Show most recent displayed successfully"));

        //-------Negative energy MAX command error case-------
        //commands to be tested
        TextUITester tester1 = new TextUITester("load IntegrationTest.csv\nenergy -1\nshow most recent\nquit");

        //setting up frontend environment
        IterableSortedCollection<Song> tree1 = new IterableRedBlackTree<Song>();
        BackendInterface backend1 = new Backend(tree1);
        Frontend frontend1 = new Frontend(new Scanner(System.in), backend1);
        frontend1.runCommandLoop();

        //test
        String output1 = tester1.checkOutput();
        assertTrue(output1.contains("[]") && output.contains("Show most recent displayed successfully"));

        //-------Negative show command error case-------
        //commands to be tested
        TextUITester tester2 = new TextUITester("load IntegrationTest.csv\nshow -1\nquit");

        //setting up frontend environment
        IterableSortedCollection<Song> tree2 = new IterableRedBlackTree<Song>();
        BackendInterface backend2 = new Backend(tree2);
        Frontend frontend2 = new Frontend(new Scanner(System.in), backend2);
        frontend2.runCommandLoop();

        //test
        String output2 = tester2.checkOutput();
        assertTrue(!output.contains("Show MAX_COUNT displayed successfully") && output2.contains("[]"));
    }
}
