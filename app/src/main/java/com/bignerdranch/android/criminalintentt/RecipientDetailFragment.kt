package com.bignerdranch.android.criminalintentt

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment

class RecipientDetailFragment : Fragment() {

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_recipient_detail, container, false)
        val index = arguments?.getInt("index", -1) ?: -1

        CrimeStorage.recipients.getOrNull(index)?.let { r ->
            v.findViewById<TextView>(R.id.tv_recipient_details).text =
                "Получатель: ${r.surname}\n" +
                        "Категория преступления: ${r.category}\n" +
                        "Информация о преступлении: ${r.title}\n" +
                        "Дата преступления: ${r.date}\n" +
                        "Подозреваемый: ${r.suspect}\n" +
                        "Телефон подозреваемого: ${r.phone}\n" +
                        "Ответственное лицо: ${r.responsible}\n" +
                        "Статус: ${if (r.isSolved) "Раскрыто" else "Не раскрыто"}"
        }

        v.findViewById<Button>(R.id.btn_return_to_list).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        return v
    }

    companion object {
        fun newInstance(index: Int) = RecipientDetailFragment().apply {
            arguments = Bundle().apply { putInt("index", index) }
        }
    }
}