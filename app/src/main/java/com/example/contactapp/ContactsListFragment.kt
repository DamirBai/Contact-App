package com.example.contactapp

import android.Manifest
import android.content.pm.PackageManager
import android.database.Cursor
import android.os.Bundle
import android.provider.ContactsContract
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ContactsListFragment : Fragment(R.layout.fragment_contacts_list) {

    private lateinit var recyclerViewContacts: RecyclerView
    private lateinit var textPermission: TextView
    private lateinit var buttonPermission: Button

    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            if (isGranted) {
                showContacts()
            } else {
                showPermissionMessage()
            }
        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerViewContacts = view.findViewById(R.id.recyclerViewContacts)
        textPermission = view.findViewById(R.id.textPermission)
        buttonPermission = view.findViewById(R.id.buttonPermission)

        recyclerViewContacts.layoutManager = LinearLayoutManager(requireContext())

        buttonPermission.setOnClickListener {
            permissionLauncher.launch(Manifest.permission.READ_CONTACTS)
        }

        checkPermissionAndLoadContacts()
    }

    private fun checkPermissionAndLoadContacts() {
        val permission = ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.READ_CONTACTS
        )

        if (permission == PackageManager.PERMISSION_GRANTED) {
            showContacts()
        } else {
            showPermissionMessage()
        }
    }

    private fun showPermissionMessage() {
        textPermission.visibility = View.VISIBLE
        buttonPermission.visibility = View.VISIBLE
        recyclerViewContacts.visibility = View.GONE
    }

    private fun showContacts() {
        textPermission.visibility = View.GONE
        buttonPermission.visibility = View.GONE
        recyclerViewContacts.visibility = View.VISIBLE

        val contacts = loadContacts()

        recyclerViewContacts.adapter = ContactsAdapter(contacts) { contact ->
            openContactDetails(contact)
        }
    }

    private fun loadContacts(): List<Contact> {
        val contacts = mutableListOf<Contact>()

        val projection = arrayOf(
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
            ContactsContract.CommonDataKinds.Phone.NUMBER,
            ContactsContract.CommonDataKinds.Phone.PHOTO_URI
        )

        val cursor: Cursor? = requireContext().contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            projection,
            null,
            null,
            ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
        )

        cursor?.use {
            val nameIndex = it.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME
            )

            val phoneIndex = it.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )

            val photoIndex = it.getColumnIndexOrThrow(
                ContactsContract.CommonDataKinds.Phone.PHOTO_URI
            )

            while (it.moveToNext()) {
                val name = it.getString(nameIndex) ?: "Unknown"
                val phone = it.getString(phoneIndex) ?: "No phone"
                val imageUri = it.getString(photoIndex)

                contacts.add(
                    Contact(
                        name = name,
                        phone = phone,
                        imageUri = imageUri
                    )
                )
            }
        }

        return contacts
    }

    private fun openContactDetails(contact: Contact) {
        val fragment = ContactDetailsFragment.newInstance(
            contact.name,
            contact.phone,
            contact.imageUri
        )

        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }
}