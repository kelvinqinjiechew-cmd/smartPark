package com.example.map;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;


public class ReportIssueActivity extends AppCompatActivity {


    // =========================================================
    // ParkingIssue class
    // =========================================================

    public static class ParkingIssue {

        private String reportTime;
        private String reporter;
        private String issueType;
        private String location;
        private String photo;


        public ParkingIssue(String reportTime,
                            String reporter,
                            String issueType,
                            String location,
                            String photo) {

            this.reportTime = reportTime;
            this.reporter = reporter;
            this.issueType = issueType;
            this.location = location;
            this.photo = photo;
        }


        public String getReportTime() {
            return reportTime;
        }


        public String getReporter() {
            return reporter;
        }


        public String getIssueType() {
            return issueType;
        }


        public String getLocation() {
            return location;
        }


        public String getPhoto() {
            return photo;
        }
    }


    // =========================================================
    // UI variables
    // =========================================================

    private Button btnFadedLines;
    private Button btnBrokenLight;
    private Button btnPothole;
    private Button btnBlockedSpace;
    private Button btnOther;

    private EditText etOtherProblem;

    private LinearLayout photoContainer;
    private ImageView ivPhoto;
    private TextView tvPhotoText;

    private Spinner spinnerLocation;

    private Button btnSubmitReport;

    private TextView btnBack;


    // =========================================================
    // Data variables
    // =========================================================

    private String selectedIssueType = "";

    private Uri selectedPhotoUri = null;


    // =========================================================
    // Photo picker
    // =========================================================

    private ActivityResultLauncher<String> photoPickerLauncher;


    // =========================================================
    // Colors
    // =========================================================

    private final int TEAL_COLOR = Color.parseColor("#008577");

    private final int WHITE_COLOR =
            Color.WHITE;

    private final int GRAY_COLOR =
            Color.GRAY;


    // =========================================================
    // onCreate
    // =========================================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_report_issue);


        // -----------------------------------------------------
        // Find views
        // -----------------------------------------------------

        btnBack =
                findViewById(R.id.btnBack);

        btnFadedLines =
                findViewById(R.id.btnFadedLines);

        btnBrokenLight =
                findViewById(R.id.btnBrokenLight);

        btnPothole =
                findViewById(R.id.btnPothole);

        btnBlockedSpace =
                findViewById(R.id.btnBlockedSpace);

        btnOther =
                findViewById(R.id.btnOther);

        etOtherProblem =
                findViewById(R.id.etOtherProblem);

        photoContainer =
                findViewById(R.id.photoContainer);

        ivPhoto =
                findViewById(R.id.ivPhoto);

        tvPhotoText =
                findViewById(R.id.tvPhotoText);

        spinnerLocation =
                findViewById(R.id.spinnerLocation);

        btnSubmitReport =
                findViewById(R.id.btnSubmitReport);


        // -----------------------------------------------------
        // Back button
        // -----------------------------------------------------

        btnBack.setOnClickListener(v -> {

            finish();

        });


        // -----------------------------------------------------
        // Setup location spinner
        // -----------------------------------------------------

        setupLocationSpinner();


        // -----------------------------------------------------
        // Issue type buttons
        // -----------------------------------------------------

        btnFadedLines.setOnClickListener(v -> {

            selectIssueType("Faded lines");

        });


        btnBrokenLight.setOnClickListener(v -> {

            selectIssueType("Broken light");

        });


        btnPothole.setOnClickListener(v -> {

            selectIssueType("Pothole");

        });


        btnBlockedSpace.setOnClickListener(v -> {

            selectIssueType("Blocked space");

        });


        btnOther.setOnClickListener(v -> {

            selectIssueType("Other");

        });


        // -----------------------------------------------------
        // Setup photo picker
        // -----------------------------------------------------

        setupPhotoPicker();


        // -----------------------------------------------------
        // Photo container
        // -----------------------------------------------------

        photoContainer.setOnClickListener(v -> {

            photoPickerLauncher.launch("image/*");

        });


        // -----------------------------------------------------
        // Submit button
        // -----------------------------------------------------

        btnSubmitReport.setOnClickListener(v -> {

            submitReport();

        });

        selectedIssueType = "Broken light";
        updateIssueButtons();
    }


    // =========================================================
    // Setup Location Spinner
    // =========================================================

    private void setupLocationSpinner() {

        String[] locations = {

                "Select location",

                "P3 - Block N Carpark",

                "P1 - Block A Carpark",

                "P2 - Block B Carpark",

                "P4 - Block C Carpark",

                "P5 - Block D Carpark",

                "Visitor Carpark"
        };


        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        locations
                );


        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );


        spinnerLocation.setAdapter(adapter);
    }


    // =========================================================
    // Select Issue Type
    // =========================================================

    private void selectIssueType(String issueType) {

        selectedIssueType = issueType;


        // -----------------------------------------------------
        // Show / hide Other EditText
        // -----------------------------------------------------

        if (issueType.equals("Other")) {

            etOtherProblem.setVisibility(
                    View.VISIBLE
            );

            etOtherProblem.requestFocus();

        } else {

            etOtherProblem.setVisibility(
                    View.GONE
            );

            etOtherProblem.setText("");
        }


        // -----------------------------------------------------
        // Update button appearance
        // -----------------------------------------------------

        updateIssueButtons();
    }


    // =========================================================
    // Update Issue Type Buttons
    // =========================================================

    private void updateIssueButtons() {

        Button[] buttons = {

                btnFadedLines,
                btnBrokenLight,
                btnPothole,
                btnBlockedSpace,
                btnOther
        };


        // -----------------------------------------------------
        // Reset all buttons
        // -----------------------------------------------------

        for (Button button : buttons) {

            button.setBackgroundTintList(
                    ColorStateList.valueOf(
                            WHITE_COLOR
                    )
            );


            button.setTextColor(
                    GRAY_COLOR
            );
        }


        // -----------------------------------------------------
        // Find selected button
        // -----------------------------------------------------

        Button selectedButton = null;


        if (selectedIssueType.equals("Faded lines")) {

            selectedButton =
                    btnFadedLines;

        } else if (selectedIssueType.equals("Broken light")) {

            selectedButton =
                    btnBrokenLight;

        } else if (selectedIssueType.equals("Pothole")) {

            selectedButton =
                    btnPothole;

        } else if (selectedIssueType.equals("Blocked space")) {

            selectedButton =
                    btnBlockedSpace;

        } else if (selectedIssueType.equals("Other")) {

            selectedButton =
                    btnOther;
        }


        // -----------------------------------------------------
        // Highlight selected button
        // -----------------------------------------------------

        if (selectedButton != null) {

            selectedButton.setBackgroundTintList(
                    ColorStateList.valueOf(
                            TEAL_COLOR
                    )
            );


            selectedButton.setTextColor(
                    WHITE_COLOR
            );
        }
    }


    // =========================================================
    // Setup Photo Picker
    // =========================================================

    private void setupPhotoPicker() {

        photoPickerLauncher =
                registerForActivityResult(
                        new ActivityResultContracts.GetContent(),
                        uri -> {

                            if (uri != null) {

                                selectedPhotoUri =
                                        uri;


                                ivPhoto.setImageURI(
                                        uri
                                );


                                tvPhotoText.setText(
                                        "Photo selected"
                                );
                            }
                        }
                );
    }


    // =========================================================
    // Submit Report
    // =========================================================

    private void submitReport() {


        // -----------------------------------------------------
        // Check Issue Type
        // -----------------------------------------------------

        if (selectedIssueType.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select an issue type",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // -----------------------------------------------------
        // Check Other description
        // -----------------------------------------------------

        if (selectedIssueType.equals("Other")) {

            String otherProblem =
                    etOtherProblem
                            .getText()
                            .toString()
                            .trim();


            if (otherProblem.isEmpty()) {

                etOtherProblem.setError(
                        "Please describe the problem"
                );

                etOtherProblem.requestFocus();

                return;
            }


            // Store the actual problem
            selectedIssueType =
                    "Other: " + otherProblem;
        }


        // -----------------------------------------------------
        // Check Location
        // -----------------------------------------------------

        if (spinnerLocation.getSelectedItemPosition() == 0) {

            Toast.makeText(
                    this,
                    "Please select a location",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }


        // -----------------------------------------------------
        // Get Location
        // -----------------------------------------------------

        String location =
                spinnerLocation
                        .getSelectedItem()
                        .toString();


        // -----------------------------------------------------
        // Get Report Time
        // -----------------------------------------------------

        String reportTime =
                new SimpleDateFormat(
                        "dd/MM/yyyy HH:mm:ss",
                        Locale.getDefault()
                ).format(
                        new Date()
                );


        // -----------------------------------------------------
        // Get Reporter
        // -----------------------------------------------------

        // For now we use a sample user.
        // Later you can replace this with
        // the logged-in user's name.

        String reporter =
                "Current User";


        // -----------------------------------------------------
        // Get Photo
        // -----------------------------------------------------

        String photo = "";


        if (selectedPhotoUri != null) {

            photo =
                    selectedPhotoUri.toString();
        }


        // -----------------------------------------------------
        // Create ParkingIssue object
        // -----------------------------------------------------

        ParkingIssue parkingIssue =
                new ParkingIssue(
                        reportTime,
                        reporter,
                        selectedIssueType,
                        location,
                        photo
                );


        // -----------------------------------------------------
        // Show successful submission dialog
        // -----------------------------------------------------

        showSuccessDialog(
                parkingIssue
        );
    }


    // =========================================================
    // Success Dialog
    // =========================================================

    private void showSuccessDialog(
            ParkingIssue parkingIssue) {


        AlertDialog dialog =
                new AlertDialog.Builder(this)

                        .setTitle(
                                "Successfully Submitted"
                        )

                        .setMessage(
                                "Your parking issue has been submitted successfully."
                        )

                        .setPositiveButton(
                                "Back to Main Menu",
                                null
                        )

                        .create();


        // -----------------------------------------------------
        // Positive button
        // -----------------------------------------------------

        dialog.setOnShowListener(
                dialogInterface -> {


                    Button button =
                            dialog.getButton(
                                    AlertDialog.BUTTON_POSITIVE
                            );


                    button.setOnClickListener(
                            v -> {


                                Intent intent =
                                        new Intent(
                                                ReportIssueActivity.this,
                                                MainActivity.class
                                        );


                                intent.addFlags(
                                        Intent.FLAG_ACTIVITY_CLEAR_TOP |
                                                Intent.FLAG_ACTIVITY_SINGLE_TOP
                                );


                                startActivity(
                                        intent
                                );


                                finish();
                            }
                    );
                }
        );


        dialog.show();
    }
}