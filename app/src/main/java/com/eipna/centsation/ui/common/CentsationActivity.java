package com.eipna.centsation.ui.common;

import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.eipna.centsation.domain.repository.AppearanceSettings;

import javax.inject.Inject;

/**
 * Base class for every screen. It applies the user's theme, contrast and screen-privacy settings,
 * turns on edge-to-edge drawing, and offers the shared toolbar and insets setup.
 * Subclasses must be annotated with @AndroidEntryPoint so the fields below are injected.
 */
public abstract class CentsationActivity extends AppCompatActivity {

    @Inject
    protected AppearanceSettings appearanceSettings;

    @Inject
    protected ThemeApplier themeApplier;

    @Inject
    protected MoneyFormatter moneyFormatter;

    @Inject
    protected DateFormatter dateFormatter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (appearanceSettings.isScreenPrivacyEnabled()) {
            getWindow().setFlags(
                    WindowManager.LayoutParams.FLAG_SECURE,
                    WindowManager.LayoutParams.FLAG_SECURE
            );
        }

        themeApplier.apply(this);
        EdgeToEdge.enable(this);
    }

    /**
     * Call right after setContentView: keeps the content clear of the system bars and installs
     * the toolbar, with an up arrow if requested.
     */
    protected void setUpScreen(@NonNull View root, @NonNull Toolbar toolbar, boolean showUpArrow) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(showUpArrow);
        }
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
