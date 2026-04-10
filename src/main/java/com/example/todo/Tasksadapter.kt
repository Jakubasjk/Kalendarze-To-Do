// TasksAdapter.kt - Poprawiona wersja z użyciem holder.bindingAdapterPosition w listenerach
package com.example.todo

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TasksAdapter(
    private val tasks: MutableList<Task>,
    private val onDelete: (Int) -> Unit,
    private val onToggle: (Int) -> Unit,
    private val onStartDrag: (RecyclerView.ViewHolder) -> Unit
) : RecyclerView.Adapter<TasksAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val cbCompleted: CheckBox = view.findViewById(R.id.cbCompleted)
        val tvTask: TextView = view.findViewById(R.id.tvTask)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
        val dragHandle: ImageView = view.findViewById(R.id.dragHandle)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val task = tasks[position]
        holder.tvTask.text = task.description
        holder.cbCompleted.isChecked = task.completed

        if (task.completed) {
            holder.tvTask.paintFlags = holder.tvTask.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.tvTask.paintFlags = holder.tvTask.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Poprawione listenery - używają aktualnej pozycji (bindingAdapterPosition)
        holder.cbCompleted.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                onToggle(currentPosition)
            }
        }

        holder.btnDelete.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                onDelete(currentPosition)
            }
        }

        holder.dragHandle.setOnLongClickListener {
            onStartDrag(holder)
            true
        }
    }

    override fun getItemCount(): Int = tasks.size
}