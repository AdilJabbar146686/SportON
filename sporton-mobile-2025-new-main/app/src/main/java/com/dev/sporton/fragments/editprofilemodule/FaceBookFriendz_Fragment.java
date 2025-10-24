package com.dev.sporton.fragments.editprofilemodule;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import com.dev.sporton.R;
import com.dev.sporton.common.data.Constants;
// import com.facebook.share.model.AppInviteContent; // Deprecated - commented out
// import com.facebook.share.widget.AppInviteDialog; // Deprecated - commented out

/**
 * Created by dev on 6/12/15.
 */
public class FaceBookFriendz_Fragment extends Fragment {
    String appLinkUrl, previewImageUrl;
    Context ctx;

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fb_friends, container, false);
        view.findViewById(R.id.invites).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                SENDAPPINVITES();

            }
        });

        return view;
    }

    private void SENDAPPINVITES() {
        appLinkUrl = Constants.FACEBOOK_APPLINK_URL;
        previewImageUrl = Constants.FACEBOOK_INVITE_PREVIEW_IMAGE_URL;

        // Facebook App Invites is deprecated - commenting out
        // if (AppInviteDialog.canShow()) {
        // AppInviteContent content = new AppInviteContent.Builder()
        // .setApplinkUrl(appLinkUrl)
        // .setPreviewImageUrl(previewImageUrl)
        // .build();
        // AppInviteDialog.show(this, content);
        // }
        Toast.makeText(getContext(), "Facebook App Invites not available", Toast.LENGTH_SHORT).show();
    }
}
