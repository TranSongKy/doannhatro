package com.example.nhatrodoan.database;

/** Giả lập transaction cho test dãy, phòng: nhớ lúc nào đang ở trong transaction. */
public class FakeNhaTroDb extends DatabaseHelper {

    private boolean trongTransaction;

    public FakeNhaTroDb() {
        super(null);
    }

    @Override
    public void runInTransaction(Runnable viec) {
        trongTransaction = true;
        try {
            viec.run();
        } finally {
            trongTransaction = false;
        }
    }

    /** DAO giả gọi hàm này ở mọi lệnh ghi và mọi lần kiểm điều kiện xóa. */
    void requireTransaction() {
        if (!trongTransaction) {
            throw new AssertionError("Phải kiểm và ghi trong cùng transaction");
        }
    }
}
