package com.eipna.centsation.ui.common;

import androidx.annotation.NonNull;
import androidx.fragment.app.FragmentManager;

import com.eipna.centsation.R;
import com.eipna.centsation.domain.model.DeadlineDates;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointForward;
import com.google.android.material.datepicker.MaterialDatePicker;

import java.util.TimeZone;
import java.util.function.LongConsumer;

public final class DeadlinePicker {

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

        picker.addOnPositiveButtonClickListener(selection ->
                onPicked.accept(DeadlineDates.localMidnightOfPickedDay(selection, TimeZone.getDefault())));
        picker.show(fragmentManager, null);
    }
}
