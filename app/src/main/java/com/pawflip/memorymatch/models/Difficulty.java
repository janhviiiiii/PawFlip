package com.pawflip.memorymatch.models;

import java.io.Serializable;

public enum Difficulty implements Serializable {

    EASY(4, 3),
    MEDIUM(4, 4), HARD(5, 4);

    private final int rows;
    private final int columns;

    Difficulty(int rows, int columns) {
        this.rows = rows;
        this.columns = columns;
    }

    public int getRows() {
        return rows;
    }

    public int getColumns() {
        return columns;
    }

    public int getTotalCards() {
        return rows * columns;
    }

    public int getTotalPairs() {
        return getTotalCards() / 2;
    }
}

/*
*
Difficulty	Rows	Columns	Cards	Pairs
EASY	    4	    3	    12  	6
MEDIUM	    4	    4	    16	    8
HARD	    5	    4	    20  	10
*
Difficulty difficulty = Difficulty.EASY;

int rows = difficulty.getRows();           // 4
int columns = difficulty.getColumns();     // 3
int cards = difficulty.getTotalCards();    // 12
int pairs = difficulty.getTotalPairs();     // 6
*/