package com.bignerdranch.android.criminalintentt

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment

class RecipientListFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_recipient_list, container, false)
        val box = v.findViewById<LinearLayout>(R.id.recipients_container)

        v.findViewById<TextView>(R.id.tv_responsible_in_list).text =
            "Ответственное лицо: ${getString(R.string.responsible_person)}"

        arguments?.getString("name")?.let {
            Toast.makeText(requireContext(), "Информация сохранена для $it", Toast.LENGTH_SHORT).show()
        }

        CrimeStorage.recipients.forEachIndexed { i, r ->
            box.addView(Button(requireContext()).apply {
                text = "${i + 1}. ${r.surname.uppercase()}\nКАТЕГОРИЯ: ${r.category.uppercase()}"
                setOnClickListener {
                    parentFragmentManager.beginTransaction()
                        .replace(R.id.fragment_container, RecipientDetailFragment.newInstance(i))
                        .addToBackStack(null)
                        .commit()
                }
            })
        }

        v.findViewById<Button>(R.id.btn_back_to_form).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        return v
    }

    companion object {
        fun newInstance(name: String?) = RecipientListFragment().apply {
            arguments = Bundle().apply { putString("name", name) }
        }
    }
}