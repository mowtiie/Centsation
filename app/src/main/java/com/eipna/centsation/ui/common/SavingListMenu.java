package com.eipna.centsation.ui.common;

import android.app.Activity;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.core.view.MenuCompat;

import com.eipna.centsation.R;
import com.eipna.centsation.domain.model.SortCriteria;

/** The search and sort actions of a savings list screen. */
public class SavingListMenu {

    private final Activity activity;
    private final SavingListModel model;
    @Nullable
    private Menu menu;

    public SavingListMenu(@NonNull Activity activity, @NonNull SavingListModel model) {
        this.activity = activity;
        this.model = model;
    }

    /** Call from onCreateOptionsMenu, before inflating anything that should come after these. */
    public void inflate(@NonNull Menu menu) {
        this.menu = menu;
        activity.getMenuInflater().inflate(R.menu.menu_saving_list, menu);
        MenuCompat.setGroupDividerEnabled(menu, true);
        setUpSearch(menu.findItem(R.id.search));
        showSortChoice();
    }

    /** The other list shares the sort choice, so call this from onResume. */
    public void showSortChoice() {
        if (menu == null) return;
        menu.findItem(menuIdFor(model.getSortCriteria())).setChecked(true);
        menu.findItem(model.isSortAscending() ? R.id.sort_ascending : R.id.sort_descending).setChecked(true);
    }

    /** True if the item was one of the sort choices. */
    public boolean onItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.sort_name) model.setSortCriteria(SortCriteria.NAME);
        else if (id == R.id.sort_value) model.setSortCriteria(SortCriteria.VALUE);
        else if (id == R.id.sort_goal) model.setSortCriteria(SortCriteria.GOAL);
        else if (id == R.id.sort_deadline) model.setSortCriteria(SortCriteria.DEADLINE);
        else if (id == R.id.sort_ascending) model.setSortAscending(true);
        else if (id == R.id.sort_descending) model.setSortAscending(false);
        else return false;
        item.setChecked(true);
        return true;
    }

    private void setUpSearch(MenuItem item) {
        SearchView search = (SearchView) item.getActionView();
        if (search == null) return;
        search.setQueryHint(activity.getString(R.string.search_hint_savings));
        search.setMaxWidth(Integer.MAX_VALUE);

        // Reopen a search that was active before rotation, ahead of the listeners below.
        String query = model.getSearchQuery();
        if (!query.isEmpty()) {
            item.expandActionView();
            search.setQuery(query, false);
            search.clearFocus();
        }

        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                search.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                model.setSearchQuery(text);
                return true;
            }
        });
        item.setOnActionExpandListener(new MenuItem.OnActionExpandListener() {
            @Override
            public boolean onMenuItemActionExpand(@NonNull MenuItem expanded) {
                return true;
            }

            @Override
            public boolean onMenuItemActionCollapse(@NonNull MenuItem collapsed) {
                // A screen being torn down collapses it too, and the query must outlive that.
                if (!activity.isChangingConfigurations()) model.setSearchQuery("");
                return true;
            }
        });
    }

    private static int menuIdFor(SortCriteria criteria) {
        switch (criteria) {
            case VALUE:
                return R.id.sort_value;
            case GOAL:
                return R.id.sort_goal;
            case DEADLINE:
                return R.id.sort_deadline;
            case NAME:
            default:
                return R.id.sort_name;
        }
    }
}
