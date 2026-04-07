package json;

import java.util.ArrayList;
import java.io.IOException;


public class BikeAnalyzer {

    // ===================================================================
    //  INNER CLASS: DangerRecord
    //  Wraps a single radar detection event with a computed danger score.
    //  Danger score = approach speed (m/s) / distance behind (m)
    //  A car going 30 m/s at 50m is far more dangerous than one at 200m.
    // ===================================================================
    static class DangerRecord implements Comparable<DangerRecord> {
        float dangerScore;    // approach speed / distance
        int   approachSpeed;  // m/s
        int   distanceBehind; // meters
        float riderSpeed;     // m/s
        float lat;
        float lng;
        long  timestamp;

        DangerRecord(int approachSpeed, int distanceBehind, BikeDataRecord source) {
            this.approachSpeed  = approachSpeed;
            this.distanceBehind = distanceBehind;
            this.riderSpeed     = source.getSpeed();
            this.lat            = source.getLat();
            this.lng            = source.getLng();
            this.timestamp      = source.getTimestamp();
            // Avoid division by zero for cars at distance 0
            this.dangerScore    = (distanceBehind > 0)
                                  ? (float) approachSpeed / distanceBehind
                                  : approachSpeed;
        }

        @Override
        public int compareTo(DangerRecord o) {
            return Float.compare(this.dangerScore, o.dangerScore);
        }
    }

    // ===================================================================
    //  MERGE SORT
    //  Works on any ArrayList of Comparable elements.
    //  Time:  O(n log n)  –  guaranteed for all inputs
    //  Space: O(n)        –  temporary sub-lists during merge
    // ===================================================================

    /** Public entry point. Call with left=0, right=list.size()-1. */
    public static void mergeSort(ArrayList<BikeDataRecord> list, int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSort(list, left, mid);
        mergeSort(list, mid + 1, right);
        merge(list, left, mid, right);
    }

    private static void merge(ArrayList<BikeDataRecord> list, int left, int mid, int right) {
        ArrayList<BikeDataRecord> L = new ArrayList<>(mid - left + 1);
        ArrayList<BikeDataRecord> R = new ArrayList<>(right - mid);
        for (int i = 0; i <= mid - left; i++) L.add(list.get(left + i));
        for (int j = 0; j <  right - mid; j++) R.add(list.get(mid + 1 + j));

        int i = 0, j = 0, k = left;
        while (i < L.size() && j < R.size()) {
            if (L.get(i).compareTo(R.get(j)) <= 0) {
                list.set(k++, L.get(i++));
            } else {
                list.set(k++, R.get(j++));
            }
        }
        while (i < L.size()) list.set(k++, L.get(i++));
        while (j < R.size()) list.set(k++, R.get(j++));
    }

    /** Overloaded Merge Sort for DangerRecord lists. */
    public static void mergeSortDanger(ArrayList<DangerRecord> list, int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSortDanger(list, left, mid);
        mergeSortDanger(list, mid + 1, right);
        mergeDanger(list, left, mid, right);
    }

    private static void mergeDanger(ArrayList<DangerRecord> list, int left, int mid, int right) {
        ArrayList<DangerRecord> L = new ArrayList<>(mid - left + 1);
        ArrayList<DangerRecord> R = new ArrayList<>(right - mid);
        for (int i = 0; i <= mid - left; i++) L.add(list.get(left + i));
        for (int j = 0; j <  right - mid; j++) R.add(list.get(mid + 1 + j));

        int i = 0, j = 0, k = left;
        while (i < L.size() && j < R.size()) {
            if (L.get(i).compareTo(R.get(j)) <= 0) {
                list.set(k++, L.get(i++));
            } else {
                list.set(k++, R.get(j++));
            }
        }
        while (i < L.size()) list.set(k++, L.get(i++));
        while (j < R.size()) list.set(k++, R.get(j++));
    }

    // ===================================================================
    //  BINARY SEARCH  (leftmost index where speed >= threshold)
    //  Precondition: list is sorted ascending by speed (sortCriteria = 3).
    //  Time:  O(log n)  |  Space: O(1)
    //  Returns -1 if no record meets the threshold.
    // ===================================================================
    public static int binarySearchSpeed(ArrayList<BikeDataRecord> sortedList, float threshold) {
        int left = 0, right = sortedList.size() - 1, result = -1;
        while (left <= right) {
            int mid = (left + right) / 2;
            if (sortedList.get(mid).getSpeed() >= threshold) {
                result = mid;
                right = mid - 1;
            } else {
                left = mid + 1;
            }
        }
        return result;
    }

    // ===================================================================
    //  MAIN
    // ===================================================================
    public static void main(String[] args) throws IOException {

        // ------------------------------------------------------------------
        //  Load all four days into one combined list
        // ------------------------------------------------------------------
        System.out.println("Loading GPS data from 4 days...");
        ArrayList<BikeDataRecord> allRecords = new ArrayList<>();
        String[] files = {
            "day1.json",
            "day2.json",
            "day3.json",
            "day4.json"
        };
        for (String file : files) {
            try {
                ArrayList<BikeDataRecord> dayRecords = BikeDataReader.parse(file);
                System.out.println("  Loaded " + dayRecords.size() + " records from " + file);
                allRecords.addAll(dayRecords);
            } catch (Exception e) {
                System.err.println("  ERROR loading " + file + ": " + e.getMessage());
            }
        }
        System.out.println("Total records loaded: " + allRecords.size() + "\n");

        // ==================================================================
        //  QUESTION 1: Top 10 Peak Power Output Moments
        //  Sort all records by power (watts) ascending using Merge Sort.
        // ==================================================================
        System.out.println("=======================================================");
        System.out.println("  QUESTION 1: Top 10 Peak Power Output Moments");
        System.out.println("  Algorithm : Merge Sort  |  O(n log n)");
        System.out.println("=======================================================");

        BikeDataRecord.sortCriteria = 7;
        ArrayList<BikeDataRecord> powerRecords = new ArrayList<>(allRecords);
        mergeSort(powerRecords, 0, powerRecords.size() - 1);

        System.out.println("Rank | Power (W) | Speed (kph) | Altitude (m) | Heart Rate (bpm)");
        System.out.println("-----|-----------|-------------|--------------|------------------");
        int rank = 1;
        for (int i = powerRecords.size() - 1; i >= powerRecords.size() - 10; i--) {
            BikeDataRecord r = powerRecords.get(i);
            System.out.printf("  %2d | %9d | %11.1f | %12.1f | %16d%n",
                rank++, r.getPow(), r.getSpeed() * 3.6f, r.getAlt(), r.getHeartrate());
        }

        // ==================================================================
        //  QUESTION 2: All GPS Points Where Speed Exceeded 10 m/s (36 kph)
        // ==================================================================
        float threshold = 10.0f;
        System.out.println("\n=======================================================");
        System.out.printf ("  QUESTION 2: GPS Points Where Speed > %.1f m/s (%.0f kph)%n",
                            threshold, threshold * 3.6f);
        System.out.println("  Algorithm : Merge Sort + Binary Search  |  O(n log n) + O(log n)");
        System.out.println("=======================================================");

        BikeDataRecord.sortCriteria = 3;
        ArrayList<BikeDataRecord> speedRecords = new ArrayList<>(allRecords);
        mergeSort(speedRecords, 0, speedRecords.size() - 1);

        int firstIdx = binarySearchSpeed(speedRecords, threshold);
        if (firstIdx == -1) {
            System.out.println("No records found exceeding the target speed.");
        } else {
            int count = speedRecords.size() - firstIdx;
            System.out.printf("Binary search found first qualifying index: %d%n", firstIdx);
            System.out.printf("Total GPS points exceeding %.1f m/s: %d (%.2f%% of all records)%n",
                threshold, count, (count * 100.0 / allRecords.size()));

            System.out.println("\nTop 10 fastest moments:");
            System.out.println("Rank | Speed (kph) | Power (W) | Altitude (m) | Heart Rate (bpm)");
            System.out.println("-----|-------------|-----------|--------------|------------------");
            rank = 1;
            for (int i = speedRecords.size() - 1; i >= speedRecords.size() - 10 && i >= firstIdx; i--) {
                BikeDataRecord r = speedRecords.get(i);
                System.out.printf("  %2d | %11.2f | %9d | %12.1f | %16d%n",
                    rank++, r.getSpeed() * 3.6f, r.getPow(), r.getAlt(), r.getHeartrate());
            }
        }

        // ==================================================================
        //  QUESTION 3: Top 10 Most Dangerous Traffic Moments
        //  Scans all records for radar detections, computes a danger score
        //  for each car detection (approach speed / distance), then sorts
        //  all danger events using Merge Sort.
        //  Danger score: higher approach speed + shorter distance = more danger.
        // ==================================================================
        System.out.println("\n=======================================================");
        System.out.println("  QUESTION 3: Top 10 Most Dangerous Traffic Moments");
        System.out.println("  Algorithm : Merge Sort on radar events  |  O(m log m)");
        System.out.println("  Danger Score = approach speed (m/s) / distance behind (m)");
        System.out.println("=======================================================");

        // Build a flat list of all individual car detection events
        ArrayList<DangerRecord> dangerEvents = new ArrayList<>();
        for (BikeDataRecord r : allRecords) {
            int[][] radar = r.getRadarArray();
            if (radar != null) {
                for (int[] car : radar) {
                    // Skip disabled radar entries (distance = -1)
                    if (car[0] > 0 && car.length > 1 && car[1] > 0) {
                        dangerEvents.add(new DangerRecord(car[1], car[0], r));
                    }
                }
            }
        }

        System.out.println("Total radar car-detection events: " + dangerEvents.size());
        mergeSortDanger(dangerEvents, 0, dangerEvents.size() - 1);

        System.out.println("\nRank | Danger Score | Car Approach (kph) | Car Distance (m) | Rider Speed (kph)");
        System.out.println("-----|--------------|--------------------|-----------------|-----------------");
        rank = 1;
        for (int i = dangerEvents.size() - 1; i >= dangerEvents.size() - 10 && i >= 0; i--) {
            DangerRecord d = dangerEvents.get(i);
            System.out.printf("  %2d | %12.3f | %18.1f | %15d | %17.1f%n",
                rank++,
                d.dangerScore,
                d.approachSpeed * 3.6f,
                d.distanceBehind,
                d.riderSpeed * 3.6f);
        }
    }
}
