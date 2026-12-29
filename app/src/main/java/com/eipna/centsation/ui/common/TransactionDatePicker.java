package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.eipna.centsation.R;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.util.function.LongConsumer;

/** Picks the day of a history entry: today or earlier. Days are UTC midnights, as the picker uses. */
public final class TransactionDatePicker {

    private static final String TAG = "transaction_date_picker";

    private TransactionDatePicker() {
    }

    public static void show(@NonNull FragmentManager fragmentManager, long selectedDay, long today,
                            @NonNull LongConsumer onPicked) {
        // An imported entry can lie ahead of today, and the calendar rejects opening past its end.
        long shown = Math.min(selectedDay, today);
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setSelection(shown)
                .setCalendarConstraints(new CalendarConstraints.Builder()
                        .setEnd(today)
                        .setOpenAt(shown)
                        .setValidator(DateValidatorPointBackward.before(today))
                        .build())
                .setTitleText(R.string.transaction_date_picker_title)
                .build();
        listen(picker, onPicked);
        picker.show(fragmentManager, TAG);
    }

    /** Gives a picker that survived a screen recreation its listener back. */
    @SuppressWarnings("unchecked")
    public static void reattach(@NonNull FragmentManager fragmentManager, @NonNull LongConsumer onPicked) {
        Fragment open = fragmentManager.findFragmentByTag(TAG);
        if (open instanceof MaterialDatePicker) listen((MaterialDatePicker<Long>) open, onPicked);
    }

    private static void listen(MaterialDatePicker<Long> picker, LongConsumer onPicked) {
        picker.addOnPositiveButtonClickListener(onPicked::accept);
    }
}
