package com.example.agendatareas;

import androidx.appcompat.app.AppCompatActivity;
import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private EditText etTitulo, etDescripcion, etLugar, etFecha;
    private Spinner spinnerEstado;
    private Button btnRegistrarTarea, btnVerListado;
    private AdminSQLiteOpenHelper dbHelper;

    private List<Estado> listaEstados;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new AdminSQLiteOpenHelper(this);

        etTitulo = findViewById(R.id.etTitulo);
        etDescripcion = findViewById(R.id.etDescripcion);
        etLugar = findViewById(R.id.etLugar);
        etFecha = findViewById(R.id.etFecha);
        spinnerEstado = findViewById(R.id.spinnerEstado);
        btnRegistrarTarea = findViewById(R.id.btnRegistrarTarea);
        btnVerListado = findViewById(R.id.btnVerListado);

        cargarEstadosEnSpinner();

        etFecha.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mostrarSelectorFecha();
            }
        });

        btnRegistrarTarea.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                registrarTarea();
            }
        });

        btnVerListado.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                switchToVerListado(); // Llama a la navegación real
            }
        });
    }


    private void cargarEstadosEnSpinner() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        listaEstados = new ArrayList<>();

        Cursor cursor = db.rawQuery("SELECT " + AdminSQLiteOpenHelper.COL_ESTADO_ID + ", " +
                AdminSQLiteOpenHelper.COL_ESTADO_NOMBRE + " FROM " + AdminSQLiteOpenHelper.TABLA_ESTADOS, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String nombre = cursor.getString(1);
                listaEstados.add(new Estado(id, nombre));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        ArrayAdapter<Estado> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, listaEstados);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEstado.setAdapter(adapter);

        spinnerEstado.setSelection(0);
    }


    private void mostrarSelectorFecha() {
        final Calendar c = Calendar.getInstance();
        int year = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year,
                                          int monthOfYear, int dayOfMonth) {
                        // Formato DD/MM/AAAA
                        etFecha.setText(dayOfMonth + "/" + (monthOfYear + 1) + "/" + year);
                    }
                }, year, month, day);
        datePickerDialog.show();
    }


    private void registrarTarea() {
        String titulo = etTitulo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();
        String lugar = etLugar.getText().toString().trim();
        String fecha = etFecha.getText().toString().trim();

        if (titulo.isEmpty() || descripcion.isEmpty() || lugar.isEmpty() || fecha.isEmpty()) {
            Toast.makeText(this, "Por favor, completa todos los campos.", Toast.LENGTH_SHORT).show();
            return;
        }

        Estado estadoSeleccionado = (Estado) spinnerEstado.getSelectedItem();
        int estadoId = estadoSeleccionado.getId();

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put(AdminSQLiteOpenHelper.COL_TAREA_TITULO, titulo);
        valores.put(AdminSQLiteOpenHelper.COL_TAREA_DESCRIPCION, descripcion);
        valores.put(AdminSQLiteOpenHelper.COL_TAREA_LUGAR, lugar);
        valores.put(AdminSQLiteOpenHelper.COL_TAREA_FECHA, fecha);
        valores.put(AdminSQLiteOpenHelper.COL_TAREA_ESTADO_ID, estadoId);

        long idRegistro = db.insert(AdminSQLiteOpenHelper.TABLA_TAREAS, null, valores);
        db.close();

        if (idRegistro > 0) {
            Toast.makeText(this, "Tarea registrada con ID: " + idRegistro, Toast.LENGTH_LONG).show();
            limpiarCampos();
        } else {
            Toast.makeText(this, "Error al registrar la tarea.", Toast.LENGTH_LONG).show();
        }
    }


    private void limpiarCampos() {
        etTitulo.setText("");
        etDescripcion.setText("");
        etLugar.setText("");
        etFecha.setText("");
        spinnerEstado.setSelection(0); // Vuelve a seleccionar "Pendiente"
    }


    private void switchToVerListado() {
        Intent intent = new Intent(MainActivity.this, ListadoTareasActivity.class);
        startActivity(intent);
    }
}