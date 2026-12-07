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
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import java.util.Locale;

public class MainActivity extends Activity implements SensorEventListener {
  private static final int PICK_GAME = 41;
  private TextView status, folderValue, gyroStatus;
  private LinearLayout root;
  private SensorManager sensorManager;
  private Sensor rotationSensor;
  private int accent = 0xffc18a43;

  @Override public void onCreate(Bundle b) {
    super.onCreate(b);
    getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    sensorManager=(SensorManager)getSystemService(SENSOR_SERVICE);
    rotationSensor=sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR);
    if(rotationSensor==null) rotationSensor=sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
    NativeEngineBridge.initialize();
    immersive(); buildHome();
  }
  private GradientDrawable panel(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);d.setStroke(1,0xff51432f);return d;}
  private TextView text(String value,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
  private Button action(String label){Button b=new Button(this);b.setText(label);b.setTextColor(0xfff3ead9);b.setAllCaps(false);b.setBackground(panel(0xff292a28,18));return b;}

  private void buildHome(){
    ScrollView scroll=new ScrollView(this);root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setPadding(26,20,26,24);root.setBackgroundColor(0xff101318);scroll.addView(root);
    TextView eyebrow=text("EA • ANDROID ARM64",12,0xffc18a43,true);eyebrow.setGravity(Gravity.CENTER);root.addView(eyebrow);
    TextView title=text("MEDAL OF HONOR",30,0xffeee5d5,true);title.setGravity(Gravity.CENTER);title.setPadding(0,8,0,0);root.addView(title);
    TextView subtitle=text("EUROPEAN ASSAULT",18,0xffc18a43,true);subtitle.setGravity(Gravity.CENTER);subtitle.setPadding(0,0,0,18);root.addView(subtitle);
    LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(18,16,18,16);card.setBackground(panel(0xff1b1e22,20));root.addView(card);
    card.addView(text("ANDROID PORT FOUNDATION",14,0xffe8d7b8,true));
    status=text("Choose the extracted game folder. The app checks for DEFAULT.XBE and DATA/.",13,0xffc7c7c7,false);status.setPadding(0,8,0,12);card.addView(status);
    Button pick=action("SELECT GAME FOLDER");card.addView(pick);pick.setOnClickListener(v->pickFolder());
    folderValue=text("No game folder selected",12,0xffa9a9a9,false);folderValue.setPadding(0,10,0,0);card.addView(folderValue);
    Button controls=action("TOUCH & GYROSCOPE TEST");root.addView(controls);controls.setOnClickListener(v->showInputTest());
    Button settings=action("MOBILE SETTINGS");root.addView(settings);settings.setOnClickListener(v->showSettings());
    TextView footer=text("TOUCH • GYRO • GRAPHICS • AUDIO",11,0xff8e887e,true);footer.setGravity(Gravity.CENTER);footer.setPadding(0,22,0,0);root.addView(footer);
    setContentView(scroll);
  }

  private void showSettings(){
    root.removeAllViews();TextView title=text("MOBILE SETTINGS",25,0xffeee5d5,true);title.setPadding(0,10,0,18);root.addView(title);
    TextView info=text("Input testing is active. Native host: "+NativeEngineBridge.status(),14,0xffc7c7c7,false);info.setPadding(0,0,0,18);root.addView(info);
    String gyro=rotationSensor==null?"Gyroscope/rotation sensor: not available":"Gyroscope/rotation sensor: detected ("+rotationSensor.getName()+")";
    for(String line:new String[]{"Graphics preset: Auto — engine pending","Frame rate: device display target — engine pending",gyro,"Touch layout test: available","Audio output: Android backend pending"}){
      TextView row=text(line,14,0xffe5d9c7,false);row.setPadding(14,15,14,15);row.setBackground(panel(0xff202328,14));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=10;root.addView(row,lp);
    }
    Button audio=action("TEST ANDROID AUDIO OUTPUT");root.addView(audio);audio.setOnClickListener(v->new Thread(()->{try{AudioOutputTest.playTone();runOnUiThread(()->Toast.makeText(this,"Android audio output test completed",Toast.LENGTH_SHORT).show());}catch(Exception ex){runOnUiThread(()->Toast.makeText(this,"Audio test failed: "+ex.getMessage(),Toast.LENGTH_LONG).show());}}).start());
    Button back=action("BACK TO MAIN MENU");root.addView(back);back.setOnClickListener(v->buildHome());
  }

  private void showInputTest(){
    stopGyro(); LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);page.setPadding(12,8,12,8);page.setBackgroundColor(0xff101318);
    TextView title=text("TOUCH + MOTION INPUT TEST",17,0xffc18a43,true);title.setGravity(Gravity.CENTER);page.addView(title);
    gyroStatus=text(rotationSensor==null?"No compatible rotation sensor found":"Waiting for sensor readings…",12,0xffe5d9c7,false);gyroStatus.setGravity(Gravity.CENTER);page.addView(gyroStatus);
    InputTestView pad=new InputTestView(this);
    pad.setInputListener(new InputTestView.InputListener(){
      @Override public void onMove(float x,float y){NativeEngineBridge.setMove(x,y);}
      @Override public void onLook(float x,float y){NativeEngineBridge.setLook(x,y);}
      @Override public void onButton(String name,boolean pressed){NativeEngineBridge.setButton(name,pressed);}
    });
    page.addView(pad,new LinearLayout.LayoutParams(-1,0,1));
    Button back=action("BACK");page.addView(back);back.setOnClickListener(v->{stopGyro();buildHome();});
    setContentView(page);startGyro();
  }

  private void startGyro(){if(rotationSensor!=null)sensorManager.registerListener(this,rotationSensor,SensorManager.SENSOR_DELAY_GAME);}
  private void stopGyro(){if(sensorManager!=null)sensorManager.unregisterListener(this);}
  @Override public void onSensorChanged(SensorEvent e){
    if(gyroStatus==null)return;
    float[] values=e.values;
    if(values.length>=3)gyroStatus.setText(String.format(Locale.US,"MOTION SENSOR • X %.2f   Y %.2f   Z %.2f",values[0],values[1],values[2]));
  }
  @Override public void onAccuracyChanged(Sensor sensor,int accuracy){}
  @Override protected void onPause(){stopGyro();super.onPause();}
  @Override protected void onResume(){super.onResume();}
  @Override protected void onDestroy(){stopGyro();NativeEngineBridge.shutdown();super.onDestroy();}

  private void pickFolder(){Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,PICK_GAME);}
  private boolean[] inspectGameFolder(Uri treeUri){
    boolean hasXbe=false,hasData=false;String treeId=DocumentsContract.getTreeDocumentId(treeUri);Uri children=DocumentsContract.buildChildDocumentsUriUsingTree(treeUri,treeId);
    String[] columns={DocumentsContract.Document.COLUMN_DISPLAY_NAME,DocumentsContract.Document.COLUMN_MIME_TYPE};Cursor cursor=null;
    try{cursor=getContentResolver().query(children,columns,null,null,null);if(cursor!=null)while(cursor.moveToNext()){String name=cursor.getString(0);if(name==null)continue;String lower=name.toLowerCase(Locale.ROOT);if(lower.equals("default.xbe"))hasXbe=true;if(lower.equals("data"))hasData=true;}}
    catch(Exception ignored){}finally{if(cursor!=null)cursor.close();}
    return new boolean[]{hasXbe,hasData};
  }
  @Override protected void onActivityResult(int request,int result,Intent data){
    super.onActivityResult(request,result,data);
    if(request==PICK_GAME&&result==RESULT_OK&&data!=null&&data.getData()!=null){
      Uri uri=data.getData();try{
        getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);boolean[] found=inspectGameFolder(uri);
        folderValue.setText("Folder: "+uri.getLastPathSegment());
        if(found[0]&&found[1]){status.setText("Folder check passed: DEFAULT.XBE and DATA/ found. File detection only; game engine is not connected.");Toast.makeText(this,"Game files detected",Toast.LENGTH_LONG).show();}
        else{String missing=(!found[0]?"DEFAULT.XBE ":"")+(!found[1]?"DATA/ ":"");status.setText("Folder check incomplete. Missing: "+missing+"Choose the extracted game root.");Toast.makeText(this,"Required game files not found",Toast.LENGTH_LONG).show();}
      }catch(Exception e){status.setText("Could not read this folder. Please select the extracted game root.");Toast.makeText(this,"Folder access error",Toast.LENGTH_LONG).show();}
    }
  }
  private void immersive(){getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY|View.SYSTEM_UI_FLAG_FULLSCREEN|View.SYSTEM_UI_FLAG_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_STABLE|View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION|View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);}
}