package com.example.daftar_mahasiswa

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.daftar_mahasiswa.db.AppDatabase
import com.example.daftar_mahasiswa.db.Student
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var etNim: EditText
    private lateinit var btnSave: Button
    private lateinit var recyclerView: RecyclerView

    private lateinit var studentAdapter: StudentAdapter
    private lateinit var db: AppDatabase

    // STATE UNTUK EDIT/UPDATE
    private var studentToUpdate: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Inisialisasi View components
        etNama = findViewById(R.id.etNama)
        etNim = findViewById(R.id.etNim)
        btnSave = findViewById(R.id.btnSave)
        recyclerView = findViewById(R.id.recyclerView)

        // Inisialisasi Database
        db = AppDatabase.getDatabase(this)

        // PERBAIKAN: Memanggil StudentAdapter dengan TIGA parameter
        studentAdapter = StudentAdapter(
            mutableListOf(),
            onDeleteClick = { student ->
                deleteStudent(student)
            },
            onItemClick = { student -> // Parameter ketiga untuk Edit
                prepareForUpdate(student)
            }
        )
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = studentAdapter
        }

        // Listener Tombol Simpan/Update
        btnSave.setOnClickListener {
            if (studentToUpdate == null) {
                saveStudent() // Insert Baru
            } else {
                updateStudent() // Update Data Lama
            }
        }

        // Muat Data Awal
        loadStudents()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    // --- FUNGSI UPDATE/EDIT ---
    private fun prepareForUpdate(student: Student) {
        studentToUpdate = student
        etNama.setText(student.nama)
        etNim.setText(student.nim)
        btnSave.text = "Update"
        Toast.makeText(this, "Mode Edit: Masukkan perubahan", Toast.LENGTH_SHORT).show()
    }

    private fun updateStudent() {
        val newNama = etNama.text.toString()
        val newNim = etNim.text.toString()

        if (newNama.isBlank() || newNim.isBlank()) {
            Toast.makeText(this, "Nama dan NIM tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }

        val student = studentToUpdate ?: return
        val updatedStudent = student.copy(nama = newNama, nim = newNim)

        lifecycleScope.launch(Dispatchers.IO) {
            db.studentDao().updateStudent(updatedStudent)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, "Mahasiswa ${updatedStudent.nama} berhasil diupdate", Toast.LENGTH_SHORT).show()
                resetForm()
                loadStudents()
            }
        }
    }
    // --- FUNGSI LAIN ---

    private fun saveStudent() {
        val nama = etNama.text.toString()
        val nim = etNim.text.toString()
        if (nama.isBlank() || nim.isBlank()) {
            Toast.makeText(this, "Nama dan NIM tidak boleh kosong", Toast.LENGTH_SHORT).show()
            return
        }
        val student = Student(nama = nama, nim = nim)
        lifecycleScope.launch(Dispatchers.IO) {
            db.studentDao().insertStudent(student)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, "Mahasiswa berhasil disimpan", Toast.LENGTH_SHORT).show()
                resetForm()
                loadStudents()
            }
        }
    }

    private fun deleteStudent(student: Student) {
        lifecycleScope.launch(Dispatchers.IO) {
            db.studentDao().deleteStudent(student)
            withContext(Dispatchers.Main) {
                Toast.makeText(this@MainActivity, "Mahasiswa ${student.nama} dihapus", Toast.LENGTH_SHORT).show()
                loadStudents()
            }
        }
    }

    private fun loadStudents() {
        lifecycleScope.launch(Dispatchers.IO) {
            val students = db.studentDao().getAllStudents()
            withContext(Dispatchers.Main) {
                studentAdapter.setData(students)
            }
        }
    }

    private fun resetForm() {
        studentToUpdate = null
        etNama.text.clear()
        etNim.text.clear()
        btnSave.text = "Simpan"
    }
}