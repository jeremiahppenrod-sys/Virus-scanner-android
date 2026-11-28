package org.androidsecurityscanner;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.io.IOException;
import java.io.InputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class MainActivity extends Activity {
    private static final int OPEN_DOCUMENT = 1;
    private final ExecutorService worker = Executors.newSingleThreadExecutor();
    private Button choose;
    private TextView result;
    private Uri activeDocument;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        int padding = (int) (24 * getResources().getDisplayMetrics().density + 0.5f);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(padding, padding, padding, padding);

        TextView title = new TextView(this);
        title.setText("File fingerprint");
        title.setTextSize(26);
        content.addView(title);

        TextView description = new TextView(this);
        description.setText("Calculate a SHA-256 fingerprint for one file. A fingerprint alone cannot tell you whether a file is safe.");
        content.addView(description);

        choose = new Button(this);
        choose.setText("Choose a file");
        choose.setOnClickListener(view -> openPicker());
        content.addView(choose);

        result = new TextView(this);
        result.setTextIsSelectable(true);
        result.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        content.addView(result);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        setContentView(scroll);

        if (state != null) {
            result.setText(state.getString("result", ""));
            String document = state.getString("document");
            if (document != null) {
                fingerprint(Uri.parse(document));
            }
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        super.onSaveInstanceState(state);
        state.putString("result", result.getText().toString());
        if (activeDocument != null) {
            state.putString("document", activeDocument.toString());
        }
    }

    private void openPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, OPEN_DOCUMENT);
        } catch (ActivityNotFoundException error) {
            result.setText("This device has no file picker.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == OPEN_DOCUMENT && resultCode == RESULT_OK) {
            Uri document = data == null ? null : data.getData();
            if (document == null) {
                result.setText("The file picker did not return a file. Choose it again.");
                return;
            }
            fingerprint(document);
        }
    }

    private void fingerprint(Uri document) {
        activeDocument = document;
        choose.setEnabled(false);
        result.setText("Calculating SHA-256…");
        worker.execute(() -> {
            String message;
            try (InputStream input = getContentResolver().openInputStream(document)) {
                if (input == null) {
                    throw new IOException("Document provider returned no stream");
                }
                message = "SHA-256\n" + Fingerprint.sha256(input);
            } catch (IOException | SecurityException error) {
                message = "Could not read this file. Check that it is available and choose it again.";
            }
            String completed = message;
            runOnUiThread(() -> {
                if (isDestroyed() || isFinishing()) {
                    return;
                }
                activeDocument = null;
                result.setText(completed);
                choose.setEnabled(true);
            });
        });
    }

    @Override
    protected void onDestroy() {
        worker.shutdownNow();
        super.onDestroy();
    }
}
