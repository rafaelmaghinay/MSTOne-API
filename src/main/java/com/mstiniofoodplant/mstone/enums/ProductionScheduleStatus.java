package com.mstiniofoodplant.mstone.enums;

public enum ProductionScheduleStatus {
    DRAFT,
    SCHEDULED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED;

    /**
     * Derives the production schedule status from its linked production order status.
     * The schedule only becomes COMPLETED when its linked production order is CLOSED.
     */
    public static ProductionScheduleStatus fromOrderStatus(ProductionOrderStatus orderStatus) {
        if (orderStatus == null) {
            return SCHEDULED;
        }
        return switch (orderStatus) {
            case DRAFT -> DRAFT;
            case SCHEDULED -> SCHEDULED;
            case IN_PROGRESS, COMPLETED, PENDING_VALIDATION, RETURNED, VALIDATED -> IN_PROGRESS;
            case CLOSED -> COMPLETED;
        };
    }
}
