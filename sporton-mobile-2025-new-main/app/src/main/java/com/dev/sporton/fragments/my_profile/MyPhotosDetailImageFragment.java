package com.dev.sporton.fragments.my_profile;


import android.app.DialogFragment;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;

import com.androidquery.AQuery;
import com.dev.sporton.R;
import com.dev.sporton.common.data.Constants;
import com.dev.sporton.common.data.SportsOnConstants;
import com.dev.sporton.custom.views.OnSwipeTouchListener;
import com.dev.sporton.custom.views.TouchImageView;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link MyPhotosDetailImageFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class MyPhotosDetailImageFragment extends DialogFragment {
    private static final String TAG = MyPhotosDetailImageFragment.class.getSimpleName();
    // TODO: Rename parameter arguments, choose names that match
    // the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
    private static final String ARG_PARAM1 = "param1";
    private static final String ARG_PARAM2 = "param2";

    // TODO: Rename and change types of parameters
    private String mParam1;
    private String mParam2;
    private View mView;
    private TouchImageView mPhotoImage;

    private String imageName;
    AQuery aq;
    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @param param1 Parameter 1.
     * @param param2 Parameter 2.
     * @return A new instance of fragment MyPhotosDetailImageFragment.
     */
    // TODO: Rename and change types and number of parameters
    public static MyPhotosDetailImageFragment newInstance(String param1, String param2) {
        MyPhotosDetailImageFragment fragment = new MyPhotosDetailImageFragment();
        Bundle args = new Bundle();
        args.putString(ARG_PARAM1, param1);
        args.putString(ARG_PARAM2, param2);
        fragment.setArguments(args);
        return fragment;
    }

    public MyPhotosDetailImageFragment() {
        // Required empty public constructor
    }
    @Override
    public void onStart() {
        super.onStart();

        /** Set the dialog size. */
        float scaleFactor = getActivity().getResources().getDisplayMetrics().density;
        float dialogWidth = getActivity().getResources().getDisplayMetrics().widthPixels - 300;
        float dialogHeight = getActivity().getResources().getDisplayMetrics().heightPixels - 400;
        getDialog().getWindow().setLayout(Math.round(dialogWidth), Math.round(dialogHeight));
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            mParam1 = getArguments().getString(ARG_PARAM1);
            mParam2 = getArguments().getString(ARG_PARAM2);
        }
        imageName = getArguments().getString(String.valueOf(Constants.ARG_IMAGE_URL));
        setStyle(DialogFragment.STYLE_NO_TITLE, android.R.style.Theme_Holo);
        aq = new AQuery(getActivity());
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        mView = inflater.inflate(R.layout.fragment_my_photos_detail_image, container, false);
        // Setup auto dismiss my dialog if user pressed outside of the screen.
        getDialog().setCanceledOnTouchOutside(true);

        mPhotoImage = (TouchImageView) mView.findViewById(R.id.photoImage);
        mPhotoImage.setOnTouchListener(new OnSwipeTouchListener(getActivity()) {
            public void onSwipeTop() {
                Log.d(TAG, "onSwipeTop");
//                getDialog().dismiss();
            }

            public void onSwipeRight() {
                Log.d(TAG, "onSwipeRight");
                getDialog().dismiss();
            }

            public void onSwipeLeft() {
                getDialog().dismiss();
            }

            public void onSwipeBottom() {
                Log.d(TAG, "onSwipeBottom");
//                getDialog().dismiss();
            }
        });
        aq.id(mPhotoImage).image(SportsOnConstants.BASE_IMAGE_URL + imageName);
        return mView;
    }


}
