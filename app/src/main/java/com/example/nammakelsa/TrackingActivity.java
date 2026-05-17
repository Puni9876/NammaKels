package com.example.nammakelsa;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class TrackingActivity extends BaseActivity implements OnMapReadyCallback {

    private GoogleMap mMap;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tracking);

        // Initialize Map
        SupportMapFragment mapFragment = (SupportMapFragment) getSupportFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(this);
        }

        findViewById(R.id.btn_back_track).setOnClickListener(v -> finish());

        findViewById(R.id.btn_complete_service).setOnClickListener(v -> {
            Intent intent = new Intent(this, ReviewActivity.class);
            startActivity(intent);
        });
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker for the worker (using HSR Layout, Bangalore as example)
        LatLng workerPos = new LatLng(12.9128, 77.6387);
        mMap.addMarker(new MarkerOptions().position(workerPos).title("Worker Location"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(workerPos, 15f));
    }
}
