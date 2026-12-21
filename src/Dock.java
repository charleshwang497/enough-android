package io.github.charleshwang497.enough;

import android.animation.*;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.view.animation.PathInterpolator;


final class Dock extends LinearLayout {
    static final int INK=0xff103832;
    private final Main owner;
    private final Paint pill=new Paint(Paint.ANTI_ALIAS_FLAG);
    private float position;
    private ValueAnimator slide;
    private final String[] names={"今日","小知","我的"};
    Dock(Main m){
        super(m);owner=m;
        setGravity(Gravity.CENTER_VERTICAL);
        setBackground(m.round(m.night?0xff24364d:INK,32));
        setElevation(m.dp(5));
        setPadding(m.dp(6),m.dp(6),m.dp(6),m.dp(6));
        pill.setColor(m.night?0xffc2dbff:0xffd4f2dd);
        for(int i=0;i<names.length;i++){
            final int index=i;
            View icon=new View(m){
                final Paint line=new Paint(Paint.ANTI_ALIAS_FLAG);
                protected void onDraw(Canvas c){
                    line.setStyle(Paint.Style.STROKE);line.setStrokeCap(Paint.Cap.ROUND);
                    line.setStrokeJoin(Paint.Join.ROUND);line.setStrokeWidth(1.8f);
                    line.setColor(index==m.tab?INK:0xffc2d6ce);
                    c.scale(getWidth()/24f,getHeight()/24f);
                    if(index==0){
                        c.drawArc(5,6,19,20,180,180,false,line);
                        c.drawLine(2,14,22,14,line);c.drawLine(6,18,18,18,line);
                        c.drawLine(12,2,12,3,line);
                    }else{
                        c.drawCircle(12,7,4,line);c.drawArc(4,14,20,27,180,180,false,line);
                    }
                }
            };
            LinearLayout cell=new LinearLayout(m);cell.setGravity(Gravity.CENTER);
            cell.setContentDescription(names[i]);cell.setOnClickListener(v->m.navigate(index));
            int size=m.dp(i==1?32:21);cell.addView(i==1?new Bird(m):icon,size,size);
            TextView title=new TextView(m);title.setText(names[i]);title.setTextSize(14);title.setSingleLine();title.setAutoSizeTextTypeUniformWithConfiguration(10,14,1,android.util.TypedValue.COMPLEX_UNIT_SP);
            title.setTextColor(INK);title.setTypeface(Typeface.DEFAULT_BOLD);
            title.setPadding(m.dp(5),0,0,0);cell.addView(title);
            cell.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
            title.setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
            addView(cell,new LayoutParams(0,m.dp(52),1));
        }
    }
    protected void onDraw(Canvas canvas){
        super.onDraw(canvas);
        float inset=getPaddingLeft(),w=(getWidth()-2*inset)/names.length,x=inset+position*w;
        canvas.drawRoundRect(x,inset,x+w,getHeight()-inset,owner.dp(28),owner.dp(28),pill);
    }
    void select(int page,boolean animate){
        int index=page;
        if(slide!=null)slide.cancel();
        setVisibility(index<0?GONE:VISIBLE);
        if(index<0)return;
        for(int i=0;i<names.length;i++){
            LinearLayout cell=(LinearLayout)getChildAt(i);
            cell.setSelected(i==index);cell.getChildAt(0).invalidate();
            ((TextView)cell.getChildAt(1)).setTextColor(i==index?INK:0xffc2d6ce);
        }
        if(!animate){position=index;invalidate();return;}
        slide=ValueAnimator.ofFloat(position,index);slide.setDuration(245);
        slide.setInterpolator(new PathInterpolator(.2f,0,.15f,1));
        slide.addUpdateListener(a->{position=(Float)a.getAnimatedValue();invalidate();});
        slide.start();
    }
}
