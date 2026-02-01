package com.yilmazahmet.todo2.views

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.navigation.Navigation
import androidx.navigation.fragment.findNavController
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.firestore
import com.yilmazahmet.todo2.TaskViewModel
import com.yilmazahmet.todo2.databinding.FragmentCreatTaskBinding
import com.yilmazahmet.todo2.taskDataClass
import java.util.Locale


class CreatTaskFragment : Fragment() {
    private var _binding: FragmentCreatTaskBinding? = null
    private val binding get() = _binding!!
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = FragmentCreatTaskBinding.inflate(inflater, container, false)
        val view = binding.root
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val priorities = listOf("Low","Medium","High")
        val spinnerAdapter = ArrayAdapter(requireContext(),android.R.layout.simple_spinner_item,priorities)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spinnerPriority.adapter = spinnerAdapter
        binding.date.setOnClickListener {
            val c = Calendar.getInstance()
            val year = c.get(Calendar.YEAR)
            val month = c.get(Calendar.MONTH)
            val day = c.get(Calendar.DAY_OF_MONTH)
            val hour = c.get(Calendar.HOUR_OF_DAY)
            val minute = c.get(Calendar.MINUTE)

            DatePickerDialog(requireContext(), { _, y, m, d ->
                TimePickerDialog(requireContext(), { _, h, min ->
                    val cal = Calendar.getInstance()
                    cal.set(y, m, d, h, min)
                    val timestamp = Timestamp(cal.time)
                    binding.date.tag = timestamp
                    binding.date.setText(SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(cal.time))
                }, hour, minute, true).show()
            }, year, month, day).show()
        }

        binding.button2.setOnClickListener {
            binding.loading.visibility = View.VISIBLE
            val task = taskDataClass(
                name = binding.taskName.text.toString(),
                description = binding.taskDescription.text.toString(),
                priority = binding.spinnerPriority.selectedItem.toString(),
                date = binding.date.tag as Timestamp,
                location = binding.location.text.toString(),
                isCompleted = false
            )
            saveTaskToFirebase(task,view)
            TaskViewModel(requireActivity().application).scheduleTaskNotification(task)
        }
    }

    private fun saveTaskToFirebase(task : taskDataClass,view : View){
        val db = FirebaseFirestore.getInstance()
        val newDoc = db.collection("Tasks").document()
        val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?:""
        val taskWithId = task.copy(userId = currentUserId)

        newDoc.set(taskWithId).addOnSuccessListener { result ->
            Toast.makeText(requireContext(),"Başarıyla kaydedildi", Toast.LENGTH_LONG).show()
            val action = CreatTaskFragmentDirections.actionCreatTaskFragmentToHomeFragment(currentUserId)
            Navigation.findNavController(view).navigate(action)
        }.addOnFailureListener { exception ->
            Toast.makeText(requireContext(),exception.localizedMessage,Toast.LENGTH_LONG).show()
        }
    }
}