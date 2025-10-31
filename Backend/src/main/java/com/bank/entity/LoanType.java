package com.bank.entity;

public enum LoanType {
    CAR_LOAN("Car Loan", 8.5),
    GOLD_LOAN("Gold Loan", 7.0),
    PERSONAL_LOAN("Personal Loan", 12.5),
    EDUCATION_LOAN("Education Loan", 9.0),
    HOME_LOAN("Home Loan", 6.8),
    AGRICULTURE_LOAN("Agriculture Loan", 5.5),
    PROPERTY_LOAN("Property Loan", 10.0),
    BUSINESS_LOAN("Business Loan", 11.5);

    private final String displayName;
    private final double baseInterestRate;

    LoanType(String displayName, double baseInterestRate) {
        this.displayName = displayName;
        this.baseInterestRate = baseInterestRate;
    }

    public String getDisplayName() {
        return displayName;
    }

    public double getBaseInterestRate() {
        return baseInterestRate;
    }
}
