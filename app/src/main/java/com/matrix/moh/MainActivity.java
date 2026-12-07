package com.matrix.moh;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.net.Uri;
import android.provider.DocumentsContract;

public class MainActivity extends Activity {
  private static final int PICK_GAME = 41;
  private TextView status;
  @Override public void onCreate(Bundle b) { super.onCreate(b); immersive();
    LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setGravity(Gravity.CENTER); root.setPadding(28,28,28,28); root.setBackgroundColor(0xff101318);
    TextView title = new TextView(this); title.setText("MEDAL OF HONOR\nEUROPEAN ASSAULT"); title.setTextColor(0xffe8e3d7); title.setTextSize(28); title.setGravity(Gravity.CENTER); root.addView(title);
    TextView note = new TextView(this); note.setText("ANDROID ARM64 • FOUNDATION BUILD"); note.setTextColor(0xffc59b55); note.setTextSize(13); note.setPadding(0,18,0,24); root.addView(note);
    Button pick = new Button(this); pick.setText("SELECT GAME FOLDER"); root.addView(pick); pick.setOnClickListener(v -> pickFolder());
    status = new TextView(this); status.setText("Select the extracted folder containing DEFAULT.XBE and DATA/"); status.setTextColor(0xffdddddd); status.setGravity(Gravity.CENTER); status.setPadding(0,24,0,0); root.addView(status);
    setContentView(root);
  }
  private void pickFolder() { Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE); i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION); startActivityForResult(i,PICK_GAME); }
  @Override protected void onActivityResult(int r,int c,Intent d) { super.onActivityResult(r,c,d); if(r==PICK_GAME && c==RESULT_OK && d!=null) { Uri u=d.getData(); getContentResolver().takePersistableUriPermission(u,Intent.FLAG_GRANT_READ_URI_PERMISSION); status.setText("Folder selected. Engine integration is not included in this foundation build.\n"+u); Toast.makeText(this,"Game folder permission saved",Toast.LENGTH_LONG).show(); } }
  private void immersive(){ getWindow().getDecorView().setSystemUiVisibility(5894|1024|512|4096); }
}
