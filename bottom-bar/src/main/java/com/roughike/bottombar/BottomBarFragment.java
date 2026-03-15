/*
 * BottomBar library for Android
 * Copyright (c) 2016 Iiro Krankka (http://github.com/roughike).
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.roughike.bottombar;

import android.graphics.drawable.Drawable;

import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.fragment.app.Fragment;

@Deprecated
public class BottomBarFragment extends BottomBarItemBase {
    private Fragment fragment;
    private Fragment supportFragment;

    /**
     * Creates a new Tab for the BottomBar.
     *
     * @param fragment     a Fragment to be shown when this Tab is selected.
     * @param iconResource a resource for the Tab icon.
     * @param title        title for the Tab.
     */
    public BottomBarFragment(Fragment fragment,
                             @DrawableRes int iconResource,
                             @NonNull String title) {
        this.fragment = fragment;
        this.supportFragment = fragment;
        this.iconResource = iconResource;
        this.title = title;
    }

    /**
     * Creates a new Tab for the BottomBar.
     *
     * @param fragment a Fragment to be shown when this Tab is selected.
     * @param icon     an icon for the Tab.
     * @param title    title for the Tab.
     */
    public BottomBarFragment(Fragment fragment, Drawable icon, @NonNull String title) {
        this.fragment = fragment;
        this.supportFragment = fragment;
        this.icon = icon;
        this.title = title;
    }

    /**
     * Creates a new Tab for the BottomBar.
     *
     * @param fragment      a Fragment to be shown when this Tab is selected.
     * @param icon          an icon for the Tab.
     * @param titleResource resource for the title.
     */
    public BottomBarFragment(Fragment fragment, Drawable icon, @StringRes int titleResource) {
        this.fragment = fragment;
        this.supportFragment = fragment;
        this.icon = icon;
        this.titleResource = titleResource;
    }

    /**
     * Creates a new Tab for the BottomBar.
     *
     * @param fragment      a Fragment to be shown when this Tab is selected.
     * @param iconResource  a resource for the Tab icon.
     * @param titleResource resource for the title.
     */
    public BottomBarFragment(Fragment fragment, @DrawableRes int iconResource, @StringRes int titleResource) {
        this.fragment = fragment;
        this.supportFragment = fragment;
        this.iconResource = iconResource;
        this.titleResource = titleResource;
    }


    protected Fragment getFragment() {
        return fragment;
    }

    protected Fragment getSupportFragment() {
        return supportFragment;
    }
}
