package com.example.map;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.app.AlertDialog;
import android.graphics.Color;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import org.maplibre.android.MapLibre;
import org.maplibre.android.WellKnownTileServer;
import org.maplibre.android.maps.MapView;
import org.maplibre.android.maps.MapLibreMap;
import org.maplibre.android.annotations.MarkerOptions;
import org.maplibre.android.camera.CameraPosition;
import org.maplibre.android.camera.CameraUpdateFactory;
import org.maplibre.android.geometry.LatLng;
import org.maplibre.android.geometry.LatLngBounds;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MAP_DEBUG";

    // OpenFreeMap Style
    private static final String MAP_STYLE =
            "https://tiles.openfreemap.org/styles/liberty";

    private MapView mapView;

    // =================================
    // PARKING INFORMATION CLASS
    // =================================

    private static class Parking {

        String name;
        String description;
        LatLng location;
        int image;

        Parking(String name, String description,
                LatLng location, int image) {

            this.name = name;
            this.description = description;
            this.location = location;
            this.image = image;
        }
    }

    // =================================
    // ON CREATE
    // =================================

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        // 1. Initialize MapLibre
        MapLibre.getInstance(
                getApplicationContext(),
                null,
                WellKnownTileServer.MapLibre
        );

        // 2. Load XML
        setContentView(R.layout.activity_main);

        TextView btnReportIssue=findViewById(R.id.btnReportIssue);
        btnReportIssue.setOnClickListener(v->{
            Intent intent=new Intent(MainActivity.this,ReportIssueActivity.class);
            startActivity(intent);
        });

        // 3. Connect MapView
        mapView = findViewById(R.id.mapView);

        // 4. Initialize MapView
        mapView.onCreate(savedInstanceState);

        // 5. Detect loading error
        mapView.addOnDidFailLoadingMapListener(errorMessage -> {
            Log.e(TAG, "MAP LOADING FAILED: " + errorMessage);
        });

        // 6. Wait for map
        mapView.getMapAsync(map -> {

            Log.d(TAG, "MAP VIEW READY");

            // 7. Load map style
            map.setStyle(MAP_STYLE, style -> {

                Log.d(TAG, "MAP STYLE LOADED");

                // 8. Disable map movement
                map.getUiSettings().setScrollGesturesEnabled(false);

                // Disable zoom
                map.getUiSettings().setZoomGesturesEnabled(false);

                // Disable rotation
                map.getUiSettings().setRotateGesturesEnabled(false);

                // Disable tilt
                map.getUiSettings().setTiltGesturesEnabled(false);

                // 9. Add Parking Markers
                addParkingMarkers(map);

            });

        });
    }

    // =================================
    // ADD PARKING MARKERS
    // =================================

    private void addParkingMarkers(MapLibreMap map) {

        ArrayList<Parking> parkingList = new ArrayList<>();

        // Parking A
        parkingList.add(new Parking(
                "Parking A",
                "UTAR Parking Area A",
                new LatLng(4.3391790875113285, 101.1362035011164),
                android.R.drawable.ic_menu_gallery
        ));

        // Parking B
        parkingList.add(new Parking(
                "Parking B",
                "UTAR Parking Area B",
                new LatLng(4.342388517050867, 101.13919218602942),
                android.R.drawable.ic_menu_gallery
        ));

        // Parking C
        parkingList.add(new Parking(
                "Parking C",
                "UTAR Parking Area C",
                new LatLng(4.336523568196249, 101.13581110175892),
                android.R.drawable.ic_menu_gallery
        ));

        // Parking D
        parkingList.add(new Parking(
                "Parking D",
                "UTAR Parking Area D",
                new LatLng(4.341362135700758, 101.14346800149386),
                android.R.drawable.ic_menu_gallery
        ));

        // Parking E
        parkingList.add(new Parking(
                "Parking E",
                "UTAR Parking Area E",
                new LatLng(4.337482135962112, 101.143960470801),
                android.R.drawable.ic_menu_gallery
        ));

        // Parking F
        parkingList.add(new Parking(
                "Parking F",
                "UTAR Parking Area F",
                new LatLng(4.334315489582743, 101.14021610691255),
                android.R.drawable.ic_menu_gallery
        ));

        // Build map boundaries
        LatLngBounds.Builder boundsBuilder =
                new LatLngBounds.Builder();

        // Add all parking markers
        for (Parking parking : parkingList) {

            map.addMarker(new MarkerOptions()
                    .position(parking.location)
                    .title(parking.name)
                    .snippet("Tap to view parking details")
            );

            boundsBuilder.include(parking.location);
        }

        // Calculate all parking locations
        LatLngBounds bounds = boundsBuilder.build();

        // Automatically show all parking markers
        mapView.post(() -> {

            // Space around markers
            int padding = (int) (70 *
                    getResources().getDisplayMetrics().density);

            if (parkingList.size() == 1) {

                map.setCameraPosition(
                        new CameraPosition.Builder()
                                .target(parkingList.get(0).location)
                                .zoom(15)
                                .build()
                );

            } else {

                // Calculate original zoom and center
                map.animateCamera(
                        CameraUpdateFactory.newLatLngBounds(
                                bounds,
                                padding
                        ),
                        500,
                        new MapLibreMap.CancelableCallback() {

                            @Override
                            public void onFinish() {

                                // Get original center
                                LatLng center = bounds.getCenter();

                                // Move center east slightly
                                // so markers appear more to the left
                                LatLng newCenter = new LatLng(
                                        center.getLatitude(),
                                        center.getLongitude()
                                );

                                // Move map without changing zoom
                                map.animateCamera(
                                        CameraUpdateFactory.newLatLngZoom(newCenter, 14.1),
                                        500
                                );
                            }

                            @Override
                            public void onCancel() {
                            }
                        }
                );
            }

        });

        // Detect marker click
        map.setOnMarkerClickListener(marker -> {

            for (Parking parking : parkingList) {

                if (parking.name.equals(marker.getTitle())) {

                    showParkingDetails(parking);

                    break;
                }
            }

            return true;
        });
    }

    // =================================
    // SHOW PARKING DETAILS
    // =================================

    private void showParkingDetails(Parking parking) {

        // Create layout
        LinearLayout layout = new LinearLayout(this);

        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (16 *
                getResources().getDisplayMetrics().density);

        layout.setPadding(padding, padding, padding, padding);

        // Parking Image
        ImageView imageView = new ImageView(this);

        imageView.setImageResource(parking.image);

        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        layout.addView(imageView,
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        (int) (180 *
                                getResources().getDisplayMetrics().density)
                )
        );

        // Parking Name
        TextView tvName = new TextView(this);

        tvName.setText(parking.name);

        tvName.setTextSize(20);

        tvName.setTextColor(Color.BLACK);

        tvName.setPadding(0, padding, 0, 8);

        layout.addView(tvName);

        // Parking Description
        TextView tvDescription = new TextView(this);

        tvDescription.setText(parking.description);

        tvDescription.setTextSize(15);

        tvDescription.setTextColor(Color.DKGRAY);

        layout.addView(tvDescription);

        // Show Dialog
        new AlertDialog.Builder(this)
                .setView(layout)
                .setPositiveButton("Close", null)
                .show();
    }

    // =================================
    // MAP LIFECYCLE
    // =================================

    @Override
    protected void onStart() {

        super.onStart();

        if (mapView != null) {
            mapView.onStart();
        }
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {

        if (mapView != null) {
            mapView.onPause();
        }

        super.onPause();
    }

    @Override
    protected void onStop() {

        if (mapView != null) {
            mapView.onStop();
        }

        super.onStop();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        super.onSaveInstanceState(outState);

        if (mapView != null) {
            mapView.onSaveInstanceState(outState);
        }
    }

    @Override
    protected void onDestroy() {

        if (mapView != null) {
            mapView.onDestroy();
        }

        super.onDestroy();
    }

    @Override
    public void onLowMemory() {

        super.onLowMemory();

        if (mapView != null) {
            mapView.onLowMemory();
        }
    }
}
