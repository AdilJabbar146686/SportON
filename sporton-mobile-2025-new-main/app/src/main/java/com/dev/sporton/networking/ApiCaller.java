package com.dev.sporton.networking;

import android.app.ProgressDialog;
import android.content.Context;
import android.graphics.PorterDuff;
import android.util.Log;
import android.widget.ProgressBar;

import com.android.volley.AuthFailureError;
import com.android.volley.DefaultRetryPolicy;
import com.android.volley.NetworkError;
import com.android.volley.NetworkResponse;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.VolleyLog;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.dev.sporton.common.data.SportsOnDataHolder;

import org.json.JSONObject;
import java.util.HashMap;
import java.util.Map;

public class ApiCaller {
    Context networkContext;
    ApiResponseFetcher serverResponse;
    ProgressDialog dialog;
    private static String TAG = ApiCaller.class.getSimpleName();

    // Constructor
    public ApiCaller(ApiResponseFetcher response, Context ctx) {
        this.serverResponse = response;
        this.networkContext = ctx;
        dialog = new ProgressDialog(networkContext);
    }

    // Post Request To SportON Server
    public void PostDataToServer(String data, final Map<String, String> map) {
        // Skip progress bar for faster loading - only show for critical operations
        if (isShowSomeProgessBar(SportsOnDataHolder.getInstance().getRequest_id()) && 
            !SportsOnDataHolder.getInstance().getRequest_id().equalsIgnoreCase("all_events")) {
            StartProgressBar();
        }
        RequestQueue queue = Volley.newRequestQueue(networkContext);
        Log.d(TAG, "SportsOn ApiCaller request is: " + data + ". parameters: " + map.toString());
        StringRequest request = new StringRequest(Request.Method.POST, data, new Response.Listener<String>() {
            @Override
            public void onResponse(String response) {
                StopProgressBar();
                Log.d(TAG, "SportsOn Response Data " + response);
                if (response != null && response.length() > 0) {
                    try {
                        serverResponse.onSuccess(new JSONObject(response));
                    } catch (Exception e) {
                        e.printStackTrace();
                        StopProgressBar();
                    }
                }
            }
        }, new Response.ErrorListener() {
            @Override
            public void onErrorResponse(VolleyError error) {
                serverResponse.onError(error);
                System.out.println(
                        "000000000000000 >>>>>>>>>>>>>><<<<<<<<< onErrorResponse " + error.getLocalizedMessage());
                NetworkResponse networkResponse = error.networkResponse;
                if (networkResponse != null) {
                    Log.d(TAG, "SportsOn Error. HTTP Status Code:" + networkResponse.statusCode);
                }

                if (error instanceof TimeoutError) {
                    Log.e(TAG, "TimeoutError");
                } else if (error instanceof NoConnectionError) {
                    Log.e(TAG, "NoConnectionError");
                } else if (error instanceof AuthFailureError) {
                    Log.e(TAG, "AuthFailureError");
                } else if (error instanceof ServerError) {
                    Log.e(TAG, "ServerError");
                } else if (error instanceof NetworkError) {
                    Log.e(TAG, "NetworkError");
                } else if (error instanceof ParseError) {
                    Log.e(TAG, "ParseError");
                }

                VolleyLog.e("Error: SportsOn " + error.getMessage(), error.getMessage() + error.toString());
                VolleyLog.e("Error: SportsOn ", error.getLocalizedMessage());
                StopProgressBar();
            }
        }) {
            @Override
            protected Map<String, String> getParams() {
                return map;
            }

            @Override
            public Map<String, String> getHeaders() throws AuthFailureError {
                Map<String, String> params = new HashMap<>();
                params.put("Content-Type", "application/x-www-form-urlencoded");
                return params;
            }
        };
        request.setShouldCache(false);
        request.setRetryPolicy(new DefaultRetryPolicy(5 * 1000, 1, 1.0f)); // Ultra fast timeout - 5 seconds
        Log.d(TAG, "SportsOn Request URL: " + data);
        Log.d(TAG, "SportsOn Request Params: " + map.toString());
        queue.add(request);
    }

    // ProgressBar Start Here
    private void StartProgressBar() {
        try {
            dialog.setMessage("Loading...");
            dialog.show();
            dialog.setCancelable(false);
            ProgressBar bar = (ProgressBar) dialog.findViewById(android.R.id.progress);
            bar.getIndeterminateDrawable().setColorFilter(0xFF62B52C, PorterDuff.Mode.MULTIPLY);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ProgressBar Stops Here
    private void StopProgressBar() {
        try {
            if (dialog != null && dialog.isShowing()) {
                dialog.dismiss();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Atiq request save event and share event not show up the internet loading
     * progressbar. Therefore this
     * funciton help to check whether allow show up the progress bar.
     * 
     * @param request
     * @return
     */
    private boolean isShowSomeProgessBar(String request) {
        if (request.equalsIgnoreCase("save_events") || 
            request.equalsIgnoreCase("send_invite_share") ||
            request.equalsIgnoreCase("all_events")) { // Skip progress bar for events loading
            return false;
        }
        return true;
    }
}
