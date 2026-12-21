package io.github.charleshwang497.enough;

import android.graphics.*;
import android.view.View;

/** The seascape has no frame loop. Only the enclosing page is animated. */
final class Horizon extends View {
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ridge=new Path();
    private final boolean night;
    private final int scene;
    private final float unit;
    Horizon(Main owner,int scene){
        super(owner);this.scene=scene;night=owner.night;unit=getResources().getDisplayMetrics().density;
    }
    protected void onDraw(Canvas c){
        float w=getWidth()/unit,h=getHeight()/unit;
        c.scale(unit,unit);
        float x=w-56,y=h*.38f,r=night?23:20;
        ink.setStyle(Paint.Style.FILL);
        if(night){
            ink.setColor(0xffc3d9fa);
            for(int i=0;i<13;i++)c.drawCircle(w-9-(i*37%83),12+(i*29%54),i%3==0?1.1f:.55f,ink);
        }
        ink.setColor(night?0x18d9e5ff:0x38fff7d9);c.drawCircle(x,y,r+14,ink);
        ink.setColor(night?0xfff3e6c9:0xffffb46d);c.drawCircle(x,y,r,ink);
        if(night){ink.setColor(0xff344665);c.drawCircle(x+8,y-6,r-2,ink);}
        float base=h-35;
        ink.setColor(night?0xff405779:0xff82b5ac);
        ridge.reset();ridge.moveTo(0,base+7);
        ridge.cubicTo(w*.54f,base+3,w*.65f,base+10,w-88,base-10);
        ridge.cubicTo(w-44,base-37+scene*4,w-28,base-12,w,base-41);
        ridge.lineTo(w,h);ridge.lineTo(0,h);ridge.close();c.drawPath(ridge,ink);
        ink.setColor(night?0xff213855:0xff377e77);
        c.drawRect(0,base+5,w,h,ink);
        ink.setColor(night?0xff14263e:0xff17544f);
        ridge.reset();ridge.moveTo(0,base-7);ridge.cubicTo(w*.23f,base-3,w*.4f,h+6,w,h-13);
        ridge.lineTo(w,h);ridge.lineTo(0,h);ridge.close();c.drawPath(ridge,ink);
        ink.setStrokeCap(Paint.Cap.ROUND);ink.setStrokeWidth(1.3f);
        ink.setColor(night?0xffb2cbe7:0xffffdca5);
        for(int i=0;i<5;i++){
            float span=17-i*2.6f,off=i%2==0?2:-3;
            c.drawLine(x-span+off,base+8+i*3.5f,x+span+off,base+8+i*3.5f,ink);
        }
    }
}
