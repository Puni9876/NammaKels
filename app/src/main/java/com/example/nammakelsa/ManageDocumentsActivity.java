package com.example.nammakelsa;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

public class ManageDocumentsActivity extends BaseActivity {

    private static final int PICK_ID_IMAGE = 101;
    private static final int PICK_CERT_IMAGE = 102;
    private static final int CAPTURE_VIDEO = 103;
    
    private ImageView ivIdProof, ivCertProof, ivVideoStatus;
    private View layoutIdPlaceholder, layoutCertPlaceholder;
    private TextView tvVideoInstruction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_documents);

        ivIdProof = findViewById(R.id.iv_id_proof);
        layoutIdPlaceholder = findViewById(R.id.layout_id_placeholder);
        ivCertProof = findViewById(R.id.iv_cert_proof);
        layoutCertPlaceholder = findViewById(R.id.layout_cert_placeholder);
        ivVideoStatus = findViewById(R.id.iv_video_status);
        tvVideoInstruction = findViewById(R.id.tv_video_instruction);

        findViewById(R.id.btn_back_docs).setOnClickListener(v -> finish());

        findViewById(R.id.card_id_proof).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_ID_IMAGE);
        });

        findViewById(R.id.card_cert_proof).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, PICK_CERT_IMAGE);
        });

        findViewById(R.id.card_video_proof).setOnClickListener(v -> {
            Intent intent = new Intent(MediaStore.ACTION_VIDEO_CAPTURE);
            startActivityForResult(intent, CAPTURE_VIDEO);
        });

        findViewById(R.id.btn_submit_docs).setOnClickListener(v -> {
            Toast.makeText(this, getString(R.string.docs_submitted), Toast.LENGTH_LONG).show();
            finish();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == PICK_ID_IMAGE && data != null) {
                Uri selectedImage = data.getData();
                if (ivIdProof != null) {
                    ivIdProof.setImageURI(selectedImage);
                    if (layoutIdPlaceholder != null) layoutIdPlaceholder.setVisibility(View.GONE);
                }
                Toast.makeText(this, getString(R.string.id_uploaded), Toast.LENGTH_SHORT).show();
            } else if (requestCode == PICK_CERT_IMAGE && data != null) {
                Uri selectedImage = data.getData();
                if (ivCertProof != null) {
                    ivCertProof.setImageURI(selectedImage);
                    if (layoutCertPlaceholder != null) layoutCertPlaceholder.setVisibility(View.GONE);
                }
                Toast.makeText(this, getString(R.string.cert_uploaded), Toast.LENGTH_SHORT).show();
            } else if (requestCode == CAPTURE_VIDEO) {
                if (ivVideoStatus != null) {
                    ivVideoStatus.setImageResource(R.drawable.ic_verified);
                }
                if (tvVideoInstruction != null) {
                    tvVideoInstruction.setText(getString(R.string.video_recorded));
                    tvVideoInstruction.setTextColor(getResources().getColor(R.color.brand_green));
                }
                Toast.makeText(this, getString(R.string.video_recorded), Toast.LENGTH_SHORT).show();
            }
        }
    }
}
