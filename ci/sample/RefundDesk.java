package com.tripdesk.refunds;

class RefundDesk {
    private final RefundRules rules = new RefundRules();
    private final Payments payments;

    RefundDesk(Payments payments) {
        this.payments = payments;
    }

    void cancel(String bookingId, long paidRupees, long hoursBefore) {
        long rupees = rules.refund(paidRupees, hoursBefore);
        payments.payBack(bookingId, rupees);
    }

    interface Payments {
        /** @param rupees whole rupees */
        void payBack(String bookingId, long rupees);
    }
}
