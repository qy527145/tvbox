package com.github.tvbox.osc.util;

import com.google.gson.JsonObject;
import com.orhanobut.hawk.Hawk;

import java.util.HashMap;
import java.util.Map;

import okhttp3.internal.Version;

/**
 * 点播 / 直播请求使用的 User-Agent，可在 web 配置页自定义，留空即使用默认值。
 */
public class CustomUA {
    /** 点播：拉取配置 json、spider jar 的默认 UA */
    public static final String DEFAULT_VOD = "okhttp/3.15";
    /** 直播：播放直播流的默认 UA（未命中 livePlayHeaders 时） */
    public static final String DEFAULT_LIVE_PLAY = "Lavf/59.27.100";

    /** 直播：拉取直播列表（txt/m3u）的默认 UA，即 OkGo 全局默认 */
    public static String defaultLiveList() {
        return Version.userAgent();
    }

    public static String getCustomVod() {
        return Hawk.get(HawkConfig.VOD_UA, "").trim();
    }

    public static String getCustomLiveList() {
        migrateLegacyLive();
        return Hawk.get(HawkConfig.LIVE_LIST_UA, "").trim();
    }

    public static String getCustomLivePlay() {
        migrateLegacyLive();
        return Hawk.get(HawkConfig.LIVE_PLAY_UA, "").trim();
    }

    /** 旧版本只有一个直播 UA（同时用于列表拉取和播放），迁移到拆分后的两项 */
    private static void migrateLegacyLive() {
        if (!Hawk.contains(HawkConfig.LIVE_UA)) return;
        String old = Hawk.get(HawkConfig.LIVE_UA, "").trim();
        Hawk.delete(HawkConfig.LIVE_UA);
        if (old.isEmpty()) return;
        if (!Hawk.contains(HawkConfig.LIVE_LIST_UA)) Hawk.put(HawkConfig.LIVE_LIST_UA, old);
        if (!Hawk.contains(HawkConfig.LIVE_PLAY_UA)) Hawk.put(HawkConfig.LIVE_PLAY_UA, old);
    }

    public static void setCustomVod(String ua) {
        set(HawkConfig.VOD_UA, ua);
    }

    public static void setCustomLiveList(String ua) {
        migrateLegacyLive();
        set(HawkConfig.LIVE_LIST_UA, ua);
    }

    public static void setCustomLivePlay(String ua) {
        migrateLegacyLive();
        set(HawkConfig.LIVE_PLAY_UA, ua);
    }

    private static void set(String key, String ua) {
        ua = ua == null ? "" : ua.trim();
        if (ua.isEmpty()) Hawk.delete(key);
        else Hawk.put(key, ua);
    }

    public static String vod() {
        String ua = getCustomVod();
        return ua.isEmpty() ? DEFAULT_VOD : ua;
    }

    public static String liveList() {
        String ua = getCustomLiveList();
        return ua.isEmpty() ? defaultLiveList() : ua;
    }

    public static String livePlay() {
        String ua = getCustomLivePlay();
        return ua.isEmpty() ? DEFAULT_LIVE_PLAY : ua;
    }

    /**
     * 点播播放：仅当自定义了点播 UA 且源本身未指定 UA 时注入，不覆盖源/解析返回的 UA。
     */
    public static HashMap<String, String> applyVodPlay(HashMap<String, String> headers) {
        String ua = getCustomVod();
        if (ua.isEmpty()) return headers;
        if (headers != null) {
            for (Map.Entry<String, String> e : headers.entrySet()) {
                if ("User-Agent".equalsIgnoreCase(e.getKey())) return headers;
            }
        }
        HashMap<String, String> h = headers == null ? new HashMap<>() : new HashMap<>(headers);
        h.put("User-Agent", ua);
        return h;
    }

    /** 供 web 配置页展示：当前自定义值（空=未自定义）与默认值 */
    public static String toJson() {
        JsonObject o = new JsonObject();
        o.addProperty("vod", getCustomVod());
        o.addProperty("vodDefault", DEFAULT_VOD);
        o.addProperty("liveList", getCustomLiveList());
        o.addProperty("liveListDefault", defaultLiveList());
        o.addProperty("livePlay", getCustomLivePlay());
        o.addProperty("livePlayDefault", DEFAULT_LIVE_PLAY);
        return o.toString();
    }
}
