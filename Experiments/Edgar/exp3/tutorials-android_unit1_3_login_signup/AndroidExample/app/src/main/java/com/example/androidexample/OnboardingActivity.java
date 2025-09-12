package com.example.androidexample;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.progressindicator.LinearProgressIndicator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class OnboardingActivity extends AppCompatActivity {

    static class Step {
        final String question;
        final List<String> options;
        Step(String q, List<String> o){ question = q; options = o; }
    }

    private final List<Step> steps = new ArrayList<>(Arrays.asList(
            new Step("What's your fitness level?",
                    Arrays.asList("Beginner", "Intermediate", "Advanced")),
            new Step("What are your training goals?",
                    Arrays.asList("Muscle gain", "Lean physique", "Sports", "Strength")),
            new Step("What are your nutrition goals?",
                    Arrays.asList("Lose weight", "Gain weight", "Maintain weight", "Just exploring")),
            new Step("How do you prefer to train?",
                    Arrays.asList("Bodybuilding", "Strength", "Cross training", "Cardio", "Recovery", "Stretch"))
    ));

    private int stepIndex = 0;
    private final List<String> answers = new ArrayList<>();

    private ImageButton btnBack;
    private LinearProgressIndicator progress;
    private TextView tvQuestion;
    private ChipGroup chipGroup;
    private MaterialButton btnSkip;
    private MaterialButton btnNext;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_onboarding);

        btnBack   = findViewById(R.id.btnBack);
        progress  = findViewById(R.id.progress);
        tvQuestion= findViewById(R.id.tvQuestion);
        chipGroup = findViewById(R.id.chipGroup);
        btnSkip   = findViewById(R.id.btnSkip);
        btnNext   = findViewById(R.id.btnNext);

        // progress setup
        progress.setMax(steps.size());
        progress.setProgressCompat(1, /*animate=*/true);

        // prepare answers list
        for (int i = 0; i < steps.size(); i++) answers.add(null);

        renderStep();

        // Back: go to previous step or finish flow
        btnBack.setOnClickListener(v -> {
            if (stepIndex == 0) {
                finish();
            } else {
                stepIndex--;
                renderStep();
            }
        });

        // Skip: advance without selecting (keeps null answer)
        btnSkip.setOnClickListener(v -> {
            stepIndex++;
            if (stepIndex >= steps.size()) {
                finishOnboarding();
            } else {
                renderStep();
            }
        });

        // Next: enabled only if user picked an option
        btnNext.setOnClickListener(v -> {
            int checkedId = chipGroup.getCheckedChipId();
            if (checkedId != -1) {
                Chip c = chipGroup.findViewById(checkedId);
                answers.set(stepIndex, String.valueOf(c.getText()));
                stepIndex++;
                if (stepIndex >= steps.size()) {
                    finishOnboarding();
                } else {
                    renderStep();
                }
            }
        });

        // Enable/disable Next based on selection
        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            btnNext.setEnabled(!checkedIds.isEmpty());
        });
    }

    private void renderStep() {
        // question
        Step s = steps.get(stepIndex);
        tvQuestion.setText(s.question);

        // chips
        chipGroup.removeAllViews();
        for (String opt : s.options) {
            Chip chip = new Chip(this, null, com.google.android.material.R.style.Widget_Material3_Chip_Assist_Elevated);
            chip.setText(opt);
            chip.setCheckable(true);
            chip.setClickable(true);
            chip.setEnsureMinTouchTargetSize(true);
            chipGroup.addView(chip);
        }
        chipGroup.setSingleSelection(true);

        // restore selection if answer exists
        btnNext.setEnabled(false);
        String saved = answers.get(stepIndex);
        if (saved != null) {
            for (int i = 0; i < chipGroup.getChildCount(); i++) {
                Chip c = (Chip) chipGroup.getChildAt(i);
                if (saved.equals(c.getText().toString())) {
                    c.setChecked(true);
                    btnNext.setEnabled(true);
                    break;
                }
            }
        }

        // progress (1-based)
        progress.setProgressCompat(stepIndex + 1, true);
    }

    private void finishOnboarding() {
        // TODO: Persist answers (e.g., SharedPreferences / send to server)
        // For now, just end the flow.
        finish();
    }
}