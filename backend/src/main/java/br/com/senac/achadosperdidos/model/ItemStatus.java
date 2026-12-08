package br.com.senac.achadosperdidos.model;

public enum ItemStatus {
    FOUND,
    AWAITING_PICKUP,
    RETURNED;

    public boolean canTransitionTo(ItemStatus next) {
        return switch (this) {
            case FOUND -> next == AWAITING_PICKUP;
            case AWAITING_PICKUP -> next == RETURNED || next == FOUND;
            case RETURNED -> false;
        };
    }
}
