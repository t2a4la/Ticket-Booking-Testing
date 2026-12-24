package edu.course.booking;

public class DiscountCalculator {

    public int calculateDiscount(CustomerType customerType,
                                 int totalOrdersInLastYear,
                                 boolean subscribedToNewsletter) {
    if (customerType == null) {
            throw new IllegalArgumentException("Invalid customer type");
        }

        if (totalOrdersInLastYear < 0) {
            throw new IllegalArgumentException("Invalid order count");
        }

        if (customerType == CustomerType.NEW
                && totalOrdersInLastYear >= 10) {
            throw new IllegalArgumentException("Infeasible combination");
        }
        int discount = 5;
        if (subscribedToNewsletter) {
            discount += 2;
        }

        if (customerType == CustomerType.REGULAR) {
            discount += 3;
        } else if (customerType == CustomerType.PREMIUM) {
            discount += 5;
        }

        if (totalOrdersInLastYear >= 10) {
            discount += 5;
        }

        return Math.min(discount, 15);
    }
}