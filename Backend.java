import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class Backend implements BackendInterface {
    private IterableSortedCollection<Song> tree;
    private int threshold = Integer.MIN_VALUE; // stores the threshold value for danceability

    public Backend(IterableSortedCollection<Song> tree) {
        this.tree = tree;
    }

    /**
     * Loads data from the .csv file referenced by filename. You can rely on the exact headers found
     * in the provided songs.csv, but you should not rely on them always being presented in this order
     * or on there not being additional columns describing other song qualities. After reading songs
     * from the file, the songs are inserted into the tree passed to this backend' constructor. Don't
     * forget to create a Comparator to pass to the constructor for each Song object that you create.
     * This will be used to store these songs in order within your tree, and to retrieve them by
     * energy range in the getRange method.
     *
     * @param filename is the name of the csv file to load data from
     * @throws IOException when there is trouble finding/reading file
     */
    @Override
    public void readData(String filename) throws IOException {
        try {
            BufferedReader csvFile = new BufferedReader(new FileReader(filename));


            String columns = csvFile.readLine();
            columns = columns.replace("\"\"", "\"");

            // stores all the column names
            List<String> position = new ArrayList<>();

            // splits the 1st string readLine to extract column names
            String current = "";
            boolean even = true;
            for (int i = 0; i < columns.length(); i++) {
                char ch = columns.charAt(i);

                if (ch == ',' && even) {
                    position.add(current);
                    current = "";
                } else if (ch == '"') {
                    even = !even;
                    current += ch;
                } else {
                    current += ch;
                }
            }
            if (current.length() > 0)
                position.add(current);

            String csv;
            while ((csv = csvFile.readLine()) != null) {
                // converts each row into a Song and inserts it to the tree
                tree.insert(splitCSV(csv, position, position.size()));
            }
            csvFile.close();

        } catch (FileNotFoundException e) {
            System.out.println(
                    "FileNotFoundException: The file name specified was not found. Re-check the file path specified.");
            e.printStackTrace();
        }

    }

    /**
     * @param csv     Each row represented as a string
     * @param columns Names of each column in the form of a List
     * @param length  number of columns
     * @return A new Song that has parameters according to the string representation of each row
     */
    private static Song splitCSV(String csv, List<String> columns, int length) {
        // replaces double quotations that might have occurred if
        // a cell has the quotation character in it

        // stores each field as a String
        List<String> result = new ArrayList<>();

        // splits in such a way that each field ends only if a comma (delimiter) occurs after
        // an even number of " characters
        String current = "";
        boolean even = true;
        for (int i = 0; i < csv.length(); i++) {
            char ch = csv.charAt(i);

            if (ch == ',' && even) {
                result.add(current);
                current = "";
            } else if (ch == '"') {
                even = !even;
                current += ch;
            } else {
                current += ch;
            }
        }
        if (current.length() > 0)
            result.add(current);

        // replaces double quotations that might have occured if a cell has the quotation character in it
        for (int i = 0; i < result.size(); i++) {
            result.set(i, result.get(i).replace("\"\"", "\""));
            if (!result.get(i).equals("")) {
                //replaces leading and trailing quotations for each cell that might have been placed for initial csv file reading purposes
                if (result.get(i).charAt(0) == '"' && result.get(i).charAt(result.get(i).length() - 1) == '"')
                    result.set(i, result.get(i).substring(1, result.get(i).length() - 1));
            }
        }

        try {
            // comparator used to compare two songs
            Comparator<Song> comparator = new Comparator<Song>() {
                @Override
                public int compare(Song o1, Song o2) {
                    return ((Integer) o1.getEnergy()).compareTo((Integer) o2.getEnergy());
                }
            };
            // makes sure to construct the song using parameters in the correct order despite the
            // organization of the csv file
            return new Song(result.get(columns.indexOf("title")), result.get(columns.indexOf("artist")),
                    result.get(columns.indexOf("top genre")),
                    Integer.parseInt(result.get(columns.indexOf("year"))),
                    Integer.parseInt(result.get(columns.indexOf("bpm"))),
                    Integer.parseInt(result.get(columns.indexOf("nrgy"))),
                    Integer.parseInt(result.get(columns.indexOf("dnce"))),
                    Integer.parseInt(result.get(columns.indexOf("dB"))),
                    Integer.parseInt(result.get(columns.indexOf("live"))), comparator);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return null;
        }
    }

    /**
     * Retrieves a list of song titles from the tree passed to the contructor. The songs should be
     * ordered by the songs' energy, and fall within the specified range of energy values. This energy
     * range will also be used by future calls to filterSongs and getFiveMost.
     * <p>
     * If a danceability filter has been set using the filterSongs method below, then only songs that
     * pass that filter should be included in the list of titles returned by this method.
     * <p>
     * When null is passed as either the low or high argument to this method, that end of the range is
     * understood to be unbounded. For example, a argument for the hight parameter means that there is
     * no maximum energy to include in the returned list.
     *
     * @param low  is the minimum energy of songs in the returned list
     * @param high is the maximum energy of songs in the returned list
     * @return List of titles for all songs from low to high that pass any set filter, or an empty
     * list when no such songs can be found
     */
    @Override
    public List<String> getRange(Integer low, Integer high) {
        List<Song> songs = new ArrayList<>();
        Comparator<Song> comparator = new Comparator<Song>() {
            @Override
            public int compare(Song o1, Song o2) {
                return ((Integer) o1.getEnergy()).compareTo((Integer) o2.getEnergy());
            }
        };

        // sets the iterator min and iterator max fields accordingly
        if (low != null)
            this.tree.setIteratorMin(new Song(null, null, null, 0, 0, low, 0, 0, 0, comparator));
        else
            this.tree.setIteratorMin(null);
        if (high != null)
            this.tree.setIteratorMax(new Song(null, null, null, 0, 0, high, 0, 0, 0, comparator));
        else
            this.tree.setIteratorMax(null);
        // collects all songs tjhat lie within the danceability threshold.
        // Note: .iterator() function automatically iterates through those songs which lie within the
        // min and max range
        Iterator<Song> a = this.tree.iterator();
        while (a.hasNext()) {
            Song b = a.next();
            if (b.getDanceability() > this.threshold)
                songs.add(b);
        }

        // sorting the songs according to the comparator
        songs.sort(comparator);

        // returning a list of song names that match all the criteria
        List<String> returnStr = new ArrayList<>();
        for (Song s : songs) {
            returnStr.add(s.getTitle());
        }
        return returnStr;
    }

    /**
     * Retrieves a list of song titles that have a danceability that is larger than the specified
     * threshold. Similar to the getRange method: this list of song titles should be ordered by the
     * songs' energy, and should only include songs that fall within the specified range of energy
     * values that was established by the most recent call to getRange. If getRange has not previously
     * been called, then no low or high energy bound should be used. The filter set by this method
     * will be used by future calls to the getRange and fiveMost methods.
     * <p>
     * When null is passed as the threshold to this method, then no danceability threshold should be
     * used. This clears the filter.
     *
     * @param threshold filters returned song titles to only include songs that have a danceability
     *                  that is larger than this threshold.
     * @return List of titles for songs that meet this filter requirement and are within any
     * previously set energy range, or an empty list when no such songs can be found
     */
    @Override
    public List<String> filterSongs(Integer threshold) {
        // sets the threshold if the threshold value is not set to null
        if (threshold != null)
            this.threshold = threshold;
        else
            this.threshold = Integer.MIN_VALUE;

        // same functionality as getRange (except there is no initialization of min and max)
        List<Song> initial = new ArrayList<>();
        List<String> filteredSongs = new ArrayList<>();
        Iterator<Song> a = this.tree.iterator();
        while (a.hasNext()) {
            Song song = a.next();
            if (song.getDanceability() > this.threshold)
                initial.add(song);
        }
        Comparator<Song> comparator = new Comparator<Song>() {
            @Override
            public int compare(Song o1, Song o2) {
                return ((Integer) o1.getEnergy()).compareTo((Integer) o2.getEnergy());
            }
        };
        initial.sort(comparator);
        for (Song s : initial) {
            filteredSongs.add(s.getTitle());
        }

        return filteredSongs;
    }

    /**
     * This method returns a list of song titles representing the five most recent songs that both
     * fall within any attribute range specified by the most recent call to getRange, and conform to
     * any filter set by the most recent call to filteredSongs. The order of the song titles in this
     * returned list is up to you.
     * <p>
     * If fewer than five such songs exist, return all of them. And return an empty list when there
     * are no such songs.
     *
     * @return List of five most recent song titles
     */
    @Override
    public List<String> fiveMost() {
        List<String> returnStr = new ArrayList<>();
        List<Song> initial = new ArrayList<>();

        // extracts all Songs that satisfy the contraints
        Iterator<Song> a = this.tree.iterator();
        while (a.hasNext()) {
            Song b = a.next();
            if (b.getDanceability() > this.threshold)
                initial.add(b);
        }

        // Comparator compared the Year values of the song
        Comparator<Song> comparator = new Comparator<Song>() {
            @Override
            public int compare(Song o1, Song o2) {
                return ((Integer) o1.getYear()).compareTo((Integer) o2.getYear());
            }
        };

        // sorts the list of songs in ascending order on the basis of Year values
        initial.sort(comparator);

        // extracts the last 5 Song titles from the sorted list of songs
        for (int i = 0; i < Math.min(5, initial.size()); i++) {
            returnStr.add(initial.get(initial.size() - i - 1).getTitle());
        }
        return returnStr;
    }
}
