package io.github.charleshwang497.enough;

import android.graphics.*;
import android.view.View;

final class Horizon extends View {
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path ridge=new Path();
    private final int scene;
    Horizon(Main owner,int scene){super(owner);this.scene=scene;}
    protected void onDraw(Canvas c){
        float w=getWidth(),h=getHeight();
        c.scale(w/320f,h/150f);
        ink.setColor(0x24d5ede0);ink.setStyle(Paint.Style.STROKE);ink.setStrokeWidth(.65f);
        for(int i=0;i<5;i++)c.drawCircle(264,63,37+i*11,ink);
        ink.setStyle(Paint.Style.FILL);ink.setColor(scene==2?0xffd8edc6:Main.SUN);
        c.save();c.translate(264,63);c.scale(h/w*320f/150f,1);c.drawCircle(0,0,22,ink);c.restore();
        for(int i=0;i<3;i++){
            float y=86+i*17;
            ridge.reset();ridge.moveTo(0,148);
            ridge.cubicTo(165,155,186,y-12,235,y);
            ridge.cubicTo(275,y+12,284,y-26,320,y-22);
            ridge.lineTo(320,151);ridge.lineTo(0,151);ridge.close();
            ink.setColor(i==0?0xff639c8d:i==1?0xff326e67:0xff16463f);c.drawPath(ridge,ink);
        }
    }
}
