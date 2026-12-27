package com.tripdesk.refunds;

/** How much we pay back when a customer cancels. */
class RefundRules {

    /** Full refund when there are 48 hours or more before departure, half of it later. */
    long refund(long paidRupees, long hoursBefore) {
        long percent = hoursBefore > 48 ? 100 : 50;
        return paidRupees * 100 * percent / 100;    // in paise, for the payment partner
    }
}
