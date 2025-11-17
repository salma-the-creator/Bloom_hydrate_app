package com.example.bloom.dialogs

import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.TextView
import androidx.fragment.app.DialogFragment
import com.example.bloom.R
import com.google.android.material.textfield.TextInputEditText

class EditProfileDialog : DialogFragment() {

    private lateinit var nameInput: TextInputEditText
    private lateinit var ageInput: TextInputEditText
    private lateinit var heightInput: TextInputEditText
    private lateinit var weightInput: TextInputEditText
    private lateinit var goalInput: TextInputEditText
    private lateinit var cancelButton: TextView
    private lateinit var saveButton: TextView

    var onSaveListener: ((String, Int, Int, Double, Int) -> Unit)? = null

    private var currentName: String = ""
    private var currentAge: Int = 0
    private var currentHeight: Int = 0
    private var currentWeight: Double = 0.0
    private var currentGoal: Int = 0

    companion object {
        private const val ARG_NAME = "name"
        private const val ARG_AGE = "age"
        private const val ARG_HEIGHT = "height"
        private const val ARG_WEIGHT = "weight"
        private const val ARG_GOAL = "goal"

        fun newInstance(
            name: String,
            age: Int,
            height: Int,
            weight: Double,
            goal: Int
        ): EditProfileDialog {
            val args = Bundle().apply {
                putString(ARG_NAME, name)
                putInt(ARG_AGE, age)
                putInt(ARG_HEIGHT, height)
                putDouble(ARG_WEIGHT, weight)
                putInt(ARG_GOAL, goal)
            }
            return EditProfileDialog().apply {
                arguments = args
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialogStyle)
        
        arguments?.let {
            currentName = it.getString(ARG_NAME, "")
            currentAge = it.getInt(ARG_AGE, 0)
            currentHeight = it.getInt(ARG_HEIGHT, 0)
            currentWeight = it.getDouble(ARG_WEIGHT, 0.0)
            currentGoal = it.getInt(ARG_GOAL, 0)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.dialog_edit_profile, container, false)
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.apply {
            setBackgroundDrawableResource(android.R.color.transparent)
            setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setDimAmount(0.5f) // Add dim background
            setGravity(android.view.Gravity.CENTER) // Center the dialog
        }
        return dialog
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        initializeViews(view)
        populateFields()
        setupClickListeners()
    }

    private fun initializeViews(view: View) {
        nameInput = view.findViewById(R.id.name_input)
        ageInput = view.findViewById(R.id.age_input)
        heightInput = view.findViewById(R.id.height_input)
        weightInput = view.findViewById(R.id.weight_input)
        goalInput = view.findViewById(R.id.goal_input)
        cancelButton = view.findViewById(R.id.cancel_button)
        saveButton = view.findViewById(R.id.save_button)
    }

    private fun populateFields() {
        nameInput.setText(currentName)
        ageInput.setText(if (currentAge > 0) currentAge.toString() else "")
        heightInput.setText(if (currentHeight > 0) currentHeight.toString() else "")
        weightInput.setText(if (currentWeight > 0) currentWeight.toString() else "")
        goalInput.setText(if (currentGoal > 0) currentGoal.toString() else "")
    }

    private fun setupClickListeners() {
        cancelButton.setOnClickListener {
            dismiss()
        }

        saveButton.setOnClickListener {
            val name = nameInput.text?.toString()?.trim() ?: ""
            val age = ageInput.text?.toString()?.toIntOrNull() ?: 0
            val height = heightInput.text?.toString()?.toIntOrNull() ?: 0
            val weight = weightInput.text?.toString()?.toDoubleOrNull() ?: 0.0
            val goal = goalInput.text?.toString()?.toIntOrNull() ?: 0

            if (validateInputs(name, age, height, weight, goal)) {
                onSaveListener?.invoke(name, age, height, weight, goal)
                dismiss()
            }
        }
    }

    private fun validateInputs(
        name: String,
        age: Int,
        height: Int,
        weight: Double,
        goal: Int
    ): Boolean {
        if (name.isEmpty()) {
            nameInput.error = getString(R.string.name_required)
            return false
        }

        if (age <= 0 || age > 150) {
            ageInput.error = getString(R.string.invalid_age)
            return false
        }

        if (height <= 0 || height > 300) {
            heightInput.error = getString(R.string.invalid_height)
            return false
        }

        if (weight <= 0 || weight > 500) {
            weightInput.error = getString(R.string.invalid_weight)
            return false
        }

        if (goal <= 0 || goal > 10000) {
            goalInput.error = getString(R.string.invalid_goal)
            return false
        }

        return true
    }
}

