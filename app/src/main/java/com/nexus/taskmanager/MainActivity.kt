package com.nexus.taskmanager

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.nexus.taskmanager.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val taskList = mutableListOf<Task>()
    private lateinit var taskAdapter: TaskAdapter
    private var nextId = 1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            setupRecyclerView()
            setupListeners()
            loadInitialTasks()
        } catch (e: Exception) {
            Toast.makeText(this, "خطأ في تشغيل التطبيق: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupRecyclerView() {
        taskAdapter = TaskAdapter(
            tasks = taskList,
            onTaskCheckedChange = { task, isChecked ->
                val index = taskList.indexOf(task)
                if (index != -1) {
                    taskList[index] = task.copy(isCompleted = isChecked)
                }
            },
            onTaskDelete = { task ->
                val index = taskList.indexOf(task)
                if (index != -1) {
                    taskList.removeAt(index)
                    taskAdapter.notifyItemRemoved(index)
                    checkEmptyState()
                }
            }
        )

        binding.recyclerViewTasks.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
        checkEmptyState()
    }

    private fun setupListeners() {
        binding.btnAddTask.setOnClickListener {
            val title = binding.etTaskInput.text.toString().trim()
            if (title.isNotEmpty()) {
                val newTask = Task(id = nextId++, title = title, isCompleted = false)
                taskList.add(0, newTask)
                taskAdapter.notifyItemInserted(0)
                binding.recyclerViewTasks.scrollToPosition(0)
                binding.etTaskInput.text?.clear()
                checkEmptyState()
            } else {
                binding.etTaskInput.error = "الرجاء إدخال عنوان المهمة"
            }
        }
    }

    private fun loadInitialTasks() {
        if (taskList.isEmpty()) {
            taskList.add(Task(nextId++, "مرحباً بك في تطبيق إدارة المهام", false))
            taskList.add(Task(nextId++, "اضغط على زر الإضافة لتسجيل مهمة جديدة", false))
            taskAdapter.notifyDataSetChanged()
            checkEmptyState()
        }
    }

    private fun checkEmptyState() {
        if (taskList.isEmpty()) {
            binding.tvEmptyState.visibility = View.VISIBLE
            binding.recyclerViewTasks.visibility = View.GONE
        } else {
            binding.tvEmptyState.visibility = View.GONE
            binding.recyclerViewTasks.visibility = View.VISIBLE
        }
    }
}
