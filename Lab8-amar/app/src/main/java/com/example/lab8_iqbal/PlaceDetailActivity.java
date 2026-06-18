package com.example.lab8_iqbal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

public class PlaceDetailActivity extends AppCompatActivity {

    // Replace with your own API key if different from the Maps key.
    private static final String API_KEY = "AIzaSyDr64tr-Y3YopYDi7PmbUou96Q0o3wSYlI";

    private ImageView imagePlace;
    private TextView txtName, txtAddress, txtPhone, txtRating, txtWebsite, txtOpenNow;

    private double placeLat;
    private double placeLng;
    private String placeName = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        imagePlace = findViewById(R.id.imagePlace);
        txtName = findViewById(R.id.txtName);
        txtAddress = findViewById(R.id.txtAddress);
        txtPhone = findViewById(R.id.txtPhone);
        txtRating = findViewById(R.id.txtRating);
        txtWebsite = findViewById(R.id.txtWebsite);
        txtOpenNow = findViewById(R.id.txtOpenNow);

        String placeId = getIntent().getStringExtra("place_id");
        if (placeId != null) {
            fetchPlaceDetails(placeId);
        } else {
            Toast.makeText(this, "No place selected", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchPlaceDetails(String placeId) {
        String url = "https://maps.googleapis.com/maps/api/place/details/json?" +
                "place_id=" + placeId +
                "&fields=name,formatted_address,formatted_phone_number,rating,website,opening_hours,geometry,photo" +
                "&key=" + API_KEY;

        RequestQueue queue = Volley.newRequestQueue(this);
        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    try {
                        JSONObject result = response.getJSONObject("result");

                        placeName = result.optString("name", "Unknown");
                        String address = result.optString("formatted_address", "Address not available");
                        String phone = result.optString("formatted_phone_number", "Phone not available");
                        double rating = result.has("rating") ? result.getDouble("rating") : Double.NaN;
                        String website = result.optString("website", "");

                        boolean openNow = false;
                        boolean hasOpeningInfo = false;
                        if (result.has("opening_hours")) {
                            hasOpeningInfo = true;
                            openNow = result.getJSONObject("opening_hours").optBoolean("open_now", false);
                        }

                        if (result.has("geometry")) {
                            JSONObject location = result.getJSONObject("geometry").getJSONObject("location");
                            placeLat = location.getDouble("lat");
                            placeLng = location.getDouble("lng");
                        }

                        txtName.setText(placeName);

                        txtAddress.setText(address);
                        txtAddress.setOnClickListener(v -> {
                            Uri gmmIntentUri = Uri.parse("geo:" + placeLat + "," + placeLng + "?q=" + placeLat + "," + placeLng + "(" + placeName + ")");
                            Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                            mapIntent.setPackage("com.google.android.apps.maps");
                            if (mapIntent.resolveActivity(getPackageManager()) != null) {
                                startActivity(mapIntent);
                            } else {
                                startActivity(new Intent(Intent.ACTION_VIEW,
                                        Uri.parse("https://www.google.com/maps/search/?api=1&query=" + placeLat + "," + placeLng)));
                            }
                        });

                        txtPhone.setText(phone);
                        if (!phone.equals("Phone not available")) {
                            txtPhone.setOnClickListener(v -> {
                                Intent dialIntent = new Intent(Intent.ACTION_DIAL);
                                dialIntent.setData(Uri.parse("tel:" + phone));
                                startActivity(dialIntent);
                            });
                        }

                        txtRating.setText("Rating: " + (Double.isNaN(rating) ? "NaN" : String.valueOf(rating)));

                        if (!website.isEmpty()) {
                            txtWebsite.setText(website);
                            txtWebsite.setOnClickListener(v ->
                                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(website))));
                        } else {
                            txtWebsite.setText("Website not available");
                        }

                        if (hasOpeningInfo) {
                            txtOpenNow.setText(openNow ? "Open" : "Closed");
                        } else {
                            txtOpenNow.setText("");
                        }

                        // Load photo if available
                        if (result.has("photos")) {
                            String photoReference = result.getJSONArray("photos")
                                    .getJSONObject(0).getString("photo_reference");
                            String photoUrl = "https://maps.googleapis.com/maps/api/place/photo" +
                                    "?maxwidth=600&photo_reference=" + photoReference +
                                    "&key=" + API_KEY;
                            Glide.with(this).load(photoUrl).into(imagePlace);
                        }

                    } catch (Exception e) {
                        Toast.makeText(this, "Error parsing place details", Toast.LENGTH_SHORT).show();
                    }
                },
                error -> Toast.makeText(this, "Request failed", Toast.LENGTH_SHORT).show());

        queue.add(request);
    }
}
