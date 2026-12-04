package com.dhyan.regain.v4;
import android.view.accessibility.AccessibilityNodeInfo;
import org.json.JSONObject;
import java.util.*;

/** Conservative view-ID checks for YouTube and installed Instagram / Instagen clients. IDs can change upstream. */
public final class ShortFormDetector {
  private static boolean visible(AccessibilityNodeInfo root,String pkg,String... ids){
    boolean found=false;for(String namespace:new String[]{pkg,"com.instagram.android"}){for(String id:ids){List<AccessibilityNodeInfo> nodes=root.findAccessibilityNodeInfosByViewId(namespace+":id/"+id);for(AccessibilityNodeInfo n:nodes)try{found|=n.isVisibleToUser();}finally{n.recycle();}}if(pkg.equals("com.instagram.android"))break;}return found;
  }
  public static String reason(String pkg,AccessibilityNodeInfo root,JSONObject policy){return reason(pkg,root,policy,pkg.equals("com.instagram.android")||pkg.toLowerCase(Locale.US).contains("instagen"));}
  public static String reason(String pkg,AccessibilityNodeInfo root,JSONObject policy,boolean instagram){
    if(root==null||!pkg.equals(String.valueOf(root.getPackageName())))return "";
    if(pkg.equals("com.google.android.youtube")){
      if(policy.optBoolean("shorts",true)&&visible(root,pkg,"reel_player_page_container","reel_recycler","reel_watch_fragment_root","shorts_player_view"))return "YouTube Shorts is paused";
      if(policy.optBoolean("youtubeFeed",false)&&visible(root,pkg,"home_feed")&&!visible(root,pkg,"player_view","watch_player"))return "YouTube home feed is paused";
    }
    if(instagram){
      if(policy.optBoolean("reels",true)&&visible(root,pkg,"clips_viewer_view_pager","clips_viewer_fragment_container","clips_video_container"))return "Instagram Reels is paused";
      if(policy.optBoolean("instagramFeed",false)&&visible(root,pkg,"row_feed_photo","row_feed_video","feed_video_container"))return "Instagram feed is paused";
    }
    return "";
  }
}
