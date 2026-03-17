/**
 * tryHeapsort.java - Single class implementation of heapsort
 * Compares bottom-up vs top-down heap construction
 */
import java.io.*;
import java.util.*;

public class Main {

    // Simple Timer class (inner static class)
    static class Timer {
        private long startTime;
        private long endTime;

        public void start() { startTime = System.nanoTime(); }
        public void stop() { endTime = System.nanoTime(); }
        public double getTimeMilliseconds() { return (endTime - startTime) / 1_000_000.0; }
        public void reset() { startTime = 0; endTime = 0; }
    }

    // Heap implementation as inner class
    static class Heap<T extends Comparable<T>> {
        private T[] heap;
        private int size;
        private Class<T> type; // Add type information

        @SuppressWarnings("unchecked")
        public Heap(int capacity) {
            // Create array of Comparable and cast
            this.heap = (T[]) new Comparable[capacity];
            this.size = 0;
        }

        // Build heap bottom-up (Floyd's algorithm)
        public void buildHeapBottomUp(T[] array) {
            this.heap = array;
            this.size = array.length;

            // Start from last non-leaf node and heapify down
            for (int i = (size / 2) - 1; i >= 0; i--) {
                heapifyDown(i);
            }
        }

        // Build heap top-down (repeated inserts)
        public void buildHeapTopDown(T[] array) {
            // Clear existing heap and rebuild
            for (int i = 0; i < array.length; i++) {
                insert(array[i]);
            }
        }

        // Insert element (for top-down construction)
        public void insert(T element) {
            if (size >= heap.length) {
                resize();
            }

            heap[size] = element;
            heapifyUp(size);
            size++;
        }

        // Heapify up for insert
        private void heapifyUp(int index) {
            int parent = (index - 1) / 2;

            while (index > 0 && heap[index].compareTo(heap[parent]) > 0) {
                swap(index, parent);
                index = parent;
                parent = (index - 1) / 2;
            }
        }

        // Heapify down for build and removal
        private void heapifyDown(int index) {
            int largest = index;
            int left = 2 * index + 1;
            int right = 2 * index + 2;

            if (left < size && heap[left].compareTo(heap[largest]) > 0) {
                largest = left;
            }

            if (right < size && heap[right].compareTo(heap[largest]) > 0) {
                largest = right;
            }

            if (largest != index) {
                swap(index, largest);
                heapifyDown(largest);
            }
        }

        // Remove and return maximum element
        public T removeMax() {
            if (size == 0) return null;

            T max = heap[0];
            heap[0] = heap[size - 1];
            heap[size - 1] = null; // Avoid memory leak
            size--;

            if (size > 0) {
                heapifyDown(0);
            }

            return max;
        }

        // Sort the heap
        public T[] heapSort() {
            @SuppressWarnings("unchecked")
            T[] sorted = (T[]) java.lang.reflect.Array.newInstance(
                    heap[0].getClass(), size);
            int originalSize = size;

            // Extract elements in sorted order
            for (int i = originalSize - 1; i >= 0; i--) {
                sorted[i] = removeMax();
            }

            return sorted;
        }

        @SuppressWarnings("unchecked")
        private void resize() {
            T[] newHeap = (T[]) new Comparable[heap.length * 2];
            System.arraycopy(heap, 0, newHeap, 0, heap.length);
            heap = newHeap;
        }

        private void swap(int i, int j) {
            T temp = heap[i];
            heap[i] = heap[j];
            heap[j] = temp;
        }

        public int getSize() { return size; }
        public boolean isEmpty() { return size == 0; }
    }

    // Main method
    public static void main(String[] args) {
        System.out.println("=====================================");
        System.out.println("     HEAPSORT IMPLEMENTATION");
        System.out.println("=====================================\n");

        // Part (c) - Test with small array first
        System.out.println("PART C: Testing with small array");
        System.out.println("-------------------------------------");
        testWithSmallArray();

        // Part (d) and (e) - Process Ulysses words and compare timings
        System.out.println("\nPART D & E: Processing Ulysses words with timings");
        System.out.println("-------------------------------------");
        processUlyssesWords();
    }

    // Test with small array (20 words)
    private static void testWithSmallArray() {
        String[] testWords = {
                "zebra", "apple", "monkey", "dog", "cat",
                "elephant", "bird", "fish", "lion", "tiger",
                "bear", "fox", "wolf", "deer", "mouse",
                "snake", "eagle", "frog", "whale", "shark"
        };

        System.out.println("Original array: " + arrayToString(testWords, 10));

        // Test bottom-up
        String[] bottomUpResult = testBottomUpSort(testWords.clone());
        System.out.println("Bottom-up sorted: " + arrayToString(bottomUpResult, 10));

        // Test top-down
        String[] topDownResult = testTopDownSort(testWords.clone());
        System.out.println("Top-down sorted:  " + arrayToString(topDownResult, 10));

        // Verify both sorts are correct
        System.out.println("\nBottom-up sort correct: " +
                (isSorted(bottomUpResult) ? "✓ YES" : "✗ NO"));
        System.out.println("Top-down sort correct:  " +
                (isSorted(topDownResult) ? "✓ YES" : "✗ NO"));
    }

    // Helper method for bottom-up sort
    private static String[] testBottomUpSort(String[] words) {
        Heap<String> heap = new Heap<>(words.length);
        heap.buildHeapBottomUp(words);
        return heap.heapSort();
    }

    // Helper method for top-down sort
    private static String[] testTopDownSort(String[] words) {
        Heap<String> heap = new Heap<>(words.length);
        heap.buildHeapTopDown(words);
        return heap.heapSort();
    }

    // Helper to convert array to string with limit
    private static String arrayToString(String[] array, int limit) {
        int showCount = Math.min(limit, array.length);
        String[] subArray = Arrays.copyOf(array, showCount);
        String result = Arrays.toString(subArray);
        if (array.length > limit) {
            result = result.substring(0, result.length() - 1) + ", ...]";
        }
        return result;
    }

    // Process Ulysses words with timing
    private static void processUlyssesWords() {
        // Read words from file
        String[] words = readWordsFromFile("words.txt");

        if (words == null || words.length == 0) {
            System.out.println("ERROR: Could not read words.txt file!");
            System.out.println("Please ensure words.txt exists in the current directory.");
            System.out.println("Current directory: " + System.getProperty("user.dir"));
            return;
        }

        System.out.println("Total words loaded: " + words.length);
        System.out.println("First few words: " +
                arrayToString(words, 5));
        System.out.println();

        // PART A: Bottom-up construction and sort
        System.out.println("PART A: Bottom-up heap construction");
        System.out.println("-------------------------------------");

        Timer timer = new Timer();

        // Time the bottom-up construction
        String[] wordsForBottomUp = words.clone();
        Heap<String> bottomUpHeap = new Heap<>(wordsForBottomUp.length);

        timer.start();
        bottomUpHeap.buildHeapBottomUp(wordsForBottomUp);
        timer.stop();
        double buildTimeBottomUp = timer.getTimeMilliseconds();

        // Time the sorting phase
        timer.reset();
        timer.start();
        String[] bottomUpSorted = bottomUpHeap.heapSort();
        timer.stop();
        double sortTimeBottomUp = timer.getTimeMilliseconds();

        // PART B: Top-down construction and sort
        System.out.println("\nPART B: Top-down heap construction");
        System.out.println("-------------------------------------");

        String[] wordsForTopDown = words.clone();
        Heap<String> topDownHeap = new Heap<>(wordsForTopDown.length);

        timer.reset();
        timer.start();
        topDownHeap.buildHeapTopDown(wordsForTopDown);
        timer.stop();
        double buildTimeTopDown = timer.getTimeMilliseconds();

        // Time the sorting phase
        timer.reset();
        timer.start();
        String[] topDownSorted = topDownHeap.heapSort();
        timer.stop();
        double sortTimeTopDown = timer.getTimeMilliseconds();

        // PART D & E - Display timings
        displayTimings(words.length,
                buildTimeBottomUp, sortTimeBottomUp,
                buildTimeTopDown, sortTimeTopDown,
                isSorted(bottomUpSorted), isSorted(topDownSorted));

        // Show sample of sorted words
        System.out.println("\nSample of sorted words (bottom-up, first 20):");
        for (int i = 0; i < Math.min(20, bottomUpSorted.length); i++) {
            System.out.printf("%4d: %s\n", i+1, bottomUpSorted[i]);
        }
    }

    // Read words from file
    private static String[] readWordsFromFile(String filename) {
        List<String> wordList = new ArrayList<>();

        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    wordList.add(line);
                }
            }
            System.out.println("Successfully read " + wordList.size() + " words from " + filename);
        } catch (FileNotFoundException e) {
            System.out.println("File not found: " + filename);
            System.out.println("Current directory: " + System.getProperty("user.dir"));
            return null;
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
            return null;
        }

        return wordList.toArray(new String[0]);
    }

    // Check if array is sorted
    private static boolean isSorted(String[] array) {
        if (array == null || array.length <= 1) return true;

        for (int i = 0; i < array.length - 1; i++) {
            if (array[i].compareTo(array[i + 1]) > 0) {
                System.out.println("DEBUG - Unsorted at position " + i +
                        ": " + array[i] + " > " + array[i + 1]);
                return false;
            }
        }
        return true;
    }

    // Display timing results (Part e)
    private static void displayTimings(int wordCount,
                                       double buildBottomUp, double sortBottomUp,
                                       double buildTopDown, double sortTopDown,
                                       boolean bottomUpCorrect, boolean topDownCorrect) {
        System.out.println("\n=====================================");
        System.out.println("PART E: TIMING RESULTS");
        System.out.println("=====================================");
        System.out.println("Number of words sorted: " + wordCount);
        System.out.println();

        System.out.println("┌─────────────────────┬─────────────────┬──────────────┐");
        System.out.println("│ Method              │ Build Time (ms) │ Sort Time    │");
        System.out.println("├─────────────────────┼─────────────────┼──────────────┤");
        System.out.printf("│ Bottom-Up           │ %15.2f │ %-12s │\n",
                buildBottomUp, String.format("%.2f ms", sortBottomUp));
        System.out.printf("│ Top-Down            │ %15.2f │ %-12s │\n",
                buildTopDown, String.format("%.2f ms", sortTopDown));
        System.out.println("└─────────────────────┴─────────────────┴──────────────┘");

        System.out.println("\n┌─────────────────────┬─────────────────┐");
        System.out.println("│ Method              │ Sort Correct?   │");
        System.out.println("├─────────────────────┼─────────────────┤");
        System.out.printf("│ Bottom-Up           │ %15s │\n",
                (bottomUpCorrect ? "✓ YES" : "✗ NO"));
        System.out.printf("│ Top-Down            │ %15s │\n",
                (topDownCorrect ? "✓ YES" : "✗ NO"));
        System.out.println("└─────────────────────┴─────────────────┘");

        // Calculate and display the ratio
        if (bottomUpCorrect && topDownCorrect) {
            double ratio = buildTopDown / buildBottomUp;
            System.out.println("\nPERFORMANCE COMPARISON:");
            System.out.printf("Bottom-up construction is %.2f times ", ratio);
            if (ratio > 1) {
                System.out.println("FASTER than top-down for heap building.");
                System.out.println("(This matches the theoretical O(n) vs O(n log n) complexity)");
            } else {
                System.out.println("SLOWER than top-down for heap building.");
            }
        }

        System.out.println("\nNOTE: The sorting phase uses the same algorithm for both");
        System.out.println("methods, so sort times should be similar.");
    }
}