package com.example.nhatrodoan.adapters;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/** Số cột thẻ phòng theo bề ngang màn và cỡ chữ của máy. */
public class DayTroAdapterTest {

    @Test
    public void coChuThuong_haiCot() {
        assertEquals(2, DayTroAdapter.getSoCot(360, 1f));
        assertEquals(2, DayTroAdapter.getSoCot(320, 1f));
    }

    @Test
    public void mayHepChuTo_motCot() {
        assertEquals(1, DayTroAdapter.getSoCot(360, 1.3f));
        assertEquals(1, DayTroAdapter.getSoCot(320, 1.15f));
    }

    @Test
    public void chuToNhungXoayNgang_haiCot() {
        assertEquals(2, DayTroAdapter.getSoCot(640, 1.3f));
    }
}
