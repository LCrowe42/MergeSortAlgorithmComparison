import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Sort {

    public static void main(String args[]) {
       timeTest(1000000);
    }



    static double[] arrayFromFile(File f) { //reads a file and builds an array containing its values
        try {
            Scanner scan = new Scanner(f);
            List<Double> list = new ArrayList<>();
            while (scan.hasNextDouble()) {
                list.add(scan.nextDouble());
            }
            scan.close();
            double[] doubleArray = new double[list.size()];

            // Iterate through the list and copy elements
            for (int i = 0; i < list.size(); i++) {
                doubleArray[i] = list.get(i); // Autoboxing from Double to double
            }
            return doubleArray;
        } catch (FileNotFoundException e) {System.out.println("File Not Found"); return null;} //if no file is found, returns null
    }

    static void insertionSort(double[] arr, int start, int end) {
        for (int i = start + 1; i <= end; i++) {
            double key = arr[i]; // Element to be inserted
            int j = i - 1;
            while (j >= start && arr[j] > key) {
                arr[j + 1] = arr[j];
                j = j - 1;
            }
            arr[j + 1] = key; //insert key
        }
    }
    
    static void mergeSort(double[] arr, int left, int right) { //Merge sort with recursion
        if (left < right) {
            int mid = (left+right)/2; //determine mid point 
            mergeSort(arr, left, mid); //recursively sort left subarray
            mergeSort(arr, mid+1, right); //recursively sort right subarray
            merge(arr, left, mid, right); //merge subarrays
        }
    }

    static void mergeSortB(double[] arr) { //Merge sort with iterative loops
        int length = arr.length; //length of original array
        for (int size = 1; size < length; size *= 2) { //size indicates length of subarrays
            for (int start = 0; start < length - size; start += size*2) { //start indicates index of first value of subarray
                int mid = start + size - 1;
                int end = Math.min(start + size * 2 - 1, length - 1);
                merge(arr, start, mid, end);
            }
        }
    }

    static void mergeSortC(double[] arr, int left, int right) { //Merge sort with recursion and insertion sort sup-procedure
        if (left < right) {
            int mid = (left+right)/2;
            if (right - left > 25) { //uses merge sort until subarrays are small enough to be efficiently insertion sorted
                mergeSort(arr, left, mid);
                mergeSort(arr, mid+1, right);
            } else { 
                insertionSort(arr,left,mid);
                insertionSort(arr,mid+1,right);
            }
            merge(arr, left, mid, right);
        }
    }

    static void mergeSortD(double[] arr) { //Merge sort with iterative loops and insertion sort sub-procedure
        int insertionLimit = 25;
        int length = arr.length;

        // Initial insertion sort pass
        for (int i = 0; i < length; i += insertionLimit) {
            insertionSort(arr, i, Math.min(i + insertionLimit - 1, length - 1));
        }

        // Bottom up merge sort
        for (int size = insertionLimit; size < length; size *= 2) {
            for (int start = 0; start < length - size; start += size * 2) {
                int mid = start + size - 1;
                int end = Math.min(start + size * 2 - 1, length - 1);

                if (mid < end) {
                    merge(arr, start, mid, end);
                }
            }
        }
    }

    static void merge(double[] arr, int left, int mid, int right) {
        int lsize = mid - left + 1; //size of left array
        int rsize = right - mid; //size of right array
        double[] larr = new double[lsize]; //new temp subarray left
        double[] rarr = new double[rsize]; //new temp subarray right
        for (int i = 0; i < lsize; ++i) //copy values from arr to temp subarrays
            larr[i] = arr[left + i];
        for (int j = 0; j < rsize; ++j)
            rarr[j] = arr[mid + 1 + j];
        int i = 0, j = 0, k = left;
        while (i < lsize && j < rsize) { //compare values to merge arrays
            if (Double.compare(larr[i], rarr[j]) <= 0) {
                arr[k] = larr[i];
                i++;
            }
            else {
                arr[k] = rarr[j];
                j++;
            }
            k++;
        }
        while (i < lsize) { //finishes filling if arrays were of different size
            arr[k] = larr[i];
            i++;
            k++;
        }
        while (j < rsize) {
            arr[k] = rarr[j];
            j++;
            k++;
        }
    }

    static void sort(char select, double[] arr) {
        if (arr.length <= 25) {
            insertionSort(arr, 0, arr.length - 1);
            System.out.println("Sorted using only Insertion Sort:");
            for (int i = 0; i < arr.length; i++) {
                System.out.print(arr[i] + " ");
            }
        } 
        else {
            switch (select) {
                case 'A' -> {mergeSort(arr,0,arr.length-1);}
                case 'B' -> {mergeSortB(arr);}
                case 'C' -> {mergeSortC(arr,0,arr.length-1);}
                case 'D' -> {mergeSortD(arr);}
            }
        }
    }

    static boolean isSorted(double[] arr) {
        for (int i = 1; i < arr.length; i++) {
            if (arr[i-1] > arr[i]) {
                return false;
            }
        }
        return true;
    }

    static void writeDoubleFile(String filename, int size) {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(filename));
            for (int i = 1; i <= size; i++) {
                writer.write(Math.random()*100 + " ");
            }
            writer.close();
        } catch (IOException e) {System.out.println("Could not create file!");}
    }

    static void printResults(long startTime, long endTime,double[] sortable) {
            System.out.println();
            System.out.println("Time to run A: " + ((endTime - startTime) / 1000000) + "ms"); //print time elapsed from start to finish of program
            System.out.println("First:" + sortable[0] + " Middle:" + sortable[sortable.length/2] + " Last:" + sortable[sortable.length-1]);
            System.out.print("Is sorted: " + isSorted(sortable));
    }

    static void timeTest(int size) {
        File f = new File("InputHW02.txt"); //create file object from file containing only doubles
        writeDoubleFile("InputHW02.txt", size); //fills file [filename] with [size] doubles separated by spaces
        double[] arr = arrayFromFile(f); //create array from values pulled from file
        if (arr != null) { //checks that file was read
            double[] sortable = Arrays.copyOf(arr, arr.length);

            long startTime = System.nanoTime(); //check start time
            sort('A', sortable);
            long endTime = System.nanoTime(); //check end time
            printResults(startTime, endTime, sortable);
            

            sortable = Arrays.copyOf(arr, arr.length);
            startTime = System.nanoTime();
            sort('B', sortable);
            endTime = System.nanoTime(); 
            printResults(startTime, endTime, sortable);

            sortable = Arrays.copyOf(arr, arr.length);
            startTime = System.nanoTime();
            sort('C', sortable);
            endTime = System.nanoTime(); 
            printResults(startTime, endTime, sortable);

            sortable = Arrays.copyOf(arr, arr.length);
            startTime = System.nanoTime();
            sort('D', sortable);
            endTime = System.nanoTime(); 
            printResults(startTime, endTime, sortable);

        } else {System.out.println("Invalid File Input");}
    }
}