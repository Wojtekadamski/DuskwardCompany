package pl.duskward.company;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.MotionEvent;
import android.view.ViewGroup;
import java.io.File;
import java.io.FileOutputStream;
import java.util.Arrays;

public final class GameSmokeInstrumentation extends Instrumentation {
    private MainActivity activity;
    private GameView view;

    @Override public void onCreate(Bundle args) {
        super.onCreate(args);
        start();
    }

    private void startGame() {
        Intent intent = new Intent(getTargetContext(), MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity = (MainActivity) startActivitySync(intent);
        waitForIdleSync();
        runOnMainSync(() -> view = (GameView)((ViewGroup)activity.findViewById(android.R.id.content)).getChildAt(0));
        for (int i=0;i<30 && view.getWidth()==0;i++) {
            SystemClock.sleep(100);
            waitForIdleSync();
        }
        if(view.getWidth()<=0 || view.getHeight()<=0)throw new AssertionError("View did not lay out");
    }

    // Exercise the same MotionEvent handler as real touch; bypass emulator input injection.
    private void tap(float x,float y) {
        runOnMainSync(() -> {
            float s=Math.min(view.getWidth()/1000f,view.getHeight()/600f);
            float px=(view.getWidth()-1000*s)/2+x*s,py=(view.getHeight()-600*s)/2+y*s;
            long time=SystemClock.uptimeMillis();
            MotionEvent down=MotionEvent.obtain(time,time,MotionEvent.ACTION_DOWN,px,py,0);
            MotionEvent up=MotionEvent.obtain(time,time+20,MotionEvent.ACTION_UP,px,py,0);
            try {
                if(!view.dispatchTouchEvent(down) || !view.dispatchTouchEvent(up))throw new AssertionError("Touch not accepted "+x+","+y);
            } finally {down.recycle();up.recycle();}
        });
        waitForIdleSync();
        SystemClock.sleep(100);
        waitForIdleSync();
    }

    private void checkpoint(Campaign.Mode mode,int turn,Integer... party)throws Exception {
        Campaign saved=activity.load();
        if(saved.mode!=mode || !saved.party.equals(Arrays.asList(party)) || saved.turn<turn)
            throw new AssertionError("Expected "+mode+" "+Arrays.toString(party)+" turn>="+turn+"; found "+saved.mode+" "+saved.party+" turn="+saved.turn);
        System.out.println("INSTRUMENTED CHECKPOINT "+saved.mode+" party="+saved.party+" turn="+saved.turn);
    }

    private void screenshot(String name)throws Exception {
        final Bitmap[] bitmap=new Bitmap[1];
        runOnMainSync(() -> {bitmap[0]=Bitmap.createBitmap(view.getWidth(),view.getHeight(),Bitmap.Config.ARGB_8888);view.draw(new Canvas(bitmap[0]));});
        File file=new File(getTargetContext().getFilesDir(),name+".png");
        try(FileOutputStream output=new FileOutputStream(file)){if(!bitmap[0].compress(Bitmap.CompressFormat.PNG,95,output))throw new AssertionError("PNG");}
        finally{bitmap[0].recycle();}
    }

    private void assertArt(){
        int[] ids={R.drawable.city_night,R.drawable.battle_bell,R.drawable.hero_atlas,R.drawable.enemy_atlas};
        int[] widths={1200,1200,1152,768},heights={720,720,768,512};
        for(int i=0;i<ids.length;i++){
            Bitmap b=android.graphics.BitmapFactory.decodeResource(getTargetContext().getResources(),ids[i]);
            if(b==null||b.getWidth()!=widths[i]||b.getHeight()!=heights[i])throw new AssertionError("Invalid graphical asset "+i);
            if(i>=2&&!b.hasAlpha())throw new AssertionError("Sprite atlas lacks alpha");
            b.recycle();
        }
    }

    @Override public void onStart() {
        Bundle report=new Bundle();
        try {
            // CI only: app data is cleared by the smoke script before instrumentation.
            assertArt();startGame();
            screenshot("01-menu");tap(250,420);checkpoint(Campaign.Mode.INTRO,0);
            tap(250,490);checkpoint(Campaign.Mode.HUB,0);screenshot("02-town");
            tap(815,520);checkpoint(Campaign.Mode.CHRONICLE,0);screenshot("02a-chronicle");
            tap(740,125);checkpoint(Campaign.Mode.CHRONICLE,0);screenshot("02b-hero-stories");
            tap(810,524);checkpoint(Campaign.Mode.HUB,0);
            tap(160,437);checkpoint(Campaign.Mode.PARTY,0);
            tap(140,175);checkpoint(Campaign.Mode.PARTY,0,0);
            tap(380,175);checkpoint(Campaign.Mode.PARTY,0,0,1);
            tap(610,285);checkpoint(Campaign.Mode.PARTY,0,0,1,6);
            screenshot("03-party");tap(835,530);checkpoint(Campaign.Mode.TRAVEL,0,0,1,6);
            screenshot("04-travel");tap(250,490);checkpoint(Campaign.Mode.COMBAT,0,0,1,6);
            screenshot("05-combat");tap(580,220);tap(655,426);checkpoint(Campaign.Mode.COMBAT,1,0,1,6);if(view.effectStart<=0||view.effectText.isEmpty())throw new AssertionError("Missing hit feedback");
            runOnMainSync(() -> activity.finish());waitForIdleSync();
            startGame();tap(250,355);checkpoint(Campaign.Mode.COMBAT,1,0,1,6);screenshot("06-resume");
            // Separate fixture: a survivor of the first contract now has a personal choice.
            Campaign fixture=new Campaign(73);
            fixture.chooseIntro(0);
            fixture.roster.get(0).expeditions=1;
            fixture.openChronicle();
            runOnMainSync(()->{view.g=fixture;view.menu=false;view.journalTab=1;view.personalHero=0;view.personalPage=0;view.changed();});
            waitForIdleSync();SystemClock.sleep(120);waitForIdleSync();
            screenshot("07-personal-choice");tap(675,378);checkpoint(Campaign.Mode.CHRONICLE,0);
            if(activity.load().roster.get(0).personalChoice!=1)throw new AssertionError("Personal choice not persisted");
            screenshot("08-personal-resolved");
            report.putString("stream","\nDUSKWARD_INSTRUMENTED_SMOKE_PASS\n");finish(Activity.RESULT_OK,report);
        } catch(Throwable failure) {
            report.putString("stream","\nDUSKWARD_INSTRUMENTED_SMOKE_FAIL: "+android.util.Log.getStackTraceString(failure)+"\n");
            finish(Activity.RESULT_CANCELED,report);
        }
    }
}


