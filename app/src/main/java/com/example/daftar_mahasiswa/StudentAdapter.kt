package com.example.daftar_mahasiswa

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.daftar_mahasiswa.db.Student // <-- PASTIKAN IMPORT INI ADA DAN BENAR!

class StudentAdapter(
    private var students: MutableList<Student>,
    private val onDeleteClick: (Student) -> Unit,
    private val onItemClick: (Student) -> Unit // <-- PASTIKAN PARAMETER KETIGA INI ADA
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = students[position]
        holder.bind(student)
    }

    override fun getItemCount(): Int = students.size

    fun setData(newStudents: List<Student>) {
        students.clear()
        students.addAll(newStudents)
        notifyDataSetChanged()
    }

    inner class StudentViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNama: TextView = itemView.findViewById(R.id.tvNama)
        private val tvNim: TextView = itemView.findViewById(R.id.tvNim)
        private val ivHapus: ImageView = itemView.findViewById(R.id.ivHapus)

        fun bind(student: Student) {
            tvNama.text = student.nama
            tvNim.text = student.nim

            // 1. Listener untuk HAPUS
            ivHapus.setOnClickListener {
                onDeleteClick(student)
            }

            // 2. Listener untuk EDIT (Item diklik)
            itemView.setOnClickListener { // <-- PASTIKAN INI ADA untuk mengaktifkan mode edit
                onItemClick(student)
            }
        }
    }
}