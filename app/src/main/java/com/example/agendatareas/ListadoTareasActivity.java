package com.example.agendatareas;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class ListadoTareasActivity extends AppCompatActivity implements TareaAdapter.OnTareaInteractionListener {

    private AdminSQLiteOpenHelper dbHelper;
    private RecyclerView rvTareas;
    private TareaAdapter tareaAdapter;
    private List<Tarea> listaTodasTareas;
    private List<Estado> listaFiltros;
    private Spinner spinnerFiltroEstado;
    private Button btnAplicarFiltro, btnVolver;

    private int estadoSeleccionadoId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_listado_tareas);

        dbHelper = new AdminSQLiteOpenHelper(this);


        rvTareas = findViewById(R.id.rvTareas);
        spinnerFiltroEstado = findViewById(R.id.spinnerFiltroEstado);
        btnAplicarFiltro = findViewById(R.id.btnAplicarFiltro);
        btnVolver = findViewById(R.id.btnVolver);


        rvTareas.setLayoutManager(new LinearLayoutManager(this));
        listaTodasTareas = new ArrayList<>();
        // Inicializamos el adaptador y le pasamos 'this' como listener
        tareaAdapter = new TareaAdapter(this, listaTodasTareas, this);
        rvTareas.setAdapter(tareaAdapter);


        cargarEstadosFiltro();
        cargarTareas(0);


        btnAplicarFiltro.setOnClickListener(v -> aplicarFiltro());
        btnVolver.setOnClickListener(v -> finish());

        spinnerFiltroEstado.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                estadoSeleccionadoId = listaFiltros.get(position).getId();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                estadoSeleccionadoId = 0;
            }
        });
    }

    private void cargarEstadosFiltro() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        listaFiltros = new ArrayList<>();

        listaFiltros.add(new Estado(0, "Mostrar Todas"));

        Cursor cursor = db.rawQuery("SELECT " + AdminSQLiteOpenHelper.COL_ESTADO_ID + ", " +
                AdminSQLiteOpenHelper.COL_ESTADO_NOMBRE + " FROM " + AdminSQLiteOpenHelper.TABLA_ESTADOS, null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(0);
                String nombre = cursor.getString(1);
                listaFiltros.add(new Estado(id, nombre));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        ArrayAdapter<Estado> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, listaFiltros);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerFiltroEstado.setAdapter(adapter);
    }


    private void cargarTareas(int estadoId) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        listaTodasTareas.clear();

        String selectQuery;
        String[] selectionArgs = null;

        if (estadoId == 0) {
            selectQuery = "SELECT * FROM " + AdminSQLiteOpenHelper.TABLA_TAREAS;
        } else {
            selectQuery = "SELECT * FROM " + AdminSQLiteOpenHelper.TABLA_TAREAS +
                    " WHERE " + AdminSQLiteOpenHelper.COL_TAREA_ESTADO_ID + " = ?";
            selectionArgs = new String[]{String.valueOf(estadoId)};
        }

        Cursor cursor = db.rawQuery(selectQuery, selectionArgs);

        if (cursor.moveToFirst()) {
            do {
                Tarea tarea = new Tarea();
                tarea.setId(cursor.getInt(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COL_TAREA_ID)));
                tarea.setFecha(cursor.getString(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COL_TAREA_FECHA)));
                tarea.setTitulo(cursor.getString(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COL_TAREA_TITULO)));
                tarea.setDescripcion(cursor.getString(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COL_TAREA_DESCRIPCION)));
                tarea.setLugar(cursor.getString(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COL_TAREA_LUGAR)));
                tarea.setEstadoId(cursor.getInt(cursor.getColumnIndexOrThrow(AdminSQLiteOpenHelper.COL_TAREA_ESTADO_ID)));
                listaTodasTareas.add(tarea);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        tareaAdapter.setTareas(listaTodasTareas);

        if (listaTodasTareas.isEmpty()) {
            Toast.makeText(this, "No hay tareas para el filtro seleccionado.", Toast.LENGTH_SHORT).show();
        }
    }

    private void aplicarFiltro() {
        cargarTareas(estadoSeleccionadoId);
    }

    @Override
    public void onEstadoChange(int tareaId, int estadoActualId) {
        int nuevoEstadoId;
        String mensaje;

        if (estadoActualId == 1) {
            nuevoEstadoId = 2;
            mensaje = "Tarea iniciada (En Ejecución).";
        } else if (estadoActualId == 2) {
            nuevoEstadoId = 3;
            mensaje = "Tarea finalizada (Realizada).";
        } else {
            return;
        }

        if (actualizarEstadoTarea(tareaId, nuevoEstadoId)) {
            Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
            cargarTareas(estadoSeleccionadoId); // Recargar la lista
        } else {
            Toast.makeText(this, "Error al actualizar el estado.", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onShowDescription(String titulo, String descripcion, String lugar) {
        mostrarDialogoDescripcion(titulo, descripcion, lugar);
    }


    private boolean actualizarEstadoTarea(int id, int nuevoEstadoId) {
        SQLiteDatabase db = dbHelper.getWritableDatabase();

        ContentValues valores = new ContentValues();
        valores.put(AdminSQLiteOpenHelper.COL_TAREA_ESTADO_ID, nuevoEstadoId);

        int filasAfectadas = db.update(
                AdminSQLiteOpenHelper.TABLA_TAREAS,
                valores,
                AdminSQLiteOpenHelper.COL_TAREA_ID + " = ?",
                new String[]{String.valueOf(id)}
        );

        db.close();
        return filasAfectadas > 0;
    }


    private void mostrarDialogoDescripcion(String titulo, String descripcion, String lugar) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);

        builder.setTitle(titulo)
                .setMessage("Lugar: " + lugar + "\n\nDescripción:\n" + descripcion)
                .setPositiveButton("Cerrar", (dialog, which) -> {
                    dialog.dismiss();
                });

        builder.create().show();
    }
}