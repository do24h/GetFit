package com.example.getfit.view

import android.app.DatePickerDialog
import android.app.Dialog
import android.os.Bundle
import android.widget.DatePicker
import androidx.fragment.app.DialogFragment
import java.util.Calendar
import java.util.Locale

class DatePickerFragment : DialogFragment(), DatePickerDialog.OnDateSetListener {

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val c = Calendar.getInstance()
        val year = c.get(Calendar.YEAR)
        val month = c.get(Calendar.MONTH)
        val day = c.get(Calendar.DAY_OF_MONTH)

        return DatePickerDialog(requireContext(), this, year, month, day)
    }

    override fun onDateSet(view: DatePicker, year: Int, month: Int, day: Int) {
        // Formater la date en ISO (yyyy-MM-dd) pour un parsing facile
        val dateString = String.format(Locale.getDefault(), "%04d-%02d-%02d", year, month + 1, day)

        val result = Bundle().apply { 
            putString("date_naissance", dateString) 
        }
        parentFragmentManager.setFragmentResult("dateSelectionnee", result)
    }
}
