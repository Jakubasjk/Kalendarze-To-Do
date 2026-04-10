
package com.example.todo

import android.graphics.Paint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.Collections
import java.util.Date
import java.util.Locale


data class Task(
    val description: String,
    var completed: Boolean = false
)

class TasksDayFragment : Fragment() {

    companion object {
        private const val ARG_DATE = "date_millis"

        fun newInstance(dateMillis: Long): TasksDayFragment {
            val fragment = TasksDayFragment()
            val args = Bundle()
            args.putLong(ARG_DATE, dateMillis)
            fragment.arguments = args
            return fragment
        }
    }

    private lateinit var rvTasks: RecyclerView
    private lateinit var etTask: EditText
    private lateinit var btnAdd: Button
    private lateinit var tvDate: TextView
    private var tasks: MutableList<Task> = mutableListOf()
    private lateinit var adapter: TasksAdapter
    private var dateMillis: Long = 0
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val itemTouchHelper by lazy {
        val simpleCallback = object : ItemTouchHelper.SimpleCallback(
            ItemTouchHelper.UP or ItemTouchHelper.DOWN, 0
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                val from = viewHolder.bindingAdapterPosition
                val to = target.bindingAdapterPosition
                Collections.swap(tasks, from, to)
                adapter.notifyItemMoved(from, to)
                saveTasks()
                return true
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {}
        }
        ItemTouchHelper(simpleCallback)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_tasks_day, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dateMillis = arguments?.getLong(ARG_DATE) ?: System.currentTimeMillis()

        rvTasks = view.findViewById(R.id.rvTasks)
        etTask = view.findViewById(R.id.etTask)
        btnAdd = view.findViewById(R.id.btnAdd)
        tvDate = view.findViewById(R.id.tvDate)

        val dateString = dateFormat.format(Date(dateMillis))
        val fullDateStr = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
            .format(Date(dateMillis))
            .replaceFirstChar { it.uppercase() }
        tvDate.text = fullDateStr

        loadTasks(dateString)

        adapter = TasksAdapter(tasks,
            onDelete = { position ->
                tasks.removeAt(position)
                adapter.notifyItemRemoved(position)
                saveTasks()
            },
            onToggle = { position ->
                tasks[position].completed = !tasks[position].completed
                adapter.notifyItemChanged(position)
                saveTasks()
            },
            onStartDrag = { viewHolder ->
                itemTouchHelper.startDrag(viewHolder)
            }
        )

        rvTasks.layoutManager = LinearLayoutManager(requireContext())
        rvTasks.adapter = adapter
        itemTouchHelper.attachToRecyclerView(rvTasks)

        btnAdd.setOnClickListener {
            val description = etTask.text.toString().trim()
            if (description.isNotEmpty()) {
                tasks.add(Task(description))
                adapter.notifyItemInserted(tasks.size - 1)
                etTask.text.clear()
                saveTasks()
            }
        }
    }

    private fun saveTasks() {
        val dateString = dateFormat.format(Date(dateMillis))
        val prefs = requireContext().getSharedPreferences("tasks_prefs", android.content.Context.MODE_PRIVATE)
        val editor = prefs.edit()
        val json = Gson().toJson(tasks)
        editor.putString(dateString, json)
        editor.apply()
    }

    private fun loadTasks(date: String) {
        val prefs = requireContext().getSharedPreferences("tasks_prefs", android.content.Context.MODE_PRIVATE)
        val json = prefs.getString(date, null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Task>>() {}.type
            tasks = Gson().fromJson(json, type)
        } else {
            tasks = mutableListOf()
        }
    }
}