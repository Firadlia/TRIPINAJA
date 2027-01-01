package com.tripinaja.model;

import java.math.BigDecimal;

public class BudgetSummary {

    // ==========================================
    // BUDGET STATUS CONSTANTS
    // ==========================================

    public static final String NOT_SET =
            "not_set";

    public static final String WITHIN_BUDGET =
            "within_budget";

    public static final String EXACT_BUDGET =
            "exact_budget";

    public static final String OVER_BUDGET =
            "over_budget";

    // ==========================================
    // ATTRIBUTES
    // ==========================================

    private int itineraryId;
    private int travelerId;
    private String title;
    private int totalHari;

    private BigDecimal budget = BigDecimal.ZERO;

    private BigDecimal totalBiaya = BigDecimal.ZERO;

    private BigDecimal remainingBudget;

    private BigDecimal overBudgetAmount =
            BigDecimal.ZERO;

    private BigDecimal usagePercentage;

    private String budgetStatus = NOT_SET;

    private boolean hasBudget;

    // ==========================================
    // CONSTRUCTORS
    // ==========================================

    public BudgetSummary() {
    }

    public BudgetSummary(
            int itineraryId,
            int travelerId,
            String title,
            int totalHari,
            BigDecimal budget,
            BigDecimal totalBiaya,
            BigDecimal remainingBudget,
            BigDecimal overBudgetAmount,
            BigDecimal usagePercentage,
            String budgetStatus,
            boolean hasBudget
    ) {

        this.itineraryId = itineraryId;
        this.travelerId = travelerId;
        this.title = title;
        this.totalHari = totalHari;
        this.budget = budget;
        this.totalBiaya = totalBiaya;
        this.remainingBudget = remainingBudget;
        this.overBudgetAmount = overBudgetAmount;
        this.usagePercentage = usagePercentage;
        this.budgetStatus = budgetStatus;
        this.hasBudget = hasBudget;
    }

    // ==========================================
    // GETTERS AND SETTERS
    // ==========================================

    public int getItineraryId() {
        return itineraryId;
    }

    public void setItineraryId(int itineraryId) {
        this.itineraryId = itineraryId;
    }

    public int getTravelerId() {
        return travelerId;
    }

    public void setTravelerId(int travelerId) {
        this.travelerId = travelerId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getTotalHari() {
        return totalHari;
    }

    public void setTotalHari(int totalHari) {
        this.totalHari = totalHari;
    }

    public BigDecimal getBudget() {
        return budget;
    }

    public void setBudget(BigDecimal budget) {
        this.budget = budget;
    }

    public BigDecimal getTotalBiaya() {
        return totalBiaya;
    }

    public void setTotalBiaya(BigDecimal totalBiaya) {
        this.totalBiaya = totalBiaya;
    }

    public BigDecimal getRemainingBudget() {
        return remainingBudget;
    }

    public void setRemainingBudget(
            BigDecimal remainingBudget
    ) {
        this.remainingBudget = remainingBudget;
    }

    public BigDecimal getOverBudgetAmount() {
        return overBudgetAmount;
    }

    public void setOverBudgetAmount(
            BigDecimal overBudgetAmount
    ) {
        this.overBudgetAmount = overBudgetAmount;
    }

    public BigDecimal getUsagePercentage() {
        return usagePercentage;
    }

    public void setUsagePercentage(
            BigDecimal usagePercentage
    ) {
        this.usagePercentage = usagePercentage;
    }

    public String getBudgetStatus() {
        return budgetStatus;
    }

    public void setBudgetStatus(String budgetStatus) {
        this.budgetStatus = budgetStatus;
    }

    public boolean hasBudget() {
        return hasBudget;
    }

    public void setHasBudget(boolean hasBudget) {
        this.hasBudget = hasBudget;
    }

    // ==========================================
    // BUDGET STATUS HELPERS
    // ==========================================

    public boolean isBudgetNotSet() {

        return NOT_SET.equals(budgetStatus);
    }

    public boolean isWithinBudget() {

        return WITHIN_BUDGET.equals(budgetStatus);
    }

    public boolean isExactBudget() {

        return EXACT_BUDGET.equals(budgetStatus);
    }

    public boolean isOverBudget() {

        return OVER_BUDGET.equals(budgetStatus);
    }

    // ==========================================
    // DISPLAY HELPERS
    // ==========================================

    public String getStatusLabel() {

        if (budgetStatus == null) {
            return "Status anggaran tidak diketahui";
        }

        return switch (budgetStatus) {

            case NOT_SET ->
                "Anggaran belum ditetapkan";

            case WITHIN_BUDGET ->
                "Masih dalam anggaran";

            case EXACT_BUDGET ->
                "Anggaran terpakai seluruhnya";

            case OVER_BUDGET ->
                "Melebihi anggaran";

            default ->
                "Status anggaran tidak diketahui";
        };
    }

    public String getStatusColor() {

        if (budgetStatus == null) {
            return "#64748B";
        }

        return switch (budgetStatus) {

            case WITHIN_BUDGET -> "#16A34A";

            case EXACT_BUDGET -> "#D97706";

            case OVER_BUDGET -> "#DC2626";

            default -> "#64748B";
        };
    }

    // Progress bar Vaadin uses values from 0 to 1.
    // Actual usage may exceed 100 percent.
    public double getProgressValue() {

        if (!hasBudget || usagePercentage == null) {

            return 0.0;
        }

        BigDecimal normalized =
                usagePercentage.movePointLeft(2);

        return normalized
                .max(BigDecimal.ZERO)
                .min(BigDecimal.ONE)
                .doubleValue();
    }

    public String getUsageLabel() {

        if (!hasBudget || usagePercentage == null) {

            return "Belum tersedia";
        }

        return usagePercentage
                .stripTrailingZeros()
                .toPlainString()
                .replace('.', ',')
                + "%";
    }

    public boolean hasRemainingBudget() {

        return hasBudget
                && remainingBudget != null
                && remainingBudget.signum() > 0;
    }

    public boolean hasBudgetDeficit() {

        return hasBudget
                && overBudgetAmount != null
                && overBudgetAmount.signum() > 0;
    }
}