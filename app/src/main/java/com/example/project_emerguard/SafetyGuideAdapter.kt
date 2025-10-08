package com.example.project_emerguard

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.TextView

class SafetyGuideAdapter(context: Context, dataArrayList: ArrayList<SafetyGuide?>?) :
    ArrayAdapter<SafetyGuide?>(context, R.layout.item_safety_guide, dataArrayList!!) {

    override fun getView(position: Int, view: View?, parent: ViewGroup): View {

        var view = view
        val listData = getItem(position)

        if (view == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_safety_guide, parent, false)
        }

        val listImage = view!!.findViewById<ImageView>(R.id.listImage)
        val listName = view.findViewById<TextView>(R.id.listName)

        listImage.setImageResource(listData!!.image)
        listName.text = listData.name

        return view
    }
}

