package io.github.charleshwang497.enough;

import android.graphics.*;
import android.view.View;

/** A small shorebird drawn in a 48-unit circle. */
final class Bird extends View {
    final Paint brush=new Paint(Paint.ANTI_ALIAS_FLAG);
    final Path path=new Path();
    Bird(Main host){super(host);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);}
    protected void onDraw(Canvas c){
        c.scale(getWidth()/48f,getHeight()/48f);
        brush.setColor(0xffffcb86);c.drawCircle(24,24,23,brush);
        brush.setColor(0xff408a7b);c.drawOval(5,23,43,45,brush);
        brush.setColor(0xfffffaf0);c.drawOval(9,8,39,42,brush);
        brush.setColor(0xff173e3a);c.drawCircle(19,22,2.1f,brush);c.drawCircle(31,22,2.1f,brush);
        path.reset();path.moveTo(20,26);path.lineTo(25,24);path.lineTo(30,26);path.lineTo(25,30);path.close();
        brush.setColor(0xffea8336);c.drawPath(path,brush);
        brush.setColor(0xff17625b);c.drawArc(7,22,41,45,15,150,false,brush);
        brush.setColor(0xff85c6b4);c.drawOval(10,33,23,38,brush);
    }
}
