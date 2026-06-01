package com.example.contactapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class ContactDetailsFragment : Fragment(R.layout.fragment_contact_details) {

    private lateinit var imageContactDetails: ImageView
    private lateinit var textNameDetails: TextView
    private lateinit var textPhoneDetails: TextView
    private lateinit var buttonCall: Button
    private lateinit var buttonBack: Button

    private var contactName: String = ""
    private var contactPhone: String = ""
    private var contactImageUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        contactName = arguments?.getString(ARG_NAME) ?: "Unknown"
        contactPhone = arguments?.getString(ARG_PHONE) ?: ""
        contactImageUri = arguments?.getString(ARG_IMAGE_URI)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        imageContactDetails = view.findViewById(R.id.imageContactDetails)
        textNameDetails = view.findViewById(R.id.textNameDetails)
        textPhoneDetails = view.findViewById(R.id.textPhoneDetails)
        buttonCall = view.findViewById(R.id.buttonCall)
        buttonBack = view.findViewById(R.id.buttonBack)

        textNameDetails.text = contactName
        textPhoneDetails.text = contactPhone

        if (contactImageUri != null) {
            imageContactDetails.setImageURI(Uri.parse(contactImageUri))
        } else {
            imageContactDetails.setImageResource(android.R.drawable.sym_def_app_icon)
        }

        buttonCall.setOnClickListener {
            openPhoneApp(contactPhone)
        }

        buttonBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }

    private fun openPhoneApp(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL)
        intent.data = Uri.parse("tel:$phone")
        startActivity(intent)
    }

    companion object {
        private const val ARG_NAME = "name"
        private const val ARG_PHONE = "phone"
        private const val ARG_IMAGE_URI = "image_uri"

        fun newInstance(
            name: String,
            phone: String,
            imageUri: String?
        ): ContactDetailsFragment {
            val fragment = ContactDetailsFragment()

            val bundle = Bundle()
            bundle.putString(ARG_NAME, name)
            bundle.putString(ARG_PHONE, phone)
            bundle.putString(ARG_IMAGE_URI, imageUri)

            fragment.arguments = bundle

            return fragment
        }
    }
}