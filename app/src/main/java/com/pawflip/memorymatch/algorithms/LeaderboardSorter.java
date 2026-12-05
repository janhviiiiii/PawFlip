package com.pawflip.memorymatch.algorithms;

import com.pawflip.memorymatch.models.GameResult;

import java.util.ArrayList;
import java.util.List;

// Contain our Merge Sort implementation.
public final class LeaderboardSorter {

    private LeaderboardSorter() {
    }

    public static List<GameResult> sort(
            List<GameResult> results
    ) {

        List<GameResult> sorted = new ArrayList<>(results);

        List<GameResult> temporary = new ArrayList<>(sorted);

        mergeSort(
                sorted,
                temporary,
                0,
                sorted.size() - 1
        );

        return sorted;
    }

    private static void mergeSort(
            List<GameResult> results,
            List<GameResult> temporary,
            int left,
            int right
    ) {

        if (left >= right) {
            return;
        }

        int middle = left + (right - left) / 2;

        mergeSort(results, temporary, left, middle);

        mergeSort(results, temporary, middle + 1, right);

        merge(
                results,
                temporary,
                left,
                middle,
                right
        );
    }

    private static void merge(
            List<GameResult> results,
            List<GameResult> temporary,
            int left,
            int middle,
            int right
    ) {

        int i = left;
        int j = middle + 1;
        int k = left;

        while (i <= middle && j <= right) {

            if (compare(
                    results.get(i),
                    results.get(j)
            ) <= 0) {

                temporary.set(k++, results.get(i++));

            } else {

                temporary.set(k++, results.get(j++));
            }
        }

        while (i <= middle) {
            temporary.set(k++, results.get(i++));
        }

        while (j <= right) {
            temporary.set(k++, results.get(j++));
        }

        for (int index = left; index <= right; index++) {

            results.set(
                    index,
                    temporary.get(index)
            );
        }
    }

    private static int compare(
            GameResult first,
            GameResult second
    ) {

        int scoreComparison = Integer.compare(
                second.getScore(),
                first.getScore()
        );

        if (scoreComparison != 0) {
            return scoreComparison;
        }

        int movesComparison = Integer.compare(
                first.getMoves(),
                second.getMoves()
        );

        if (movesComparison != 0) {
            return movesComparison;
        }

        int timeComparison = Long.compare(
                first.getElapsedSeconds(),
                second.getElapsedSeconds()
        );

        if (timeComparison != 0) {
            return timeComparison;
        }

        return Long.compare(
                second.getPlayedAt(),
                first.getPlayedAt()
        );
    }

    public static List<GameResult> getTopResults(
            List<GameResult> results,
            int limit
    ) {

        List<GameResult> sorted = sort(results);

        int count = Math.min(
                Math.max(0, limit),
                sorted.size()
        );

        return new ArrayList<>(
                sorted.subList(0, count)
        );
    }
}