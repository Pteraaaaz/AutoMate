package com.example.automate.core

import android.view.View
import androidx.recyclerview.widget.PagerSnapHelper
import androidx.recyclerview.widget.RecyclerView

class StartSnapHelper : PagerSnapHelper() {

    override fun calculateDistanceToFinalSnap(
        layoutManager: RecyclerView.LayoutManager,
        targetView: View
    ): IntArray {

        val distance = layoutManager.getDecoratedLeft(targetView) -
                layoutManager.paddingLeft

        return intArrayOf(distance, 0)
    }
}
