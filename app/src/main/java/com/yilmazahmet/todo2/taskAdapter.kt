package com.yilmazahmet.todo2

import android.icu.text.SimpleDateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.yilmazahmet.todo2.databinding.RecyclerNotcomplateRowBinding
import java.util.Locale

class taskAdapter(var onEditClickListener: (taskDataClass) -> Unit)
    : ListAdapter<taskDataClass, taskAdapter.TaskViewHolder>(DiffCallback) {

    object DiffCallback : DiffUtil.ItemCallback<taskDataClass>() {
        override fun areItemsTheSame(oldItem: taskDataClass, newItem: taskDataClass): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: taskDataClass, newItem: taskDataClass): Boolean {
            return oldItem == newItem
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = RecyclerNotcomplateRowBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = getItem(position)  // 🔑 Artık taskList yok, getItem() kullanıyoruz

        holder.binding.taskDescription.text = task.description
        holder.binding.taskTitle.text = task.name
        holder.binding.taskPriority.text = task.priority

        val formattedDate = task.date.toDate()
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        holder.binding.taskDueDate.text = sdf.format(formattedDate)

        holder.binding.taskLocation.text = task.location

        // Önce varsayılan olarak görünür/görünmez ayarla
        if (task.isCompleted == false) {
            holder.binding.doneButton.visibility = View.VISIBLE
            holder.binding.editButton.visibility = View.VISIBLE
        } else {
            holder.binding.doneButton.visibility = View.GONE
            holder.binding.editButton.visibility = View.GONE
        }

        // Edit
        holder.binding.editButton.setOnClickListener {
            onEditClickListener.invoke(task)
        }

        // Done
        holder.binding.doneButton.setOnClickListener {
            if (task.isCompleted == true) {
                Toast.makeText(holder.itemView.context, "Zaten tamamlamışsınız", Toast.LENGTH_LONG)
                    .show()
            } else {
                val db = FirebaseFirestore.getInstance()
                val taskRef = db.collection("Tasks").document(task.id)

                taskRef.update("completed", true)
                    .addOnSuccessListener {
                        Toast.makeText(
                            holder.itemView.context,
                            "Görev başarıyla tamamlandı!",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    .addOnFailureListener { e ->
                        Toast.makeText(
                            holder.itemView.context,
                            "Görev tamamlanamadı ${e.localizedMessage}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
        }

        // Delete
        holder.binding.deleteButton.setOnClickListener {
            val db = FirebaseFirestore.getInstance()
            val taskRef = db.collection("Tasks").document(task.id)

            taskRef.delete().addOnSuccessListener {
                Toast.makeText(
                    holder.itemView.context,
                    "Silme işlemi başarı ile gerçekleşti",
                    Toast.LENGTH_LONG
                ).show()
            }.addOnFailureListener {
                Toast.makeText(
                    holder.itemView.context,
                    "Silme işlemi başarısız oldu",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    class TaskViewHolder(val binding: RecyclerNotcomplateRowBinding) :
        RecyclerView.ViewHolder(binding.root)
}