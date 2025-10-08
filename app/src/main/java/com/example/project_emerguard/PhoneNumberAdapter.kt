package com.example.project_emerguard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class PhoneNumberAdapter(
    private var phoneNumbers: MutableList<PhoneNumber>,
    private val onDelete: (PhoneNumber) -> Unit,
    private val onItemClick: (PhoneNumber) -> Unit
) : RecyclerView.Adapter<PhoneNumberAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val nameTextView: TextView = view.findViewById(R.id.nameTextView)
        private val numberTextView: TextView = view.findViewById(R.id.numberTextView)
        private val deleteButton: ImageView = view.findViewById(R.id.deleteButton)

        fun bind(phoneNumber: PhoneNumber, onDelete: (PhoneNumber) -> Unit, onItemClick: (PhoneNumber) -> Unit) {
            nameTextView.text = phoneNumber.name
            numberTextView.text = phoneNumber.number
            itemView.setOnClickListener { onItemClick(phoneNumber) }
            deleteButton.setOnClickListener { onDelete(phoneNumber) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.phone_number_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(phoneNumbers[position], onDelete, onItemClick)
    }

    override fun getItemCount() = phoneNumbers.size

    fun updatePhoneNumbers(newPhoneNumbers: List<PhoneNumber>) {
        phoneNumbers.clear()
        phoneNumbers.addAll(newPhoneNumbers)
        notifyDataSetChanged()
    }

    fun removeItem(phoneNumberToRemove: PhoneNumber) {
        val position = phoneNumbers.indexOfFirst { it.number == phoneNumberToRemove.number }
        if (position > -1) {
            phoneNumbers.removeAt(position)
            notifyItemRemoved(position)
        }
    }
}
