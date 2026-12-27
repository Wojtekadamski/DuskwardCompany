package pl.duskward.company;

import android.content.Context;
import android.graphics.*;

/** Original raster assets packed for Android; drawn without bitmap allocation during frames. */
final class GameArt {
    private final Bitmap city,arena,heroes,enemies;
    private final Rect source=new Rect();
    private final RectF dest=new RectF();
    private final Paint image=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
    private final Paint overlay=new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final ColorMatrixColorFilter GRAY;
    static {ColorMatrix m=new ColorMatrix();m.setSaturation(0);GRAY=new ColorMatrixColorFilter(m);}
    GameArt(Context c){
        city=BitmapFactory.decodeResource(c.getResources(),R.drawable.city_night);
        arena=BitmapFactory.decodeResource(c.getResources(),R.drawable.battle_bell);
        heroes=BitmapFactory.decodeResource(c.getResources(),R.drawable.hero_atlas);
        enemies=BitmapFactory.decodeResource(c.getResources(),R.drawable.enemy_atlas);
        if(city==null||arena==null||heroes==null||enemies==null)throw new IllegalStateException("Game art failed to load");
    }
    void scene(Canvas c,boolean battle){
        Bitmap b=battle?arena:city;
        image.setAlpha(255);image.setColorFilter(null);
        dest.set(0,0,1000,600);
        c.drawBitmap(b,null,dest,image);
    }
    private void sprite(Canvas c,Bitmap b,int id,int cols,int rows,float cx,float cy,float size,boolean muted){
        int w=b.getWidth()/cols,h=b.getHeight()/rows;
        int x=id%cols*w,y=id/cols*h;
        source.set(x,y,x+w,y+h);dest.set(cx-size/2,cy-size/2,cx+size/2,cy+size/2);
        image.setColorFilter(muted?GRAY:null);image.setAlpha(muted?135:255);
        c.drawBitmap(b,source,dest,image);
        image.setColorFilter(null);image.setAlpha(255);
    }
    void hero(Canvas c,int id,float cx,float cy,float size,boolean muted){
        sprite(c,heroes,Math.max(0,Math.min(23,id)),6,4,cx,cy,size,muted);
    }
    void enemy(Canvas c,int type,boolean boss,boolean wraith,float cx,float cy,float size,boolean dead){
        sprite(c,enemies,boss?4:wraith?5:Math.max(0,Math.min(3,type)),3,2,cx,cy,size,dead);
    }
    void ground(Canvas c,float x,float y,float radius,int color,boolean selected){
        overlay.setColor(0x9a080911);overlay.setStyle(Paint.Style.FILL);
        c.drawOval(x-radius,y-radius*.19f,x+radius,y+radius*.19f,overlay);
        if(selected){overlay.setColor(color);overlay.setStyle(Paint.Style.STROKE);overlay.setStrokeWidth(3);
            c.drawOval(x-radius,y-radius*.19f,x+radius,y+radius*.19f,overlay);overlay.setStyle(Paint.Style.FILL);}
    }
    /** Item icons stay simple and distinct at 28–48 dp. */
    void item(Canvas c,Gear.Item item,float x,float y,float size){
        overlay.setStyle(Paint.Style.FILL);
        int color=item.rarity().color;
        overlay.setColor(0xef111420);c.drawRoundRect(x,y,x+size,y+size,5,5,overlay);
        overlay.setStyle(Paint.Style.STROKE);overlay.setStrokeWidth(2);overlay.setColor(color);c.drawRoundRect(x+1,y+1,x+size-1,y+size-1,5,5,overlay);
        overlay.setStyle(Paint.Style.FILL);c.save();c.translate(x,y);c.scale(size/40f,size/40f);
        Path path=new Path();
        switch(item.slot()){
            case WEAPON:
                overlay.setColor(0xffc7d6de);path.moveTo(33,6);path.lineTo(30,18);path.lineTo(14,32);path.lineTo(10,27);path.lineTo(25,11);path.close();c.drawPath(path,overlay);
                overlay.setColor(color);c.drawRect(7,22,22,26,overlay);overlay.setColor(0xff79533a);c.drawRect(6,27,13,35,overlay);break;
            case OFFHAND:
                overlay.setColor(0xffaebfce);path.moveTo(8,8);path.lineTo(32,8);path.lineTo(31,24);path.lineTo(20,35);path.lineTo(9,24);path.close();c.drawPath(path,overlay);
                overlay.setColor(color);c.drawRect(18,10,22,29,overlay);c.drawRect(12,15,28,19,overlay);break;
            case ARMOR:
                overlay.setColor(0xffa6aebf);path.moveTo(13,9);path.lineTo(27,9);path.lineTo(35,17);path.lineTo(30,24);path.lineTo(26,21);path.lineTo(26,33);path.lineTo(14,33);path.lineTo(14,21);path.lineTo(10,24);path.lineTo(5,17);path.close();c.drawPath(path,overlay);
                overlay.setColor(color);c.drawRect(14,25,26,29,overlay);break;
            default:
                overlay.setColor(0xffb39257);overlay.setStyle(Paint.Style.STROKE);overlay.setStrokeWidth(3);c.drawCircle(20,18,11,overlay);overlay.setStyle(Paint.Style.FILL);
                overlay.setColor(color);path.moveTo(20,11);path.lineTo(28,20);path.lineTo(20,32);path.lineTo(12,20);path.close();c.drawPath(path,overlay);
        }
        c.restore();
    }
}
