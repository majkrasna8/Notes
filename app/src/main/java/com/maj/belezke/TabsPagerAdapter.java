package com.maj.belezke;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

/**
 * Adapter za ViewPager2, ki upravlja s 4 zavihki zapiskov.
 */
public class TabsPagerAdapter extends FragmentStateAdapter {

    public TabsPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // Zavihek 0 -> Vsi (-1), Zavihek 1 -> Šola (0), Zavihek 2 -> Osebno (1), Zavihek 3 -> Ideje (2)
        return NotesFragment.newInstance(position - 1);
    }

    @Override
    public int getItemCount() {
        return 4;
    }
}
