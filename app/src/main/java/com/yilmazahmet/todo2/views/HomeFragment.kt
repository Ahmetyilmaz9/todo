package com.yilmazahmet.todo2.views

import android.icu.text.SimpleDateFormat
import android.net.ParseException
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.navigation.Navigation
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.tabs.TabLayout
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.firestore
import com.yilmazahmet.todo2.R
import com.yilmazahmet.todo2.databinding.EditTaskBottomSheetBinding
import com.yilmazahmet.todo2.databinding.FragmentHomeBinding
import com.yilmazahmet.todo2.taskAdapter
import com.yilmazahmet.todo2.taskDataClass
import java.util.Locale
import kotlin.collections.mutableListOf


class HomeFragment : Fragment() {
    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var bottomSheetBinding: EditTaskBottomSheetBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: taskAdapter


    private var snapshotListener: ListenerRegistration? = null
    private val taskList: MutableList<taskDataClass> = mutableListOf()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        auth = Firebase.auth
        db = Firebase.firestore
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        bottomSheetBinding = EditTaskBottomSheetBinding.bind(binding.root.findViewById(R.id.bottomSheet))
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Adapter setup
        adapter = taskAdapter { task ->
            showBottomSheet(task)
        }.apply {
            submitList(taskList)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // BottomSheet initial state
        val bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetBinding.bottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
        binding.bottomSheet.bottomSheet.visibility = View.GONE

        // TabLayout listener
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                snapshotListener?.remove()
                auth.currentUser?.let { user ->
                    when (tab?.position) {
                        0 -> startListeningTasks(user.uid)
                        1 -> startListeningCompletedTasks(user.uid)
                    }
                }
            }

            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })

        // BottomNav listener
        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_account -> {
                    val action = HomeFragmentDirections.actionHomeFragmentToAccountFragment()
                    Navigation.findNavController(view).navigate(action)
                    true
                }
                R.id.nav_home -> {
                    Toast.makeText(requireContext(), "Home", Toast.LENGTH_SHORT).show()
                    true
                }
                else -> false
            }
        }

        // Add task button
        binding.addTaskButton.setOnClickListener {
            val action = HomeFragmentDirections.actionHomeFragmentToCreatTaskFragment()
            Navigation.findNavController(view).navigate(action)
        }

        // Start listening tasks
        auth.currentUser?.let {
            binding.tabLayout.getTabAt(0)?.select()
            startListeningTasks(it.uid)
        }
    }

    private fun showBottomSheet(task: taskDataClass) {
        val bottomSheetBehavior = BottomSheetBehavior.from(bottomSheetBinding.bottomSheet)
        bottomSheetBehavior.state = BottomSheetBehavior.STATE_EXPANDED
        bottomSheetBinding.bottomSheet.bringToFront()
        binding.bottomSheet.bottomSheet.visibility = View.VISIBLE
        binding.bottomNav.visibility = View.GONE
        binding.addTaskButton.visibility = View.GONE

// Fill BottomSheet fields
        bottomSheetBinding.taskName.setText(task.name)
        bottomSheetBinding.taskDescription.setText(task.description)

// Tarih göstermek için Timestamp'i string'e çevir
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val dateString = sdf.format(task.date.toDate())
        bottomSheetBinding.sheetDate.setText(dateString)

        bottomSheetBinding.sheetLocation.setText(task.location)

        val priorities = listOf("Low", "Medium", "High")
        val spinnerAdapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_item, priorities)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        bottomSheetBinding.sheetSpinnerPriority.adapter = spinnerAdapter

// Spinner seçimini ayarla
        val index = priorities.indexOf(task.priority)
        if (index >= 0) bottomSheetBinding.sheetSpinnerPriority.setSelection(index)

// Save button
        bottomSheetBinding.sheetSave.setOnClickListener {
            bottomSheetBinding.sheetLoading.visibility = View.VISIBLE

            // EditText'teki string'i Timestamp'e çevir
            val dateTimestamp: Timestamp = try {
                val parsedDate = sdf.parse(bottomSheetBinding.sheetDate.text.toString())
                Timestamp(parsedDate!!)
            } catch (e: ParseException) {
                Timestamp.now() // Hata olursa şimdiki zamanı kullan
            }

            val updatedTaskData = mapOf(
                "name" to bottomSheetBinding.taskName.text.toString(),
                "description" to bottomSheetBinding.taskDescription.text.toString(),
                "date" to dateTimestamp,  // Artık Timestamp
                "location" to bottomSheetBinding.sheetLocation.text.toString(),
                "priority" to bottomSheetBinding.sheetSpinnerPriority.selectedItem.toString()
            )

            db.collection("Tasks").document(task.id).update(updatedTaskData)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Task updated successfully", Toast.LENGTH_SHORT).show()
                    bottomSheetBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                    binding.bottomNav.visibility = View.VISIBLE
                    binding.bottomSheet.bottomSheet.visibility = View.GONE
                    binding.addTaskButton.visibility = View.VISIBLE
                }
                .addOnFailureListener { e ->
                    Toast.makeText(requireContext(), "Error updating task: ${e.message}", Toast.LENGTH_LONG).show()
                    bottomSheetBinding.sheetLoading.visibility = View.GONE
                    binding.bottomSheet.bottomSheet.visibility = View.GONE
                    binding.bottomNav.visibility = View.VISIBLE
                    binding.addTaskButton.visibility = View.VISIBLE
                }
        }
    }

    private fun startListeningTasks(userId: String) {
        snapshotListener = db.collection("Tasks")
            .whereEqualTo("userId", userId)
            .whereEqualTo("completed", false)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(requireContext(), "Error listening to tasks: ${error.message}", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                val list = mutableListOf<taskDataClass>()
                value?.forEach { doc ->
                    list.add(taskDataClass(
                        doc.id,
                        doc.getString("name") ?: "",
                        doc.getString("description") ?: "",
                        doc.getTimestamp("date") ?: com.google.firebase.Timestamp.now(),
                        doc.getString("priority") ?: "",
                        doc.getString("location") ?: ""
                    ))
                }
                adapter.submitList(list)
            }
    }

    private fun startListeningCompletedTasks(userId: String) {
        snapshotListener = db.collection("Tasks")
            .whereEqualTo("userId", userId)
            .whereEqualTo("completed", true)
            .addSnapshotListener { value, error ->
                if (error != null) {
                    Toast.makeText(requireContext(), "Error listening to completed tasks: ${error.message}", Toast.LENGTH_LONG).show()
                    return@addSnapshotListener
                }
                val list = mutableListOf<taskDataClass>()
                value?.forEach { doc ->
                    list.add(taskDataClass(
                        doc.id,
                        doc.getString("name") ?: "",
                        doc.getString("description") ?: "",
                        doc.getTimestamp("date") ?: com.google.firebase.Timestamp.now(),
                        doc.getString("priority") ?: "",
                        doc.getString("location") ?: "",
                        doc.getBoolean("complated") ?: true
                    ))
                }
                adapter.submitList(list)
            }
    }

    override fun onDestroyView() {
        super.onDestroyView()

        snapshotListener?.remove()
        _binding = null
    }
}