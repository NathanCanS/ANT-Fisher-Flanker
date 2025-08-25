package com.example.fisherflanker

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var playButton: Button
    private lateinit var titleText: TextView
    private lateinit var instructionText: TextView
    private lateinit var aplicadorEditText: EditText
    private lateinit var tabletEditText: EditText
    private lateinit var escuelaEditText: EditText
    private lateinit var participanteEditText: EditText
    private lateinit var gradoEditText: EditText
    private lateinit var grupoSpinner: Spinner
    private lateinit var subjectNumberEditText: EditText
    private lateinit var testNumberEditText: EditText

    // Variables para los nuevos botones
    private lateinit var block1Button: Button
    private lateinit var block2Button: Button
    private lateinit var block3Button: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        initViews()
        setupClickListeners()
    }

    private fun initViews() {
        playButton = findViewById(R.id.playButton)
        titleText = findViewById(R.id.titleText)
        instructionText = findViewById(R.id.instructionText)
        aplicadorEditText = findViewById(R.id.aplicadorEditText)
        tabletEditText = findViewById(R.id.tabletEditText)
        escuelaEditText = findViewById(R.id.escuelaEditText)
        participanteEditText = findViewById(R.id.participanteEditText)
        gradoEditText = findViewById(R.id.gradoEditText)
        grupoSpinner = findViewById(R.id.grupoSpinner)
        subjectNumberEditText = findViewById(R.id.subjectNumberEditText)
        testNumberEditText = findViewById(R.id.testNumberEditText)

        // Inicializar los nuevos botones
        block1Button = findViewById(R.id.block1Button)
        block2Button = findViewById(R.id.block2Button)
        block3Button = findViewById(R.id.block3Button)

        setupSpinner()
    }

    private fun setupSpinner() {
        val grupoOptions = arrayOf("GC", "GE")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, grupoOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        grupoSpinner.adapter = adapter
    }

    private fun setupClickListeners() {
        // Botón principal ▶ (flujo completo desde el inicio)
        playButton.setOnClickListener {
            startTaskFlow(0) // Empezar desde fase 0 (Instrucciones)
        }

        // Botones de acceso directo con nuevos índices de fase
        block1Button.setOnClickListener {
            startTaskFlow(2) // Fase 2: Directo a Bloque 1 (sin instrucciones ni práctica)
        }

        block2Button.setOnClickListener {
            startTaskFlow(4) // Fase 4: Directo a Bloque 2
        }

        block3Button.setOnClickListener {
            startTaskFlow(6) // Fase 6: Directo a Bloque 3
        }
    }

    private fun startTaskFlow(startingPhase: Int) {
        // Validate all input fields before starting test
        val aplicador = aplicadorEditText.text.toString().trim()
        val tablet = tabletEditText.text.toString().trim()
        val escuela = escuelaEditText.text.toString().trim()
        val participante = participanteEditText.text.toString().trim()
        val grado = gradoEditText.text.toString().trim()
        val grupo = grupoSpinner.selectedItem.toString()
        val subjectNumber = subjectNumberEditText.text.toString().trim()
        val testNumber = testNumberEditText.text.toString().trim()

        // Validate required fields
        if (aplicador.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el nombre del aplicador", Toast.LENGTH_SHORT).show()
            return
        }

        if (tablet.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el número de tablet", Toast.LENGTH_SHORT).show()
            return
        }

        if (escuela.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese la escuela", Toast.LENGTH_SHORT).show()
            return
        }

        if (participante.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el nombre del participante", Toast.LENGTH_SHORT).show()
            return
        }

        if (grado.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el grado", Toast.LENGTH_SHORT).show()
            return
        }

        if (subjectNumber.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el número de sujeto", Toast.LENGTH_SHORT).show()
            return
        }

        if (testNumber.isEmpty()) {
            Toast.makeText(this, "Por favor ingrese el número de prueba", Toast.LENGTH_SHORT).show()
            return
        }

        // Clear previous results before starting new test
        TaskDataManager.clearResults(this)

        val intent = Intent(this, TaskActivity::class.java)
        intent.putExtra("APLICADOR", aplicador)
        intent.putExtra("TABLET", tablet)
        intent.putExtra("ESCUELA", escuela)
        intent.putExtra("PARTICIPANTE", participante)
        intent.putExtra("GRADO", grado)
        intent.putExtra("GRUPO", grupo)
        intent.putExtra("SUBJECT_NUMBER", subjectNumber)
        intent.putExtra("TEST_NUMBER", testNumber)
        intent.putExtra("STARTING_PHASE", startingPhase) // Pasar la fase inicial
        startActivity(intent)
    }
}