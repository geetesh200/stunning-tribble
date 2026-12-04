package com.cashbuddy.rewards;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.webkit.*;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.google.android.gms.ads.*;
import com.google.android.gms.ads.rewarded.*;

public class MainActivity extends Activity {
    private WebView web;
    private RewardedAd reward;
    private boolean loading, showing, initialized;
    private static final String TEST_REWARD = "ca-app-pub-3940256099942544/5224354917";
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xff101915);
        root.setPadding(0,24,0,24);
        if (android.os.Build.VERSION.SDK_INT >= 30) root.setOnApplyWindowInsetsListener((v, insets) -> {android.graphics.Insets bars=insets.getInsets(android.view.WindowInsets.Type.systemBars());v.setPadding(bars.left,bars.top,bars.right,bars.bottom);return insets;});
        web = new WebView(this); web.setBackgroundColor(0xff101915);
        web.getSettings().setJavaScriptEnabled(true); web.getSettings().setDomStorageEnabled(true);
        web.getSettings().setAllowFileAccess(false); web.getSettings().setAllowContentAccess(false);
        web.addJavascriptInterface(new Bridge(), "AndroidApp");
        web.setWebViewClient(new WebViewClient(){@Override public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r){return true;}});
        root.addView(web,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1));
        setContentView(root); web.loadUrl("file:///android_asset/index.html");
    }
    private void js(String s){if(web!=null)web.evaluateJavascript(s,null);}
    private void loadReward(){
        if(loading||reward!=null||isFinishing())return; loading=true;
        RewardedAd.load(this, TEST_REWARD,new AdRequest.Builder().build(),new RewardedAdLoadCallback(){
            @Override public void onAdLoaded(RewardedAd ad){loading=false;reward=ad;js("adStatus('Test ad ready. Tap again to watch.')");}
            @Override public void onAdFailedToLoad(LoadAdError e){loading=false;reward=null;js("adStatus('Test ad unavailable. Try again later.')");}
        });
    }
    private class Bridge {
        @JavascriptInterface public void watch(){runOnUiThread(()->{
            if(showing)return;
            if(!initialized){initialized=true;js("adStatus('Preparing Google test ads…')");MobileAds.initialize(MainActivity.this, status->runOnUiThread(()->loadReward()));return;}
            if(reward==null){js("adStatus('Loading test ad…')");loadReward();return;}
            RewardedAd ad=reward;reward=null;showing=true;
            ad.setFullScreenContentCallback(new FullScreenContentCallback(){
                @Override public void onAdDismissedFullScreenContent(){showing=false;loadReward();}
                @Override public void onAdFailedToShowFullScreenContent(AdError e){showing=false;js("adStatus('Could not show test ad.')");loadReward();}
            });
            ad.show(MainActivity.this, item -> js("awardAd()"));
        });}
        @JavascriptInterface public void share(String message){runOnUiThread(()->{Intent i=new Intent(Intent.ACTION_SEND);i.setType("text/plain");i.putExtra(Intent.EXTRA_TEXT,message);startActivity(Intent.createChooser(i,"Share CashBuddy"));});}
    }
    @Override protected void onDestroy(){if(web!=null){web.removeJavascriptInterface("AndroidApp");web.destroy();web=null;}super.onDestroy();}
}
