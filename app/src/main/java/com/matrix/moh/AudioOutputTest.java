package com.matrix.moh;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Build;

/** Android PCM output diagnostic. This validates device playback only; it is not the game's audio mixer. */
public final class AudioOutputTest {
  private AudioOutputTest() {}
  public static void playTone() {
    final int sampleRate=44100;
    final int frames=sampleRate/2;
    final short[] pcm=new short[frames];
    for(int i=0;i<frames;i++){
      double envelope=Math.min(1.0,Math.min(i/500.0,(frames-i)/500.0));
      pcm[i]=(short)(Math.sin(2.0*Math.PI*440.0*i/sampleRate)*5000.0*envelope);
    }
    final int min=AudioTrack.getMinBufferSize(sampleRate,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
    if(min<=0)throw new IllegalStateException("AudioTrack buffer unavailable: "+min);
    AudioTrack track=null;
    try {
      AudioAttributes attributes=new AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build();
      AudioFormat format=new AudioFormat.Builder().setSampleRate(sampleRate)
        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
        .setEncoding(AudioFormat.ENCODING_PCM_16BIT).build();
      track=new AudioTrack.Builder().setAudioAttributes(attributes).setAudioFormat(format)
        .setBufferSizeInBytes(Math.max(min,pcm.length*2))
        .setTransferMode(AudioTrack.MODE_STATIC).build();
      int written=track.write(pcm,0,pcm.length);
      if(written<pcm.length)throw new IllegalStateException("Short PCM write: "+written);
      track.play();
      try{Thread.sleep(600);}catch(InterruptedException e){Thread.currentThread().interrupt();}
    } finally {
      if(track!=null){try{track.stop();}catch(Exception ignored){}track.release();}
    }
  }
}
