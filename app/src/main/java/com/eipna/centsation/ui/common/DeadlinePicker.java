package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import com.eipna.centsation.R;
import com.eipna.centsation.domain.model.DeadlineDates;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.util.TimeZone;
import java.util.function.LongConsumer;

public final class DeadlinePicker {

    private static final String TAG = "deadline_picker";

    private DeadlinePicker() {
    }

    /** Shows the date picker and reports the chosen day as local midnight, ready to store. */
    public static void show(@NonNull FragmentManager fragmentManager, @NonNull LongConsumer onPicked) {
        MaterialDatePicker<Long> picker = MaterialDatePicker.Builder.datePicker()
                .setCalendarConstraints(new CalendarConstraints.Builder()
                        .setValidator(DateValidatorPointForward.now())
                        .build())
                .setTitleText(R.string.deadline_picker_title)
                .build();

        listen(picker, onPicked);
        picker.show(fragmentManager, TAG);
    }

    /**
     * Call from onCreate: a picker that was open when the screen was recreated has lost its
     * listener, so give it back.
     */
    @SuppressWarnings("unchecked")
    public static void reattach(@NonNull FragmentManager fragmentManager, @NonNull LongConsumer onPicked) {
        Fragment open = fragmentManager.findFragmentByTag(TAG);
        if (open instanceof MaterialDatePicker) listen((MaterialDatePicker<Long>) open, onPicked);
    }

    private static void listen(MaterialDatePicker<Long> picker, LongConsumer onPicked) {
        picker.addOnPositiveButtonClickListener(selection ->
                onPicked.accept(DeadlineDates.localMidnightOfPickedDay(selection, TimeZone.getDefault())));
    }
}
