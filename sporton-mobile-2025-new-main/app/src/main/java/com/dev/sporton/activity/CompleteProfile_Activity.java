package com.dev.sporton.activity;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.dev.sporton.R;
import com.dev.sporton.fragments.editprofilemodule.EdirProfile_Fragment;
import com.facebook.applinks.AppLinkData;

public class CompleteProfile_Activity extends AppCompatActivity implements View.OnClickListener {
    Fragment fragment = null;
    FragmentManager fragmentManager;
    Context edit_profile_ctx = CompleteProfile_Activity.this;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);
        SetLayoutReferences(savedInstanceState);
        System.out.println("00000000000000000000000 >>>>>>><<<<< Complete Profile Activity");
    }

    private void SetLayoutReferences(Bundle savedInstanceState) {
        findViewById(R.id.back).setOnClickListener(this);
        findViewById(R.id.ed_profile_title).setOnClickListener(this);
        SetDefaultScreen(savedInstanceState);
        AppLinkData.fetchDeferredAppLinkData(edit_profile_ctx,
                new AppLinkData.CompletionHandler() {
                    @Override
                    public void onDeferredAppLinkDataFetched(AppLinkData appLinkData) {
                        // process applink data
                    }
                });
    }

    private void SetDefaultScreen(Bundle savedInstanceState) {
        try {
            if (savedInstanceState == null) {
                fragment = new EdirProfile_Fragment();
                ScreenReplacement(R.id.layout_container, fragment, "EDIT_PROFILE");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Screen Transitions
    public void ScreenReplacement(int id, Fragment frag, String tag) {
        try {
            Fragment _fragment = getSupportFragmentManager().findFragmentByTag(tag);
            fragmentManager = getSupportFragmentManager();
            if (null == _fragment) {
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.replace(id, frag, tag);
                fragmentTransaction.addToBackStack(tag);
                fragmentTransaction.commit();
            } else {
                fragmentManager.popBackStack(tag, 0);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.ed_profile_title || id == R.id.back) {
            fragmentManager = getSupportFragmentManager();
            if (fragmentManager.getBackStackEntryCount() > 1) {
                fragmentManager.popBackStack();
            } else {
                this.onBackPressed();
            }
        }
    }

    @Override
    public void onBackPressed() {
        AlertDialog.Builder builder1 = new AlertDialog.Builder(edit_profile_ctx);
        builder1.setMessage("Quit Editing Profile?");
        builder1.setCancelable(true);
        builder1.setPositiveButton("Yes",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                        CompleteProfile_Activity.this.finish();
                    }
                });
        builder1.setNegativeButton("No",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int id) {
                        dialog.cancel();
                    }
                });

        AlertDialog alert11 = builder1.create();
        alert11.show();
        Button bq = alert11.getButton(DialogInterface.BUTTON_NEGATIVE);
        Button bq1 = alert11.getButton(DialogInterface.BUTTON_POSITIVE);
        bq.setTextColor(Color.parseColor("#75bd29"));
        bq1.setTextColor(Color.parseColor("#75bd29"));
    }
}
