package io.github.charleshwang497.enough;

import android.app.Activity;
import android.os.Bundle;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import android.graphics.Color;

public final class Reader extends Activity {
    private WebView web;
    private TextView site;
    private String last;
    private TextView control(String title,View.OnClickListener tap){
        TextView t=new TextView(this);
        t.setText(title);t.setTextSize(15);t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);t.setOnClickListener(tap);return t;
    }
    protected void onCreate(Bundle saved){
        super.onCreate(saved);
        last=getIntent().getStringExtra("url");
        if(!Digest.secure(last)){finish();return;}
        int unit=Math.round(getResources().getDisplayMetrics().density*56);
        getWindow().setStatusBarColor(0xff133c37);
        LinearLayout root=new LinearLayout(this);root.setOrientation(1);
        LinearLayout top=new LinearLayout(this);top.setBackgroundColor(0xff133c37);
        top.addView(control("关闭",v->finish()),unit,unit);
        site=control("",v->{});site.setClickable(false);site.setSingleLine();
        site.setEllipsize(android.text.TextUtils.TruncateAt.MIDDLE);
        top.addView(site,new LinearLayout.LayoutParams(0,unit,1));
        top.addView(control("刷新",v->{if(web!=null)web.loadUrl(last);}),unit,unit);
        root.addView(top);
        ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        root.addView(progress,-1,Math.max(4,unit/18));
        setContentView(root);
        try{web=new WebView(this);}catch(RuntimeException e){
            site.setText("请更新系统 WebView");return;
        }
        root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
        WebSettings s=web.getSettings();
        s.setAllowFileAccess(false);s.setAllowContentAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        s.setSafeBrowsingEnabled(true);s.setJavaScriptCanOpenWindowsAutomatically(false);
        s.setJavaScriptEnabled(true);s.setDomStorageEnabled(true);
        s.setBuiltInZoomControls(true);s.setDisplayZoomControls(false);
        CookieManager.getInstance().setAcceptThirdPartyCookies(web,false);
        web.setWebChromeClient(new WebChromeClient(){
            public void onProgressChanged(WebView view,int n){
                progress.setProgress(n);progress.setVisibility(n==100?View.INVISIBLE:View.VISIBLE);
            }
        });
        web.setWebViewClient(new WebViewClient(){
            public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req){
                return !Digest.secure(req.getUrl().toString());
            }
            public void onPageStarted(WebView view,String url,android.graphics.Bitmap icon){
                if(!Digest.secure(url)){view.stopLoading();return;}
                last=url;site.setText(android.net.Uri.parse(url).getHost());
            }
            public void onReceivedError(WebView view,WebResourceRequest req,WebResourceError e){
                if(req.isForMainFrame()){site.setText("加载失败 · 请刷新");}
            }
            public boolean onRenderProcessGone(WebView view,RenderProcessGoneDetail detail){
                root.removeView(view);view.destroy();web=null;finish();return true;
            }
        });
        if(saved==null||web.restoreState(saved)==null)web.loadUrl(last);
        else if(Digest.secure(web.getUrl())){last=web.getUrl();site.setText(android.net.Uri.parse(last).getHost());}
    }
    protected void onSaveInstanceState(Bundle b){super.onSaveInstanceState(b);if(web!=null)web.saveState(b);}
    public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else finish();}
    protected void onPause(){if(web!=null)web.onPause();super.onPause();}
    protected void onResume(){super.onResume();if(web!=null)web.onResume();}
    protected void onDestroy(){
        if(web!=null){((ViewGroup)web.getParent()).removeView(web);web.destroy();}
        super.onDestroy();
    }
}
