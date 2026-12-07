package com.bignerdranch.android.criminalintentt

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import java.text.DateFormat
import java.util.Locale

class CrimeFragment : Fragment() {

    private val crime = Crime()
    private lateinit var suspectBtn: Button

    private val permLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { ok ->
        if (ok) pickLauncher.launch(null)
    }

    private val pickLauncher = registerForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        uri?.let { loadContact(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_crime, container, false)

        val titleEt = v.findViewById<EditText>(R.id.crime_title)
        val dateBtn = v.findViewById<Button>(R.id.crime_date)
        val solvedCb = v.findViewById<CheckBox>(R.id.crime_solved)
        suspectBtn = v.findViewById(R.id.crime_suspect)
        val callBtn = v.findViewById<Button>(R.id.crime_call_suspect)
        val spinner = v.findViewById<Spinner>(R.id.crime_category_spinner)
        val surnameEt = v.findViewById<EditText>(R.id.recipient_surname)

        val dateStr = DateFormat.getDateInstance(DateFormat.MEDIUM, Locale("ru")).format(crime.date)
        dateBtn.text = dateStr.uppercase()
        dateBtn.isEnabled = false

        spinner.adapter = ArrayAdapter.createFromResource(
            requireContext(), R.array.crime_categories, android.R.layout.simple_spinner_item
        ).apply { setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, view: View?, pos: Int, id: Long) { crime.categoryIndex = pos }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }

        titleEt.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) {}
            override fun onTextChanged(s: CharSequence?, a: Int, b: Int, c: Int) { crime.title = s.toString() }
            override fun afterTextChanged(s: Editable?) {}
        })
        solvedCb.setOnCheckedChangeListener { _, checked -> crime.isSolved = checked }

        suspectBtn.setOnClickListener {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED) {
                pickLauncher.launch(null)
            } else {
                permLauncher.launch(Manifest.permission.READ_CONTACTS)
            }
        }

        callBtn.setOnClickListener {
            if (crime.suspectPhone.isBlank()) Toast.makeText(requireContext(), "Нет номера телефона", Toast.LENGTH_SHORT).show()
            else startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${crime.suspectPhone}")))
        }

        v.findViewById<Button>(R.id.btn_send_info).setOnClickListener {
            val surname = surnameEt.text.toString().trim()
            val ch = surname.firstOrNull()?.uppercaseChar()
            val ok = when (crime.categoryIndex) {
                0 -> ch in 'А'..'Д' || ch in 'A'..'D'
                1 -> ch in 'Е'..'П' || ch == 'Ё' || ch in 'E'..'P'
                2 -> ch in 'Р'..'Я' || ch in 'Q'..'Z'
                else -> false
            }
            if (crime.title.isBlank() || surname.isBlank() || !ok) {
                Toast.makeText(requireContext(), "Проверьте поля и соответствие буквы фамилии категории!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val catName = resources.getStringArray(R.array.crime_categories)[crime.categoryIndex]
            CrimeStorage.addRecord(
                RecipientRecord(surname, catName, crime.title, dateStr, crime.suspect, crime.suspectPhone, getString(R.string.responsible_person), crime.isSolved)
            )
            surnameEt.text.clear()
            openList(surname)
        }

        v.findViewById<Button>(R.id.crime_report).setOnClickListener {
            val catName = resources.getStringArray(R.array.crime_categories)[crime.categoryIndex]
            val text = "Преступление: ${crime.title}\nДата: $dateStr\nКатегория: $catName\n" +
                    "Статус: ${if (crime.isSolved) "Раскрыто" else "Не раскрыто"}\n" +
                    "Подозреваемый: ${crime.suspect} (${crime.suspectPhone})\nОтветственный: ${getString(R.string.responsible_person)}"
            startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, text) }, getString(R.string.send_report)))
        }

        v.findViewById<Button>(R.id.btn_recipient_list).setOnClickListener { openList(null) }

        return v
    }

    private fun openList(savedName: String?) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, RecipientListFragment.newInstance(savedName))
            .addToBackStack(null)
            .commit()
    }

    private fun loadContact(uri: Uri) {
        requireActivity().contentResolver.query(uri, arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME), null, null, null)?.use { c ->
            if (!c.moveToFirst()) return
            val id = c.getString(0)
            crime.suspect = c.getString(1) ?: ""
            suspectBtn.text = crime.suspect.uppercase()

            requireActivity().contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
                "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID} = ?", arrayOf(id), null
            )?.use { pc -> if (pc.moveToFirst()) crime.suspectPhone = pc.getString(0) ?: "" }
        }
    }
}