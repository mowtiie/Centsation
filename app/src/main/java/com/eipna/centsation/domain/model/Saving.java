package com.eipna.centsation.domain.model;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Locale;
import java.util.Objects;
import java.util.TimeZone;

/** A savings goal. Immutable: use the with* methods to derive a changed copy. */
public final class Saving {

    /** Stored in the deadline column when a saving has no deadline. */
    public static final long NO_DEADLINE = 0L;

    /** Stored in the goal column when a saving has no goal. */
    public static final double NO_GOAL = 0;

    /** The highest progress reported; anything above is shown as "999+". */
    public static final int MAX_PROGRESS_PERCENT = 999;

    private final String id;
    private final String name;
    private final double currentSaving;
    private final double goal;
    private final String notes;
    private final boolean archived;
    private final long deadline;
    @Nullable
    private final String currencyCode;

    public Saving(@NonNull String id, @Nullable String name, double currentSaving, double goal,
                  @Nullable String notes, boolean archived, long deadline) {
        this(id, name, currentSaving, goal, notes, archived, deadline, null);
    }

    public Saving(@NonNull String id, @Nullable String name, double currentSaving, double goal,
                  @Nullable String notes, boolean archived, long deadline, @Nullable String currencyCode) {
        this.id = Objects.requireNonNull(id, "id");
        this.name = name == null ? "" : name;
        this.currentSaving = currentSaving;
        this.goal = goal;
        this.notes = notes == null ? "" : notes;
        this.archived = archived;
        this.deadline = deadline;
        this.currencyCode = currencyCode;
    }

    @NonNull
    public String getID() {
        return id;
    }

    @NonNull
    public String getName() {
        return name;
    }

    public double getCurrentSaving() {
        return currentSaving;
    }

    public double getGoal() {
        return goal;
    }

    /** Never null; empty when the saving has no notes. */
    @NonNull
    public String getNotes() {
        return notes;
    }

    public boolean isArchived() {
        return archived;
    }

    public long getDeadline() {
        return deadline;
    }

    /** The saving's own currency, or null to follow the one chosen in settings. */
    @Nullable
    public String getCurrencyCode() {
        return currencyCode;
    }

    public boolean hasDeadline() {
        return deadline != NO_DEADLINE;
    }

    /** When the reminder for this saving's deadline should be shown (morning of the deadline day). */
    public long getReminderTime() {
        return DeadlineDates.reminderTime(deadline, TimeZone.getDefault());
    }

    /** True if there is a deadline whose reminder has not been shown yet. */
    public boolean hasUpcomingDeadline(long now) {
        return hasDeadline() && getReminderTime() > now;
    }

    public boolean hasGoal() {
        return Money.toCents(goal) > 0;
    }

    public boolean isGoalReached() {
        return hasGoal() && Money.toCents(currentSaving) >= Money.toCents(goal);
    }

    /**
     * Whole percent of the goal saved, from 0 to {@link #MAX_PROGRESS_PERCENT}. 0 when there is no
     * goal or the balance is not positive. May exceed 100.
     */
    public int getProgressPercent() {
        long goalCents = Money.toCents(goal);
        long savedCents = Money.toCents(currentSaving);
        if (goalCents <= 0 || savedCents <= 0) return 0;
        // In floating point, because a huge balance would overflow a long multiplication.
        return (int) Math.min(MAX_PROGRESS_PERCENT, savedCents * 100d / goalCents);
    }

    /** True if the name or notes contain the query, ignoring case. A blank query matches everything. */
    public boolean matches(@Nullable String query) {
        String wanted = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return name.toLowerCase(Locale.ROOT).contains(wanted) || notes.toLowerCase(Locale.ROOT).contains(wanted);
    }

    public Saving withArchived(boolean archived) {
        return new Saving(id, name, currentSaving, goal, notes, archived, deadline, currencyCode);
    }

    public Saving withCurrentSaving(double currentSaving) {
        return new Saving(id, name, currentSaving, goal, notes, archived, deadline, currencyCode);
    }

    public Saving withCurrency(@Nullable String currencyCode) {
        return new Saving(id, name, currentSaving, goal, notes, archived, deadline, currencyCode);
    }

    /** Applies the user-editable fields; the balance and archive state are kept. */
    public Saving withEdits(@NonNull String name, double goal, @Nullable String notes, long deadline,
                            @Nullable String currencyCode) {
        return new Saving(id, name, currentSaving, goal, notes, archived, deadline, currencyCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Saving)) return false;
        Saving other = (Saving) o;
        return Double.compare(currentSaving, other.currentSaving) == 0
                && Double.compare(goal, other.goal) == 0
                && archived == other.archived
                && deadline == other.deadline
                && Objects.equals(id, other.id)
                && name.equals(other.name)
                && notes.equals(other.notes)
                && Objects.equals(currencyCode, other.currencyCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, currentSaving, goal, notes, archived, deadline, currencyCode);
    }
}
