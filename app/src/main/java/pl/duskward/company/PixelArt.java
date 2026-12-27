package pl.duskward.company;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;

/** Hand-authored geometric pixel silhouettes; no externally sourced graphics. */
final class PixelArt {
    private static void block(Canvas c,Paint p,float l,float t,float cell,int x,int y,int w,int h,int color){p.setColor(color);c.drawRect(l+x*cell,t+y*cell,l+(x+w)*cell,t+(y+h)*cell,p);}
    static void hero(Canvas c,Paint p,HeroCatalog.Def d,int id,float x,float y,float height,boolean dead){
        float s=height/24f,l=x-8*s,t=y-12*s;int cloth=d.color(),shade=dark(cloth),skin=new int[]{0xffe6b088,0xffb67d60,0xfff0ccac,0xffca957d}[id%4],outline=0xff25222c,hair=new int[]{0xff583f41,0xff3d3744,0xff91684f,0xffc7ba9b}[id%4];
        if(dead){cloth=0xff636374;shade=0xff393846;skin=0xff8a8386;}
        block(c,p,l,t,s,3,22,10,1,0x55221c27);
        block(c,p,l,t,s,5,3,7,9,outline);block(c,p,l,t,s,4,5,2,5,hair);block(c,p,l,t,s,6,4,5,2,hair);block(c,p,l,t,s,6,6,5,5,skin);
        if(id%3==0)block(c,p,l,t,s,4,3,9,3,shade);
        block(c,p,l,t,s,7,8,1,1,outline);block(c,p,l,t,s,10,8,1,1,outline);
        block(c,p,l,t,s,6,11,5,2,skin);
        block(c,p,l,t,s,4,12,9,7,outline);block(c,p,l,t,s,5,12,7,6,cloth);block(c,p,l,t,s,5,16,7,2,shade);block(c,p,l,t,s,7,12,2,5,0xffead5a9);
        block(c,p,l,t,s,4,18,4,4,shade);block(c,p,l,t,s,9,18,4,4,shade);block(c,p,l,t,s,3,21,5,1,outline);block(c,p,l,t,s,9,21,5,1,outline);
        switch(d.role()){
            case FRONT:
                block(c,p,l,t,s,0,12,5,7,outline);block(c,p,l,t,s,1,13,3,5,cloth);block(c,p,l,t,s,2,14,1,3,0xfff1d29a);block(c,p,l,t,s,13,6,2,12,0xffacb9cc);block(c,p,l,t,s,12,15,4,1,0xffe3c18d);break;
            case DAMAGE:
                block(c,p,l,t,s,13,8,2,10,0xffc9c4c0);block(c,p,l,t,s,12,15,4,2,0xffd49f5e);block(c,p,l,t,s,2,13,2,4,skin);break;
            case CONTROL:
                block(c,p,l,t,s,13,4,1,16,0xff9d704d);block(c,p,l,t,s,12,3,3,4,cloth);block(c,p,l,t,s,13,4,1,2,0xffe1e9ff);block(c,p,l,t,s,2,13,3,3,shade);break;
            case SUPPORT:
                block(c,p,l,t,s,2,13,4,5,0xff735446);block(c,p,l,t,s,3,14,2,2,0xffe1c298);block(c,p,l,t,s,13,7,1,13,0xffad925d);block(c,p,l,t,s,12,6,3,3,0xffffe2a8);break;
        }
    }
    static void enemy(Canvas c,Paint p,int type,float x,float y,float height,boolean boss){
        float s=height/24f,l=x-8*s,t=y-12*s;int a=new int[]{0xff798892,0xffa4a0b7,0xffa9b986,0xffb18c79,0xffc68568}[Math.min(4,type)],dark=dark(a),ink=0xff282332;
        block(c,p,l,t,s,2,22,12,1,0x55201926);
        if(boss){
            block(c,p,l,t,s,1,4,14,15,ink);block(c,p,l,t,s,3,3,10,18,dark);block(c,p,l,t,s,3,5,10,12,a);block(c,p,l,t,s,4,7,8,8,0xff302a42);block(c,p,l,t,s,6,8,1,5,0xffffca80);block(c,p,l,t,s,6,12,4,1,0xffffca80);
            block(c,p,l,t,s,0,7,2,2,a);block(c,p,l,t,s,14,7,2,2,a);block(c,p,l,t,s,0,13,2,2,a);block(c,p,l,t,s,14,13,2,2,a);block(c,p,l,t,s,5,2,6,2,a);block(c,p,l,t,s,5,19,6,2,a);
        }else{
            block(c,p,l,t,s,3,5,10,13,ink);block(c,p,l,t,s,4,6,8,10,dark);block(c,p,l,t,s,5,6,6,7,a);block(c,p,l,t,s,6,8,1,2,0xffff845f);block(c,p,l,t,s,9,8,1,2,0xffff845f);block(c,p,l,t,s,6,12,4,1,ink);
            block(c,p,l,t,s,1,12,3,5,dark);block(c,p,l,t,s,12,12,3,5,dark);block(c,p,l,t,s,4,17,3,5,dark);block(c,p,l,t,s,9,17,3,5,dark);
            if(type==2){block(c,p,l,t,s,2,4,12,3,a);block(c,p,l,t,s,5,2,6,3,a);}if(type==3){block(c,p,l,t,s,2,4,12,4,a);block(c,p,l,t,s,3,10,10,7,dark);}
        }
    }
    private static int dark(int c){return Color.rgb((int)(Color.red(c)*.67f),(int)(Color.green(c)*.67f),(int)(Color.blue(c)*.67f));}
}
