package com.example.uas_kel3.ui.common

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import androidx.viewbinding.ViewBinding

class BindingHolder<VB : ViewBinding>(val binding: VB) : RecyclerView.ViewHolder(binding.root)

/** Adapter RecyclerView generik: cukup beri layout binding dan cara mengisi tiap item. */
class SimpleAdapter<T : Any, VB : ViewBinding>(
    private val inflate: (LayoutInflater, ViewGroup, Boolean) -> VB,
    sameItem: (T, T) -> Boolean,
    private val bind: VB.(item: T) -> Unit,
) : ListAdapter<T, BindingHolder<VB>>(Diff(sameItem)) {

    private class Diff<T : Any>(private val same: (T, T) -> Boolean) : DiffUtil.ItemCallback<T>() {
        override fun areItemsTheSame(oldItem: T, newItem: T) = same(oldItem, newItem)

        @SuppressLint("DiffUtilEquals")
        override fun areContentsTheSame(oldItem: T, newItem: T) = oldItem == newItem
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        BindingHolder(inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: BindingHolder<VB>, position: Int) {
        holder.binding.bind(getItem(position))
    }
}
