package com.dev.sporton.networking;

import org.json.JSONObject;

/**
 * Created by jst on 5/22/15.
 */
public interface ApiResponseFetcher {
    void onSuccess(JSONObject obj);
    void onError(Object error);
}
