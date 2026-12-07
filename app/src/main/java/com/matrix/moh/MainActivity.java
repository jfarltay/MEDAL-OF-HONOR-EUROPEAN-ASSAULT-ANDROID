package com.matrix.moh;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;
import android.database.Cursor;
import android.widget.Toast;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import java.util.Locale;

public class MainActivity extends Activity {
  private static final int PICK_GAME = 41;
  private TextView status, folderValue;
  private LinearLayout root;
  private int accent = 0xffc18a43;

  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    immersive();
    buildHome();
  }

  private GradientDrawable panel(int color, int radius) {
    GradientDrawable d = new GradientDrawable();
    d.setColor(color); d.setCornerRadius(radius); d.setStroke(1, 0xff51432f); return d;
  }
  private TextView text(String value, int size, int color, boolean bold) {
    TextView t = new TextView(this); t.setText(value); t.setTextSize(size); t.setTextColor(color);
    if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD); return t;
  }
  private Button action(String label) {
    Button b = new Button(this); b.setText(label); b.setTextColor(0xfff3ead9);
    b.setAllCaps(false); b.setBackground(panel(0xff292a28, 18)); return b;
  }

  private void buildHome() {
    ScrollView scroll = new ScrollView(this);
    root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(26, 20, 26, 24); root.setBackgroundColor(0xff101318); scroll.addView(root);
    TextView eyebrow = text("EA • ANDROID ARM64", 12, accent, true);
    eyebrow.setGravity(Gravity.CENTER); root.addView(eyebrow);
    TextView title = text("MEDAL OF HONOR", 30, 0xffeee5d5, true);
    title.setGravity(Gravity.CENTER); title.setPadding(0, 8, 0, 0); root.addView(title);
    TextView subtitle = text("EUROPEAN ASSAULT", 18, accent, true);
    subtitle.setGravity(Gravity.CENTER); subtitle.setPadding(0, 0, 0, 18); root.addView(subtitle);
    LinearLayout card = new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
    card.setPadding(18, 16, 18, 16); card.setBackground(panel(0xff1b1e22, 20)); root.addView(card);
    card.addView(text("ANDROID PORT FOUNDATION", 14, 0xffe8d7b8, true));
    status = text("Choose the extracted game folder. The app will check for DEFAULT.XBE and DATA/.", 13, 0xffc7c7c7, false);
    status.setPadding(0, 8, 0, 12); card.addView(status);
    Button pick = action("SELECT GAME FOLDER"); card.addView(pick); pick.setOnClickListener(v -> pickFolder());
    folderValue = text("No game folder selected", 12, 0xffa9a9a9, false);
    folderValue.setPadding(0, 10, 0, 0); card.addView(folderValue);
    Button settings = action("MOBILE SETTINGS"); settings.setPadding(0, 8, 0, 8); root.addView(settings);
    settings.setOnClickListener(v -> showSettings());
    TextView footer = text("TOUCH • GYRO • GRAPHICS • AUDIO", 11, 0xff8e887e, true);
    footer.setGravity(Gravity.CENTER); footer.setPadding(0, 22, 0, 0); root.addView(footer);
    setContentView(scroll);
  }

  private void showSettings() {
    root.removeAllViews();
    TextView title = text("MOBILE SETTINGS", 25, 0xffeee5d5, true);
    title.setPadding(0, 10, 0, 18); root.addView(title);
    TextView info = text("These controls are preparation only; in-game effects require the game engine integration.", 14, 0xffc7c7c7, false);
    info.setPadding(0, 0, 0, 18); root.addView(info);
    for (String line : new String[]{"Graphics preset: Auto — pending engine","Frame rate: 60 FPS target — pending engine","Gyroscope: sensor bridge pending","Touch layout: customization pending","Audio output: backend pending"}) {
      TextView row = text(line, 14, 0xffe5d9c7, false);
      row.setPadding(14, 15, 14, 15); row.setBackground(panel(0xff202328, 14));
      LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2); lp.bottomMargin = 10; root.addView(row, lp);
    }
    Button back = action("BACK TO MAIN MENU"); root.addView(back); back.setOnClickListener(v -> buildHome());
  }

  private void pickFolder() {
    Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
    i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
    startActivityForResult(i, PICK_GAME);
  }

  private boolean[] inspectGameFolder(Uri treeUri) {
    boolean hasXbe = false, hasData = false;
    String treeId = DocumentsContract.getTreeDocumentId(treeUri);
    Uri children = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, treeId);
    String[] columns = {DocumentsContract.Document.COLUMN_DISPLAY_NAME, DocumentsContract.Document.COLUMN_MIME_TYPE};
    Cursor cursor = null;
    try {
      cursor = getContentResolver().query(children, columns, null, null, null);
      if (cursor != null) while (cursor.moveToNext()) {
        String name = cursor.getString(0);
        if (name == null) continue;
        String lower = name.toLowerCase(Locale.ROOT);
        if (lower.equals("default.xbe")) hasXbe = true;
        if (lower.equals("data")) hasData = true;
      }
    } catch (Exception ignored) {
    } finally { if (cursor != null) cursor.close(); }
    return new boolean[]{hasXbe, hasData};
  }

  @Override protected void onActivityResult(int request, int result, Intent data) {
    super.onActivityResult(request, result, data);
    if (request == PICK_GAME && result == RESULT_OK && data != null && data.getData() != null) {
      Uri uri = data.getData();
      try {
        getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
        boolean[] found = inspectGameFolder(uri);
        folderValue.setText("Folder: " + uri.getLastPathSegment());
        if (found[0] && found[1]) {
          status.setText("Folder check passed: DEFAULT.XBE and DATA/ found. This verifies file presence only; it does not launch the game.");
          Toast.makeText(this, "Game files detected", Toast.LENGTH_LONG).show();
        } else {
          String missing = (!found[0] ? "DEFAULT.XBE " : "") + (!found[1] ? "DATA/ " : "");
          status.setText("Folder check incomplete. Missing: " + missing + "Choose the extracted game root folder.");
          Toast.makeText(this, "Required game files not found", Toast.LENGTH_LONG).show();
        }
      } catch (Exception e) {
        status.setText("Could not read this folder. Please select the extracted game root.");
        Toast.makeText(this, "Folder access error", Toast.LENGTH_LONG).show();
      }
    }
  }

  private void immersive() {
    getWindow().getDecorView().setSystemUiVisibility(
      View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY | View.SYSTEM_UI_FLAG_FULLSCREEN |
      View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
      View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
  }
}
