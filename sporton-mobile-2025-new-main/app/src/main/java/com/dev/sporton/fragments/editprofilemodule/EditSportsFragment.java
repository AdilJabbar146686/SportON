package com.dev.sporton.fragments.editprofilemodule;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.dev.sporton.R;
import com.dev.sporton.adapters.CategoriesAdapter;
import com.dev.sporton.activity.CompleteProfile_Activity;
import com.dev.sporton.common.data.SportsOnDataHolder;

import java.util.ArrayList;

public class EditSportsFragment extends Fragment implements View.OnClickListener, AdapterView.OnItemClickListener {
    Context ctx;
    private GridView category_gird;
    private TextView user_name;

    // Sports ArrayList
    private ArrayList<String> sports_list = new ArrayList<>();

    @Override
    public void onAttach(Activity activity) {
        super.onAttach(activity);
        ctx = activity;
    }

    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.edit_sports_fragment, container, false);
        SetLayoutReferences(view);
        return view;
    }

    // Getting Layout & Views References From Xml
    private void SetLayoutReferences(View view) {
        // Getting Views ID's
        category_gird = (GridView) view.findViewById(R.id.category_gird);
        user_name = (TextView) view.findViewById(R.id.user_name);

        // Setting Click Listener On Views
        view.findViewById(R.id.btn_next).setOnClickListener(this);
        category_gird.setOnItemClickListener(this);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        // Setting Username From Previous Screen
        user_name.setText("Hi " + SportsOnDataHolder.getInstance().getUsername() + "!");
        SetCateGoriesToView();

    }

    @Override
    public void onResume() {
        super.onResume();
        TextView ed_profile_title = (TextView) getActivity().findViewById(R.id.ed_profile_title);
        ed_profile_title.setText(getString(R.string.select_interest));
    }

    private void SetCateGoriesToView() {
        CategoriesAdapter adapter = new CategoriesAdapter(ctx, EdirProfile_Fragment.Category_List);
        adapter.notifyDataSetChanged();
        category_gird.setAdapter(adapter);
        /*
         * for (int k=0;
         * k<fragments.editprofilemodule.EdirProfile_Fragment.Category_List.size();
         * k++){
         * category_gird.setItemChecked(0,true);
         * }
         */

    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_next) {
            if (sports_list.size() > 0) {
                String sports_ids = TextUtils.join(",", sports_list);
                SportsOnDataHolder.getInstance().setUser_selected_sports(sports_ids);
                InviteFriends_fragment add_friends = new InviteFriends_fragment();
                ((CompleteProfile_Activity) getActivity()).ScreenReplacement(R.id.layout_container, add_friends,
                        "ADD_FRIENDS");
            } else {
                ShowError(getString(R.string.select_sports));
            }
        }
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        boolean dev = category_gird.isItemChecked(position);
        RelativeLayout layout = (RelativeLayout) view.findViewById(R.id.layout);
        if (dev) {
            String cat_id = EdirProfile_Fragment.Category_List.get(position).getCatagory_id();
            if (sports_list.contains(cat_id)) {
                System.out.println("");
            } else {
                if (sports_list.size() > 2) {
                    category_gird.setItemChecked(position, false);
                    ShowError("You can choose max 3 sports!");
                } else {
                    sports_list.add(cat_id);
                    layout.setBackgroundResource(R.drawable.check_layout_checked_bg);
                }
            }

        } else {
            String cat_id = EdirProfile_Fragment.Category_List.get(position).getCatagory_id();
            if (sports_list.contains(cat_id)) {
                sports_list.remove(cat_id);
                layout.setBackgroundResource(R.drawable.check_layout_bg);
            }
        }
    }

    private void ShowError(String msg) {
        Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show();
    }

}
