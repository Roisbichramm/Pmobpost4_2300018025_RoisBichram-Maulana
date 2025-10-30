package com.rois.pos4

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar

class MainActivity : AppCompatActivity() {



    // Deklarasi komponen input
    private lateinit var etNama: EditText

    private lateinit var mPendudukDao : PendudukDao

    private lateinit var appExecutor : AppExecutor
    private lateinit var etNIK: EditText
    private lateinit var etKabupaten: EditText
    private lateinit var etKecamatan: EditText
    private lateinit var etDesa: EditText
    private lateinit var etRT: EditText
    private lateinit var etRW: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var spStatus: Spinner
    private lateinit var btnSimpan: Button
    private lateinit var btnReset: Button
    private lateinit var tvOutput: TextView

    // List untuk menyimpan data sementara
    private val daftarPenduduk = mutableListOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)


        // Hubungkan variabel dengan komponen di XML
        etNama = findViewById(R.id.etNama)
        etNIK = findViewById(R.id.etNIK)
        etKabupaten = findViewById(R.id.etKabupaten)
        etKecamatan = findViewById(R.id.etKecamatan)
        etDesa = findViewById(R.id.etDesa)
        etRT = findViewById(R.id.etRT)
        etRW = findViewById(R.id.etRW)
        rgGender = findViewById(R.id.rgGender)
        spStatus = findViewById(R.id.spStatus)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnReset = findViewById(R.id.btnReset)
        tvOutput = findViewById(R.id.tvOutput)

        appExecutor = AppExecutor()
        val db = DatabasePenduduk.getDatabase(this)
        mPendudukDao = db.pendudukDao()

        // Isi pilihan status ke spinner
        val statusList = arrayOf("Belum Menikah", "Menikah", "Cerai Hidup", "Cerai Mati")
        spStatus.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, statusList)

        // Tombol SIMPAN → panggil fungsi simpanData()
        btnSimpan.setOnClickListener { simpanData() }

        // Tombol RESET → hapus semua data dan reset tampilan
        btnReset.setOnClickListener {
            daftarPenduduk.clear()
            tvOutput.text = "Daftar Penduduk Negara:\nBelum ada data yang tersimpan."
            Snackbar.make(btnReset, "Data berhasil direset!", Snackbar.LENGTH_SHORT).show()
        }

        // Teks awal
        tvOutput.text = "Daftar Penduduk Negara:\nBelum ada data yang tersimpan."
    }

    // Fungsi untuk menyimpan data warga
    private fun simpanData() {
        val nama = etNama.text.toString().trim()
        val nik = etNIK.text.toString().trim()
        val kabupaten = etKabupaten.text.toString().trim()
        val kecamatan = etKecamatan.text.toString().trim()
        val desa = etDesa.text.toString().trim()
        val rt = etRT.text.toString().trim()
        val rw = etRW.text.toString().trim()
        val genderId = rgGender.checkedRadioButtonId
        val status = spStatus.selectedItem.toString()

        // Validasi form
        if (nama.isEmpty() || nik.isEmpty() || kabupaten.isEmpty() || kecamatan.isEmpty()
            || desa.isEmpty() || rt.isEmpty() || rw.isEmpty() || genderId == -1) {
            Snackbar.make(btnSimpan, "Semua data harus diisi!", Snackbar.LENGTH_SHORT).show()
            return
        }

        val gender = findViewById<RadioButton>(genderId).text.toString()

        val pendudukBaru = Penduduk(
            nama = nama,
            nik = nik,
            kabupaten = kabupaten,
            kecamatan = kecamatan,
            desa = desa,
            rt = rt,
            rw = rw,
            gender = gender,
            status = status,
        )

//      Tambah data baru ke List
        val nomor = daftarPenduduk.size + 1
        val data = "$nomor. $nama ($gender) - $status\n" +
                "NIK: $nik\n" +
                "Alamat: RT $rt/RW $rw, $desa, $kecamatan, $kabupaten\n"

        daftarPenduduk.add(data)
        // Tampilkan semua data
        val hasil = StringBuilder("Daftar Warga Negara: \n")
        daftarPenduduk.forEach { hasil.append(it).append("\n")}
        tvOutput.text = hasil.toString()

        appExecutor.diskIO.execute {
                mPendudukDao.insert(pendudukBaru)
                runOnUiThread {
                    Snackbar.make(btnSimpan, "Data berhasil disimpan!", Snackbar.LENGTH_SHORT).show()
                    kosongkanForm()

                }

            }
    }

    // Kosongkan form setelah simpan
    private fun kosongkanForm() {
        etNama.text.clear()
        etNIK.text.clear()
        etKabupaten.text.clear()
        etKecamatan.text.clear()
        etDesa.text.clear()
        etRT.text.clear()
        etRW.text.clear()
        rgGender.clearCheck()
        spStatus.setSelection(0)
    }
}
